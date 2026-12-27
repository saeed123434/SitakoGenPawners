package com.sitakogenpawners.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.EntityType;
import org.bukkit.inventory.ItemStack;

public class SpawnerPreset {
   private final String id;
   private String displayName;
   private EntityType mobType;
   private int intervalSeconds;
   private int mobsPerCycle;
   private int stackCount;
   private double mobHealth;
   private final List<SpawnerDrop> customDrops;

   public SpawnerPreset(String var1, String var2, EntityType var3, int var4, int var5, int var6, List<?> var7) {
      this(var1, var2, var3, var4, var5, var6, 20.0, var7);
   }

   public SpawnerPreset(String var1, String var2, EntityType var3, int var4, int var5, int var6, double var7, List<?> var9) {
      this.id = Objects.requireNonNull(var1, "id cannot be null");
      this.displayName = var2 != null ? var2 : var1;
      this.mobType = var3 != null ? var3 : EntityType.PIGLIN;
      this.intervalSeconds = Math.max(1, var4);
      this.mobsPerCycle = Math.max(1, var5);
      this.stackCount = Math.max(1, var6);
      this.mobHealth = Math.max(1.0, var7);
      this.customDrops = new ArrayList<>();
      if (var9 != null) {
         for (Object var10 : var9) {
            if (var10 instanceof SpawnerDrop var12) {
               this.customDrops.add(var12.clone());
            } else if (var10 instanceof ItemStack) {
               ItemStack var13 = (ItemStack)var10;
               if (!var13.getType().isAir()) {
                  this.customDrops.add(new SpawnerDrop(var13, 100.0));
               }
            }
         }
      }
   }

   public String getId() {
      return this.id;
   }

   public String getDisplayName() {
      return this.displayName;
   }

   public void setDisplayName(String var1) {
      this.displayName = var1;
   }

   public EntityType getMobType() {
      return this.mobType;
   }

   public void setMobType(EntityType var1) {
      this.mobType = var1;
   }

   public int getIntervalSeconds() {
      return this.intervalSeconds;
   }

   public void setIntervalSeconds(int var1) {
      this.intervalSeconds = Math.max(1, var1);
   }

   public int getMobsPerCycle() {
      return this.mobsPerCycle;
   }

   public void setMobsPerCycle(int var1) {
      this.mobsPerCycle = Math.max(1, var1);
   }

   public int getStackCount() {
      return this.stackCount;
   }

   public void setStackCount(int var1) {
      this.stackCount = Math.max(1, var1);
   }

   public double getMobHealth() {
      return this.mobHealth;
   }

   public void setMobHealth(double var1) {
      this.mobHealth = Math.max(1.0, var1);
   }

   public List<SpawnerDrop> getDrops() {
      ArrayList var1 = new ArrayList();

      for (SpawnerDrop var2 : this.customDrops) {
         if (var2 != null) {
            var1.add(var2.clone());
         }
      }

      return var1;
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

   public void saveToConfig(ConfigurationSection var1) {
      var1.set("displayName", this.displayName);
      var1.set("mobType", this.mobType.name());
      var1.set("intervalSeconds", this.intervalSeconds);
      var1.set("mobsPerCycle", this.mobsPerCycle);
      var1.set("stackCount", this.stackCount);
      var1.set("mobHealth", this.mobHealth);
      ArrayList var2 = new ArrayList();

      for (SpawnerDrop var3 : this.customDrops) {
         String var5 = var3.serialize();
         if (var5 != null) {
            var2.add(var5);
         }
      }

      var1.set("customLoot", var2);
   }

   public static SpawnerPreset loadFromConfig(String var0, ConfigurationSection var1) {
      String var2 = var1.getString("displayName", var0);
      String var3 = var1.getString("mobType", "PIGLIN");

      EntityType var4;
      try {
         var4 = EntityType.valueOf(var3);
      } catch (Exception var15) {
         var4 = EntityType.PIGLIN;
      }

      int var5 = var1.getInt("intervalSeconds", 5);
      int var6 = var1.getInt("mobsPerCycle", 1);
      int var7 = var1.getInt("stackCount", 1);
      double var8 = var1.getDouble("mobHealth", 20.0);
      ArrayList var10 = new ArrayList();

      for (String var12 : var1.getStringList("customLoot")) {
         SpawnerDrop var14 = SpawnerDrop.deserialize(var12);
         if (var14 != null) {
            var10.add(var14);
         }
      }

      return new SpawnerPreset(var0, var2, var4, var5, var6, var7, var8, var10);
   }
}
