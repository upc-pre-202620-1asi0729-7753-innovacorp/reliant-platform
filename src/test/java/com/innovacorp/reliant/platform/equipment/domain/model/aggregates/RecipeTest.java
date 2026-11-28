package com.innovacorp.reliant.platform.equipment.domain.model.aggregates;

import com.innovacorp.reliant.platform.equipment.domain.model.events.RecipeCreatedEvent;
import com.innovacorp.reliant.platform.equipment.domain.model.events.RecipePublishedEvent;
import com.innovacorp.reliant.platform.equipment.domain.model.valueobjects.HvofSystemId;
import com.innovacorp.reliant.platform.equipment.domain.model.valueobjects.RecipeStatus;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RecipeTest {

    @Test
    void reconstitutionNeverReplaysTheCreationEvent() {
        var recipe = Recipe.reconstitute(12L, new HvofSystemId(1L), 12, "WC-10Co-4Cr", "Amperit 558.074", RecipeStatus.ACTIVE, List.of(), List.of());

        assertTrue(recipe.domainEvents().isEmpty());
        assertEquals(RecipeStatus.ACTIVE, recipe.getStatus());
    }

    @Test
    void registersTheCreationEventOnlyWhenTheRepositoryAsksForIt() {
        var recipe = new Recipe(new HvofSystemId(1L), 12, "WC-10Co-4Cr", "Amperit 558.074", List.of(), List.of());

        assertTrue(recipe.domainEvents().isEmpty());
        recipe.onCreated();

        assertEquals(1, recipe.domainEvents().size());
        assertInstanceOf(RecipeCreatedEvent.class, recipe.domainEvents().iterator().next());
    }

    @Test
    void publishingADraftRegistersThePublishedEventAndRejectsASecondPublication() {
        var recipe = new Recipe(new HvofSystemId(1L), 12, "WC-10Co-4Cr", "Amperit 558.074", List.of(), List.of());

        recipe.publish();

        assertEquals(RecipeStatus.ACTIVE, recipe.getStatus());
        assertInstanceOf(RecipePublishedEvent.class, recipe.domainEvents().iterator().next());
        assertThrows(IllegalStateException.class, recipe::publish);
    }
}
