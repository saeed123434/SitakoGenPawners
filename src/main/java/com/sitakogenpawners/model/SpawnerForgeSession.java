package com.sitakogenpawners.model;

import java.util.ArrayList;
import java.util.List;
import org.bukkit.Material;
import org.bukkit.entity.EntityType;
import org.bukkit.inventory.ItemStack;

public class SpawnerForgeSession {
   private EntityType mobType = EntityType.PIGLIN;
   private int intervalSeconds = 5;
   private int mobsPerCycle = 1;
   private int stackCount = 1;
   private double mobHealth = 20.0;
   private final List<SpawnerDrop> customDrops = new ArrayList<>();
   private int mobSelectorPage = 0;

   public SpawnerForgeSession() {
      this.customDrops.add(new SpawnerDrop(new ItemStack(Material.GOLD_NUGGET, 1), 100.0));
   }

   public EntityType getMobType() {
      return this.mobType;
   }

   public void setMobType(EntityType var1) {
      this.mobType = var1 != null ? var1 : EntityType.PIGLIN;
   }

   public int getIntervalSeconds() {
      return this.intervalSeconds;
   }

   public void setIntervalSeconds(int var1) {
      this.intervalSeconds = Math.max(1, Math.min(3600, var1));
   }

   public int getMobsPerCycle() {
      return this.mobsPerCycle;
   }

   public void setMobsPerCycle(int var1) {
      this.mobsPerCycle = Math.max(1, Math.min(100, var1));
   }

   public int getStackCount() {
      return this.stackCount;
   }

   public void setStackCount(int var1) {
      this.stackCount = Math.max(1, Math.min(100, var1));
   }

   public double getMobHealth() {
      return this.mobHealth;
   }

   public void setMobHealth(double var1) {
      this.mobHealth = Math.max(1.0, Math.min(2048.0, var1));
   }

   public List<SpawnerDrop> getDrops() {
      return this.customDrops;
   }

   public void setDrops(List<SpawnerDrop> var1) {
      this.customDrops.clear();
      if (var1 != null) {
         for (SpawnerDrop var2 : var1) {
            if (var2 != null && var2.getItem() != null && !var2.getItem().getType().isAir()) {
               this.customDrops.add(var2.clone());
            }
         }
      }
   }

   public List<ItemStack> getCustomLoot() {
      ArrayList var1 = new ArrayList();

      for (SpawnerDrop var2 : this.customDrops) {
         if (var2 != null && var2.getItem() != null) {
            var1.add(var2.getItem());
         }
      }

      return var1;
   }

   public void setCustomLoot(List<ItemStack> var1) {
      this.customDrops.clear();
      if (var1 != null) {
         for (ItemStack var2 : var1) {
            if (var2 != null && !var2.getType().isAir()) {
               this.customDrops.add(new SpawnerDrop(var2, 100.0));
            }
         }
      }
   }

   public int getMobSelectorPage() {
      return this.mobSelectorPage;
   }

   public void setMobSelectorPage(int var1) {
      this.mobSelectorPage = Math.max(0, var1);
   }

   public void reset() {
      this.mobType = EntityType.PIGLIN;
      this.intervalSeconds = 5;
      this.mobsPerCycle = 1;
      this.stackCount = 1;
      this.mobHealth = 20.0;
      this.customDrops.clear();
      this.customDrops.add(new SpawnerDrop(new ItemStack(Material.GOLD_NUGGET, 1), 100.0));
      this.mobSelectorPage = 0;
   }
}
