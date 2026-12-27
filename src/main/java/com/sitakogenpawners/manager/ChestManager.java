package com.sitakogenpawners.manager;

import com.sitakogenpawners.display.HologramManager;
import com.sitakogenpawners.integration.VaultHook;
import com.sitakogenpawners.model.ActiveChest;
import com.sitakogenpawners.model.ActiveGenerator;
import com.sitakogenpawners.model.GeneratorRecipe;
import com.sitakogenpawners.util.PDCUtil;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Map;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

public class ChestManager {
   private final Plugin plugin;
   private final HologramManager hologramManager;
   private final PDCUtil pdcUtil;
   private final File file;
   private final Map<Location, ActiveChest> activeChests = new ConcurrentHashMap<>();
   private final Map<UUID, ActiveChest> chestsById = new ConcurrentHashMap<>();
   private GeneratorManager generatorManager;

   public ChestManager(Plugin var1, HologramManager var2, PDCUtil var3) {
      this.plugin = var1;
      this.hologramManager = var2;
      this.pdcUtil = var3;
      this.file = new File(var1.getDataFolder(), "chests.yml");
   }

   public void setGeneratorManager(GeneratorManager var1) {
      this.generatorManager = var1;
   }

   public void start() {
      this.loadData();
   }

   public void stop() {
      this.saveData();

      for (ActiveChest var1 : this.activeChests.values()) {
         this.hologramManager.removeChest(var1);
      }

      this.activeChests.clear();
      this.chestsById.clear();
   }

   public void registerChest(ActiveChest var1) {
      this.activeChests.put(var1.getLocation(), var1);
      this.chestsById.put(var1.getChestId(), var1);
      this.hologramManager.spawnOrUpdateChest(var1);
      this.saveData();
   }

   public void unregisterChest(Location var1) {
      ActiveChest var2 = this.activeChests.remove(var1);
      if (var2 != null) {
         this.chestsById.remove(var2.getChestId());
         this.hologramManager.removeChest(var2);
         this.saveData();
      }
   }

   public ActiveChest getChest(Location var1) {
      return this.activeChests.get(var1);
   }

   public ActiveChest getChestById(UUID var1) {
      return var1 == null ? null : this.chestsById.get(var1);
   }

   public Collection<ActiveChest> getAllChests() {
      return Collections.unmodifiableCollection(this.activeChests.values());
   }

   public boolean linkBeaconToChest(ActiveGenerator var1, ActiveChest var2) {
      if (var1 != null && var2 != null) {
         if (var1.getLinkedChestId() != null) {
            ActiveChest var3 = this.getChestById(var1.getLinkedChestId());
            if (var3 != null) {
               var3.disconnectBeacon(var1.getLocation());
               this.hologramManager.spawnOrUpdateChest(var3);
            }
         }

         if (!var2.canConnectMoreBeacons()) {
            return false;
         } else {
            boolean var4 = var2.connectBeacon(var1.getLocation());
            if (var4) {
               var1.setLinkedChestId(var2.getChestId());
               this.hologramManager.spawnOrUpdateChest(var2);
               this.saveData();
               return true;
            } else {
               return false;
            }
         }
      } else {
         return false;
      }
   }

   public void unlinkBeacon(ActiveGenerator var1) {
      if (var1 != null && var1.getLinkedChestId() != null) {
         ActiveChest var2 = this.getChestById(var1.getLinkedChestId());
         if (var2 != null) {
            var2.disconnectBeacon(var1.getLocation());
            this.hologramManager.spawnOrUpdateChest(var2);
         }

         var1.setLinkedChestId(null);
         this.saveData();
      }
   }

   public void tick(VaultHook var1, PriceManager var2) {
      for (ActiveChest var3 : this.activeChests.values()) {
         Location var5 = var3.getLocation();
         World var6 = var5.getWorld();
         if (var6 != null) {
            int var7 = var5.getBlockX() >> 4;
            int var8 = var5.getBlockZ() >> 4;
            if (var6.isChunkLoaded(var7, var8)) {
               Block var9 = var5.getBlock();
               if (var9.getType() != Material.CHEST && var9.getType() != Material.TRAPPED_CHEST && var9.getType() != Material.BARREL) {
                  this.unregisterChest(var5);
               } else {
                  this.hologramManager.spawnOrUpdateChest(var3);
                  boolean var10 = this.plugin.getConfig().getBoolean("autosell.enabled", true);
                  Player chestOwner = var3.getOwnerUuid() != null ? Bukkit.getPlayer(var3.getOwnerUuid()) : null;
                  boolean freeAll = this.plugin.getConfig().getBoolean("autosell.free-for-all", false);
                  boolean allowBuyOrRedeem = this.plugin.getConfig().getBoolean("autosell.allow-buyable", false)
                     || this.plugin.getConfig().getBoolean("autosell.allow-redeemable", false);
                  boolean rankPermOk = this.plugin.getConfig().getBoolean("autosell.allow-permission", true)
                     && com.sitakogenpawners.gui.GeneratorGUI.hasAutoSellRankPermission(chestOwner);
                  boolean chestCanAutoSell = var10 && var3.isAutoSellEnabled() && (
                     freeAll || rankPermOk || (allowBuyOrRedeem && var3.isAutoSellEffective(var10))
                  );
                  if (chestCanAutoSell && var3.getTotalStored() > 0 && var1 != null && var1.hasEconomy()) {
                     double var11 = 0.0;
                     int var13 = 0;

                     for (Entry var14 : var3.getStoredByRecipe().entrySet()) {
                        int var16 = (Integer)var14.getValue();
                        if (var16 > 0) {
                           double var17 = var2 != null ? var2.getPrice((GeneratorRecipe)var14.getKey()) : 10.0;
                           var11 += (double)var16 * var17;
                           var13 += var16;
                        }
                     }

                     if (var11 > 0.0 && var3.getOwnerUuid() != null) {
                        Player var19 = Bukkit.getPlayer(var3.getOwnerUuid());
                        if (var19 != null && var19.isOnline() && var1.deposit(var19, var11)) {
                           var3.clearStored();
                           this.hologramManager.spawnOrUpdateChest(var3);
                           if (this.generatorManager != null) {
                              this.generatorManager.recordAutoSell(var3.getOwnerUuid(), var13, var11);
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   public void loadData() {
      this.activeChests.clear();
      this.chestsById.clear();
      if (this.file.exists()) {
         YamlConfiguration var1 = YamlConfiguration.loadConfiguration(this.file);
         if (var1.isConfigurationSection("chests")) {
            ConfigurationSection var2 = var1.getConfigurationSection("chests");

            for (String var3 : var2.getKeys(false)) {
               String var5 = var2.getString(var3 + ".world");
               if (var5 != null) {
                  World var6 = Bukkit.getWorld(var5);
                  if (var6 != null) {
                     int var7 = var2.getInt(var3 + ".x");
                     int var8 = var2.getInt(var3 + ".y");
                     int var9 = var2.getInt(var3 + ".z");
                     Location var10 = new Location(var6, (double)var7, (double)var8, (double)var9);
                     String var11 = var2.getString(var3 + ".id");
                     UUID var12 = var11 != null ? UUID.fromString(var11) : UUID.randomUUID();
                     String var13 = var2.getString(var3 + ".name", "⚡ Beacon Storage Chest");
                     int var14 = var2.getInt(var3 + ".capacity", 10000);
                     int var15 = var2.getInt(var3 + ".max_beacons", 10);
                     boolean var16 = var2.getBoolean(var3 + ".autosell", false);
                     String var17 = var2.getString(var3 + ".autosell_mode", var16 ? "UNLOCKED" : "NONE");
                     ActiveChest.ChestAutoSellMode var18 = ActiveChest.ChestAutoSellMode.fromString(var17);
                     boolean var19 = var2.getBoolean(var3 + ".autosell_unlocked", var16);
                     long var20 = var2.getLong(var3 + ".autosell_expiration", 0L);
                     double var22 = var2.getDouble(var3 + ".autosell_buy_cost", 0.0);
                     ActiveChest var24 = new ActiveChest(var12, var10, var13, var14, var15, var18, var19, var16, var20, var22);
                     String var25 = var2.getString(var3 + ".owner_uuid");
                     if (var25 != null) {
                        var24.setOwner(UUID.fromString(var25), var2.getString(var3 + ".owner_name", "Unknown"));
                     }

                     for (String var26 : var2.getStringList(var3 + ".trusted")) {
                        try {
                           var24.trust(UUID.fromString(var26));
                        } catch (Exception var33) {
                        }
                     }

                     for (String var34 : var2.getStringList(var3 + ".connected_beacons")) {
                        String[] var28 = var34.split(",");
                        if (var28.length >= 4) {
                           World var29 = Bukkit.getWorld(var28[0]);
                           if (var29 != null) {
                              try {
                                 var24.connectBeacon(
                                    new Location(
                                       var29, (double)Integer.parseInt(var28[1]), (double)Integer.parseInt(var28[2]), (double)Integer.parseInt(var28[3])
                                    )
                                 );
                              } catch (Exception var32) {
                              }
                           }
                        }
                     }

                     for (String var35 : var2.getStringList(var3 + ".stored")) {
                        String[] var38 = var35.split("::");
                        if (var38.length == 2) {
                           try {
                              GeneratorRecipe var39 = GeneratorRecipe.parse(var38[0]);
                              int var30 = Integer.parseInt(var38[1]);
                              var24.setStored(var39, var30);
                           } catch (Exception var31) {
                           }
                        }
                     }

                     this.activeChests.put(var10, var24);
                     this.chestsById.put(var24.getChestId(), var24);
                     this.hologramManager.spawnOrUpdateChest(var24);
                  }
               }
            }
         }
      }
   }

   public void saveData() {
      if (!this.plugin.getDataFolder().exists()) {
         this.plugin.getDataFolder().mkdirs();
      }

      YamlConfiguration var1 = new YamlConfiguration();
      ConfigurationSection var2 = var1.createSection("chests");
      int var3 = 0;

      for (ActiveChest var4 : this.activeChests.values()) {
         Location var6 = var4.getLocation();
         if (var6.getWorld() != null) {
            String var7 = "chest_" + var3++;
            ConfigurationSection var8 = var2.createSection(var7);
            var8.set("id", var4.getChestId().toString());
            var8.set("world", var6.getWorld().getName());
            var8.set("x", var6.getBlockX());
            var8.set("y", var6.getBlockY());
            var8.set("z", var6.getBlockZ());
            var8.set("name", var4.getName());
            var8.set("capacity", var4.getMaxCapacity());
            var8.set("max_beacons", var4.getMaxConnectedBeacons());
            var8.set("autosell", var4.isAutoSellEnabled());
            var8.set("autosell_mode", var4.getAutoSellMode().name());
            var8.set("autosell_unlocked", var4.isAutoSellUnlocked());
            var8.set("autosell_expiration", var4.getAutoSellExpirationMillis());
            var8.set("autosell_buy_cost", var4.getAutoSellBuyCost());
            if (var4.getOwnerUuid() != null) {
               var8.set("owner_uuid", var4.getOwnerUuid().toString());
               var8.set("owner_name", var4.getOwnerName());
            }

            ArrayList var9 = new ArrayList();

            for (UUID var10 : var4.getTrustedMembers()) {
               var9.add(var10.toString());
            }

            var8.set("trusted", var9);
            ArrayList var15 = new ArrayList();

            for (Location var16 : var4.getConnectedBeacons()) {
               if (var16.getWorld() != null) {
                  var15.add(var16.getWorld().getName() + "," + var16.getBlockX() + "," + var16.getBlockY() + "," + var16.getBlockZ());
               }
            }

            var8.set("connected_beacons", var15);
            ArrayList var17 = new ArrayList();

            for (Entry var18 : var4.getStoredByRecipe().entrySet()) {
               var17.add(((GeneratorRecipe)var18.getKey()).serialize() + "::" + var18.getValue());
            }

            var8.set("stored", var17);
         }
      }

      try {
         var1.save(this.file);
      } catch (IOException var14) {
         this.plugin.getLogger().warning("Failed to save chests.yml: " + var14.getMessage());
      }
   }
}
