package com.innovacorp.reliant.platform.processmonitoring.application.internal.outboundservices.acl;

import com.innovacorp.reliant.platform.equipment.interfaces.acl.EquipmentContextFacade;
import com.innovacorp.reliant.platform.processmonitoring.domain.model.valueobjects.RecipeBand;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Wraps the Equipment ACL facade and translates its snapshots into this context's value objects.
 */
@Service
public class ExternalEquipmentService {
    private final EquipmentContextFacade equipmentContextFacade;

    public ExternalEquipmentService(EquipmentContextFacade equipmentContextFacade) {
        this.equipmentContextFacade = equipmentContextFacade;
    }

    public Long fetchHvofSystemOrganizationId(Long hvofSystemId) {
        return equipmentContextFacade.fetchHvofSystemOrganizationId(hvofSystemId);
    }

    public List<RecipeBand> fetchActiveRecipeBands(Long hvofSystemId, Integer recipeNumber) {
        return equipmentContextFacade.fetchActiveRecipeBands(hvofSystemId, recipeNumber).stream()
                .map(s -> new RecipeBand(s.parameter(), s.setpoint(), s.lowerShutdown(), s.lowerWarning(), s.nominalMin(), s.nominalMax(),
                        s.upperWarning(), s.upperShutdown(), s.unitSymbol(), s.unitCategory()))
                .toList();
    }

    public String fetchHvofSystemStatus(Long hvofSystemId) {
        return equipmentContextFacade.fetchHvofSystemStatus(hvofSystemId);
    }

    public List<String> fetchActiveRecipeApplicableComponentTypes(Long hvofSystemId, Integer recipeNumber) {
        return equipmentContextFacade.fetchActiveRecipeApplicableComponentTypes(hvofSystemId, recipeNumber);
    }

    public List<DerivedParameterSpec> fetchActiveRecipeDerivedParameters(Long hvofSystemId, Integer recipeNumber) {
        return equipmentContextFacade.fetchActiveRecipeDerivedParameters(hvofSystemId, recipeNumber).stream()
                .map(d -> new DerivedParameterSpec(d.name(), d.leftParameter(), d.operator(), d.rightParameter(), d.unitSymbol()))
                .toList();
    }

    /** Process Monitoring's own copy of a derived parameter definition (no Equipment type crosses the boundary). */
    public record DerivedParameterSpec(String name, String leftParameter, String operator, String rightParameter, String unitSymbol) {
        public double evaluate(double left, double right) {
            return switch (operator) {
                case "+" -> left + right;
                case "-" -> left - right;
                case "*" -> left * right;
                default -> right == 0 ? Double.NaN : left / right;
            };
        }
    }
}
