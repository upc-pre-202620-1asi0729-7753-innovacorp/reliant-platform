package com.innovacorp.reliant.platform.traceability.application.internal.queryservices;

import com.innovacorp.reliant.platform.traceability.application.internal.outboundservices.acl.ExternalIamService;
import com.innovacorp.reliant.platform.traceability.application.queryservices.FieldReturnQueryService;
import com.innovacorp.reliant.platform.traceability.domain.model.aggregates.FieldReturn;
import com.innovacorp.reliant.platform.traceability.domain.model.aggregates.RecoveredComponent;
import com.innovacorp.reliant.platform.traceability.domain.model.queries.GetAllFieldReturnsByComponentIdQuery;
import com.innovacorp.reliant.platform.traceability.domain.model.queries.GetFieldReturnByIdQuery;
import com.innovacorp.reliant.platform.traceability.domain.model.queries.GetPcrComplianceQuery;
import com.innovacorp.reliant.platform.traceability.domain.model.valueobjects.PcrOutcome;
import com.innovacorp.reliant.platform.traceability.domain.repositories.FieldReturnRepository;
import com.innovacorp.reliant.platform.traceability.domain.repositories.RecoveredComponentRepository;
import com.innovacorp.reliant.platform.shared.domain.model.valueobjects.OrganizationId;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class FieldReturnQueryServiceImpl implements FieldReturnQueryService {
    private final FieldReturnRepository fieldReturnRepository;
    private final RecoveredComponentRepository componentRepository;
    private final ExternalIamService externalIamService;

    public FieldReturnQueryServiceImpl(FieldReturnRepository fieldReturnRepository, RecoveredComponentRepository componentRepository, ExternalIamService externalIamService) {
        this.fieldReturnRepository = fieldReturnRepository;
        this.componentRepository = componentRepository;
        this.externalIamService = externalIamService;
    }

    @Override
    public Optional<FieldReturn> handle(GetFieldReturnByIdQuery query) {
        return fieldReturnRepository.findById(query.fieldReturnId());
    }

    @Override
    public List<FieldReturn> handle(GetAllFieldReturnsByComponentIdQuery query) {
        return fieldReturnRepository.findAllByComponentId(query.componentId());
    }

    @Override
    public List<PcrComplianceEntry> handle(GetPcrComplianceQuery query) {
        var returns = (query.assetOwner()
                ? fieldReturnRepository.findAllByAssetOwnerOrganizationId(query.organizationId())
                : fieldReturnRepository.findAllBySupplierOrganizationId(new OrganizationId(query.organizationId()))).stream()
                .filter(r -> query.from() == null || !r.getReturnedAt().isBefore(query.from()))
                .filter(r -> query.to() == null || !r.getReturnedAt().isAfter(query.to()))
                .toList();
        Map<String, List<FieldReturn>> groups = new LinkedHashMap<>();
        Map<String, String> labels = new LinkedHashMap<>();
        for (var r : returns) {
            var component = componentRepository.findById(r.getComponentIdValue());
            String key;
            String label;
            switch (query.groupBy()) {
                case MACHINE_MODEL -> { key = component.map(RecoveredComponent::getMachineModel).orElse("unknown"); label = key; }
                case COMPONENT_TYPE -> { key = component.map(c -> c.getComponentType().name()).orElse("unknown"); label = key; }
                default -> {
                    key = String.valueOf(r.getSupplierOrganizationIdValue());
                    label = externalIamService.fetchOrganizationLegalNameById(r.getSupplierOrganizationIdValue()).orElse("Supplier " + key);
                }
            }
            groups.computeIfAbsent(key, k -> new java.util.ArrayList<>()).add(r);
            labels.putIfAbsent(key, label);
        }
        return groups.entrySet().stream()
                .map(e -> {
                    var list = e.getValue();
                    long achieved = list.stream().filter(r -> r.getPcrOutcome() == PcrOutcome.ACHIEVED).count();
                    long premature = list.stream().filter(r -> r.getPcrOutcome() == PcrOutcome.PREMATURE_FAILURE).count();
                    long notEvaluable = list.stream().filter(r -> r.getPcrOutcome() == PcrOutcome.NOT_EVALUABLE).count();
                    long evaluable = achieved + premature;
                    double rate = evaluable == 0 ? 0.0 : (double) achieved / evaluable;
                    double averageLife = list.stream().filter(r -> r.getServiceLifeHours() != null).mapToInt(FieldReturn::getServiceLifeHours).average().orElse(0.0);
                    return new PcrComplianceEntry(e.getKey(), labels.get(e.getKey()), list.size(), achieved, premature, notEvaluable, rate, averageLife);
                })
                .sorted(Comparator.comparingDouble(PcrComplianceEntry::complianceRate).reversed())
                .toList();
    }
}
