package com.sitakogenpawners.util;

import com.sitakogenpawners.model.ActiveChest;
import com.sitakogenpawners.model.ActiveGenerator;
import com.sitakogenpawners.model.GeneratorRecipe;
import com.sitakogenpawners.model.SpawnerDrop;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.StringJoiner;
import java.util.Map.Entry;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.block.TileState;
import org.bukkit.entity.EntityType;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;

public class PDCUtil {
   private final NamespacedKey keyIsGenerator;
   private final NamespacedKey keyMaxCapacity;
   private final NamespacedKey keyRecipes;
   private final NamespacedKey keyStored;
   private final NamespacedKey keyAutoSellUnlocked;
   private final NamespacedKey keyAutoSellExpiration;
   private final NamespacedKey keyAutoSellV2;
   private final NamespacedKey keyIsChest;
   private final NamespacedKey keyChestName;
   private final NamespacedKey keyChestCapacity;
   private final NamespacedKey keyChestMaxBeacons;
   private final NamespacedKey keyChestAutoSell;
   private final NamespacedKey keyChestAutoSellMode;
   private final NamespacedKey keyChestAutoSellUnlocked;
   private final NamespacedKey keyChestAutoSellExpiration;
   private final NamespacedKey keyChestAutoSellCost;
   private final NamespacedKey keyIsLinkerTool;
   private final NamespacedKey keyIsAutoSellVoucher;
   private final NamespacedKey keyVoucherScope;
   private final NamespacedKey keyVoucherDurationMillis;
   private final NamespacedKey keyVoucherTarget;
   private final NamespacedKey keyIsFuelItem;
   private final NamespacedKey keyFuelUnits;
   private final NamespacedKey keyCurrentFuel;
   private final NamespacedKey keyMaxFuel;
   private final NamespacedKey keyBurnRate;
   private final NamespacedKey keyIsSpawner;
   private final NamespacedKey keySpawnerMobType;
   private final NamespacedKey keySpawnerInterval;
   private final NamespacedKey keySpawnerMobsPerCycle;
   private final NamespacedKey keySpawnerStack;
   private final NamespacedKey keySpawnerLoot;
   private final NamespacedKey keySpawnerMobHealth;
   private final NamespacedKey legacyKeyIsGenerator;
   private final NamespacedKey legacyKeyMaxCapacity;
   private final NamespacedKey legacyKeyRecipes;
   private final NamespacedKey legacyKeyStored;
   private final NamespacedKey legacyKeyAutoSellUnlocked;
   private final NamespacedKey legacyKeyAutoSellExpiration;
   private final NamespacedKey legacyKeyIsChest;
   private final NamespacedKey legacyKeyChestName;
   private final NamespacedKey legacyKeyChestCapacity;
   private final NamespacedKey legacyKeyChestMaxBeacons;
   private final NamespacedKey legacyKeyChestAutoSell;
   private final NamespacedKey legacyKeyChestAutoSellMode;
   private final NamespacedKey legacyKeyChestAutoSellUnlocked;
   private final NamespacedKey legacyKeyChestAutoSellExpiration;
   private final NamespacedKey legacyKeyChestAutoSellCost;
   private final NamespacedKey legacyKeyIsLinkerTool;
   private final NamespacedKey legacyKeyIsAutoSellVoucher;
   private final NamespacedKey legacyKeyVoucherScope;
   private final NamespacedKey legacyKeyVoucherDurationMillis;
   private final NamespacedKey legacyKeyVoucherTarget;
   private final NamespacedKey legacyKeyIsFuelItem;
   private final NamespacedKey legacyKeyFuelUnits;
   private final NamespacedKey legacyKeyCurrentFuel;
   private final NamespacedKey legacyKeyMaxFuel;
   private final NamespacedKey legacyKeyBurnRate;
   private final NamespacedKey legacyKeyIsSpawner;
   private final NamespacedKey legacyKeySpawnerMobType;
   private final NamespacedKey legacyKeySpawnerInterval;
   private final NamespacedKey legacyKeySpawnerMobsPerCycle;
   private final NamespacedKey legacyKeySpawnerStack;
   private final NamespacedKey legacyKeySpawnerLoot;
   private final NamespacedKey legacyKeySpawnerMobHealth;

   public PDCUtil(Plugin var1) {
      this.keyIsGenerator = new NamespacedKey(var1, "is_generator");
      this.keyMaxCapacity = new NamespacedKey(var1, "max_capacity");
      this.keyRecipes = new NamespacedKey(var1, "recipes");
      this.keyStored = new NamespacedKey(var1, "stored");
      this.keyAutoSellUnlocked = new NamespacedKey(var1, "autosell_unlocked");
      this.keyAutoSellExpiration = new NamespacedKey(var1, "autosell_expiration");
      this.keyAutoSellV2 = new NamespacedKey(var1, "autosell_v2");
      this.keyIsChest = new NamespacedKey(var1, "is_beacon_chest");
      this.keyChestName = new NamespacedKey(var1, "chest_name");
      this.keyChestCapacity = new NamespacedKey(var1, "chest_capacity");
      this.keyChestMaxBeacons = new NamespacedKey(var1, "chest_max_beacons");
      this.keyChestAutoSell = new NamespacedKey(var1, "chest_autosell");
      this.keyChestAutoSellMode = new NamespacedKey(var1, "chest_autosell_mode");
      this.keyChestAutoSellUnlocked = new NamespacedKey(var1, "chest_autosell_unlocked");
      this.keyChestAutoSellExpiration = new NamespacedKey(var1, "chest_autosell_expiration");
      this.keyChestAutoSellCost = new NamespacedKey(var1, "chest_autosell_cost");
      this.keyIsLinkerTool = new NamespacedKey(var1, "is_linker_tool");
      this.keyIsAutoSellVoucher = new NamespacedKey(var1, "is_autosell_voucher");
      this.keyVoucherScope = new NamespacedKey(var1, "voucher_scope");
      this.keyVoucherDurationMillis = new NamespacedKey(var1, "voucher_duration");
      this.keyVoucherTarget = new NamespacedKey(var1, "voucher_target");
      this.keyIsFuelItem = new NamespacedKey(var1, "is_fuel_item");
      this.keyFuelUnits = new NamespacedKey(var1, "fuel_units");
      this.keyCurrentFuel = new NamespacedKey(var1, "current_fuel");
      this.keyMaxFuel = new NamespacedKey(var1, "max_fuel");
      this.keyBurnRate = new NamespacedKey(var1, "burn_rate");
      this.keyIsSpawner = new NamespacedKey(var1, "is_mob_spawner");
      this.keySpawnerMobType = new NamespacedKey(var1, "spawner_mob_type");
      this.keySpawnerInterval = new NamespacedKey(var1, "spawner_interval");
      this.keySpawnerMobsPerCycle = new NamespacedKey(var1, "spawner_mobs_per_cycle");
      this.keySpawnerStack = new NamespacedKey(var1, "spawner_stack");
      this.keySpawnerLoot = new NamespacedKey(var1, "spawner_loot");
      this.keySpawnerMobHealth = new NamespacedKey(var1, "spawner_mob_health");
      this.legacyKeyIsGenerator = new NamespacedKey("beacongenerators", "is_generator");
      this.legacyKeyMaxCapacity = new NamespacedKey("beacongenerators", "max_capacity");
      this.legacyKeyRecipes = new NamespacedKey("beacongenerators", "recipes");
      this.legacyKeyStored = new NamespacedKey("beacongenerators", "stored");
      this.legacyKeyAutoSellUnlocked = new NamespacedKey("beacongenerators", "autosell_unlocked");
      this.legacyKeyAutoSellExpiration = new NamespacedKey("beacongenerators", "autosell_expiration");
      this.legacyKeyIsChest = new NamespacedKey("beacongenerators", "is_beacon_chest");
      this.legacyKeyChestName = new NamespacedKey("beacongenerators", "chest_name");
      this.legacyKeyChestCapacity = new NamespacedKey("beacongenerators", "chest_capacity");
      this.legacyKeyChestMaxBeacons = new NamespacedKey("beacongenerators", "chest_max_beacons");
      this.legacyKeyChestAutoSell = new NamespacedKey("beacongenerators", "chest_autosell");
      this.legacyKeyChestAutoSellMode = new NamespacedKey("beacongenerators", "chest_autosell_mode");
      this.legacyKeyChestAutoSellUnlocked = new NamespacedKey("beacongenerators", "chest_autosell_unlocked");
      this.legacyKeyChestAutoSellExpiration = new NamespacedKey("beacongenerators", "chest_autosell_expiration");
      this.legacyKeyChestAutoSellCost = new NamespacedKey("beacongenerators", "chest_autosell_cost");
      this.legacyKeyIsLinkerTool = new NamespacedKey("beacongenerators", "is_linker_tool");
      this.legacyKeyIsAutoSellVoucher = new NamespacedKey("beacongenerators", "is_autosell_voucher");
      this.legacyKeyVoucherScope = new NamespacedKey("beacongenerators", "voucher_scope");
      this.legacyKeyVoucherDurationMillis = new NamespacedKey("beacongenerators", "voucher_duration");
      this.legacyKeyVoucherTarget = new NamespacedKey("beacongenerators", "voucher_target");
      this.legacyKeyIsFuelItem = new NamespacedKey("beacongenerators", "is_fuel_item");
      this.legacyKeyFuelUnits = new NamespacedKey("beacongenerators", "fuel_units");
      this.legacyKeyCurrentFuel = new NamespacedKey("beacongenerators", "current_fuel");
      this.legacyKeyMaxFuel = new NamespacedKey("beacongenerators", "max_fuel");
      this.legacyKeyBurnRate = new NamespacedKey("beacongenerators", "burn_rate");
      this.legacyKeyIsSpawner = new NamespacedKey("beacongenerators", "is_mob_spawner");
      this.legacyKeySpawnerMobType = new NamespacedKey("beacongenerators", "spawner_mob_type");
      this.legacyKeySpawnerInterval = new NamespacedKey("beacongenerators", "spawner_interval");
      this.legacyKeySpawnerMobsPerCycle = new NamespacedKey("beacongenerators", "spawner_mobs_per_cycle");
      this.legacyKeySpawnerStack = new NamespacedKey("beacongenerators", "spawner_stack");
      this.legacyKeySpawnerLoot = new NamespacedKey("beacongenerators", "spawner_loot");
      this.legacyKeySpawnerMobHealth = new NamespacedKey("beacongenerators", "spawner_mob_health");
   }

   private <T, Z> Z getWithFallback(PersistentDataContainer var1, NamespacedKey var2, NamespacedKey var3, PersistentDataType<T, Z> var4) {
      if (var1 == null) {
         return null;
      } else {
         Object var5 = var1.get(var2, var4);
         if (var5 != null) {
            return (Z)var5;
         } else {
            if (var2 != null) {
               NamespacedKey var6 = new NamespacedKey("zenithgenerators", var2.getKey());
               var5 = var1.get(var6, var4);
               if (var5 != null) {
                  return (Z)var5;
               }
            }

            return (Z)(var3 != null ? var1.get(var3, var4) : null);
         }
      }
   }

   private <T, Z> void setBoth(PersistentDataContainer var1, NamespacedKey var2, NamespacedKey var3, PersistentDataType<T, Z> var4, Z var5) {
      if (var1 != null) {
         var1.set(var2, var4, var5);
         if (var2 != null) {
            NamespacedKey var6 = new NamespacedKey("zenithgenerators", var2.getKey());
            var1.set(var6, var4, var5);
         }

         if (var3 != null) {
            var1.set(var3, var4, var5);
         }
      }
   }

   private void removeBoth(PersistentDataContainer var1, NamespacedKey var2, NamespacedKey var3) {
      if (var1 != null) {
         var1.remove(var2);
         if (var2 != null) {
            NamespacedKey var4 = new NamespacedKey("zenithgenerators", var2.getKey());
            var1.remove(var4);
         }

         if (var3 != null) {
            var1.remove(var3);
         }
      }
   }

   public boolean isGenerator(ItemStack var1) {
      if (var1 != null && var1.hasItemMeta()) {
         Byte var2 = this.getWithFallback(
            var1.getItemMeta().getPersistentDataContainer(), this.keyIsGenerator, this.legacyKeyIsGenerator, PersistentDataType.BYTE
         );
         return var2 != null && var2 == 1;
      } else {
         return false;
      }
   }

   public int getMaxCapacity(ItemStack var1) {
      if (!this.isGenerator(var1)) {
         return 0;
      } else {
         Integer var2 = this.getWithFallback(
            var1.getItemMeta().getPersistentDataContainer(), this.keyMaxCapacity, this.legacyKeyMaxCapacity, PersistentDataType.INTEGER
         );
         return var2 != null ? var2 : 0;
      }
   }

   public List<GeneratorRecipe> getRecipes(ItemStack var1) {
      if (!this.isGenerator(var1)) {
         return Collections.emptyList();
      } else {
         String var2 = this.getWithFallback(var1.getItemMeta().getPersistentDataContainer(), this.keyRecipes, this.legacyKeyRecipes, PersistentDataType.STRING);
         return this.deserializeRecipes(var2);
      }
   }

   public Map<Material, Integer> getStored(ItemStack var1) {
      if (!this.isGenerator(var1)) {
         return Collections.emptyMap();
      } else {
         String var2 = this.getWithFallback(var1.getItemMeta().getPersistentDataContainer(), this.keyStored, this.legacyKeyStored, PersistentDataType.STRING);
         return this.deserializeStored(var2);
      }
   }

   public void applyToItem(ItemStack var1, int var2, List<GeneratorRecipe> var3, Map<Material, Integer> var4) {
      if (var1 != null) {
         ItemMeta var5 = var1.getItemMeta();
         if (var5 != null) {
            PersistentDataContainer var6 = var5.getPersistentDataContainer();
            this.setBoth(var6, this.keyIsGenerator, this.legacyKeyIsGenerator, PersistentDataType.BYTE, (byte)1);
            this.setBoth(var6, this.keyMaxCapacity, this.legacyKeyMaxCapacity, PersistentDataType.INTEGER, var2);
            this.setBoth(var6, this.keyRecipes, this.legacyKeyRecipes, PersistentDataType.STRING, this.serializeRecipes(var3));
            if (var4 != null && !var4.isEmpty()) {
               this.setBoth(var6, this.keyStored, this.legacyKeyStored, PersistentDataType.STRING, this.serializeStored(var4));
            } else {
               this.removeBoth(var6, this.keyStored, this.legacyKeyStored);
            }

            var1.setItemMeta(var5);
         }
      }
   }

   public boolean isTileGenerator(TileState var1) {
      if (var1 == null) {
         return false;
      } else {
         Byte var2 = this.getWithFallback(var1.getPersistentDataContainer(), this.keyIsGenerator, this.legacyKeyIsGenerator, PersistentDataType.BYTE);
         return var2 != null && var2 == 1;
      }
   }

   public void applyToTile(TileState var1, int var2, List<GeneratorRecipe> var3, Map<Material, Integer> var4) {
      PersistentDataContainer var5 = var1.getPersistentDataContainer();
      this.setBoth(var5, this.keyIsGenerator, this.legacyKeyIsGenerator, PersistentDataType.BYTE, (byte)1);
      this.setBoth(var5, this.keyMaxCapacity, this.legacyKeyMaxCapacity, PersistentDataType.INTEGER, var2);
      this.setBoth(var5, this.keyRecipes, this.legacyKeyRecipes, PersistentDataType.STRING, this.serializeRecipes(var3));
      if (var4 != null && !var4.isEmpty()) {
         this.setBoth(var5, this.keyStored, this.legacyKeyStored, PersistentDataType.STRING, this.serializeStored(var4));
      } else {
         this.removeBoth(var5, this.keyStored, this.legacyKeyStored);
      }

      var1.update(true);
   }

   public void applyToTile(TileState var1, ActiveGenerator var2) {
      if (var1 != null && var2 != null) {
         PersistentDataContainer var3 = var1.getPersistentDataContainer();
         this.setBoth(var3, this.keyIsGenerator, this.legacyKeyIsGenerator, PersistentDataType.BYTE, (byte)1);
         this.setBoth(var3, this.keyMaxCapacity, this.legacyKeyMaxCapacity, PersistentDataType.INTEGER, var2.getMaxCapacity());
         this.setBoth(var3, this.keyRecipes, this.legacyKeyRecipes, PersistentDataType.STRING, this.serializeRecipes(var2.getRecipes()));
         if (var2.getTotalStored() > 0) {
            this.setBoth(var3, this.keyStored, this.legacyKeyStored, PersistentDataType.STRING, this.serializeStoredRecipes(var2));
         } else {
            this.removeBoth(var3, this.keyStored, this.legacyKeyStored);
         }

         if (var2.isAutoSellUnlocked()) {
            this.setBoth(var3, this.keyAutoSellUnlocked, this.legacyKeyAutoSellUnlocked, PersistentDataType.BYTE, (byte)1);
            var3.set(this.keyAutoSellV2, PersistentDataType.BYTE, (byte)1);
            if (var2.getAutoSellExpirationMillis() > 0L) {
               this.setBoth(var3, this.keyAutoSellExpiration, this.legacyKeyAutoSellExpiration, PersistentDataType.LONG, var2.getAutoSellExpirationMillis());
            } else {
               this.removeBoth(var3, this.keyAutoSellExpiration, this.legacyKeyAutoSellExpiration);
            }
         } else {
            this.removeBoth(var3, this.keyAutoSellUnlocked, this.legacyKeyAutoSellUnlocked);
            this.removeBoth(var3, this.keyAutoSellExpiration, this.legacyKeyAutoSellExpiration);
            var3.remove(this.keyAutoSellV2);
         }

         this.setBoth(var3, this.keyCurrentFuel, this.legacyKeyCurrentFuel, PersistentDataType.INTEGER, var2.getCurrentFuel());
         this.setBoth(var3, this.keyMaxFuel, this.legacyKeyMaxFuel, PersistentDataType.INTEGER, var2.getMaxFuel());
         this.setBoth(var3, this.keyBurnRate, this.legacyKeyBurnRate, PersistentDataType.INTEGER, var2.getBurnRate());
         var1.update(true);
      }
   }

   public ActiveGenerator readFromTile(TileState var1) {
      if (!this.isTileGenerator(var1)) {
         return null;
      } else {
         PersistentDataContainer var2 = var1.getPersistentDataContainer();
         Integer var3 = this.getWithFallback(var2, this.keyMaxCapacity, this.legacyKeyMaxCapacity, PersistentDataType.INTEGER);
         if (var3 != null && var3 > 0) {
            String var4 = this.getWithFallback(var2, this.keyRecipes, this.legacyKeyRecipes, PersistentDataType.STRING);
            List var5 = this.deserializeRecipes(var4);
            if (var5.isEmpty()) {
               return null;
            } else {
               ActiveGenerator var6 = new ActiveGenerator(var1.getLocation(), var3, var5);
               String var7 = this.getWithFallback(var2, this.keyStored, this.legacyKeyStored, PersistentDataType.STRING);
               this.deserializeStoredIntoGenerator(var6, var7);
               Byte var8 = this.getWithFallback(var2, this.keyAutoSellUnlocked, this.legacyKeyAutoSellUnlocked, PersistentDataType.BYTE);
               if (var8 != null && var8 == 1) {
                  var6.setAutoSellUnlocked(true);
                  var6.setAutoSellEnabled(true);
                  Long var9 = this.getWithFallback(var2, this.keyAutoSellExpiration, this.legacyKeyAutoSellExpiration, PersistentDataType.LONG);
                  if (var9 != null && var9 > 0L) {
                     var6.setAutoSellExpirationMillis(var9);
                  }
               }

               Integer var12 = this.getWithFallback(var2, this.keyCurrentFuel, this.legacyKeyCurrentFuel, PersistentDataType.INTEGER);
               if (var12 != null) {
                  var6.setCurrentFuel(var12);
               }

               Integer var10 = this.getWithFallback(var2, this.keyMaxFuel, this.legacyKeyMaxFuel, PersistentDataType.INTEGER);
               if (var10 != null) {
                  var6.setMaxFuel(var10);
               }

               Integer var11 = this.getWithFallback(var2, this.keyBurnRate, this.legacyKeyBurnRate, PersistentDataType.INTEGER);
               if (var11 != null) {
                  var6.setBurnRate(var11);
               }

               return var6;
            }
         } else {
            return null;
         }
      }
   }

   public String serializeStoredRecipes(ActiveGenerator var1) {
      if (var1 == null) {
         return "";
      } else {
         StringJoiner var2 = new StringJoiner(";");
         List var3 = var1.getRecipes();

         for (int var4 = 0; var4 < var3.size(); var4++) {
            int var5 = var1.getStoredAmount((GeneratorRecipe)var3.get(var4));
            if (var5 > 0) {
               var2.add(var4 + ":" + var5);
            }
         }

         return var2.toString();
      }
   }

   public void deserializeStoredIntoGenerator(ActiveGenerator var1, String var2) {
      if (var1 != null && var2 != null && !var2.isBlank()) {
         List var3 = var1.getRecipes();
         String[] var4 = var2.split(";");

         for (String var5 : var4) {
            String[] var9 = var5.split(":");
            if (var9.length == 2) {
               try {
                  int var14 = Integer.parseInt(var9[0].trim());
                  int var15 = Integer.parseInt(var9[1].trim());
                  if (var14 >= 0 && var14 < var3.size() && var15 > 0) {
                     var1.setStored((GeneratorRecipe)var3.get(var14), var15);
                  }
               } catch (NumberFormatException var13) {
                  Material var10 = Material.matchMaterial(var9[0].trim());
                  if (var10 != null) {
                     try {
                        int var11 = Integer.parseInt(var9[1].trim());
                        if (var11 > 0) {
                           var1.setStored(var10, var11);
                        }
                     } catch (NumberFormatException var12) {
                     }
                  }
               }
            }
         }
      }
   }

   public String serializeRecipes(List<GeneratorRecipe> var1) {
      if (var1 != null && !var1.isEmpty()) {
         StringJoiner var2 = new StringJoiner(";");

         for (GeneratorRecipe var3 : var1) {
            var2.add(var3.serialize());
         }

         return var2.toString();
      } else {
         return "";
      }
   }

   public List<GeneratorRecipe> deserializeRecipes(String var1) {
      ArrayList var2 = new ArrayList();
      if (var1 != null && !var1.isBlank()) {
         String[] var3 = var1.split(";");

         for (String var4 : var3) {
            try {
               if (!var4.isBlank()) {
                  var2.add(GeneratorRecipe.parse(var4.trim()));
               }
            } catch (Exception var8) {
            }
         }

         return var2;
      } else {
         return var2;
      }
   }

   public String serializeStored(Map<Material, Integer> var1) {
      if (var1 != null && !var1.isEmpty()) {
         StringJoiner var2 = new StringJoiner(";");

         for (Entry var3 : var1.entrySet()) {
            var2.add(((Material)var3.getKey()).name() + ":" + var3.getValue());
         }

         return var2.toString();
      } else {
         return "";
      }
   }

   public Map<Material, Integer> deserializeStored(String var1) {
      LinkedHashMap var2 = new LinkedHashMap();
      if (var1 != null && !var1.isBlank()) {
         String[] var3 = var1.split(";");

         for (String var4 : var3) {
            String[] var8 = var4.split(":");
            if (var8.length == 2) {
               Material var9 = Material.matchMaterial(var8[0].trim());
               if (var9 != null) {
                  try {
                     int var10 = Integer.parseInt(var8[1].trim());
                     if (var10 > 0) {
                        var2.put(var9, var10);
                     }
                  } catch (NumberFormatException var11) {
                  }
               }
            }
         }

         return var2;
      } else {
         return var2;
      }
   }

   public boolean isBeaconChest(ItemStack var1) {
      if (var1 != null && var1.hasItemMeta()) {
         Byte var2 = this.getWithFallback(var1.getItemMeta().getPersistentDataContainer(), this.keyIsChest, this.legacyKeyIsChest, PersistentDataType.BYTE);
         return var2 != null && var2 == 1;
      } else {
         return false;
      }
   }

   public boolean isTileChest(TileState var1) {
      if (var1 == null) {
         return false;
      } else {
         Byte var2 = this.getWithFallback(var1.getPersistentDataContainer(), this.keyIsChest, this.legacyKeyIsChest, PersistentDataType.BYTE);
         return var2 != null && var2 == 1;
      }
   }

   public void applyChestToItem(ItemStack var1, String var2, int var3, int var4, boolean var5) {
      this.applyChestToItem(var1, var2, var3, var4, var5 ? ActiveChest.ChestAutoSellMode.UNLOCKED : ActiveChest.ChestAutoSellMode.NONE);
   }

   public void applyChestToItem(ItemStack var1, String var2, int var3, int var4, ActiveChest.ChestAutoSellMode var5) {
      this.applyChestToItem(var1, var2, var3, var4, var5, 0.0);
   }

   public void applyChestToItem(ItemStack var1, String var2, int var3, int var4, ActiveChest.ChestAutoSellMode var5, double var6) {
      if (var1 != null && var1.hasItemMeta()) {
         ItemMeta var8 = var1.getItemMeta();
         PersistentDataContainer var9 = var8.getPersistentDataContainer();
         this.setBoth(var9, this.keyIsChest, this.legacyKeyIsChest, PersistentDataType.BYTE, (byte)1);
         if (var2 != null) {
            this.setBoth(var9, this.keyChestName, this.legacyKeyChestName, PersistentDataType.STRING, var2);
         }

         this.setBoth(var9, this.keyChestCapacity, this.legacyKeyChestCapacity, PersistentDataType.INTEGER, var3);
         this.setBoth(var9, this.keyChestMaxBeacons, this.legacyKeyChestMaxBeacons, PersistentDataType.INTEGER, var4);
         boolean var10 = var5 == ActiveChest.ChestAutoSellMode.UNLOCKED;
         this.setBoth(var9, this.keyChestAutoSell, this.legacyKeyChestAutoSell, PersistentDataType.BYTE, (byte)(var10 ? 1 : 0));
         this.setBoth(var9, this.keyChestAutoSellMode, this.legacyKeyChestAutoSellMode, PersistentDataType.STRING, var5.name());
         this.setBoth(var9, this.keyChestAutoSellUnlocked, this.legacyKeyChestAutoSellUnlocked, PersistentDataType.BYTE, (byte)(var10 ? 1 : 0));
         this.setBoth(var9, this.keyChestAutoSellCost, this.legacyKeyChestAutoSellCost, PersistentDataType.DOUBLE, Math.max(0.0, var6));
         var1.setItemMeta(var8);
      }
   }

   public void applyChestToTile(TileState var1, String var2, int var3, int var4, boolean var5) {
      this.applyChestToTile(var1, var2, var3, var4, var5 ? ActiveChest.ChestAutoSellMode.UNLOCKED : ActiveChest.ChestAutoSellMode.NONE, var5, 0.0);
   }

   public void applyChestToTile(TileState var1, String var2, int var3, int var4, ActiveChest.ChestAutoSellMode var5, boolean var6) {
      this.applyChestToTile(var1, var2, var3, var4, var5, var6, 0.0);
   }

   public void applyChestToTile(TileState var1, String var2, int var3, int var4, ActiveChest.ChestAutoSellMode var5, boolean var6, double var7) {
      if (var1 != null) {
         PersistentDataContainer var9 = var1.getPersistentDataContainer();
         this.setBoth(var9, this.keyIsChest, this.legacyKeyIsChest, PersistentDataType.BYTE, (byte)1);
         if (var2 != null) {
            this.setBoth(var9, this.keyChestName, this.legacyKeyChestName, PersistentDataType.STRING, var2);
         }

         this.setBoth(var9, this.keyChestCapacity, this.legacyKeyChestCapacity, PersistentDataType.INTEGER, var3);
         this.setBoth(var9, this.keyChestMaxBeacons, this.legacyKeyChestMaxBeacons, PersistentDataType.INTEGER, var4);
         this.setBoth(var9, this.keyChestAutoSell, this.legacyKeyChestAutoSell, PersistentDataType.BYTE, (byte)(var6 ? 1 : 0));
         this.setBoth(var9, this.keyChestAutoSellMode, this.legacyKeyChestAutoSellMode, PersistentDataType.STRING, var5.name());
         this.setBoth(var9, this.keyChestAutoSellUnlocked, this.legacyKeyChestAutoSellUnlocked, PersistentDataType.BYTE, (byte)(var6 ? 1 : 0));
         this.setBoth(var9, this.keyChestAutoSellCost, this.legacyKeyChestAutoSellCost, PersistentDataType.DOUBLE, Math.max(0.0, var7));
         var1.update(true);
      }
   }

   public double getChestAutoSellCost(ItemStack var1) {
      if (!this.isBeaconChest(var1)) {
         return 0.0;
      } else {
         Double var2 = this.getWithFallback(
            var1.getItemMeta().getPersistentDataContainer(), this.keyChestAutoSellCost, this.legacyKeyChestAutoSellCost, PersistentDataType.DOUBLE
         );
         return var2 != null ? var2 : 0.0;
      }
   }

   public double getChestAutoSellCost(TileState var1) {
      if (!this.isTileChest(var1)) {
         return 0.0;
      } else {
         Double var2 = this.getWithFallback(
            var1.getPersistentDataContainer(), this.keyChestAutoSellCost, this.legacyKeyChestAutoSellCost, PersistentDataType.DOUBLE
         );
         return var2 != null ? var2 : 0.0;
      }
   }

   public int getChestCapacity(ItemStack var1) {
      if (!this.isBeaconChest(var1)) {
         return 10000;
      } else {
         Integer var2 = this.getWithFallback(
            var1.getItemMeta().getPersistentDataContainer(), this.keyChestCapacity, this.legacyKeyChestCapacity, PersistentDataType.INTEGER
         );
         return var2 != null ? var2 : 10000;
      }
   }

   public int getChestMaxBeacons(ItemStack var1) {
      if (!this.isBeaconChest(var1)) {
         return 10;
      } else {
         Integer var2 = this.getWithFallback(
            var1.getItemMeta().getPersistentDataContainer(), this.keyChestMaxBeacons, this.legacyKeyChestMaxBeacons, PersistentDataType.INTEGER
         );
         return var2 != null ? var2 : 10;
      }
   }

   public boolean getChestAutoSell(ItemStack var1) {
      if (!this.isBeaconChest(var1)) {
         return false;
      } else {
         Byte var2 = this.getWithFallback(
            var1.getItemMeta().getPersistentDataContainer(), this.keyChestAutoSell, this.legacyKeyChestAutoSell, PersistentDataType.BYTE
         );
         return var2 != null && var2 == 1;
      }
   }

   public ActiveChest.ChestAutoSellMode getChestAutoSellMode(ItemStack var1) {
      if (!this.isBeaconChest(var1)) {
         return ActiveChest.ChestAutoSellMode.NONE;
      } else {
         String var2 = this.getWithFallback(
            var1.getItemMeta().getPersistentDataContainer(), this.keyChestAutoSellMode, this.legacyKeyChestAutoSellMode, PersistentDataType.STRING
         );
         if (var2 != null) {
            return ActiveChest.ChestAutoSellMode.fromString(var2);
         } else {
            return this.getChestAutoSell(var1) ? ActiveChest.ChestAutoSellMode.UNLOCKED : ActiveChest.ChestAutoSellMode.NONE;
         }
      }
   }

   public boolean isChestAutoSellUnlocked(ItemStack var1) {
      if (!this.isBeaconChest(var1)) {
         return false;
      } else {
         Byte var2 = this.getWithFallback(
            var1.getItemMeta().getPersistentDataContainer(), this.keyChestAutoSellUnlocked, this.legacyKeyChestAutoSellUnlocked, PersistentDataType.BYTE
         );
         return var2 != null ? var2 == 1 : this.getChestAutoSell(var1);
      }
   }

   public String getChestName(ItemStack var1) {
      if (!this.isBeaconChest(var1)) {
         return "⚡ Beacon Storage Chest";
      } else {
         String var2 = this.getWithFallback(
            var1.getItemMeta().getPersistentDataContainer(), this.keyChestName, this.legacyKeyChestName, PersistentDataType.STRING
         );
         return var2 != null ? var2 : "⚡ Beacon Storage Chest";
      }
   }

   public boolean isLinkerTool(ItemStack var1) {
      if (var1 != null && var1.hasItemMeta()) {
         Byte var2 = this.getWithFallback(
            var1.getItemMeta().getPersistentDataContainer(), this.keyIsLinkerTool, this.legacyKeyIsLinkerTool, PersistentDataType.BYTE
         );
         return var2 != null && var2 == 1;
      } else {
         return false;
      }
   }

   public void markAsLinkerTool(ItemStack var1) {
      if (var1 != null && var1.hasItemMeta()) {
         ItemMeta var2 = var1.getItemMeta();
         this.setBoth(var2.getPersistentDataContainer(), this.keyIsLinkerTool, this.legacyKeyIsLinkerTool, PersistentDataType.BYTE, (byte)1);
         var1.setItemMeta(var2);
      }
   }

   public boolean isAutoSellVoucher(ItemStack var1) {
      if (var1 != null && var1.hasItemMeta()) {
         Byte var2 = this.getWithFallback(
            var1.getItemMeta().getPersistentDataContainer(), this.keyIsAutoSellVoucher, this.legacyKeyIsAutoSellVoucher, PersistentDataType.BYTE
         );
         return var2 != null && var2 == 1;
      } else {
         return false;
      }
   }

   public void markAsAutoSellVoucher(ItemStack var1) {
      if (var1 != null && var1.hasItemMeta()) {
         ItemMeta var2 = var1.getItemMeta();
         this.setBoth(var2.getPersistentDataContainer(), this.keyIsAutoSellVoucher, this.legacyKeyIsAutoSellVoucher, PersistentDataType.BYTE, (byte)1);
         var1.setItemMeta(var2);
      }
   }

   public boolean isAutoSellUnlocked(ItemStack var1) {
      if (!this.isGenerator(var1)) {
         return false;
      } else {
         Byte var2 = this.getWithFallback(
            var1.getItemMeta().getPersistentDataContainer(), this.keyAutoSellUnlocked, this.legacyKeyAutoSellUnlocked, PersistentDataType.BYTE
         );
         return var2 != null && var2 == 1;
      }
   }

   public long getAutoSellExpiration(ItemStack var1) {
      if (!this.isGenerator(var1)) {
         return 0L;
      } else {
         Long var2 = this.getWithFallback(
            var1.getItemMeta().getPersistentDataContainer(), this.keyAutoSellExpiration, this.legacyKeyAutoSellExpiration, PersistentDataType.LONG
         );
         return var2 != null ? var2 : 0L;
      }
   }

   public boolean isAutoSellV2(ItemStack var1) {
      if (!this.isGenerator(var1)) {
         return false;
      }
      Byte v2 = var1.getItemMeta().getPersistentDataContainer().get(this.keyAutoSellV2, PersistentDataType.BYTE);
      return v2 != null && v2 == 1;
   }

   public void applyAutoSellToItem(ItemStack var1, boolean var2, long var3) {
      if (var1 != null && var1.hasItemMeta()) {
         ItemMeta var5 = var1.getItemMeta();
         PersistentDataContainer var6 = var5.getPersistentDataContainer();
         if (var2) {
            this.setBoth(var6, this.keyAutoSellUnlocked, this.legacyKeyAutoSellUnlocked, PersistentDataType.BYTE, (byte)1);
            var6.set(this.keyAutoSellV2, PersistentDataType.BYTE, (byte)1);
            if (var3 > 0L) {
               this.setBoth(var6, this.keyAutoSellExpiration, this.legacyKeyAutoSellExpiration, PersistentDataType.LONG, var3);
            } else {
               this.removeBoth(var6, this.keyAutoSellExpiration, this.legacyKeyAutoSellExpiration);
            }
         } else {
            this.removeBoth(var6, this.keyAutoSellUnlocked, this.legacyKeyAutoSellUnlocked);
            this.removeBoth(var6, this.keyAutoSellExpiration, this.legacyKeyAutoSellExpiration);
            var6.remove(this.keyAutoSellV2);
         }

         var1.setItemMeta(var5);
      }
   }

   public void applyVoucherData(ItemStack var1, String var2, long var3) {
      this.applyVoucherData(var1, var2, var3, "ANY");
   }

   public void applyVoucherData(ItemStack var1, String var2, long var3, String var5) {
      if (var1 != null && var1.hasItemMeta()) {
         ItemMeta var6 = var1.getItemMeta();
         PersistentDataContainer var7 = var6.getPersistentDataContainer();
         this.setBoth(var7, this.keyIsAutoSellVoucher, this.legacyKeyIsAutoSellVoucher, PersistentDataType.BYTE, (byte)1);
         this.setBoth(var7, this.keyVoucherScope, this.legacyKeyVoucherScope, PersistentDataType.STRING, var2 != null ? var2 : "SINGLE");
         this.setBoth(var7, this.keyVoucherDurationMillis, this.legacyKeyVoucherDurationMillis, PersistentDataType.LONG, var3);
         this.setBoth(var7, this.keyVoucherTarget, this.legacyKeyVoucherTarget, PersistentDataType.STRING, var5 != null ? var5 : "ANY");
         var1.setItemMeta(var6);
      }
   }

   public String getVoucherScope(ItemStack var1) {
      if (!this.isAutoSellVoucher(var1)) {
         return "SINGLE";
      } else {
         String var2 = this.getWithFallback(
            var1.getItemMeta().getPersistentDataContainer(), this.keyVoucherScope, this.legacyKeyVoucherScope, PersistentDataType.STRING
         );
         return var2 != null ? var2 : "SINGLE";
      }
   }

   public String getVoucherTarget(ItemStack var1) {
      if (!this.isAutoSellVoucher(var1)) {
         return "ANY";
      } else {
         String var2 = this.getWithFallback(
            var1.getItemMeta().getPersistentDataContainer(), this.keyVoucherTarget, this.legacyKeyVoucherTarget, PersistentDataType.STRING
         );
         return var2 != null ? var2 : "ANY";
      }
   }

   public long getVoucherDurationMillis(ItemStack var1) {
      if (!this.isAutoSellVoucher(var1)) {
         return 0L;
      } else {
         Long var2 = this.getWithFallback(
            var1.getItemMeta().getPersistentDataContainer(), this.keyVoucherDurationMillis, this.legacyKeyVoucherDurationMillis, PersistentDataType.LONG
         );
         return var2 != null ? var2 : 0L;
      }
   }

   public boolean isFuelItem(ItemStack var1) {
      if (var1 != null && var1.hasItemMeta()) {
         Byte var2 = this.getWithFallback(
            var1.getItemMeta().getPersistentDataContainer(), this.keyIsFuelItem, this.legacyKeyIsFuelItem, PersistentDataType.BYTE
         );
         return var2 != null && var2 == 1;
      } else {
         return false;
      }
   }

   public int getFuelUnits(ItemStack var1) {
      if (!this.isFuelItem(var1)) {
         return 0;
      } else {
         Integer var2 = this.getWithFallback(
            var1.getItemMeta().getPersistentDataContainer(), this.keyFuelUnits, this.legacyKeyFuelUnits, PersistentDataType.INTEGER
         );
         return var2 != null ? var2 : 0;
      }
   }

   public void applyFuelData(ItemStack var1, int var2) {
      if (var1 != null && var1.hasItemMeta()) {
         ItemMeta var3 = var1.getItemMeta();
         PersistentDataContainer var4 = var3.getPersistentDataContainer();
         this.setBoth(var4, this.keyIsFuelItem, this.legacyKeyIsFuelItem, PersistentDataType.BYTE, (byte)1);
         this.setBoth(var4, this.keyFuelUnits, this.legacyKeyFuelUnits, PersistentDataType.INTEGER, var2);
         var1.setItemMeta(var3);
      }
   }

   public int getCurrentFuel(ItemStack var1) {
      if (!this.isGenerator(var1)) {
         return 0;
      } else {
         Integer var2 = this.getWithFallback(
            var1.getItemMeta().getPersistentDataContainer(), this.keyCurrentFuel, this.legacyKeyCurrentFuel, PersistentDataType.INTEGER
         );
         return var2 != null ? var2 : 0;
      }
   }

   public int getMaxFuel(ItemStack var1) {
      if (!this.isGenerator(var1)) {
         return 1000;
      } else {
         Integer var2 = this.getWithFallback(
            var1.getItemMeta().getPersistentDataContainer(), this.keyMaxFuel, this.legacyKeyMaxFuel, PersistentDataType.INTEGER
         );
         return var2 != null ? var2 : 1000;
      }
   }

   public void applyFuelToItem(ItemStack var1, int var2, int var3) {
      this.applyFuelToItem(var1, var2, var3, 1);
   }

   public void applyFuelToItem(ItemStack var1, int var2, int var3, int var4) {
      if (var1 != null && var1.hasItemMeta()) {
         ItemMeta var5 = var1.getItemMeta();
         PersistentDataContainer var6 = var5.getPersistentDataContainer();
         this.setBoth(var6, this.keyCurrentFuel, this.legacyKeyCurrentFuel, PersistentDataType.INTEGER, var2);
         this.setBoth(var6, this.keyMaxFuel, this.legacyKeyMaxFuel, PersistentDataType.INTEGER, var3);
         this.setBoth(var6, this.keyBurnRate, this.legacyKeyBurnRate, PersistentDataType.INTEGER, Math.max(1, var4));
         var1.setItemMeta(var5);
      }
   }

   public int getBurnRate(ItemStack var1) {
      if (!this.isGenerator(var1)) {
         return 1;
      } else {
         Integer var2 = this.getWithFallback(
            var1.getItemMeta().getPersistentDataContainer(), this.keyBurnRate, this.legacyKeyBurnRate, PersistentDataType.INTEGER
         );
         return var2 != null && var2 > 0 ? var2 : 1;
      }
   }

   public boolean isSpawner(ItemStack var1) {
      if (var1 != null && var1.hasItemMeta()) {
         Byte var2 = this.getWithFallback(var1.getItemMeta().getPersistentDataContainer(), this.keyIsSpawner, this.legacyKeyIsSpawner, PersistentDataType.BYTE);
         return var2 != null && var2 == 1;
      } else {
         return false;
      }
   }

   public EntityType getSpawnerMobType(ItemStack var1) {
      if (!this.isSpawner(var1)) {
         return EntityType.PIGLIN;
      } else {
         String var2 = this.getWithFallback(
            var1.getItemMeta().getPersistentDataContainer(), this.keySpawnerMobType, this.legacyKeySpawnerMobType, PersistentDataType.STRING
         );
         if (var2 == null) {
            return EntityType.PIGLIN;
         } else {
            try {
               return EntityType.valueOf(var2);
            } catch (Exception var3) {
               return EntityType.PIGLIN;
            }
         }
      }
   }

   public int getSpawnerInterval(ItemStack var1) {
      if (!this.isSpawner(var1)) {
         return 5;
      } else {
         Integer var2 = this.getWithFallback(
            var1.getItemMeta().getPersistentDataContainer(), this.keySpawnerInterval, this.legacyKeySpawnerInterval, PersistentDataType.INTEGER
         );
         return var2 != null && var2 > 0 ? var2 : 5;
      }
   }

   public int getSpawnerMobsPerCycle(ItemStack var1) {
      if (!this.isSpawner(var1)) {
         return 1;
      } else {
         Integer var2 = this.getWithFallback(
            var1.getItemMeta().getPersistentDataContainer(), this.keySpawnerMobsPerCycle, this.legacyKeySpawnerMobsPerCycle, PersistentDataType.INTEGER
         );
         return var2 != null && var2 > 0 ? var2 : 1;
      }
   }

   public int getSpawnerStack(ItemStack var1) {
      if (!this.isSpawner(var1)) {
         return 1;
      } else {
         Integer var2 = this.getWithFallback(
            var1.getItemMeta().getPersistentDataContainer(), this.keySpawnerStack, this.legacyKeySpawnerStack, PersistentDataType.INTEGER
         );
         return var2 != null && var2 > 0 ? var2 : 1;
      }
   }

   public double getSpawnerMobHealth(ItemStack var1) {
      if (!this.isSpawner(var1)) {
         return 20.0;
      } else {
         Double var2 = this.getWithFallback(
            var1.getItemMeta().getPersistentDataContainer(), this.keySpawnerMobHealth, this.legacyKeySpawnerMobHealth, PersistentDataType.DOUBLE
         );
         return var2 != null && var2 > 0.0 ? var2 : 20.0;
      }
   }

   public double getSpawnerTileMobHealth(TileState var1) {
      if (var1 == null) {
         return 20.0;
      } else {
         Double var2 = this.getWithFallback(
            var1.getPersistentDataContainer(), this.keySpawnerMobHealth, this.legacyKeySpawnerMobHealth, PersistentDataType.DOUBLE
         );
         return var2 != null && var2 > 0.0 ? var2 : 20.0;
      }
   }

   public List<SpawnerDrop> getSpawnerDrops(ItemStack var1) {
      if (!this.isSpawner(var1)) {
         return Collections.emptyList();
      } else {
         String var2 = this.getWithFallback(
            var1.getItemMeta().getPersistentDataContainer(), this.keySpawnerLoot, this.legacyKeySpawnerLoot, PersistentDataType.STRING
         );
         if (var2 != null && !var2.isBlank()) {
            ArrayList var3 = new ArrayList();

            String[] var7;
            for (String var4 : var7 = var2.split(";")) {
               if (!var4.isBlank()) {
                  SpawnerDrop var8 = SpawnerDrop.deserialize(var4);
                  if (var8 != null) {
                     var3.add(var8);
                  }
               }
            }

            return var3;
         } else {
            return Collections.emptyList();
         }
      }
   }

   public List<ItemStack> getSpawnerLoot(ItemStack var1) {
      List<SpawnerDrop> var2 = this.getSpawnerDrops(var1);
      ArrayList var3 = new ArrayList();

      for (SpawnerDrop var4 : var2) {
         if (var4 != null && var4.getItem() != null) {
            var3.add(var4.getItem());
         }
      }

      return var3;
   }

   public void applySpawnerToItem(ItemStack var1, EntityType var2, int var3, int var4, int var5, List<?> var6) {
      this.applySpawnerToItem(var1, var2, var3, var4, var5, 20.0, var6);
   }

   public void applySpawnerToItem(ItemStack var1, EntityType var2, int var3, int var4, int var5, double var6, List<?> var8) {
      if (var1 != null && var1.hasItemMeta()) {
         ItemMeta var9 = var1.getItemMeta();
         PersistentDataContainer var10 = var9.getPersistentDataContainer();
         this.setBoth(var10, this.keyIsSpawner, this.legacyKeyIsSpawner, PersistentDataType.BYTE, (byte)1);
         this.setBoth(var10, this.keySpawnerMobType, this.legacyKeySpawnerMobType, PersistentDataType.STRING, (var2 != null ? var2 : EntityType.PIGLIN).name());
         this.setBoth(var10, this.keySpawnerInterval, this.legacyKeySpawnerInterval, PersistentDataType.INTEGER, Math.max(1, var3));
         this.setBoth(var10, this.keySpawnerMobsPerCycle, this.legacyKeySpawnerMobsPerCycle, PersistentDataType.INTEGER, Math.max(1, var4));
         this.setBoth(var10, this.keySpawnerStack, this.legacyKeySpawnerStack, PersistentDataType.INTEGER, Math.max(1, var5));
         this.setBoth(var10, this.keySpawnerMobHealth, this.legacyKeySpawnerMobHealth, PersistentDataType.DOUBLE, Math.max(1.0, var6));
         StringJoiner var11 = new StringJoiner(";");
         if (var8 != null) {
            for (Object var12 : var8) {
               if (var12 instanceof SpawnerDrop) {
                  SpawnerDrop var14 = (SpawnerDrop)var12;
                  String var15 = var14.serialize();
                  if (var15 != null) {
                     var11.add(var15);
                  }
               } else if (var12 instanceof ItemStack) {
                  ItemStack var18 = (ItemStack)var12;
                  if (!var18.getType().isAir()) {
                     SpawnerDrop var16 = new SpawnerDrop(var18, 100.0);
                     String var17 = var16.serialize();
                     if (var17 != null) {
                        var11.add(var17);
                     }
                  }
               }
            }
         }

         this.setBoth(var10, this.keySpawnerLoot, this.legacyKeySpawnerLoot, PersistentDataType.STRING, var11.toString());
         var1.setItemMeta(var9);
      }
   }

   public boolean isSpawnerTile(TileState var1) {
      if (var1 == null) {
         return false;
      } else {
         Byte var2 = this.getWithFallback(var1.getPersistentDataContainer(), this.keyIsSpawner, this.legacyKeyIsSpawner, PersistentDataType.BYTE);
         return var2 != null && var2 == 1;
      }
   }

   public EntityType getSpawnerTileMobType(TileState tile) {
      if (tile == null) return EntityType.PIGLIN;
      String raw = this.getWithFallback(tile.getPersistentDataContainer(), this.keySpawnerMobType, this.legacyKeySpawnerMobType, PersistentDataType.STRING);
      if (raw == null) return EntityType.PIGLIN;
      try {
         return EntityType.valueOf(raw);
      } catch (Exception e) {
         return EntityType.PIGLIN;
      }
   }

   public int getSpawnerTileInterval(TileState tile) {
      if (tile == null) return 5;
      Integer val = this.getWithFallback(tile.getPersistentDataContainer(), this.keySpawnerInterval, this.legacyKeySpawnerInterval, PersistentDataType.INTEGER);
      return val != null && val > 0 ? val : 5;
   }

   public int getSpawnerTileMobsPerCycle(TileState tile) {
      if (tile == null) return 1;
      Integer val = this.getWithFallback(tile.getPersistentDataContainer(), this.keySpawnerMobsPerCycle, this.legacyKeySpawnerMobsPerCycle, PersistentDataType.INTEGER);
      return val != null && val > 0 ? val : 1;
   }

   public int getSpawnerTileStack(TileState tile) {
      if (tile == null) return 1;
      Integer val = this.getWithFallback(tile.getPersistentDataContainer(), this.keySpawnerStack, this.legacyKeySpawnerStack, PersistentDataType.INTEGER);
      return val != null && val > 0 ? val : 1;
   }

   public List<SpawnerDrop> getSpawnerTileDrops(TileState tile) {
      if (tile == null) return Collections.emptyList();
      String raw = this.getWithFallback(tile.getPersistentDataContainer(), this.keySpawnerLoot, this.legacyKeySpawnerLoot, PersistentDataType.STRING);
      if (raw == null || raw.isBlank()) return Collections.emptyList();
      List<SpawnerDrop> list = new ArrayList<>();
      for (String part : raw.split(";")) {
         if (!part.isBlank()) {
            SpawnerDrop drop = SpawnerDrop.deserialize(part);
            if (drop != null) list.add(drop);
         }
      }
      return list;
   }

   public void applySpawnerToTile(TileState var1, EntityType var2, int var3, int var4, int var5, List<?> var6) {
      this.applySpawnerToTile(var1, var2, var3, var4, var5, 20.0, var6);
   }

   public void applySpawnerToTile(TileState var1, EntityType var2, int var3, int var4, int var5, double var6, List<?> var8) {
      if (var1 != null) {
         PersistentDataContainer var9 = var1.getPersistentDataContainer();
         this.setBoth(var9, this.keyIsSpawner, this.legacyKeyIsSpawner, PersistentDataType.BYTE, (byte)1);
         this.setBoth(var9, this.keySpawnerMobType, this.legacyKeySpawnerMobType, PersistentDataType.STRING, (var2 != null ? var2 : EntityType.PIGLIN).name());
         this.setBoth(var9, this.keySpawnerInterval, this.legacyKeySpawnerInterval, PersistentDataType.INTEGER, Math.max(1, var3));
         this.setBoth(var9, this.keySpawnerMobsPerCycle, this.legacyKeySpawnerMobsPerCycle, PersistentDataType.INTEGER, Math.max(1, var4));
         this.setBoth(var9, this.keySpawnerStack, this.legacyKeySpawnerStack, PersistentDataType.INTEGER, Math.max(1, var5));
         this.setBoth(var9, this.keySpawnerMobHealth, this.legacyKeySpawnerMobHealth, PersistentDataType.DOUBLE, Math.max(1.0, var6));
         StringJoiner var10 = new StringJoiner(";");
         if (var8 != null) {
            for (Object var11 : var8) {
               if (var11 instanceof SpawnerDrop) {
                  SpawnerDrop var13 = (SpawnerDrop)var11;
                  String var14 = var13.serialize();
                  if (var14 != null) {
                     var10.add(var14);
                  }
               } else if (var11 instanceof ItemStack) {
                  ItemStack var17 = (ItemStack)var11;
                  if (!var17.getType().isAir()) {
                     SpawnerDrop var15 = new SpawnerDrop(var17, 100.0);
                     String var16 = var15.serialize();
                     if (var16 != null) {
                        var10.add(var16);
                     }
                  }
               }
            }
         }

         this.setBoth(var9, this.keySpawnerLoot, this.legacyKeySpawnerLoot, PersistentDataType.STRING, var10.toString());
         var1.update();
      }
   }
}
