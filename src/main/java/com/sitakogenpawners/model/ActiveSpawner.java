package com.sitakogenpawners.model;

import com.sitakogenpawners.util.TextUtil;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.EntityType;
import org.bukkit.inventory.ItemStack;

public class ActiveSpawner {
   private final Location location;
   private UUID ownerUuid;
   private String ownerName;
   private EntityType mobType;
   private int intervalSeconds;
   private int mobsPerCycle;
   private int stackCount;
   private double mobHealth;
   private final List<SpawnerDrop> customDrops;
   private UUID hologramId;
   private int currentTimer;

   public ActiveSpawner(Location var1, UUID var2, String var3, EntityType var4, int var5, int var6, int var7, List<?> var8) {
      this(var1, var2, var3, var4, var5, var6, var7, 20.0, var8);
   }

   public ActiveSpawner(Location var1, UUID var2, String var3, EntityType var4, int var5, int var6, int var7, double var8, List<?> var10) {
      this.location = Objects.requireNonNull(var1, "Location cannot be null");
      this.ownerUuid = var2;
      this.ownerName = var3 != null ? var3 : "Unknown";
      this.mobType = var4 != null ? var4 : EntityType.PIGLIN;
      this.intervalSeconds = Math.max(1, var5);
      this.mobsPerCycle = Math.max(1, var6);
      this.stackCount = Math.max(1, var7);
      this.mobHealth = Math.max(1.0, var8);
      this.customDrops = new ArrayList<>();
      if (var10 != null) {
         for (Object var11 : var10) {
            if (var11 instanceof SpawnerDrop var13) {
               this.customDrops.add(var13.clone());
            } else if (var11 instanceof ItemStack) {
               ItemStack var14 = (ItemStack)var11;
               if (!var14.getType().isAir()) {
                  this.customDrops.add(new SpawnerDrop(var14, 100.0));
               }
            }
         }
      }

      this.currentTimer = this.intervalSeconds;
   }

   public Location getLocation() {
      return this.location.clone();
   }

   public UUID getOwnerUuid() {
      return this.ownerUuid;
   }

   public void setOwner(UUID var1, String var2) {
      this.ownerUuid = var1;
      this.ownerName = var2 != null ? var2 : "Unknown";
   }

   public String getOwnerName() {
      return this.ownerName;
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

   public void addStack(int var1) {
      this.stackCount = Math.max(1, this.stackCount + var1);
   }

   public boolean removeStack(int var1) {
      this.stackCount -= var1;
      return this.stackCount > 0;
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

   public UUID getHologramId() {
      return this.hologramId;
   }

   public void setHologramId(UUID var1) {
      this.hologramId = var1;
   }

   public int getCurrentTimer() {
      return this.currentTimer;
   }

   public void setCurrentTimer(int var1) {
      this.currentTimer = var1;
   }

   public boolean tick() {
      this.currentTimer--;
      if (this.currentTimer <= 0) {
         this.currentTimer = this.intervalSeconds;
         return true;
      } else {
         return false;
      }
   }

   public String getMobFriendlyName() {
      return TextUtil.getFriendlyMobName(this.mobType);
   }

   public boolean isMatching(ActiveSpawner var1) {
      if (var1 == null) {
         return false;
      } else if (this.mobType != var1.mobType) {
         return false;
      } else if (this.intervalSeconds != var1.intervalSeconds) {
         return false;
      } else {
         return this.mobsPerCycle != var1.mobsPerCycle ? false : !(Math.abs(this.mobHealth - var1.mobHealth) > 0.001);
      }
   }

   public void saveToConfig(ConfigurationSection var1) {
      var1.set("world", this.location.getWorld() != null ? this.location.getWorld().getName() : "world");
      var1.set("x", this.location.getBlockX());
      var1.set("y", this.location.getBlockY());
      var1.set("z", this.location.getBlockZ());
      var1.set("ownerUuid", this.ownerUuid != null ? this.ownerUuid.toString() : null);
      var1.set("ownerName", this.ownerName);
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

   public static ActiveSpawner loadFromConfig(ConfigurationSection var0) {
      String var1 = var0.getString("world", "world");
      World var2 = Bukkit.getWorld(var1);
      if (var2 == null) {
         return null;
      } else {
         int var3 = var0.getInt("x");
         int var4 = var0.getInt("y");
         int var5 = var0.getInt("z");
         Location var6 = new Location(var2, (double)var3, (double)var4, (double)var5);
         String var7 = var0.getString("ownerUuid");
         UUID var8 = var7 != null ? UUID.fromString(var7) : null;
         String var9 = var0.getString("ownerName", "Unknown");
         String var10 = var0.getString("mobType", "PIGLIN");

         EntityType var11;
         try {
            var11 = EntityType.valueOf(var10);
         } catch (Exception var22) {
            var11 = EntityType.PIGLIN;
         }

         int var12 = var0.getInt("intervalSeconds", 5);
         int var13 = var0.getInt("mobsPerCycle", 1);
         int var14 = var0.getInt("stackCount", 1);
         double var15 = var0.getDouble("mobHealth", 20.0);
         ArrayList var17 = new ArrayList();

         for (String var19 : var0.getStringList("customLoot")) {
            SpawnerDrop var21 = SpawnerDrop.deserialize(var19);
            if (var21 != null) {
               var17.add(var21);
            }
         }

         return new ActiveSpawner(var6, var8, var9, var11, var12, var13, var14, var15, var17);
      }
   }
}
