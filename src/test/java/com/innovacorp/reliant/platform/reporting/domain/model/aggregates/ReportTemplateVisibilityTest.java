package com.innovacorp.reliant.platform.reporting.domain.model.aggregates;

import com.innovacorp.reliant.platform.reporting.domain.model.valueobjects.HexColor;
import com.innovacorp.reliant.platform.reporting.domain.model.valueobjects.PageOrientation;
import com.innovacorp.reliant.platform.reporting.domain.model.valueobjects.PageSize;
import com.innovacorp.reliant.platform.reporting.domain.model.valueobjects.ReportKind;
import com.innovacorp.reliant.platform.reporting.domain.model.valueobjects.TemplateStatus;
import com.innovacorp.reliant.platform.reporting.domain.model.valueobjects.TemplateVisibility;
import com.innovacorp.reliant.platform.shared.domain.model.valueobjects.OrganizationId;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ReportTemplateVisibilityTest {

    private ReportTemplate template() {
        return ReportTemplate.reconstitute(1L, new OrganizationId(1L), 9L, ReportKind.QUALITY_CERTIFICATE, "Certificate", "", new HexColor("#1F3A5F"), new HexColor("#F08A24"),
                "", "", PageSize.A4, PageOrientation.PORTRAIT, true, true, TemplateStatus.ACTIVE, List.of(), TemplateVisibility.ORGANIZATION, List.of());
    }

    @Test
    void onlyTheOwnerSharesAndSharedUsersCanUseIt() {
        var template = template();

        assertThrows(IllegalStateException.class, () -> template.share(4L, TemplateVisibility.PRIVATE, List.of()));

        template.share(9L, TemplateVisibility.SHARED, List.of(4L, 4L, 7L));
        assertEquals(List.of(4L, 7L), template.getSharedWithUserIds());
        assertTrue(template.isUsableBy(9L));
        assertTrue(template.isUsableBy(4L));
        assertFalse(template.isUsableBy(5L));

        template.share(9L, TemplateVisibility.PRIVATE, null);
        assertTrue(template.getSharedWithUserIds().isEmpty());
        assertFalse(template.isUsableBy(4L));
    }
}
