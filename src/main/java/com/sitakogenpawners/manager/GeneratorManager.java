package com.sitakogenpawners.manager;

import com.sitakogenpawners.display.HologramManager;
import com.sitakogenpawners.gui.GeneratorGUI;
import com.sitakogenpawners.integration.VaultHook;
import com.sitakogenpawners.model.ActiveChest;
import com.sitakogenpawners.model.ActiveGenerator;
import com.sitakogenpawners.model.GeneratorRecipe;
import com.sitakogenpawners.util.GeneratorSanitizer;
import com.sitakogenpawners.util.PDCUtil;
import com.sitakogenpawners.util.TextUtil;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;
import org.bukkit.Bukkit;
import org.bukkit.Chunk;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.block.TileState;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.permissions.PermissionAttachmentInfo;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.Vector;

public class GeneratorManager {
   private final Plugin plugin;
   private final HologramManager hologramManager;
   private final PDCUtil pdcUtil;
   private final Map<Location, ActiveGenerator> activeGenerators = new ConcurrentHashMap<>();
   private final File dataFile;
   private final File limitsFile;
   private final File playerAutoSellFile;
   private final Map<UUID, Integer> playerLimits = new ConcurrentHashMap<>();
   private final Map<UUID, Long> playerGlobalAutoSellMap = new ConcurrentHashMap<>();
   private final Map<UUID, GeneratorManager.AutoSellSummary> pendingSummaries = new ConcurrentHashMap<>();
   private int summaryTickCounter = 0;
   private final Map<UUID, UUID> playerChestLinkingTarget = new ConcurrentHashMap<>();
   private final Map<UUID, Location> playerBeaconLinkingTarget = new ConcurrentHashMap<>();
   private final Map<UUID, Long> playerLinkingExpiry = new ConcurrentHashMap<>();
   private BukkitTask tickTask;
   private BukkitTask autoSaveTask;
   private ChestManager chestManager;
   private VaultHook vaultHook;
   private PriceManager priceManager;

   public GeneratorManager(Plugin var1, HologramManager var2, PDCUtil var3) {
      this.plugin = var1;
      this.hologramManager = var2;
      this.pdcUtil = var3;
      this.dataFile = new File(var1.getDataFolder(), "generators.yml");
      this.limitsFile = new File(var1.getDataFolder(), "player_limits.yml");
      this.playerAutoSellFile = new File(var1.getDataFolder(), "player_autosell.yml");
   }

   public void setChestManager(ChestManager var1) {
      this.chestManager = var1;
   }

   public ChestManager getChestManager() {
      return this.chestManager;
   }

   public void setVaultHook(VaultHook var1) {
      this.vaultHook = var1;
   }

   public void setPriceManager(PriceManager var1) {
      this.priceManager = var1;
   }

   public void start() {
      this.loadData();
      this.loadPlayerLimits();
      this.loadPlayerAutoSell();
      this.tickTask = Bukkit.getScheduler().runTaskTimer(this.plugin, this::tick, 20L, 20L);
      int var2 = this.plugin.getConfig().getInt("persistence.auto-save-interval", 180);
      long var3 = Math.max(20L, (long)var2 * 20L);
      this.autoSaveTask = Bukkit.getScheduler().runTaskTimer(this.plugin, () -> {
         this.saveData();
         this.savePlayerLimits();
         this.savePlayerAutoSell();
      }, var3, var3);
   }

   public void stop() {
      if (this.tickTask != null) {
         this.tickTask.cancel();
         this.tickTask = null;
      }

      if (this.autoSaveTask != null) {
         this.autoSaveTask.cancel();
         this.autoSaveTask = null;
      }

      this.flushAutoSellSummaries();
      this.saveData();
      this.savePlayerLimits();
      this.savePlayerAutoSell();

      for (ActiveGenerator var1 : this.activeGenerators.values()) {
         this.hologramManager.remove(var1);
      }

      this.activeGenerators.clear();
   }

   public void startChestLinking(Player var1, UUID var2) {
      this.playerBeaconLinkingTarget.remove(var1.getUniqueId());
      this.playerChestLinkingTarget.put(var1.getUniqueId(), var2);
      this.playerLinkingExpiry.put(var1.getUniqueId(), System.currentTimeMillis() + 60000L);
   }

   public void startBeaconLinking(Player var1, Location var2) {
      this.playerChestLinkingTarget.remove(var1.getUniqueId());
      this.playerBeaconLinkingTarget.put(var1.getUniqueId(), var2);
      this.playerLinkingExpiry.put(var1.getUniqueId(), System.currentTimeMillis() + 60000L);
   }

   public UUID getChestLinkingTarget(Player var1) {
      Long var2 = this.playerLinkingExpiry.get(var1.getUniqueId());
      if (var2 != null && System.currentTimeMillis() <= var2) {
         return this.playerChestLinkingTarget.get(var1.getUniqueId());
      } else {
         this.cancelLinking(var1);
         return null;
      }
   }

   public Location getBeaconLinkingTarget(Player var1) {
      Long var2 = this.playerLinkingExpiry.get(var1.getUniqueId());
      if (var2 != null && System.currentTimeMillis() <= var2) {
         return this.playerBeaconLinkingTarget.get(var1.getUniqueId());
      } else {
         this.cancelLinking(var1);
         return null;
      }
   }

   public boolean isLinking(Player var1) {
      Long var2 = this.playerLinkingExpiry.get(var1.getUniqueId());
      if (var2 == null || System.currentTimeMillis() > var2) {
         this.cancelLinking(var1);
         return false;
      } else {
         return this.playerChestLinkingTarget.containsKey(var1.getUniqueId()) || this.playerBeaconLinkingTarget.containsKey(var1.getUniqueId());
      }
   }

   public void cancelLinking(Player var1) {
      this.playerChestLinkingTarget.remove(var1.getUniqueId());
      this.playerBeaconLinkingTarget.remove(var1.getUniqueId());
      this.playerLinkingExpiry.remove(var1.getUniqueId());
   }

   public void loadPlayerLimits() {
      this.playerLimits.clear();
      if (this.limitsFile.exists()) {
         YamlConfiguration var1 = YamlConfiguration.loadConfiguration(this.limitsFile);
         if (var1.isConfigurationSection("limits")) {
            ConfigurationSection var2 = var1.getConfigurationSection("limits");

            for (String var3 : var2.getKeys(false)) {
               try {
                  this.playerLimits.put(UUID.fromString(var3), var2.getInt(var3));
               } catch (Exception var5) {
               }
            }
         }
      }
   }

   public void savePlayerLimits() {
      if (!this.plugin.getDataFolder().exists()) {
         this.plugin.getDataFolder().mkdirs();
      }

      YamlConfiguration var1 = new YamlConfiguration();

      for (Entry var2 : this.playerLimits.entrySet()) {
         var1.set("limits." + ((UUID)var2.getKey()).toString(), var2.getValue());
      }

      try {
         var1.save(this.limitsFile);
      } catch (IOException var4) {
         this.plugin.getLogger().warning("Failed to save player_limits.yml: " + var4.getMessage());
      }
   }

   public int getEffectivePlacementLimit(Player var1) {
      if (!var1.isOp() && !var1.hasPermission("beacongenerators.admin") && !var1.hasPermission("zenithgenerators.admin")) {
         if (this.playerLimits.containsKey(var1.getUniqueId())) {
            return this.playerLimits.get(var1.getUniqueId());
         } else {
            int var2 = 0;

            for (PermissionAttachmentInfo var3 : var1.getEffectivePermissions()) {
               String var5 = var3.getPermission().toLowerCase(Locale.ROOT);
               if (var5.startsWith("beacongenerators.limit.")) {
                  try {
                     int var6 = Integer.parseInt(var5.substring("beacongenerators.limit.".length()));
                     var2 = Math.max(var2, var6);
                  } catch (NumberFormatException var7) {
                  }
               } else if (var5.startsWith("zenithgenerators.limit.")) {
                  try {
                     int var10 = Integer.parseInt(var5.substring("zenithgenerators.limit.".length()));
                     var2 = Math.max(var2, var10);
                  } catch (NumberFormatException var8) {
                  }
               }
            }

            if (var2 > 0) {
               return var2;
            } else {
               int var9 = this.plugin.getConfig().getInt("limits.max-beacons-per-player", 0);
               return var9 <= 0 ? Integer.MAX_VALUE : var9;
            }
         }
      } else {
         return Integer.MAX_VALUE;
      }
   }

   public void setPlayerLimit(UUID var1, int var2) {
      if (var1 != null) {
         this.playerLimits.put(var1, var2);
         this.savePlayerLimits();
      }
   }

   public void addPlayerLimitBonus(UUID var1, int var2) {
      if (var1 != null) {
         int var3 = this.playerLimits.getOrDefault(var1, this.plugin.getConfig().getInt("limits.max-beacons-per-player", 0));
         this.playerLimits.put(var1, var3 + var2);
         this.savePlayerLimits();
      }
   }

   public int getPlayerCustomLimit(UUID var1) {
      return this.playerLimits.getOrDefault(var1, -1);
   }

   public void resetPlayerLimit(UUID var1) {
      if (var1 != null) {
         this.playerLimits.remove(var1);
         this.savePlayerLimits();
      }
   }

   public void registerGenerator(ActiveGenerator var1) {
      this.activeGenerators.put(var1.getLocation(), var1);
      this.hologramManager.spawnOrUpdate(var1);
      this.saveData();
   }

   public void unregisterGenerator(Location var1) {
      ActiveGenerator var2 = this.activeGenerators.remove(var1);
      if (var2 != null) {
         this.hologramManager.remove(var2);
         if (this.chestManager != null) {
            this.chestManager.unlinkBeacon(var2);
         }

         this.saveData();
      }
   }

   public ActiveGenerator getGenerator(Location var1) {
      return this.activeGenerators.get(var1);
   }

   public Collection<ActiveGenerator> getAllGenerators() {
      return Collections.unmodifiableCollection(this.activeGenerators.values());
   }

   public int getPlacedBeaconsCount(UUID var1) {
      if (var1 == null) {
         return 0;
      } else {
         int var2 = 0;

         for (ActiveGenerator var3 : this.activeGenerators.values()) {
            if (var1.equals(var3.getOwnerUuid())) {
               var2++;
            }
         }

         return var2;
      }
   }

   private void tick() {
      boolean var1 = this.plugin.getConfig().getBoolean("effects.particles", true);
      boolean var2 = this.plugin.getConfig().getBoolean("effects.sounds", true);
      if (this.chestManager != null) {
         this.chestManager.tick(this.vaultHook, this.priceManager);
      }

      for (ActiveGenerator var3 : this.activeGenerators.values()) {
         Location var5 = var3.getLocation();
         World var6 = var5.getWorld();
         if (var6 != null) {
            int var7 = var5.getBlockX() >> 4;
            int var8 = var5.getBlockZ() >> 4;
            if (var6.isChunkLoaded(var7, var8)) {
               Block var9 = var5.getBlock();
               if (var9.getType() != Material.BEACON) {
                  this.unregisterGenerator(var5);
               } else {
                  if (var1) {
                     double var10 = (double)System.currentTimeMillis() / 300.0;
                     double var12 = 0.65;
                     double var14 = var12 * Math.cos(var10);
                     double var16 = var12 * Math.sin(var10);
                     var6.spawnParticle(Particle.PORTAL, var5.clone().add(0.5 + var14, 0.5, 0.5 + var16), 1, 0.0, 0.0, 0.0, 0.0);
                     var6.spawnParticle(Particle.ENCHANTMENT_TABLE, var5.clone().add(0.5 - var14, 0.8, 0.5 - var16), 1, 0.0, 0.0, 0.0, 0.0);
                  }

                  boolean var26 = this.plugin.getConfig().getBoolean("fuel.enabled", false);
                  int var11 = this.plugin.getConfig().getInt("fuel.burn-per-drop", 1);
                  if (var26 && var3.getCurrentFuel() <= 0) {
                     this.hologramManager.spawnOrUpdate(var3);
                  } else {
                     for (GeneratorRecipe var27 : new ArrayList<>(var3.getRecipes())) {
                        var3.incrementElapsed(var27);
                        if (var3.getElapsedSeconds(var27) >= var27.getIntervalSeconds()) {
                           var3.resetElapsed(var27);
                           double var32 = ThreadLocalRandom.current().nextDouble() * 100.0;
                           if (var32 <= var27.getChancePercent()) {
                              int var35 = var27.getAmount();
                              if (var3.getLinkedChestId() != null && this.chestManager != null) {
                                 ActiveChest var17 = this.chestManager.getChestById(var3.getLinkedChestId());
                                 if (var17 != null) {
                                    int var40 = var17.addStored(var27, var35);
                                    if (var40 > 0) {
                                       if (var26) {
                                          int var19 = var3.getBurnRate() > 0 ? var3.getBurnRate() : var11;
                                          var3.consumeFuel(var19);
                                       }

                                       if (this.plugin.getConfig().getBoolean("particles.chest-link-trails", true)) {
                                          this.spawnChestLinkTrail(var6, var5, var17.getLocation());
                                       }

                                       if (var2 && var27.getChancePercent() <= 20.0) {
                                          var6.playSound(var5, Sound.BLOCK_AMETHYST_BLOCK_CHIME, 0.8F, 1.6F);
                                          var6.spawnParticle(Particle.FIREWORKS_SPARK, var5.clone().add(0.5, 1.0, 0.5), 3, 0.1, 0.1, 0.1, 0.02);
                                       }
                                    }
                                    continue;
                                 }

                                 var3.setLinkedChestId(null);
                              }

                              int var37 = var3.addStored(var27, var35);
                              if (var37 > 0) {
                                 if (var26) {
                                    int var18 = var3.getBurnRate() > 0 ? var3.getBurnRate() : var11;
                                    var3.consumeFuel(var18);
                                 }

                                 if (var2 && var27.getChancePercent() <= 20.0) {
                                    var6.playSound(var5, Sound.BLOCK_AMETHYST_BLOCK_CHIME, 0.8F, 1.6F);
                                    var6.spawnParticle(Particle.FIREWORKS_SPARK, var5.clone().add(0.5, 1.0, 0.5), 3, 0.1, 0.1, 0.1, 0.02);
                                 }
                              }
                           }
                        }
                     }

                     if (var3.isAutoSellUnlocked() && var3.isAutoSellExpired()) {
                        var3.setAutoSellUnlocked(false);
                        var3.setAutoSellEnabled(false);
                        var3.setAutoSellExpirationMillis(0L);
                        BlockState var30;
                        if ((var30 = var5.getBlock().getState()) instanceof TileState) {
                           TileState var28 = (TileState)var30;
                           this.pdcUtil.applyToTile(var28, var3);
                        }

                        if (var3.getOwnerUuid() != null) {
                           Player var33 = Bukkit.getPlayer(var3.getOwnerUuid());
                           if (var33 != null && var33.isOnline()) {
                              var33.sendMessage(
                                 TextUtil.text(
                                    "<gradient:#ff5555:#aa0000><bold>⚡ AUTO-SELL EXPIRED</bold></gradient> <gray>for your generator at <yellow>"
                                       + var5.getBlockX()
                                       + ", "
                                       + var5.getBlockY()
                                       + ", "
                                       + var5.getBlockZ()
                                       + "</yellow>!</gray>"
                                 )
                              );
                              var33.playSound(var33.getLocation(), Sound.BLOCK_BEACON_DEACTIVATE, 1.0F, 0.8F);
                           }
                        }
                     }

                     boolean var29 = this.plugin.getConfig().getBoolean("autosell.enabled", true);
                     boolean var31 = this.plugin.getConfig().getBoolean("autosell.free-for-all", false);
                     boolean var34 = var3.getOwnerUuid() != null && this.hasGlobalAutoSell(var3.getOwnerUuid());
                     Player ownerPlayer = var3.getOwnerUuid() != null ? Bukkit.getPlayer(var3.getOwnerUuid()) : null;
                     boolean var15 = this.plugin.getConfig().getBoolean("autosell.allow-permission", true)
                        && com.sitakogenpawners.gui.GeneratorGUI.hasAutoSellRankPermission(ownerPlayer);
                     boolean allowBuyOrRedeem = this.plugin.getConfig().getBoolean("autosell.allow-buyable", false)
                        || this.plugin.getConfig().getBoolean("autosell.allow-redeemable", false);
                     boolean legacyUnlockAllowed = allowBuyOrRedeem && var3.isAutoSellUnlocked() && !var3.isAutoSellExpired();
                     boolean var36 = var29 && var3.isAutoSellEnabled() && (var31 || var34 || var15 || legacyUnlockAllowed);
                     if (var36 && var3.getTotalStored() > 0 && this.vaultHook != null && this.vaultHook.hasEconomy()) {
                        double var38 = 0.0;
                        int var42 = 0;

                        for (GeneratorRecipe var20 : var3.getRecipes()) {
                           int var22 = var3.getStoredAmount(var20);
                           if (var22 > 0) {
                              double var23 = this.priceManager != null ? this.priceManager.getPrice(var20) : 10.0;
                              var38 += (double)var22 * var23;
                              var42 += var22;
                           }
                        }

                        if (var38 > 0.0 && var3.getOwnerUuid() != null) {
                           Player var44 = Bukkit.getPlayer(var3.getOwnerUuid());
                           if (var44 != null && var44.isOnline() && this.vaultHook.deposit(var44, var38)) {
                              var3.clearStored();
                              this.recordAutoSell(var3.getOwnerUuid(), var42, var38);
                           }
                        }
                     }

                     this.hologramManager.spawnOrUpdate(var3);

                     for (Player var39 : Bukkit.getOnlinePlayers()) {
                        InventoryHolder var43 = var39.getOpenInventory().getTopInventory().getHolder();
                        if (var43 instanceof GeneratorGUI) {
                           GeneratorGUI var45 = (GeneratorGUI)var43;
                           if (var45.getGenerator().getLocation().equals(var5)) {
                              var45.refresh();
                           }
                        }
                     }
                  }
               }
            }
         }
      }

      int var25 = this.plugin.getConfig().getInt("autosell.summary-interval-seconds", 60);
      this.summaryTickCounter++;
      if (this.summaryTickCounter >= var25) {
         this.summaryTickCounter = 0;
         this.flushAutoSellSummaries();
      }
   }

   public void recordAutoSell(UUID var1, int var2, double var3) {
      if (var1 != null && var2 > 0 && !(var3 <= 0.0)) {
         this.pendingSummaries.computeIfAbsent(var1, var0 -> new GeneratorManager.AutoSellSummary()).add(var2, var3);
      }
   }

   public void flushAutoSellSummaries() {
      if (!this.pendingSummaries.isEmpty()) {
         String var1 = this.plugin.getConfig().getString("autosell.notification-mode", "ACTIONBAR").toUpperCase();
         if ("NONE".equals(var1)) {
            this.pendingSummaries.clear();
         } else {
            for (Entry var2 : this.pendingSummaries.entrySet()) {
               UUID var4 = (UUID)var2.getKey();
               GeneratorManager.AutoSellSummary var5 = (GeneratorManager.AutoSellSummary)var2.getValue();
               if (var5.getTotalItems() > 0 && !(var5.getTotalEarned() <= 0.0)) {
                  Player var6 = Bukkit.getPlayer(var4);
                  if (var6 != null && var6.isOnline()) {
                     String var7 = this.vaultHook != null
                        ? this.vaultHook.format(var5.getTotalEarned())
                        : String.format(Locale.ROOT, "$%.2f", var5.getTotalEarned());
                     if ("ACTIONBAR".equals(var1)) {
                        var6.sendActionBar(
                           TextUtil.text(
                              "<gradient:#00ff87:#60efff><bold>⚡ AUTO-SELL (1m):</bold></gradient> <gray>Sold <white><bold>"
                                 + var5.getTotalItems()
                                 + "</bold></white> items for <gold><bold>"
                                 + var7
                                 + "</bold></gold></gray>"
                           )
                        );
                     } else if ("CHAT".equals(var1)) {
                        var6.sendMessage(
                           TextUtil.text(
                              "<gradient:#00ff87:#60efff><bold>⚡ AUTO-SELL (1m):</bold></gradient> <gray>Sold <white><bold>"
                                 + var5.getTotalItems()
                                 + "</bold></white> items for <gold><bold>"
                                 + var7
                                 + "</bold></gold> in the last minute!</gray>"
                           )
                        );
                     }
                  }
               }
            }

            this.pendingSummaries.clear();
         }
      }
   }

   public void saveData() {
      if (!this.plugin.getDataFolder().exists()) {
         this.plugin.getDataFolder().mkdirs();
      }

      YamlConfiguration var1 = new YamlConfiguration();
      ConfigurationSection var2 = var1.createSection("generators");
      int var3 = 0;

      for (ActiveGenerator var4 : this.activeGenerators.values()) {
         Location var6 = var4.getLocation();
         if (var6.getWorld() != null) {
            String var7 = "gen_" + var3++;
            ConfigurationSection var8 = var2.createSection(var7);
            var8.set("world", var6.getWorld().getName());
            var8.set("x", var6.getBlockX());
            var8.set("y", var6.getBlockY());
            var8.set("z", var6.getBlockZ());
            var8.set("max_capacity", var4.getMaxCapacity());
            var8.set("recipes", this.pdcUtil.serializeRecipes(var4.getRecipes()));
            var8.set("stored", this.pdcUtil.serializeStoredRecipes(var4));
            if (var4.getOwnerUuid() != null) {
               var8.set("owner_uuid", var4.getOwnerUuid().toString());
               var8.set("owner_name", var4.getOwnerName());
            }

            ArrayList var9 = new ArrayList();

            for (UUID var10 : var4.getTrustedMembers()) {
               var9.add(var10.toString());
            }

            var8.set("trusted", var9);
            var8.set("autosell_unlocked", var4.isAutoSellUnlocked());
            var8.set("autosell_enabled", var4.isAutoSellEnabled());
            var8.set("autosell_expiration", var4.getAutoSellExpirationMillis());
            var8.set("current_fuel", var4.getCurrentFuel());
            var8.set("max_fuel", var4.getMaxFuel());
            var8.set("burn_rate", var4.getBurnRate());
            if (var4.getLinkedChestId() != null) {
               var8.set("linked_chest", var4.getLinkedChestId().toString());
            }
         }
      }

      try {
         var1.save(this.dataFile);
      } catch (IOException var12) {
         this.plugin.getLogger().severe("Failed to save generators.yml: " + var12.getMessage());
      }
   }

   public void loadData() {
      if (!this.dataFile.exists()) {
         File var1 = new File(this.plugin.getDataFolder(), "generators.json");
         if (!var1.exists()) {
            return;
         }
      }

      YamlConfiguration var23 = YamlConfiguration.loadConfiguration(this.dataFile);
      ConfigurationSection var2 = var23.getConfigurationSection("generators");
      if (var2 != null) {
         for (String var3 : var2.getKeys(false)) {
            ConfigurationSection var5 = var2.getConfigurationSection(var3);
            if (var5 != null) {
               String var6 = var5.getString("world");
               if (var6 != null) {
                  World var7 = Bukkit.getWorld(var6);
                  if (var7 != null) {
                     int var8 = var5.getInt("x");
                     int var9 = var5.getInt("y");
                     int var10 = var5.getInt("z");
                     int var11 = var5.getInt("max_capacity", 500);
                     String var12 = var5.getString("recipes", "");
                     String var13 = var5.getString("stored", "");
                     Location var14 = new Location(var7, (double)var8, (double)var9, (double)var10);
                     List<GeneratorRecipe> var15 = this.pdcUtil.deserializeRecipes(var12);
                     if (!var15.isEmpty()) {
                        if (GeneratorSanitizer.isEnabled(this.plugin.getConfig())) {
                           GeneratorSanitizer.SanitizeResult sr = GeneratorSanitizer.sanitize(
                              var15,
                              var11,
                              GeneratorSanitizer.getMinIntervalSeconds(this.plugin.getConfig()),
                              GeneratorSanitizer.getMaxAmountPerDrop(this.plugin.getConfig()),
                              GeneratorSanitizer.getMaxCapacityCap(this.plugin.getConfig())
                           );
                           var15 = sr.recipes();
                           var11 = sr.clampedCapacity();
                        }
                        ActiveGenerator var16 = new ActiveGenerator(var14, var11, var15);
                        this.pdcUtil.deserializeStoredIntoGenerator(var16, var13);
                        String var17 = var5.getString("owner_uuid");
                        if (var17 != null) {
                           try {
                              var16.setOwner(UUID.fromString(var17), var5.getString("owner_name", "Unknown"));
                           } catch (Exception var22) {
                           }
                        }

                        for (String var18 : var5.getStringList("trusted")) {
                           try {
                              var16.trust(UUID.fromString(var18));
                           } catch (Exception var21) {
                           }
                        }

                        var16.setAutoSellUnlocked(var5.getBoolean("autosell_unlocked", false));
                        var16.setAutoSellEnabled(var5.getBoolean("autosell_enabled", false));
                        var16.setAutoSellExpirationMillis(var5.getLong("autosell_expiration", 0L));
                        var16.setCurrentFuel(var5.getInt("current_fuel", 0));
                        var16.setMaxFuel(var5.getInt("max_fuel", 1000));
                        var16.setBurnRate(var5.getInt("burn_rate", 1));
                        String var24 = var5.getString("linked_chest");
                        if (var24 != null) {
                           try {
                              var16.setLinkedChestId(UUID.fromString(var24));
                           } catch (Exception var20) {
                           }
                        }

                        this.activeGenerators.put(var14, var16);
                     }
                  }
               }
            }
         }
      }
   }

   public void spawnChestLinkTrail(World var1, Location var2, Location var3) {
      if (var1 != null && var2 != null && var3 != null) {
         Location var4 = var2.clone().add(0.5, 1.2, 0.5);
         Location var5 = var3.clone().add(0.5, 0.6, 0.5);
         double var6 = var4.distance(var5);
         if (!(var6 > 48.0)) {
            int var8 = Math.min((int)Math.round(var6 / 0.8), 50);
            if (var8 >= 2) {
               Vector var9 = var5.toVector().subtract(var4.toVector()).multiply(1.0 / (double)var8);
               Location var10 = var4.clone();

               for (int var11 = 0; var11 <= var8; var11++) {
                  var1.spawnParticle(Particle.PORTAL, var10, 1, 0.0, 0.0, 0.0, 0.0);
                  var10.add(var9);
               }
            }
         }
      }
   }

   public int getGeneratorsInChunk(Chunk var1) {
      if (var1 == null) {
         return 0;
      } else {
         int var2 = 0;

         for (ActiveGenerator var3 : this.activeGenerators.values()) {
            Location var5 = var3.getLocation();
            if (var5.getWorld() != null
               && var5.getWorld().equals(var1.getWorld())
               && var5.getBlockX() >> 4 == var1.getX()
               && var5.getBlockZ() >> 4 == var1.getZ()) {
               var2++;
            }
         }

         return var2;
      }
   }

   public boolean hasGlobalAutoSell(UUID var1) {
      if (var1 == null) {
         return false;
      } else {
         Long var2 = this.playerGlobalAutoSellMap.get(var1);
         if (var2 == null) {
            return false;
         } else {
            return var2 == 0L ? true : var2 > System.currentTimeMillis();
         }
      }
   }

   public long getGlobalAutoSellRemaining(UUID var1) {
      if (var1 == null) {
         return 0L;
      } else {
         Long var2 = this.playerGlobalAutoSellMap.get(var1);
         if (var2 == null) {
            return 0L;
         } else {
            return var2 == 0L ? -1L : Math.max(0L, var2 - System.currentTimeMillis());
         }
      }
   }

   public void setGlobalAutoSell(UUID var1, long var2) {
      if (var1 != null) {
         if (var2 <= 0L) {
            this.playerGlobalAutoSellMap.put(var1, 0L);
         } else {
            long var4 = this.playerGlobalAutoSellMap.getOrDefault(var1, 0L);
            long var6 = var4 > System.currentTimeMillis() ? var4 : System.currentTimeMillis();
            this.playerGlobalAutoSellMap.put(var1, var6 + var2);
         }

         this.savePlayerAutoSell();
      }
   }

   public void loadPlayerAutoSell() {
      this.playerGlobalAutoSellMap.clear();
      if (this.playerAutoSellFile.exists()) {
         YamlConfiguration var1 = YamlConfiguration.loadConfiguration(this.playerAutoSellFile);
         ConfigurationSection var2 = var1.getConfigurationSection("players");
         if (var2 != null) {
            for (String var3 : var2.getKeys(false)) {
               try {
                  UUID var5 = UUID.fromString(var3);
                  long var6 = var2.getLong(var3 + ".expiration", 0L);
                  this.playerGlobalAutoSellMap.put(var5, var6);
               } catch (Exception var8) {
               }
            }
         }
      }
   }

   public void savePlayerAutoSell() {
      if (!this.plugin.getDataFolder().exists()) {
         this.plugin.getDataFolder().mkdirs();
      }

      YamlConfiguration var1 = new YamlConfiguration();

      for (Entry var2 : this.playerGlobalAutoSellMap.entrySet()) {
         var1.set("players." + ((UUID)var2.getKey()).toString() + ".expiration", var2.getValue());
      }

      try {
         var1.save(this.playerAutoSellFile);
      } catch (IOException var4) {
         this.plugin.getLogger().warning("Failed to save player_autosell.yml: " + var4.getMessage());
      }
   }

   public static class AutoSellSummary {
      private int totalItems = 0;
      private double totalEarned = 0.0;

      public synchronized void add(int var1, double var2) {
         this.totalItems += var1;
         this.totalEarned += var2;
      }

      public synchronized int getTotalItems() {
         return this.totalItems;
      }

      public synchronized double getTotalEarned() {
         return this.totalEarned;
      }
   }
}
