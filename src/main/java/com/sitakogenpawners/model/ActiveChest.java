package com.sitakogenpawners.model;

import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import org.bukkit.Location;

public class ActiveChest {
   private final UUID chestId;
   private final Location location;
   private String name;
   private int maxCapacity;
   private int maxConnectedBeacons;
   private ActiveChest.ChestAutoSellMode autoSellMode = ActiveChest.ChestAutoSellMode.NONE;
   private boolean autoSellUnlocked = false;
   private boolean autoSellEnabled = false;
   private long autoSellExpirationMillis = 0L;
   private double autoSellBuyCost = 0.0;
   private UUID ownerUuid;
   private String ownerName;
   private final Set<UUID> trustedMembers = new HashSet<>();
   private final Map<GeneratorRecipe, Integer> storedByRecipe = new LinkedHashMap<>();
   private final Set<Location> connectedBeacons = new HashSet<>();
   private UUID hologramId;
   private boolean dirty = false;

   public ActiveChest(UUID var1, Location var2, String var3, int var4, int var5, boolean var6) {
      this(var1, var2, var3, var4, var5, var6 ? ActiveChest.ChestAutoSellMode.UNLOCKED : ActiveChest.ChestAutoSellMode.NONE, var6, var6, 0L, 0.0);
   }

   public ActiveChest(UUID var1, Location var2, String var3, int var4, int var5, ActiveChest.ChestAutoSellMode var6, boolean var7, boolean var8, long var9) {
      this(var1, var2, var3, var4, var5, var6, var7, var8, var9, 0.0);
   }

   public ActiveChest(
      UUID var1, Location var2, String var3, int var4, int var5, ActiveChest.ChestAutoSellMode var6, boolean var7, boolean var8, long var9, double var11
   ) {
      this.chestId = var1 != null ? var1 : UUID.randomUUID();
      this.location = var2;
      this.name = var3 != null ? var3 : "⚡ Beacon Storage Chest";
      this.maxCapacity = Math.max(100, var4);
      this.maxConnectedBeacons = Math.max(1, var5);
      this.autoSellMode = var6 != null ? var6 : ActiveChest.ChestAutoSellMode.NONE;
      this.autoSellUnlocked = var7 || this.autoSellMode == ActiveChest.ChestAutoSellMode.UNLOCKED;
      this.autoSellEnabled = var8;
      this.autoSellExpirationMillis = var9;
      this.autoSellBuyCost = Math.max(0.0, var11);
   }

   public UUID getChestId() {
      return this.chestId;
   }

   public Location getLocation() {
      return this.location;
   }

   public String getName() {
      return this.name;
   }

   public void setName(String var1) {
      this.name = var1;
      this.dirty = true;
   }

   public int getMaxCapacity() {
      return this.maxCapacity;
   }

   public void setMaxCapacity(int var1) {
      this.maxCapacity = Math.max(100, var1);
      this.dirty = true;
   }

   public int getMaxConnectedBeacons() {
      return this.maxConnectedBeacons;
   }

   public void setMaxConnectedBeacons(int var1) {
      this.maxConnectedBeacons = Math.max(1, var1);
      this.dirty = true;
   }

   public boolean isAutoSellEnabled() {
      return this.autoSellEnabled;
   }

   public void setAutoSellEnabled(boolean var1) {
      this.autoSellEnabled = var1;
      this.dirty = true;
   }

   public ActiveChest.ChestAutoSellMode getAutoSellMode() {
      return this.autoSellMode != null ? this.autoSellMode : ActiveChest.ChestAutoSellMode.NONE;
   }

   public void setAutoSellMode(ActiveChest.ChestAutoSellMode var1) {
      this.autoSellMode = var1 != null ? var1 : ActiveChest.ChestAutoSellMode.NONE;
      this.dirty = true;
   }

   public boolean isAutoSellUnlocked() {
      return this.autoSellUnlocked || this.autoSellMode == ActiveChest.ChestAutoSellMode.UNLOCKED;
   }

   public void setAutoSellUnlocked(boolean var1) {
      this.autoSellUnlocked = var1;
      this.dirty = true;
   }

   public long getAutoSellExpirationMillis() {
      return this.autoSellExpirationMillis;
   }

   public void setAutoSellExpirationMillis(long var1) {
      this.autoSellExpirationMillis = var1;
      this.dirty = true;
   }

   public double getAutoSellBuyCost() {
      return this.autoSellBuyCost;
   }

   public void setAutoSellBuyCost(double var1) {
      this.autoSellBuyCost = Math.max(0.0, var1);
      this.dirty = true;
   }

   public boolean isAutoSellExpired() {
      return this.autoSellExpirationMillis > 0L && System.currentTimeMillis() > this.autoSellExpirationMillis;
   }

   public boolean isAutoSellEffective(boolean var1) {
      if (!var1) {
         return false;
      } else if (!this.autoSellEnabled) {
         return false;
      } else {
         return !this.isAutoSellUnlocked() ? false : !this.isAutoSellExpired();
      }
   }

   public UUID getOwnerUuid() {
      return this.ownerUuid;
   }

   public String getOwnerName() {
      return this.ownerName;
   }

   public void setOwner(UUID var1, String var2) {
      this.ownerUuid = var1;
      this.ownerName = var2;
      this.dirty = true;
   }

   public Set<UUID> getTrustedMembers() {
      return Collections.unmodifiableSet(this.trustedMembers);
   }

   public void trust(UUID var1) {
      if (var1 != null) {
         this.trustedMembers.add(var1);
         this.dirty = true;
      }
   }

   public void untrust(UUID var1) {
      if (var1 != null) {
         this.trustedMembers.remove(var1);
         this.dirty = true;
      }
   }

   public boolean isTrusted(UUID var1) {
      if (var1 == null) {
         return false;
      } else {
         return this.ownerUuid != null && this.ownerUuid.equals(var1) ? true : this.trustedMembers.contains(var1);
      }
   }

   public int getTotalStored() {
      int var1 = 0;

      for (int var2 : this.storedByRecipe.values()) {
         var1 += var2;
      }

      return var1;
   }

   public int getSpaceRemaining() {
      return Math.max(0, this.maxCapacity - this.getTotalStored());
   }

   public boolean isFull() {
      return this.getTotalStored() >= this.maxCapacity;
   }

   public int addStored(GeneratorRecipe var1, int var2) {
      if (var2 > 0 && !this.isFull() && var1 != null) {
         int var3 = this.getSpaceRemaining();
         int var4 = Math.min(var3, var2);
         this.storedByRecipe.put(var1, this.storedByRecipe.getOrDefault(var1, 0) + var4);
         this.dirty = true;
         return var4;
      } else {
         return 0;
      }
   }

   public int getStoredAmount(GeneratorRecipe var1) {
      return this.storedByRecipe.getOrDefault(var1, 0);
   }

   public Map<GeneratorRecipe, Integer> getStoredByRecipe() {
      return Collections.unmodifiableMap(this.storedByRecipe);
   }

   public void setStored(GeneratorRecipe var1, int var2) {
      if (var1 != null) {
         if (var2 <= 0) {
            this.storedByRecipe.put(var1, 0);
         } else {
            this.storedByRecipe.put(var1, var2);
         }

         this.dirty = true;
      }
   }

   public int removeStored(GeneratorRecipe var1, int var2) {
      if (var2 > 0 && var1 != null) {
         int var3 = this.storedByRecipe.getOrDefault(var1, 0);
         if (var3 <= 0) {
            return 0;
         } else {
            int var4 = Math.min(var3, var2);
            this.storedByRecipe.put(var1, var3 - var4);
            this.dirty = true;
            return var4;
         }
      } else {
         return 0;
      }
   }

   public void clearStored() {
      this.storedByRecipe.clear();
      this.dirty = true;
   }

   public Set<Location> getConnectedBeacons() {
      return Collections.unmodifiableSet(this.connectedBeacons);
   }

   public boolean canConnectMoreBeacons() {
      return this.connectedBeacons.size() < this.maxConnectedBeacons;
   }

   public boolean connectBeacon(Location var1) {
      if (var1 != null && this.canConnectMoreBeacons()) {
         boolean var2 = this.connectedBeacons.add(var1);
         if (var2) {
            this.dirty = true;
         }

         return var2;
      } else {
         return false;
      }
   }

   public boolean disconnectBeacon(Location var1) {
      if (var1 == null) {
         return false;
      } else {
         boolean var2 = this.connectedBeacons.remove(var1);
         if (var2) {
            this.dirty = true;
         }

         return var2;
      }
   }

   public UUID getHologramId() {
      return this.hologramId;
   }

   public void setHologramId(UUID var1) {
      this.hologramId = var1;
   }

   public boolean isDirty() {
      return this.dirty;
   }

   public void setDirty(boolean var1) {
      this.dirty = var1;
   }

   public static enum ChestAutoSellMode {
      NONE,
      BUYABLE,
      REDEEMABLE,
      BOTH,
      UNLOCKED;

      public static ActiveChest.ChestAutoSellMode fromString(String var0) {
         if (var0 == null) {
            return NONE;
         } else {
            try {
               return valueOf(var0.toUpperCase(Locale.ROOT));
            } catch (Exception var1) {
               return NONE;
            }
         }
      }
   }
}
