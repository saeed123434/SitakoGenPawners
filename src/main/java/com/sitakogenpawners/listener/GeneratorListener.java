package com.sitakogenpawners.listener;

import com.sitakogenpawners.display.HologramManager;
import com.sitakogenpawners.gui.BeaconChestGUI;
import com.sitakogenpawners.gui.GeneratorGUI;
import com.sitakogenpawners.integration.VaultHook;
import com.sitakogenpawners.manager.ChestManager;
import com.sitakogenpawners.manager.GeneratorManager;
import com.sitakogenpawners.manager.PriceManager;
import com.sitakogenpawners.model.ActiveChest;
import com.sitakogenpawners.model.ActiveGenerator;
import com.sitakogenpawners.model.GeneratorRecipe;
import com.sitakogenpawners.util.GeneratorSanitizer;
import com.sitakogenpawners.util.ItemFactory;
import com.sitakogenpawners.util.PDCUtil;
import com.sitakogenpawners.util.TextUtil;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.Map.Entry;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.block.TileState;
import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockDamageEvent;
import org.bukkit.event.block.BlockExplodeEvent;
import org.bukkit.event.block.BlockPistonExtendEvent;
import org.bukkit.event.block.BlockPistonRetractEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;

public class GeneratorListener implements Listener {
   private final GeneratorManager generatorManager;
   private final HologramManager hologramManager;
   private final PDCUtil pdcUtil;
   private final ItemFactory itemFactory;
   private final VaultHook vaultHook;
   private final PriceManager priceManager;
   private final Plugin plugin;
   private ChestManager chestManager;
   private final java.util.Set<UUID> noticedPlayers = java.util.concurrent.ConcurrentHashMap.newKeySet();

   public GeneratorListener(GeneratorManager var1, HologramManager var2, PDCUtil var3, ItemFactory var4, VaultHook var5, PriceManager var6, Plugin var7) {
      this.generatorManager = var1;
      this.hologramManager = var2;
      this.pdcUtil = var3;
      this.itemFactory = var4;
      this.vaultHook = var5;
      this.priceManager = var6;
      this.plugin = var7;
      this.chestManager = var1.getChestManager();
   }

   public void setChestManager(ChestManager var1) {
      this.chestManager = var1;
   }

   @EventHandler
   public void onPlayerJoinNotice(PlayerJoinEvent event) {
      if (!this.plugin.getConfig().getBoolean("balance.rebalance-notice.enabled", false)) {
         return;
      }
      Player p = event.getPlayer();
      if (!this.noticedPlayers.add(p.getUniqueId())) {
         return;
      }
      org.bukkit.Bukkit.getScheduler().runTaskLater(this.plugin, () -> {
         if (!p.isOnline()) return;
         p.sendMessage(TextUtil.text("<dark_gray><strikethrough>----------------------------------------------</strikethrough></dark_gray>"));
         p.sendMessage(TextUtil.text("<gradient:#00f2fe:#ffd700><bold>⚡ GENERATOR ECONOMY UPDATE ⚡</bold></gradient>"));
         p.sendMessage(TextUtil.text("<gray>• Generators moved to the new <yellow><bold>Generators</bold></yellow> category in <green>/shop</green>!</gray>"));
         p.sendMessage(TextUtil.text("<gray>• All generator drop values now sync <green>live with /shop</green> prices.</gray>"));
         p.sendMessage(TextUtil.text("<gray>• Auto-Sell is <gold>Voucher-Only</gold> and legacy OP generators were balanced.</gray>"));
         p.sendMessage(TextUtil.text("<dark_gray><strikethrough>----------------------------------------------</strikethrough></dark_gray>"));
      }, 60L);
   }

   private ChestManager getChestMgr() {
      return this.chestManager != null ? this.chestManager : this.generatorManager.getChestManager();
   }

   @EventHandler(
      priority = EventPriority.HIGHEST,
      ignoreCancelled = true
   )
   public void onBlockPlace(BlockPlaceEvent var1) {
      ItemStack var2 = var1.getItemInHand();
      Player var3 = var1.getPlayer();
      Block var4 = var1.getBlockPlaced();
      if (this.pdcUtil.isBeaconChest(var2)) {
         int var5 = this.pdcUtil.getChestCapacity(var2);
         int var6 = this.pdcUtil.getChestMaxBeacons(var2);
         ActiveChest.ChestAutoSellMode var7 = this.pdcUtil.getChestAutoSellMode(var2);
         boolean var8 = this.pdcUtil.isChestAutoSellUnlocked(var2);
         double var9 = this.pdcUtil.getChestAutoSellCost(var2);
         String var11 = this.pdcUtil.getChestName(var2);
         BlockState var13;
         if ((var13 = var4.getState()) instanceof TileState) {
            TileState var12 = (TileState)var13;
            this.pdcUtil.applyChestToTile(var12, var11, var5, var6, var7, var8, var9);
         }

         ActiveChest var14 = new ActiveChest(UUID.randomUUID(), var4.getLocation(), var11, var5, var6, var7, var8, var8, 0L, var9);
         var14.setOwner(var3.getUniqueId(), var3.getName());
         ChestManager var15 = this.getChestMgr();
         if (var15 != null) {
            var15.registerChest(var14);
         }

         var3.sendMessage(TextUtil.text("<green>⚡ <bold>Vacuum Storage Chest</bold> placed and synchronized with hologram!</green>"));
         var3.playSound(var3.getLocation(), Sound.BLOCK_CHEST_OPEN, 1.0F, 1.2F);
      } else if (this.pdcUtil.isGenerator(var2)) {
         int var18 = this.plugin.getConfig().getInt("limits.max-generators-per-chunk", 0);
         if (var18 > 0 && !var3.isOp() && !var3.hasPermission("beacongenerators.admin") && !var3.hasPermission("zenithgenerators.admin")) {
            int var19 = this.generatorManager.getGeneratorsInChunk(var4.getChunk());
            if (var19 >= var18) {
               var1.setCancelled(true);
               var3.playSound(var3.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 1.0F, 0.8F);
               var3.sendMessage(
                  TextUtil.text("<red>✖ This chunk has reached its maximum generator limit of <yellow><bold>" + var18 + "</bold></yellow>!</red>")
               );
               return;
            }
         }

         int var20 = this.generatorManager.getEffectivePlacementLimit(var3);
         if (var20 > 0 && !var3.isOp() && !var3.hasPermission("beacongenerators.admin") && !var3.hasPermission("zenithgenerators.admin")) {
            int var21 = this.generatorManager.getPlacedBeaconsCount(var3.getUniqueId());
            if (var21 >= var20) {
               var1.setCancelled(true);
               var3.playSound(var3.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 1.0F, 0.8F);
               var3.sendMessage(TextUtil.text("<red>✖ You have reached your beacon placement limit of <yellow><bold>" + var20 + "</bold></yellow>!</red>"));
               return;
            }
         }

         int var22 = this.pdcUtil.getMaxCapacity(var2);
         List<GeneratorRecipe> var23 = this.pdcUtil.getRecipes(var2);
         Map<Material, Integer> var24 = this.pdcUtil.getStored(var2);
         boolean var10 = this.pdcUtil.isAutoSellUnlocked(var2);
         long var25 = this.pdcUtil.getAutoSellExpiration(var2);
         if (var22 <= 0 || var23.isEmpty()) {
            return;
         }

         boolean sanitizedNotice = false;
         if (GeneratorSanitizer.isEnabled(this.plugin.getConfig())) {
            GeneratorSanitizer.SanitizeResult sr = GeneratorSanitizer.sanitize(
               var23,
               var22,
               GeneratorSanitizer.getMinIntervalSeconds(this.plugin.getConfig()),
               GeneratorSanitizer.getMaxAmountPerDrop(this.plugin.getConfig()),
               GeneratorSanitizer.getMaxCapacityCap(this.plugin.getConfig())
            );
            var23 = sr.recipes();
            var22 = sr.clampedCapacity();
            if (sr.modified()) {
               sanitizedNotice = true;
            }
            // Strip legacy pre-patch permanent Auto-Sell carried by old generator items in chests/vaults
            if (var10 && GeneratorSanitizer.isRequireV2AutoSell(this.plugin.getConfig()) && !this.pdcUtil.isAutoSellV2(var2)) {
               var10 = false;
               var25 = 0L;
               sanitizedNotice = true;
            }
         }

         ActiveGenerator var26 = new ActiveGenerator(var4.getLocation(), var22, var23);
         var26.setOwner(var3.getUniqueId(), var3.getName());
         var26.setAutoSellUnlocked(var10);
         var26.setAutoSellEnabled(false);
         var26.setAutoSellExpirationMillis(var25);
         int var27 = this.pdcUtil.getCurrentFuel(var2);
         int var28 = this.pdcUtil.getMaxFuel(var2);
         var26.setCurrentFuel(var27);
         var26.setMaxFuel(var28);
         if (var24 != null) {
            for (Entry<Material, Integer> var16 : var24.entrySet()) {
               var26.setStored(var16.getKey(), var16.getValue());
            }
         }

         BlockState var30;
         if ((var30 = var4.getState()) instanceof TileState) {
            TileState var29 = (TileState)var30;
            this.pdcUtil.applyToTile(var29, var26);
         }

         this.generatorManager.registerGenerator(var26);
         var3.sendMessage(TextUtil.text("<green>⚡ <bold>Beacon Generator</bold> placed and activated!</green>"));
         if (sanitizedNotice) {
            var3.sendMessage(TextUtil.text("<yellow>⚠ This legacy generator was automatically updated to the new balanced rates &amp; voucher-only Auto-Sell rules.</yellow>"));
         }
         var3.playSound(var3.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 0.8F, 1.5F);
      }
   }

   @EventHandler(
      priority = EventPriority.HIGHEST
   )
   public void onPlayerInteract(PlayerInteractEvent var1) {
      if (var1.getAction() == Action.RIGHT_CLICK_BLOCK || var1.getAction() == Action.RIGHT_CLICK_AIR) {
         Player var2 = var1.getPlayer();
         ItemStack var3 = var2.getInventory().getItemInMainHand();
         boolean var4 = this.plugin.getConfig().getBoolean("protection.trust-enabled", true);
         if (this.pdcUtil.isAutoSellVoucher(var3)) {
            if (!this.plugin.getConfig().getBoolean("autosell.allow-redeemable", false)
               && !com.sitakogenpawners.gui.GeneratorGUI.hasAutoSellRankPermission(var2)) {
               var1.setCancelled(true);
               var2.playSound(var2.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 1.0F, 0.8F);
               var2.sendMessage(TextUtil.text("<red>✖ Generator Auto-Sell requires <gradient:#D20000:#FF4444><bold>SUPREME</bold></gradient><red> rank or higher!</red>"));
               return;
            }
            String var5 = this.pdcUtil.getVoucherScope(var3);
            long var6 = this.pdcUtil.getVoucherDurationMillis(var3);
            if ("GLOBAL".equalsIgnoreCase(var5)) {
               var1.setCancelled(true);
               this.generatorManager.setGlobalAutoSell(var2.getUniqueId(), var6);
               var3.subtract(1);
               var2.playSound(var2.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 1.0F, 1.2F);
               if (var6 <= 0L) {
                  var2.sendMessage(TextUtil.text("<gradient:#00f2fe:#4facfe><bold>⭐ PERMANENT GLOBAL AUTO-SELL UNLOCKED! ⭐</bold></gradient>"));
                  var2.sendMessage(TextUtil.text("<gray>All your placed generators will now automatically sell items!</gray>"));
               } else {
                  var2.sendMessage(TextUtil.text("<gradient:#00f2fe:#4facfe><bold>⭐ GLOBAL AUTO-SELL ACTIVATED! ⭐</bold></gradient>"));
                  var2.sendMessage(
                     TextUtil.text("<gray>Unlocked for all your generators for <yellow>" + ItemFactory.formatDuration(var6) + "</yellow>!</gray>")
                  );
               }

               return;
            }

            Block var8 = var1.getClickedBlock();
            if (var1.getAction() != Action.RIGHT_CLICK_BLOCK || var8 == null) {
               var2.sendMessage(TextUtil.text("<yellow>ℹ Right-click directly onto any placed Generator or Vacuum Chest to unlock Auto-Sell for it!</yellow>"));
               var1.setCancelled(true);
               return;
            }

            String var9 = this.pdcUtil.getVoucherTarget(var3);
            if (var8.getType() == Material.BEACON) {
               if ("CHEST".equalsIgnoreCase(var9)) {
                  var1.setCancelled(true);
                  var2.playSound(var2.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 1.0F, 0.8F);
                  var2.sendMessage(TextUtil.text("<red>✖ This voucher is specifically for Vacuum Storage Chests!</red>"));
                  return;
               }

               ActiveGenerator var10 = this.generatorManager.getGenerator(var8.getLocation());
               if (var10 != null) {
                  var1.setCancelled(true);
                  if (var4
                     && var10.getOwnerUuid() != null
                     && !var10.isTrusted(var2.getUniqueId())
                     && !var2.isOp()
                     && !var2.hasPermission("beacongenerators.admin")
                     && !var2.hasPermission("zenithgenerators.admin")) {
                     var2.playSound(var2.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 1.0F, 0.8F);
                     var2.sendMessage(TextUtil.text("<red>✖ You can only apply Auto-Sell vouchers to generators you own or are trusted on!</red>"));
                     return;
                  }

                  if (var10.isAutoSellUnlocked() && var10.getAutoSellExpirationMillis() == 0L) {
                     var2.sendMessage(TextUtil.text("<yellow>This generator already has permanent Auto-Sell unlocked!</yellow>"));
                     var2.playSound(var2.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 1.0F, 0.8F);
                     return;
                  }

                  var10.setAutoSellUnlocked(true);
                  if (var6 > 0L) {
                     var10.setAutoSellExpirationMillis(System.currentTimeMillis() + var6);
                  } else {
                     var10.setAutoSellExpirationMillis(0L);
                  }

                  BlockState var12;
                  if ((var12 = var8.getState()) instanceof TileState) {
                     TileState var11 = (TileState)var12;
                     this.pdcUtil.applyToTile(var11, var10);
                  }

                  this.hologramManager.spawnOrUpdate(var10);
                  var3.subtract(1);
                  var2.playSound(var2.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1.0F, 1.8F);
                  if (var6 <= 0L) {
                     var2.sendMessage(
                        TextUtil.text("<gradient:#00ff88:#00aa44><bold>⚡ PERMANENT AUTO-SELL UNLOCKED</bold></gradient> <gray>for this generator!</gray>")
                     );
                  } else {
                     var2.sendMessage(
                        TextUtil.text(
                           "<gradient:#00ff88:#00aa44><bold>⚡ AUTO-SELL UNLOCKED</bold></gradient> <gray>for this generator for <yellow>"
                              + ItemFactory.formatDuration(var6)
                              + "</yellow>!</gray>"
                        )
                     );
                  }

                  return;
               }
            } else if (var8.getType() == Material.CHEST) {
               if ("GENERATOR".equalsIgnoreCase(var9)) {
                  var1.setCancelled(true);
                  var2.playSound(var2.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 1.0F, 0.8F);
                  var2.sendMessage(TextUtil.text("<red>✖ This voucher is specifically for Generators!</red>"));
                  return;
               }

               ChestManager var33 = this.getChestMgr();
               ActiveChest var36 = var33 != null ? var33.getChest(var8.getLocation()) : null;
               if (var36 != null) {
                  var1.setCancelled(true);
                  if (var4
                     && var36.getOwnerUuid() != null
                     && !var36.isTrusted(var2.getUniqueId())
                     && !var2.isOp()
                     && !var2.hasPermission("beacongenerators.admin")
                     && !var2.hasPermission("zenithgenerators.admin")) {
                     var2.playSound(var2.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 1.0F, 0.8F);
                     var2.sendMessage(TextUtil.text("<red>✖ You can only apply Auto-Sell vouchers to chests you own or are trusted on!</red>"));
                     return;
                  }

                  if (var36.getAutoSellMode() == ActiveChest.ChestAutoSellMode.NONE) {
                     var2.playSound(var2.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 1.0F, 0.8F);
                     var2.sendMessage(
                        TextUtil.text("<red>✖ This vacuum chest is configured for storage only. Auto-sell cannot be unlocked on this unit.</red>")
                     );
                     return;
                  }

                  if (var36.getAutoSellMode() == ActiveChest.ChestAutoSellMode.BUYABLE) {
                     var2.playSound(var2.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 1.0F, 0.8F);
                     var2.sendMessage(TextUtil.text("<red>✖ This chest only allows purchasing Auto-Sell via Vault coins in its GUI!</red>"));
                     return;
                  }

                  if (var36.isAutoSellUnlocked() && var36.getAutoSellExpirationMillis() == 0L) {
                     var2.sendMessage(TextUtil.text("<yellow>This chest already has permanent Auto-Sell unlocked!</yellow>"));
                     var2.playSound(var2.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 1.0F, 0.8F);
                     return;
                  }

                  var36.setAutoSellUnlocked(true);
                  var36.setAutoSellEnabled(true);
                  if (var6 > 0L) {
                     var36.setAutoSellExpirationMillis(System.currentTimeMillis() + var6);
                  } else {
                     var36.setAutoSellExpirationMillis(0L);
                  }

                  BlockState var40;
                  if ((var40 = var8.getState()) instanceof TileState) {
                     TileState var39 = (TileState)var40;
                     this.pdcUtil
                        .applyChestToTile(
                           var39,
                           var36.getName(),
                           var36.getMaxCapacity(),
                           var36.getMaxConnectedBeacons(),
                           var36.getAutoSellMode(),
                           true,
                           var36.getAutoSellBuyCost()
                        );
                  }

                  this.hologramManager.spawnOrUpdateChest(var36);
                  var3.subtract(1);
                  var2.playSound(var2.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1.0F, 1.8F);
                  if (var6 <= 0L) {
                     var2.sendMessage(
                        TextUtil.text("<gradient:#00ff88:#00aa44><bold>⚡ PERMANENT AUTO-SELL UNLOCKED</bold></gradient> <gray>for this vacuum chest!</gray>")
                     );
                  } else {
                     var2.sendMessage(
                        TextUtil.text(
                           "<gradient:#00ff88:#00aa44><bold>⚡ AUTO-SELL UNLOCKED</bold></gradient> <gray>for this vacuum chest for <yellow>"
                              + ItemFactory.formatDuration(var6)
                              + "</yellow>!</gray>"
                        )
                     );
                  }

                  return;
               }
            }
         }

         if (this.pdcUtil.isFuelItem(var3)) {
            Block var18 = var1.getClickedBlock();
            if (var1.getAction() != Action.RIGHT_CLICK_BLOCK || var18 == null || var18.getType() != Material.BEACON) {
               var2.sendMessage(TextUtil.text("<yellow>ℹ Right-click directly onto any placed Generator to recharge its energy core!</yellow>"));
               var1.setCancelled(true);
               return;
            }

            ActiveGenerator var20 = this.generatorManager.getGenerator(var18.getLocation());
            if (var20 != null) {
               var1.setCancelled(true);
               if (var4
                  && var20.getOwnerUuid() != null
                  && !var20.isTrusted(var2.getUniqueId())
                  && !var2.isOp()
                  && !var2.hasPermission("beacongenerators.admin")
                  && !var2.hasPermission("zenithgenerators.admin")) {
                  var2.playSound(var2.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 1.0F, 0.8F);
                  var2.sendMessage(TextUtil.text("<red>✖ You can only refuel generators you own or are trusted on!</red>"));
                  return;
               }

               if (var20.getCurrentFuel() >= var20.getMaxFuel()) {
                  var2.playSound(var2.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 1.0F, 0.8F);
                  var2.sendMessage(TextUtil.text("<yellow>Generator fuel tank is already completely full!</yellow>"));
                  return;
               }

               int var24 = this.pdcUtil.getFuelUnits(var3);
               int var29 = var20.getMaxFuel() - var20.getCurrentFuel();
               int var32 = Math.min(var24, var29);
               int var35 = var20.addFuel(var32);
               int var37 = var24 - var32;
               BlockState var13;
               if ((var13 = var18.getState()) instanceof TileState) {
                  TileState var38 = (TileState)var13;
                  this.pdcUtil.applyToTile(var38, var20);
               }

               this.hologramManager.spawnOrUpdate(var20);
               if (var37 <= 0) {
                  var3.subtract(1);
               } else if (var3.getAmount() == 1) {
                  this.itemFactory.updateFuelCell(var3, var37);
               } else {
                  var3.subtract(1);
                  ItemStack var14 = this.itemFactory.createFuelCell(var3.getType(), var37);
                  HashMap<Integer, ItemStack> var15 = var2.getInventory().addItem(new ItemStack[]{var14});
                  if (!var15.isEmpty()) {
                     for (ItemStack var16 : var15.values()) {
                        var2.getWorld().dropItemNaturally(var2.getLocation(), var16);
                     }
                  }
               }

               var2.playSound(var2.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1.0F, 1.5F);
               var18.getWorld().spawnParticle(Particle.FIREWORKS_SPARK, var18.getLocation().clone().add(0.5, 1.2, 0.5), 15, 0.2, 0.2, 0.2, 0.05);
               var2.sendMessage(
                  TextUtil.text(
                     "<green>⚡ Recharged <yellow><bold>+"
                        + var35
                        + "</bold></yellow> energy! (<gold>"
                        + var20.getCurrentFuel()
                        + "/"
                        + var20.getMaxFuel()
                        + "</gold>)</green>"
                  )
               );
               if (var37 > 0) {
                  var2.sendMessage(TextUtil.text("<gray>Remaining fuel in battery: <yellow><bold>" + var37 + " units</bold></yellow>.</gray>"));
               }

               return;
            }
         }

         if (var1.getAction() == Action.RIGHT_CLICK_BLOCK) {
            Block var19 = var1.getClickedBlock();
            if (var19 != null) {
               ChestManager var21 = this.getChestMgr();
               if (this.generatorManager.isLinking(var2)) {
                  if (var2.isSneaking()) {
                     this.generatorManager.cancelLinking(var2);
                     var2.playSound(var2.getLocation(), Sound.UI_BUTTON_CLICK, 0.8F, 0.8F);
                     var2.sendMessage(TextUtil.text("<yellow>Direct linking mode cancelled.</yellow>"));
                     return;
                  }

                  UUID var7 = this.generatorManager.getChestLinkingTarget(var2);
                  if (var7 != null && var19.getType() == Material.BEACON) {
                     ActiveGenerator var25 = this.generatorManager.getGenerator(var19.getLocation());
                     if (var25 != null) {
                        var1.setCancelled(true);
                        if (var4
                           && var25.getOwnerUuid() != null
                           && !var25.isTrusted(var2.getUniqueId())
                           && !var2.isOp()
                           && !var2.hasPermission("beacongenerators.admin")
                           && !var2.hasPermission("zenithgenerators.admin")) {
                           var2.playSound(var2.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 1.0F, 0.8F);
                           var2.sendMessage(TextUtil.text("<red>✖ You are not authorized to link this beacon generator!</red>"));
                           return;
                        }

                        if (var21 != null) {
                           ActiveChest var31 = var21.getChestById(var7);
                           if (var31 == null) {
                              var2.playSound(var2.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 1.0F, 0.8F);
                              var2.sendMessage(TextUtil.text("<red>✖ The selected vacuum chest no longer exists.</red>"));
                              this.generatorManager.cancelLinking(var2);
                              return;
                           }

                           if (var21.linkBeaconToChest(var25, var31)) {
                              var2.playSound(var2.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1.0F, 1.5F);
                              var2.sendMessage(
                                 TextUtil.text("<green>✔ Successfully linked beacon to vacuum storage chest! Drops will route into the chest.</green>")
                              );
                              this.generatorManager.cancelLinking(var2);
                           } else {
                              var2.playSound(var2.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 1.0F, 0.8F);
                              var2.sendMessage(
                                 TextUtil.text(
                                    "<red>✖ Cannot link: Vacuum chest reached maximum limit of <yellow>"
                                       + var31.getMaxConnectedBeacons()
                                       + "</yellow> beacons!</red>"
                                 )
                              );
                           }
                        }

                        return;
                     }
                  }

                  Location var26 = this.generatorManager.getBeaconLinkingTarget(var2);
                  if (var26 != null && var21 != null) {
                     ActiveChest var30 = var21.getChest(var19.getLocation());
                     if (var30 != null) {
                        var1.setCancelled(true);
                        if (var4
                           && var30.getOwnerUuid() != null
                           && !var30.isTrusted(var2.getUniqueId())
                           && !var2.isOp()
                           && !var2.hasPermission("beacongenerators.admin")
                           && !var2.hasPermission("zenithgenerators.admin")) {
                           var2.playSound(var2.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 1.0F, 0.8F);
                           var2.sendMessage(TextUtil.text("<red>✖ You are not authorized to link to this vacuum chest!</red>"));
                           return;
                        }

                        ActiveGenerator var34 = this.generatorManager.getGenerator(var26);
                        if (var34 == null) {
                           var2.playSound(var2.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 1.0F, 0.8F);
                           var2.sendMessage(TextUtil.text("<red>✖ The beacon generator no longer exists.</red>"));
                           this.generatorManager.cancelLinking(var2);
                           return;
                        }

                        if (var21.linkBeaconToChest(var34, var30)) {
                           var2.playSound(var2.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1.0F, 1.5F);
                           var2.sendMessage(
                              TextUtil.text("<green>✔ Successfully linked beacon to vacuum storage chest! Drops will route into the chest.</green>")
                           );
                           this.generatorManager.cancelLinking(var2);
                        } else {
                           var2.playSound(var2.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 1.0F, 0.8F);
                           var2.sendMessage(
                              TextUtil.text(
                                 "<red>✖ Cannot link: Vacuum chest reached maximum limit of <yellow>"
                                    + var30.getMaxConnectedBeacons()
                                    + "</yellow> beacons!</red>"
                              )
                           );
                        }

                        return;
                     }
                  }
               }

               if (var21 != null) {
                  ActiveChest var22 = var21.getChest(var19.getLocation());
                  if (var22 != null) {
                     var1.setCancelled(true);
                     if (var4
                        && var22.getOwnerUuid() != null
                        && !var22.isTrusted(var2.getUniqueId())
                        && !var2.isOp()
                        && !var2.hasPermission("beacongenerators.admin")
                        && !var2.hasPermission("zenithgenerators.admin")) {
                        var2.playSound(var2.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 1.0F, 0.8F);
                        var2.sendMessage(
                           TextUtil.text(
                              "<red>✖ You are not authorized to access "
                                 + (var22.getOwnerName() != null ? var22.getOwnerName() + "'s" : "this")
                                 + " vacuum chest!</red>"
                           )
                        );
                        return;
                     }

                     BeaconChestGUI var28 = new BeaconChestGUI(
                        var22, var21, this.hologramManager, this.vaultHook, this.priceManager, this.generatorManager, this.plugin
                     );
                     var2.openInventory(var28.getInventory());
                     var2.playSound(var19.getLocation(), Sound.BLOCK_CHEST_OPEN, 0.8F, 1.2F);
                     return;
                  }
               }

               if (var19.getType() == Material.BEACON) {
                  ActiveGenerator var23 = this.generatorManager.getGenerator(var19.getLocation());
                  if (var23 == null) {
                     return;
                  }

                  var1.setCancelled(true);
                  if (var4
                     && var23.getOwnerUuid() != null
                     && !var23.isTrusted(var2.getUniqueId())
                     && !var2.isOp()
                     && !var2.hasPermission("beacongenerators.admin")
                     && !var2.hasPermission("zenithgenerators.admin")) {
                     var2.playSound(var2.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 1.0F, 0.8F);
                     var2.sendMessage(
                        TextUtil.text(
                           "<red>✖ You are not authorized to access "
                              + (var23.getOwnerName() != null ? var23.getOwnerName() + "'s" : "this")
                              + " beacon generator!</red>"
                        )
                     );
                     return;
                  }

                  GeneratorGUI var27 = new GeneratorGUI(var23, this.hologramManager, this.vaultHook, this.priceManager, this.generatorManager, this.plugin);
                  var2.openInventory(var27.getInventory());
                  var2.playSound(var19.getLocation(), Sound.BLOCK_CHEST_OPEN, 0.8F, 1.2F);
               }
            }
         }
      }
   }

   @EventHandler(
      priority = EventPriority.HIGHEST,
      ignoreCancelled = true
   )
   public void onBlockDamage(BlockDamageEvent var1) {
      if (this.plugin.getConfig().getBoolean("mining.instant", true)) {
         Block var2 = var1.getBlock();
         Location var3 = var2.getLocation();
         if (var2.getType() == Material.BEACON && this.generatorManager.getGenerator(var3) != null) {
            var1.setInstaBreak(true);
         } else {
            ChestManager var4 = this.getChestMgr();
            if (var4 != null && var4.getChest(var3) != null) {
               var1.setInstaBreak(true);
            }
         }
      }
   }

   @EventHandler(
      priority = EventPriority.HIGHEST,
      ignoreCancelled = true
   )
   public void onBlockBreak(BlockBreakEvent var1) {
      Block var2 = var1.getBlock();
      Location var3 = var2.getLocation();
      Player var4 = var1.getPlayer();
      Location var5 = var3.clone().add(0.5, 0.5, 0.5);
      ChestManager var6 = this.getChestMgr();
      if (var6 != null) {
         ActiveChest var7 = var6.getChest(var3);
         if (var7 != null) {
            boolean var17 = this.plugin.getConfig().getBoolean("protection.trust-enabled", true);
            if (var17
               && var7.getOwnerUuid() != null
               && !var7.isTrusted(var4.getUniqueId())
               && !var4.isOp()
               && !var4.hasPermission("beacongenerators.admin")
               && !var4.hasPermission("zenithgenerators.admin")) {
               var1.setCancelled(true);
               var4.playSound(var4.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 1.0F, 0.8F);
               var4.sendMessage(TextUtil.text("<red>✖ You do not have permission to break this vacuum chest!</red>"));
               return;
            }

            var1.setDropItems(false);

            for (Entry var19 : var7.getStoredByRecipe().entrySet()) {
               GeneratorRecipe var25 = (GeneratorRecipe)var19.getKey();
               int var27 = (Integer)var19.getValue();
               int var28 = var25.getMaterial().getMaxStackSize();

               while (var27 > 0) {
                  int var29 = Math.min(var27, var28);
                  ItemStack var15 = var25.createDropItemStack(var29);
                  var2.getWorld().dropItemNaturally(var5, var15);
                  var27 -= var29;
               }
            }

            ItemStack var20 = this.itemFactory
               .createCustomChest(var7.getName(), var7.getMaxCapacity(), var7.getMaxConnectedBeacons(), var7.isAutoSellEnabled());
            boolean var23 = this.plugin.getConfig().getBoolean("mining.direct-delivery", true);
            if (var23) {
               HashMap<Integer, ItemStack> var26 = var4.getInventory().addItem(new ItemStack[]{var20});
               if (!var26.isEmpty()) {
                  var2.getWorld().dropItemNaturally(var5, var20);
               } else {
                  var4.sendMessage(TextUtil.text("<green>⚡ Vacuum Storage Chest retrieved directly into your inventory!</green>"));
                  var4.playSound(var4.getLocation(), Sound.ENTITY_ITEM_PICKUP, 0.9F, 1.2F);
               }
            } else {
               var2.getWorld().dropItemNaturally(var5, var20);
            }

            var6.unregisterChest(var3);
            return;
         }
      }

      if (var2.getType() == Material.BEACON) {
         ActiveGenerator var16 = this.generatorManager.getGenerator(var3);
         if (var16 == null) {
            return;
         }

         boolean var8 = this.plugin.getConfig().getBoolean("protection.trust-enabled", true);
         if (var8
            && var16.getOwnerUuid() != null
            && !var16.isTrusted(var4.getUniqueId())
            && !var4.isOp()
            && !var4.hasPermission("beacongenerators.admin")
            && !var4.hasPermission("zenithgenerators.admin")) {
            var1.setCancelled(true);
            var4.playSound(var4.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 1.0F, 0.8F);
            var4.sendMessage(TextUtil.text("<red>✖ You do not have permission to break this beacon generator!</red>"));
            return;
         }

         var1.setDropItems(false);
         if (var16.hasLinkedChest() && var6 != null) {
            var6.unlinkBeacon(var16);
         }

         for (GeneratorRecipe var9 : var16.getRecipes()) {
            int var11 = var16.getStoredAmount(var9);
            int var12 = var9.getMaterial().getMaxStackSize();

            while (var11 > 0) {
               int var13 = Math.min(var11, var12);
               ItemStack var14 = var9.createDropItemStack(var13);
               var2.getWorld().dropItemNaturally(var5, var14);
               var11 -= var13;
            }
         }

         ItemStack var18 = this.itemFactory
            .createBeacon(
               var16.getMaxCapacity(),
               var16.getRecipes(),
               var16.isAutoSellUnlocked(),
               var16.getAutoSellExpirationMillis(),
               var16.getCurrentFuel(),
               var16.getMaxFuel()
            );
         boolean var21 = this.plugin.getConfig().getBoolean("mining.direct-delivery", true);
         if (var21) {
            HashMap<Integer, ItemStack> var24 = var4.getInventory().addItem(new ItemStack[]{var18});
            if (!var24.isEmpty()) {
               var2.getWorld().dropItemNaturally(var5, var18);
               var4.sendMessage(TextUtil.text("<yellow>Your inventory was full! Beacon dropped at your feet.</yellow>"));
            } else {
               var4.sendMessage(TextUtil.text("<green>⚡ Beacon Generator retrieved directly into your inventory!</green>"));
               var4.playSound(var4.getLocation(), Sound.ENTITY_ITEM_PICKUP, 0.9F, 1.2F);
            }
         } else {
            var2.getWorld().dropItemNaturally(var5, var18);
         }

         this.generatorManager.unregisterGenerator(var3);
      }
   }

   @EventHandler(
      priority = EventPriority.HIGHEST
   )
   public void onInventoryClick(InventoryClickEvent var1) {
      InventoryHolder var3;
      if ((var3 = var1.getInventory().getHolder()) instanceof GeneratorGUI) {
         GeneratorGUI var2 = (GeneratorGUI)var3;
         var1.setCancelled(true);
         HumanEntity var5;
         if (var1.getClick() != ClickType.NUMBER_KEY
            && var1.getClick() != ClickType.SWAP_OFFHAND
            && var1.getClick() != ClickType.DOUBLE_CLICK
            && var1.getClickedInventory() == var1.getInventory()
            && (var5 = var1.getWhoClicked()) instanceof Player) {
            Player var4 = (Player)var5;
            var2.handleClick(var4, var1.getSlot(), var1.getClick());
         }
      } else {
         InventoryHolder var9;
         if ((var9 = var1.getInventory().getHolder()) instanceof BeaconChestGUI) {
            BeaconChestGUI var8 = (BeaconChestGUI)var9;
            var1.setCancelled(true);
            if (var1.getClick() == ClickType.NUMBER_KEY || var1.getClick() == ClickType.SWAP_OFFHAND || var1.getClick() == ClickType.DOUBLE_CLICK) {
               return;
            }

            HumanEntity var7;
            if (var1.getClickedInventory() == var1.getInventory() && (var7 = var1.getWhoClicked()) instanceof Player) {
               Player var6 = (Player)var7;
               var8.handleClick(var6, var1.getSlot(), var1.getClick());
            }
         }
      }
   }

   @EventHandler(
      priority = EventPriority.HIGHEST
   )
   public void onInventoryDrag(InventoryDragEvent var1) {
      if (var1.getInventory().getHolder() instanceof GeneratorGUI || var1.getInventory().getHolder() instanceof BeaconChestGUI) {
         var1.setCancelled(true);
      }
   }

   @EventHandler(
      priority = EventPriority.HIGHEST,
      ignoreCancelled = true
   )
   public void onEntityExplode(EntityExplodeEvent var1) {
      ChestManager var2 = this.getChestMgr();
      var1.blockList().removeIf(var2x -> {
         Location var3 = var2x.getLocation();
         return this.generatorManager.getGenerator(var3) != null ? true : var2 != null && var2.getChest(var3) != null;
      });
   }

   @EventHandler(
      priority = EventPriority.HIGHEST,
      ignoreCancelled = true
   )
   public void onBlockExplode(BlockExplodeEvent var1) {
      ChestManager var2 = this.getChestMgr();
      var1.blockList().removeIf(var2x -> {
         Location var3 = var2x.getLocation();
         return this.generatorManager.getGenerator(var3) != null ? true : var2 != null && var2.getChest(var3) != null;
      });
   }

   @EventHandler(
      priority = EventPriority.HIGHEST,
      ignoreCancelled = true
   )
   public void onPistonExtend(BlockPistonExtendEvent var1) {
      ChestManager var2 = this.getChestMgr();

      for (Block var3 : var1.getBlocks()) {
         Location var5 = var3.getLocation();
         if (this.generatorManager.getGenerator(var5) != null || var2 != null && var2.getChest(var5) != null) {
            var1.setCancelled(true);
            return;
         }
      }
   }

   @EventHandler(
      priority = EventPriority.HIGHEST,
      ignoreCancelled = true
   )
   public void onPistonRetract(BlockPistonRetractEvent var1) {
      ChestManager var2 = this.getChestMgr();

      for (Block var3 : var1.getBlocks()) {
         Location var5 = var3.getLocation();
         if (this.generatorManager.getGenerator(var5) != null || var2 != null && var2.getChest(var5) != null) {
            var1.setCancelled(true);
            return;
         }
      }
   }
}
