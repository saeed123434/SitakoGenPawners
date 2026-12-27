package com.sitakogenpawners.util;

import com.sitakogenpawners.model.GeneratorRecipe;
import org.bukkit.configuration.file.FileConfiguration;

import java.util.ArrayList;
import java.util.List;

/**
 * Enforces hard economy balance caps on both loaded and newly-placed generators so legacy OP
 * generator items tucked inside chests/vaults cannot bypass balanced drop intervals, quantities,
 * storage capacities, or voucher-only Auto-Sell rules.
 */
public final class GeneratorSanitizer {

    public record SanitizeResult(List<GeneratorRecipe> recipes, int clampedCapacity, boolean modified) {}

    private GeneratorSanitizer() {
    }

    public static int getMinIntervalSeconds(FileConfiguration cfg) {
        return cfg == null ? 10 : Math.max(1, cfg.getInt("balance.min-interval-seconds", 10));
    }

    public static int getMaxAmountPerDrop(FileConfiguration cfg) {
        return cfg == null ? 1 : Math.max(1, cfg.getInt("balance.max-amount-per-drop", 1));
    }

    public static int getMaxCapacityCap(FileConfiguration cfg) {
        return cfg == null ? 2500 : Math.max(100, cfg.getInt("balance.max-capacity-cap", 2500));
    }

    public static boolean isRequireV2AutoSell(FileConfiguration cfg) {
        return cfg == null || cfg.getBoolean("balance.require-v2-autosell-voucher", true);
    }

    public static boolean isEnabled(FileConfiguration cfg) {
        return cfg == null || cfg.getBoolean("balance.sanitize-legacy-generators", true);
    }

    public static SanitizeResult sanitize(List<GeneratorRecipe> recipes, int maxCapacity, int minIntervalSec, int maxAmount, int maxCapacityCap) {
        boolean modified = false;
        int safeCap = Math.max(1, Math.min(maxCapacity, Math.max(100, maxCapacityCap)));
        if (safeCap != maxCapacity) {
            modified = true;
        }
        List<GeneratorRecipe> out = new ArrayList<>(recipes == null ? 0 : recipes.size());
        if (recipes != null) {
            for (GeneratorRecipe r : recipes) {
                if (r == null) continue;
                int safeInterval = Math.max(minIntervalSec, r.getIntervalSeconds());
                int safeAmt = Math.max(1, Math.min(maxAmount, r.getAmount()));
                if (safeInterval != r.getIntervalSeconds() || safeAmt != r.getAmount()) {
                    modified = true;
                    out.add(new GeneratorRecipe(
                            r.getMaterial(),
                            safeAmt,
                            safeInterval,
                            r.getChancePercent(),
                            r.getItemTemplate(),
                            r.getCustomName()
                    ));
                } else {
                    out.add(r);
                }
            }
        }
        return new SanitizeResult(out, safeCap, modified);
    }
}
