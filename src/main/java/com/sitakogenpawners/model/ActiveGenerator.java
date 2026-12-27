package com.sitakogenpawners.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.Map.Entry;
import org.bukkit.Location;
import org.bukkit.Material;

public class ActiveGenerator {
   private final Location location;
   private int maxCapacity;
   private final List<GeneratorRecipe> recipes;
   private final Map<GeneratorRecipe, Integer> storedByRecipe = new LinkedHashMap<>();
   private final Map<GeneratorRecipe, Integer> elapsedSeconds = new HashMap<>();
   private UUID hologramId;
   private boolean dirty = false;
   private UUID ownerUuid;
   private String ownerName;
   private final Set<UUID> trustedMembers = new HashSet<>();
   private boolean autoSellUnlocked = false;
   private boolean autoSellEnabled = false;
   private long autoSellExpirationMillis = 0L;
   private UUID linkedChestId;
   private int currentFuel = 0;
   private int maxFuel = 1000;
   private int burnRate = 1;

   public ActiveGenerator(Location var1, int var2, List<GeneratorRecipe> var3) {
      this.location = var1;
      this.maxCapacity = var2;
      this.recipes = new ArrayList<>(var3);

      for (GeneratorRecipe var4 : var3) {
         this.elapsedSeconds.put(var4, 0);
         this.storedByRecipe.put(var4, 0);
      }
   }

   public Location getLocation() {
      return this.location;
   }

   public int getMaxCapacity() {
      return this.maxCapacity;
   }

   public void setMaxCapacity(int var1) {
      this.maxCapacity = Math.max(1, var1);
      this.dirty = true;
   }

   public int getLowestTimeLeft() {
      if (this.recipes.isEmpty()) {
         return 0;
      } else {
         int var1 = Integer.MAX_VALUE;

         for (GeneratorRecipe var2 : this.recipes) {
            int var4 = this.getElapsedSeconds(var2);
            int var5 = Math.max(0, var2.getIntervalSeconds() - var4);
            if (var5 < var1) {
               var1 = var5;
            }
         }

         return var1 == Integer.MAX_VALUE ? 0 : var1;
      }
   }

   public List<GeneratorRecipe> getRecipes() {
      return Collections.unmodifiableList(this.recipes);
   }

   public GeneratorRecipe getOrCreateRecipeFor(Material var1, GeneratorRecipe var2) {
      if (var1 == null) {
         return var2;
      } else {
         for (GeneratorRecipe var3 : this.recipes) {
            if (var3.getMaterial() == var1) {
               return var3;
            }
         }

         int var8 = var2 != null ? var2.getAmount() : 1;
         int var9 = var2 != null ? var2.getIntervalSeconds() : 3;
         double var5 = var2 != null ? var2.getChancePercent() : 100.0;
         GeneratorRecipe var7 = new GeneratorRecipe(var1, var8, var9, var5);
         this.recipes.add(var7);
         this.storedByRecipe.put(var7, 0);
         this.elapsedSeconds.put(var7, 0);
         this.dirty = true;
         return var7;
      }
   }

   public Map<GeneratorRecipe, Integer> getStoredByRecipe() {
      return Collections.unmodifiableMap(this.storedByRecipe);
   }

   public Map<Material, Integer> getStoredItems() {
      LinkedHashMap<Material, Integer> var1 = new LinkedHashMap<>();

      for (Entry<GeneratorRecipe, Integer> var2 : this.storedByRecipe.entrySet()) {
         Material var4 = var2.getKey().getMaterial();
         var1.put(var4, var1.getOrDefault(var4, 0) + var2.getValue());
      }

      return Collections.unmodifiableMap(var1);
   }

   public int getStoredAmount(GeneratorRecipe var1) {
      return this.storedByRecipe.getOrDefault(var1, 0);
   }

   public int getStoredAmount(Material var1) {
      int var2 = 0;

      for (Entry<GeneratorRecipe, Integer> var3 : this.storedByRecipe.entrySet()) {
         if (var3.getKey().getMaterial() == var1) {
            var2 += var3.getValue();
         }
      }

      return var2;
   }

   public int getTotalStored() {
      int var1 = 0;

      for (int var2 : this.storedByRecipe.values()) {
         var1 += var2;
      }

      return var1;
   }

   public int getEffectiveMaxCapacity() {
      return this.maxCapacity;
   }

   public int getSpaceRemaining() {
      return Math.max(0, this.getEffectiveMaxCapacity() - this.getTotalStored());
   }

   public boolean isFull() {
      return this.getTotalStored() >= this.getEffectiveMaxCapacity();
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

   public int addStored(Material var1, int var2) {
      for (GeneratorRecipe var3 : this.recipes) {
         if (var3.getMaterial() == var1) {
            return this.addStored(var3, var2);
         }
      }

      return 0;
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

   public void setStored(Material var1, int var2) {
      for (GeneratorRecipe var3 : this.recipes) {
         if (var3.getMaterial() == var1) {
            this.setStored(var3, var2);
            return;
         }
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

   public int removeStored(Material var1, int var2) {
      for (GeneratorRecipe var3 : this.recipes) {
         if (var3.getMaterial() == var1) {
            return this.removeStored(var3, var2);
         }
      }

      return 0;
   }

   public void clearStored() {
      for (GeneratorRecipe var1 : this.recipes) {
         this.storedByRecipe.put(var1, 0);
      }

      this.dirty = true;
   }

   public int getElapsedSeconds(GeneratorRecipe var1) {
      return this.elapsedSeconds.getOrDefault(var1, 0);
   }

   public void incrementElapsed(GeneratorRecipe var1) {
      this.elapsedSeconds.put(var1, this.elapsedSeconds.getOrDefault(var1, 0) + 1);
   }

   public void resetElapsed(GeneratorRecipe var1) {
      this.elapsedSeconds.put(var1, 0);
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

   public UUID getOwnerUuid() {
      return this.ownerUuid;
   }

   public void setOwner(UUID var1, String var2) {
      this.ownerUuid = var1;
      this.ownerName = var2;
      this.dirty = true;
   }

   public String getOwnerName() {
      return this.ownerName;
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

   public boolean isAutoSellUnlocked() {
      return this.autoSellUnlocked;
   }

   public void setAutoSellUnlocked(boolean var1) {
      this.autoSellUnlocked = var1;
      this.dirty = true;
   }

   public boolean isAutoSellEnabled() {
      return this.autoSellEnabled;
   }

   public void setAutoSellEnabled(boolean var1) {
      this.autoSellEnabled = var1;
      this.dirty = true;
   }

   public long getAutoSellExpirationMillis() {
      return this.autoSellExpirationMillis;
   }

   public void setAutoSellExpirationMillis(long var1) {
      this.autoSellExpirationMillis = var1;
      this.dirty = true;
   }

   public boolean isAutoSellExpired() {
      return this.autoSellExpirationMillis > 0L && System.currentTimeMillis() > this.autoSellExpirationMillis;
   }

   public boolean isAutoSellEffective(boolean var1) {
      if (!this.autoSellEnabled) {
         return false;
      } else if (var1) {
         return true;
      } else {
         return this.autoSellUnlocked ? !this.isAutoSellExpired() : false;
      }
   }

   public UUID getLinkedChestId() {
      return this.linkedChestId;
   }

   public boolean hasLinkedChest() {
      return this.linkedChestId != null;
   }

   public void setLinkedChestId(UUID var1) {
      this.linkedChestId = var1;
      this.dirty = true;
   }

   public int getCurrentFuel() {
      return this.currentFuel;
   }

   public void setCurrentFuel(int var1) {
      this.currentFuel = Math.max(0, Math.min(this.maxFuel, var1));
      this.dirty = true;
   }

   public int getMaxFuel() {
      return this.maxFuel;
   }

   public void setMaxFuel(int var1) {
      this.maxFuel = Math.max(1, var1);
      this.dirty = true;
   }

   public int addFuel(int var1) {
      if (var1 <= 0) {
         return 0;
      } else {
         int var2 = Math.max(0, this.maxFuel - this.currentFuel);
         int var3 = Math.min(var2, var1);
         this.currentFuel += var3;
         this.dirty = true;
         return var3;
      }
   }

   public boolean consumeFuel(int var1) {
      if (var1 <= 0) {
         return true;
      } else if (this.currentFuel >= var1) {
         this.currentFuel -= var1;
         this.dirty = true;
         return true;
      } else {
         return false;
      }
   }

   public boolean hasFuel() {
      return this.currentFuel > 0;
   }

   public boolean isOutOfFuel(boolean var1) {
      return var1 && this.currentFuel <= 0;
   }

   public int getBurnRate() {
      return this.burnRate > 0 ? this.burnRate : 1;
   }

   public void setBurnRate(int var1) {
      this.burnRate = Math.max(1, var1);
      this.dirty = true;
   }
}
