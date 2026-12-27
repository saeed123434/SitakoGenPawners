package com.sitakogenpawners;

import com.sitakogenpawners.model.GeneratorRecipe;
import com.sitakogenpawners.util.GeneratorSanitizer;
import com.sitakogenpawners.util.TextUtil;
import org.bukkit.Material;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SitakoGenPawnersSmokeTest {

    @Test
    void recipeParsingAndFormattingWork() {
        GeneratorRecipe recipe = GeneratorRecipe.parse("DIAMOND:5:10:100");
        assertNotNull(recipe);
        assertEquals(Material.DIAMOND, recipe.getMaterial());
        assertNotNull(TextUtil.text("<gradient:#00FF5A:#FFD700>SitakoGenPawners</gradient>"));
    }

    @Test
    void legacyOpGeneratorSanitizerClampsRateAmountAndCapacity() {
        GeneratorRecipe opRecipe = new GeneratorRecipe(Material.DIAMOND, 64, 1, 100.0);
        GeneratorRecipe normalRecipe = new GeneratorRecipe(Material.COAL, 1, 10, 100.0);

        var res = GeneratorSanitizer.sanitize(List.of(opRecipe, normalRecipe), 999999, 10, 1, 2500);
        assertTrue(res.modified());
        assertEquals(2500, res.clampedCapacity());
        assertEquals(2, res.recipes().size());
        assertEquals(1, res.recipes().get(0).getAmount());
        assertEquals(10, res.recipes().get(0).getIntervalSeconds());
        assertEquals(1, res.recipes().get(1).getAmount());
        assertEquals(10, res.recipes().get(1).getIntervalSeconds());

        var clean = GeneratorSanitizer.sanitize(List.of(normalRecipe), 1250, 10, 1, 2500);
        assertFalse(clean.modified());
        assertEquals(1250, clean.clampedCapacity());
    }
}
