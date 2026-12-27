package com.sitakogenpawners.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class BeaconPreset {
   private final String name;
   private final int maxCapacity;
   private final List<GeneratorRecipe> recipes;
   private final boolean autoSellUnlocked;
   private final int maxFuel;
   private final int burnRate;

   public BeaconPreset(String var1, int var2, List<GeneratorRecipe> var3, boolean var4, int var5, int var6) {
      this.name = var1;
      this.maxCapacity = Math.max(1, var2);
      this.recipes = new ArrayList<>(var3);
      this.autoSellUnlocked = var4;
      this.maxFuel = Math.max(10, var5);
      this.burnRate = Math.max(1, var6);
   }

   public BeaconPreset(String var1, int var2, List<GeneratorRecipe> var3, boolean var4) {
      this(var1, var2, var3, var4, 1000, 1);
   }

   public BeaconPreset(String var1, int var2, List<GeneratorRecipe> var3) {
      this(var1, var2, var3, false, 1000, 1);
   }

   public String getName() {
      return this.name;
   }

   public int getMaxCapacity() {
      return this.maxCapacity;
   }

   public List<GeneratorRecipe> getRecipes() {
      return Collections.unmodifiableList(this.recipes);
   }

   public boolean isAutoSellUnlocked() {
      return this.autoSellUnlocked;
   }

   public int getMaxFuel() {
      return this.maxFuel;
   }

   public int getBurnRate() {
      return this.burnRate;
   }
}
