package com.sitakogenpawners.gui;

import com.sitakogenpawners.SitakoGenPawnersPlugin;
import com.sitakogenpawners.display.HologramManager;
import com.sitakogenpawners.integration.VaultHook;
import com.sitakogenpawners.manager.ChestManager;
import com.sitakogenpawners.manager.GeneratorManager;
import com.sitakogenpawners.manager.PriceManager;
import com.sitakogenpawners.model.ActiveChest;
import com.sitakogenpawners.model.ActiveGenerator;
import com.sitakogenpawners.model.GeneratorRecipe;
import com.sitakogenpawners.util.ItemFactory;
import com.sitakogenpawners.util.TextUtil;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.block.BlockState;
import org.bukkit.block.TileState;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.Plugin;

public class BeaconChestGUI implements InventoryHolder {
   private final ActiveChest chest;
   private final ChestManager chestManager;
   private final HologramManager hologramManager;
   private final VaultHook vaultHook;
   private final PriceManager priceManager;
   private final GeneratorManager generatorManager;
   private final Plugin plugin;
   private final Inventory inventory;
   private final Map<Integer, GeneratorRecipe> slotRecipeMap = new HashMap<>();

   public BeaconChestGUI(ActiveChest var1, ChestManager var2, HologramManager var3, VaultHook var4, PriceManager var5, GeneratorManager var6, Plugin var7) {
      this.chest = var1;
      this.chestManager = var2;
      this.hologramManager = var3;
      this.vaultHook = var4;
      this.priceManager = var5;
      this.generatorManager = var6;
      this.plugin = var7;
      this.inventory = Bukkit.createInventory(
         this, 54, TextUtil.text("<dark_gray>⚡ <gradient:#00f2fe:#4facfe><bold>VACUUM STORAGE VAULT</bold></gradient></dark_gray>")
      );
      this.refresh();
   }

   public Inventory getInventory() {
      return this.inventory;
   }

   public ActiveChest getChest() {
      return this.chest;
   }

   public void refresh() {
      this.inventory.clear();
      this.slotRecipeMap.clear();
      ItemStack var1 = this.createPane(Material.BLACK_STAINED_GLASS_PANE, "<dark_gray> </dark_gray>");
      ItemStack var2 = this.createPane(Material.CYAN_STAINED_GLASS_PANE, "<dark_gray> </dark_gray>");
      ItemStack var3 = this.createPane(Material.GRAY_STAINED_GLASS_PANE, "<dark_gray> </dark_gray>");

      for (int var4 = 0; var4 < 54; var4++) {
         this.inventory.setItem(var4, var1);
      }

      this.inventory.setItem(0, var2);
      this.inventory.setItem(1, var2);
      this.inventory.setItem(3, var2);
      this.inventory.setItem(5, var2);
      this.inventory.setItem(7, var2);
      this.inventory.setItem(8, var2);
      this.inventory.setItem(2, this.createConnectedGeneratorsItem());
      this.inventory.setItem(4, this.createStorageCoreItem());
      this.inventory.setItem(6, this.createAutoSellToggleItem());
      int[] var13 = new int[]{9, 17, 18, 26, 27, 35, 36, 44};

      for (int var5 : var13) {
         this.inventory.setItem(var5, var3);
      }

      int[] var14 = new int[]{10, 11, 12, 13, 14, 15, 16, 19, 20, 21, 22, 23, 24, 25, 28, 29, 30, 31, 32, 33, 34, 37, 38, 39, 40, 41, 42, 43};
      Map var15 = this.chest.getStoredByRecipe();
      ArrayList var16 = new ArrayList(var15.keySet());
      if (this.generatorManager != null) {
         for (Location var17 : this.chest.getConnectedBeacons()) {
            ActiveGenerator var10 = this.generatorManager.getGenerator(var17);
            if (var10 != null) {
               for (GeneratorRecipe var11 : var10.getRecipes()) {
                  if (!var16.contains(var11)) {
                     var16.add(var11);
                  }
               }
            }
         }
      }

      if (var16.isEmpty()) {
         ItemStack var18 = new ItemStack(Material.HOPPER);
         ItemMeta var20 = var18.getItemMeta();
         if (var20 != null) {
            var20.displayName(TextUtil.text("<gradient:#00f2fe:#4facfe><bold>⚡ Vacuum Chamber Idle ⚡</bold></gradient>"));
            var20.lore(
               List.of(
                  TextUtil.text("<gray>No generators linked or stored loot yet.</gray>"),
                  TextUtil.text("<dark_gray>------------------------</dark_gray>"),
                  TextUtil.text("<yellow>Click <white>'⚡ Link to Generator'</white> below,</yellow>"),
                  TextUtil.text("<yellow>then right-click any Generator in the world!</yellow>"),
                  TextUtil.text("<dark_gray>------------------------</dark_gray>"),
                  TextUtil.text("<green>Drops from linked generators pipe directly here!</green>")
               )
            );
            var18.setItemMeta(var20);
         }

         this.inventory.setItem(22, var18);
      } else {
         for (int var19 = 0; var19 < var14.length && var19 < var16.size(); var19++) {
            int var21 = var14[var19];
            GeneratorRecipe var22 = (GeneratorRecipe)var16.get(var19);
            int var23 = this.chest.getStoredAmount(var22);
            ItemStack var24 = this.createStoredDisplayItem(var22, var23);
            this.inventory.setItem(var21, var24);
            this.slotRecipeMap.put(var21, var22);
         }
      }

      this.inventory.setItem(45, this.createCloseButton());
      this.inventory.setItem(46, var1);
      this.inventory.setItem(47, this.createCollectAllItem());
      this.inventory.setItem(48, var1);
      this.inventory.setItem(49, this.createLinkButton());
      this.inventory.setItem(50, var1);
      this.inventory.setItem(51, this.createSellAllItem());
      this.inventory.setItem(52, var1);
      this.inventory.setItem(53, this.createChestInfoItem());
   }

   private ItemStack createStorageCoreItem() {
      ItemStack var1 = new ItemStack(Material.CHEST);
      ItemMeta var2 = var1.getItemMeta();
      if (var2 != null) {
         var2.displayName(TextUtil.text("<gradient:#00f2fe:#4facfe><bold>✦ CHEST STORAGE CORE ✦</bold></gradient>"));
         int var3 = this.chest.getTotalStored();
         int var4 = this.chest.getMaxCapacity();
         int var5 = var4 > 0 ? (int)Math.round((double)var3 * 100.0 / (double)var4) : 0;
         String var6 = this.renderProgressBar(var3, var4, 12);
         ArrayList var7 = new ArrayList();
         var7.add(
            TextUtil.text(
               "<gray>Current Load: <aqua><bold>" + var3 + "</bold></aqua><gray>/</gray><dark_aqua><bold>" + var4 + "</bold></dark_aqua> items</gray>"
            )
         );
         var7.add(TextUtil.text("<gray>Progress: [" + var6 + "] <white><bold>" + var5 + "%</bold></white></gray>"));
         var7.add(TextUtil.text("<dark_gray>------------------------</dark_gray>"));
         var7.add(TextUtil.text("<gray>Free Slots: <green><bold>" + Math.max(0, var4 - var3) + "</bold></green> items</gray>"));
         var2.lore(var7);
         var1.setItemMeta(var2);
      }

      return var1;
   }

   private ItemStack createConnectedGeneratorsItem() {
      ItemStack var1 = new ItemStack(Material.BEACON);
      ItemMeta var2 = var1.getItemMeta();
      if (var2 != null) {
         var2.displayName(TextUtil.text("<gradient:#00f2fe:#4facfe><bold>✦ CONNECTED GENERATORS ✦</bold></gradient>"));
         int var3 = this.chest.getConnectedBeacons().size();
         int var4 = this.chest.getMaxConnectedBeacons();
         ArrayList var5 = new ArrayList();
         var5.add(
            TextUtil.text("<gray>Linked Generators: <yellow><bold>" + var3 + "</bold></yellow><gray>/</gray><gold><bold>" + var4 + "</bold></gold></gray>")
         );
         var5.add(TextUtil.text("<dark_gray>------------------------</dark_gray>"));
         if (var3 == 0) {
            var5.add(TextUtil.text("<yellow>No generators connected yet.</yellow>"));
            var5.add(TextUtil.text("<gray>Click <aqua>'⚡ Link to Generator'</aqua> below,</gray>"));
            var5.add(TextUtil.text("<gray>then right-click any Generator in the world!</gray>"));
         } else {
            int var6 = 0;

            for (Location var7 : this.chest.getConnectedBeacons()) {
               if (var6 < 5) {
                  String var9 = var7.getBlockX() + ", " + var7.getBlockY() + ", " + var7.getBlockZ();
                  var5.add(TextUtil.text(" <gray>• Generator at <yellow>" + var9 + "</yellow></gray>"));
                  var6++;
               }
            }

            if (var3 > 5) {
               var5.add(TextUtil.text(" <dark_gray>... and " + (var3 - 5) + " more generators</dark_gray>"));
            }
         }

         var2.lore(var5);
         var1.setItemMeta(var2);
      }

      return var1;
   }

   private ItemStack createAutoSellToggleItem() {
      boolean var1 = this.plugin.getConfig().getBoolean("autosell.enabled", true);
      if (!var1) {
         ItemStack var9 = new ItemStack(Material.REDSTONE_BLOCK);
         ItemMeta var11 = var9.getItemMeta();
         if (var11 != null) {
            var11.displayName(TextUtil.text("<gradient:#ff5555:#aa0000><bold>✦ AUTO-SELL DISABLED ✦</bold></gradient>"));
            var11.lore(List.of(TextUtil.text("<gray>Auto-sell is disabled server-wide</gray>"), TextUtil.text("<gray>by the server administrator.</gray>")));
            var9.setItemMeta(var11);
         }

         return var9;
      } else {
         ActiveChest.ChestAutoSellMode var2 = this.chest.getAutoSellMode();
         if (var2 == ActiveChest.ChestAutoSellMode.NONE) {
            ItemStack var10 = new ItemStack(Material.BARRIER);
            ItemMeta var13 = var10.getItemMeta();
            if (var13 != null) {
               var13.displayName(TextUtil.text("<gradient:#ff5555:#aa0000><bold>✦ AUTO-SELL NOT AVAILABLE ✦</bold></gradient>"));
               var13.lore(
                  List.of(
                     TextUtil.text("<gray>This vacuum chest is configured as</gray>"),
                     TextUtil.text("<red><bold>Storage Only</bold></red><gray>. Auto-sell cannot be unlocked.</gray>")
                  )
               );
               var10.setItemMeta(var13);
            }

            return var10;
         } else {
            boolean var3 = this.chest.isAutoSellUnlocked();
            if (var3) {
               boolean var12 = this.chest.isAutoSellEnabled();
               ItemStack var5 = new ItemStack(var12 ? Material.GOLD_BLOCK : Material.REDSTONE_BLOCK);
               ItemMeta var14 = var5.getItemMeta();
               if (var14 != null) {
                  if (var12) {
                     var14.displayName(TextUtil.text("<gradient:#00ff87:#60efff><bold>⚡ AUTO-SELL: ACTIVE ⚡</bold></gradient>"));
                     ArrayList var15 = new ArrayList();
                     var15.add(TextUtil.text("<gray>Chest Auto-Sell is currently <green><bold>ENABLED</bold></green>.</gray>"));
                     var15.add(TextUtil.text("<gray>Piped drops convert directly into Vault cash.</gray>"));
                     if (this.chest.getAutoSellExpirationMillis() > 0L) {
                        var15.add(
                           TextUtil.text(
                              "<aqua>⏳ Time Remaining: <yellow><bold>"
                                 + ItemFactory.formatRemainingTime(this.chest.getAutoSellExpirationMillis())
                                 + "</bold></yellow></aqua>"
                           )
                        );
                     } else {
                        var15.add(TextUtil.text("<green>✦ Duration: <white><bold>Permanent</bold></white></green>"));
                     }

                     var15.add(TextUtil.text("<dark_gray>------------------------</dark_gray>"));
                     var15.add(TextUtil.text("<yellow>▶ Click to PAUSE Auto-Sell</yellow>"));
                     var15.add(TextUtil.text("<gray>(Loot will store inside chest)</gray>"));
                     var14.lore(var15);
                     var14.addEnchant(Enchantment.DURABILITY, 1, true);
                     var14.addItemFlags(new ItemFlag[]{ItemFlag.HIDE_ENCHANTS});
                  } else {
                     var14.displayName(TextUtil.text("<gradient:#ff5555:#aa0000><bold>⚡ AUTO-SELL: PAUSED ⚡</bold></gradient>"));
                     ArrayList var16 = new ArrayList();
                     var16.add(TextUtil.text("<gray>Chest Auto-Sell is currently <red><bold>OFF</bold></red>.</gray>"));
                     var16.add(TextUtil.text("<gray>All piped drops accumulate in storage.</gray>"));
                     if (this.chest.getAutoSellExpirationMillis() > 0L) {
                        var16.add(
                           TextUtil.text(
                              "<aqua>⏳ Time Remaining: <yellow><bold>"
                                 + ItemFactory.formatRemainingTime(this.chest.getAutoSellExpirationMillis())
                                 + "</bold></yellow></aqua>"
                           )
                        );
                     } else {
                        var16.add(TextUtil.text("<green>✦ Duration: <white><bold>Permanent</bold></white></green>"));
                     }

                     var16.add(TextUtil.text("<dark_gray>------------------------</dark_gray>"));
                     var16.add(TextUtil.text("<green>▶ Click to ACTIVATE Auto-Sell</green>"));
                     var14.lore(var16);
                  }

                  var5.setItemMeta(var14);
               }

               return var5;
            } else {
               double var4 = this.chest.getAutoSellBuyCost() > 0.0
                  ? this.chest.getAutoSellBuyCost()
                  : this.plugin.getConfig().getDouble("autosell.chest-buy-cost", this.plugin.getConfig().getDouble("autosell.buy-cost", 5000.0));
               ItemStack var6 = new ItemStack(Material.RAW_GOLD_BLOCK);
               ItemMeta var7 = var6.getItemMeta();
               if (var7 != null) {
                  var7.displayName(TextUtil.text("<gradient:#ffd200:#f7971e><bold>✦ AUTO-SELL: LOCKED ✦</bold></gradient>"));
                  ArrayList var8 = new ArrayList();
                  var8.add(TextUtil.text("<gray>Automatically sells piped drops to Vault.</gray>"));
                  var8.add(TextUtil.text("<dark_gray>------------------------</dark_gray>"));
                  boolean allowBuy = this.plugin.getConfig().getBoolean("autosell.allow-buyable", false);
                  boolean allowRedeem = this.plugin.getConfig().getBoolean("autosell.allow-redeemable", false);
                  boolean allowPerm = this.plugin.getConfig().getBoolean("autosell.allow-permission", true);
                  var8.add(TextUtil.text("<yellow><bold>Unlock Options:</bold></yellow>"));
                  if (allowBuy && (var2 == ActiveChest.ChestAutoSellMode.BUYABLE || var2 == ActiveChest.ChestAutoSellMode.BOTH)) {
                     var8.add(
                        TextUtil.text("<green>◀ Left-Click: <white>Buy for <gold>$" + String.format(Locale.ROOT, "%.2f", var4) + "</gold></white></green>")
                     );
                  }

                  if (allowRedeem && (var2 == ActiveChest.ChestAutoSellMode.REDEEMABLE || var2 == ActiveChest.ChestAutoSellMode.BOTH)) {
                     var8.add(TextUtil.text("<light_purple>▶ Right-Click: <white>Redeem Auto-Sell Voucher</white></light_purple>"));
                  }

                  if (allowPerm) {
                     var8.add(TextUtil.text("<aqua>✦ Rank Required: <gradient:#D20000:#FF4444><bold>SUPREME</bold></gradient><white>+ Rank</white></aqua>"));
                  }

                  var8.add(TextUtil.text("<dark_gray>------------------------</dark_gray>"));
                  if (allowRedeem) {
                     var8.add(TextUtil.text("<gray>You can also right-click this chest in-world</gray>"));
                     var8.add(TextUtil.text("<gray>while holding an Auto-Sell Voucher to unlock!</gray>"));
                  } else {
                     var8.add(TextUtil.text("<gray>Upgrade to <gradient:#D20000:#FF4444><bold>SUPREME</bold></gradient><gray>+ rank to toggle Auto-Sell!</gray>"));
                  }
                  var7.lore(var8);
                  var6.setItemMeta(var7);
               }

               return var6;
            }
         }
      }
   }

   private ItemStack createCollectAllItem() {
      ItemStack var1 = new ItemStack(Material.HOPPER_MINECART);
      ItemMeta var2 = var1.getItemMeta();
      if (var2 != null) {
         var2.displayName(TextUtil.text("<gradient:#ffd700:#ffaa00><bold>✦ COLLECT ALL STORED ITEMS ✦</bold></gradient>"));
         ArrayList var3 = new ArrayList();
         var3.add(TextUtil.text("<gray>Transfers all stored loot into your inventory.</gray>"));
         var3.add(TextUtil.text("<dark_gray>------------------------</dark_gray>"));
         var3.add(
            TextUtil.text(
               "<yellow>Total Stored: <white><bold>"
                  + this.chest.getTotalStored()
                  + "</bold></white><gray>/</gray><gold>"
                  + this.chest.getMaxCapacity()
                  + "</gold></yellow>"
            )
         );
         var3.add(TextUtil.text("<dark_gray>------------------------</dark_gray>"));
         if (this.chest.getTotalStored() > 0) {
            var3.add(TextUtil.text("<green>▶ Click to collect all loot!</green>"));
         } else {
            var3.add(TextUtil.text("<red>✖ Vacuum storage is currently empty.</red>"));
         }

         var2.lore(var3);
         var1.setItemMeta(var2);
      }

      return var1;
   }

   private ItemStack createSellAllItem() {
      ItemStack var1 = new ItemStack(Material.EMERALD_BLOCK);
      ItemMeta var2 = var1.getItemMeta();
      if (var2 != null) {
         var2.displayName(TextUtil.text("<gradient:#00ff87:#60efff><bold>✦ SELL ALL TO VAULT ✦</bold></gradient>"));
         ArrayList var3 = new ArrayList();
         var3.add(TextUtil.text("<gray>Instantly sells all items in the vacuum vault.</gray>"));
         var3.add(TextUtil.text("<dark_gray>------------------------</dark_gray>"));
         double var4 = 0.0;
         int var6 = 0;
         if (this.priceManager != null) {
            for (Entry var7 : this.chest.getStoredByRecipe().entrySet()) {
               int var9 = (Integer)var7.getValue();
               if (var9 > 0) {
                  var4 += (double)var9 * this.priceManager.getPrice((GeneratorRecipe)var7.getKey());
                  var6 += var9;
               }
            }
         }

         var3.add(
            TextUtil.text(
               "<yellow>Total Value: <gold><bold>"
                  + (this.vaultHook != null ? this.vaultHook.format(var4) : "$" + String.format("%.2f", var4))
                  + "</bold></gold></yellow>"
            )
         );
         var3.add(TextUtil.text("<yellow>Items to Sell: <white><bold>" + var6 + "</bold></white></yellow>"));
         var3.add(TextUtil.text("<dark_gray>------------------------</dark_gray>"));
         if (var6 > 0) {
            var3.add(TextUtil.text("<green>▶ Click to liquidate entire chest!</green>"));
         } else {
            var3.add(TextUtil.text("<red>✖ No items available to sell.</red>"));
         }

         var2.lore(var3);
         var1.setItemMeta(var2);
      }

      return var1;
   }

   private ItemStack createLinkButton() {
      ItemStack var1 = new ItemStack(Material.CONDUIT);
      ItemMeta var2 = var1.getItemMeta();
      if (var2 != null) {
         var2.displayName(TextUtil.text("<gradient:#00f2fe:#4facfe><bold>⚡ LINK TO GENERATOR ⚡</bold></gradient>"));
         List var3 = List.of(
            TextUtil.text("<gray>Connects a placed Generator to this vacuum vault.</gray>"),
            TextUtil.text("<dark_gray>------------------------</dark_gray>"),
            TextUtil.text("<yellow>1. Click this button</yellow> <gray>(Linking Mode activates for 60s)</gray>"),
            TextUtil.text("<yellow>2. Right-click</yellow> <gray>any Generator block in the world!</gray>"),
            TextUtil.text("<dark_gray>------------------------</dark_gray>"),
            TextUtil.text("<aqua>Pipes all future generated loot directly into this chest!</aqua>"),
            TextUtil.text("<green>▶ Click to start linking</green>")
         );
         var2.lore(var3);
         var1.setItemMeta(var2);
      }

      return var1;
   }

   private ItemStack createChestInfoItem() {
      ItemStack var1 = new ItemStack(Material.NETHER_STAR);
      ItemMeta var2 = var1.getItemMeta();
      if (var2 != null) {
         var2.displayName(TextUtil.text("<gradient:#00f2fe:#4facfe><bold>✦ CHEST TELEMETRY ✦</bold></gradient>"));
         var2.lore(
            List.of(
               TextUtil.text(
                  "<gray>Owner: <yellow>" + (this.chest.getOwnerName() != null ? this.chest.getOwnerName() : "Public / Unclaimed") + "</yellow></gray>"
               ),
               TextUtil.text(
                  "<gray>Location: <white>"
                     + this.chest.getLocation().getBlockX()
                     + ", "
                     + this.chest.getLocation().getBlockY()
                     + ", "
                     + this.chest.getLocation().getBlockZ()
                     + "</white></gray>"
               ),
               TextUtil.text("<gray>Trusted: <gold>" + this.chest.getTrustedMembers().size() + " members</gold></gray>"),
               TextUtil.text("<dark_gray>------------------------</dark_gray>"),
               TextUtil.text("<aqua>Break chest instantly with direct delivery to pick up.</aqua>")
            )
         );
         var1.setItemMeta(var2);
      }

      return var1;
   }

   private ItemStack createStoredDisplayItem(GeneratorRecipe var1, int var2) {
      ItemStack var3 = var1.createDropItemStack(Math.max(1, Math.min(64, var2)));
      ItemMeta var4 = var3.getItemMeta();
      if (var4 != null) {
         String var5 = var1.getCustomName() != null ? var1.getCustomName() : "<white>" + var1.getFriendlyName() + "</white>";
         var4.displayName(TextUtil.text(var5 + " <dark_gray>(<gold><bold>" + var2 + "x</bold></gold>)</dark_gray>"));
         ArrayList var6 = new ArrayList();
         var6.add(TextUtil.text("<dark_gray>Stored Vacuum Item</dark_gray>"));
         var6.add(TextUtil.text("<dark_gray>------------------------</dark_gray>"));
         var6.add(TextUtil.text("<gray>Stored Count: <gold><bold>" + var2 + "</bold></gold></gray>"));
         if (this.priceManager != null) {
            double var7 = this.priceManager.getPrice(var1);
            var6.add(
               TextUtil.text("<gray>Unit Price: <green><bold>" + (this.vaultHook != null ? this.vaultHook.format(var7) : "$" + var7) + "</bold></green></gray>")
            );
            var6.add(
               TextUtil.text(
                  "<gray>Batch Value: <gold><bold>"
                     + (this.vaultHook != null ? this.vaultHook.format((double)var2 * var7) : "$" + (double)var2 * var7)
                     + "</bold></gold></gray>"
               )
            );
         }

         var6.add(TextUtil.text("<dark_gray>------------------------</dark_gray>"));
         if (var2 > 0) {
            var6.add(TextUtil.text("<yellow>▶ Left-Click to collect 1 stack (64)</yellow>"));
            var6.add(TextUtil.text("<yellow>▶ Right-Click to collect ALL (" + var2 + ")</yellow>"));
         } else {
            var6.add(TextUtil.text("<gray>Linked generator drop (currently 0 stored)</gray>"));
         }

         var4.lore(var6);
         var3.setItemMeta(var4);
      }

      return var3;
   }

   private ItemStack createCloseButton() {
      ItemStack var1 = new ItemStack(Material.BARRIER);
      ItemMeta var2 = var1.getItemMeta();
      if (var2 != null) {
         var2.displayName(TextUtil.text("<red><bold>✖ Close Vault</bold></red>"));
         var1.setItemMeta(var2);
      }

      return var1;
   }

   private ItemStack createPane(Material var1, String var2) {
      ItemStack var3 = new ItemStack(var1);
      ItemMeta var4 = var3.getItemMeta();
      if (var4 != null) {
         var4.displayName(TextUtil.text(var2));
         var3.setItemMeta(var4);
      }

      return var3;
   }

   public void handleClick(Player var1, int var2, ClickType var3) {
      if (var2 == 45) {
         var1.closeInventory();
      } else if (var2 == 6) {
         boolean var4 = this.plugin.getConfig().getBoolean("autosell.enabled", true);
         if (!var4) {
            var1.playSound(var1.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 1.0F, 0.8F);
            var1.sendMessage(TextUtil.text("<red>✖ Auto-sell is disabled server-wide by the server administrator.</red>"));
         } else {
            boolean rankPermOk = this.plugin.getConfig().getBoolean("autosell.allow-permission", false)
               && GeneratorGUI.hasAutoSellRankPermission(var1);
            boolean freeAll = this.plugin.getConfig().getBoolean("autosell.free-for-all", false);
            boolean allowBuy = this.plugin.getConfig().getBoolean("autosell.allow-buyable", false);
            boolean allowRedeem = this.plugin.getConfig().getBoolean("autosell.allow-redeemable", false);
            if (!freeAll && !rankPermOk && !allowBuy && !allowRedeem) {
               if (this.chest.isAutoSellEnabled()) {
                  this.chest.setAutoSellEnabled(false);
                  this.hologramManager.spawnOrUpdateChest(this.chest);
                  var1.playSound(var1.getLocation(), Sound.UI_BUTTON_CLICK, 0.8F, 0.8F);
                  var1.sendMessage(TextUtil.text("<yellow>✔ Chest Auto-Sell has been <bold>PAUSED</bold>.</yellow>"));
                  this.refresh();
                  return;
               }
               var1.playSound(var1.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 1.0F, 0.8F);
               var1.sendMessage(TextUtil.text("<red>✖ Generator Auto-Sell requires <gradient:#D20000:#FF4444><bold>SUPREME</bold></gradient><red> rank or higher!</red>"));
               return;
            }
            ActiveChest.ChestAutoSellMode var5 = this.chest.getAutoSellMode();
            if (var5 == ActiveChest.ChestAutoSellMode.NONE && !rankPermOk) {
               var1.playSound(var1.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 1.0F, 0.8F);
               var1.sendMessage(TextUtil.text("<red>✖ This vacuum chest is configured for storage only. Auto-sell cannot be unlocked on this unit.</red>"));
            } else if (this.chest.isAutoSellUnlocked() || rankPermOk) {
               if (!this.chest.isAutoSellUnlocked()) this.chest.setAutoSellUnlocked(true);
               boolean var6 = this.chest.isAutoSellEnabled();
               boolean var7 = !var6;
               this.chest.setAutoSellEnabled(var7);
               this.hologramManager.spawnOrUpdateChest(this.chest);
               var1.playSound(var1.getLocation(), Sound.UI_BUTTON_CLICK, 0.8F, var7 ? 1.5F : 0.8F);
               var1.sendMessage(
                  TextUtil.text(
                     var7
                        ? "<green>✔ Chest Auto-Sell is now <bold>ACTIVE</bold>! Piped drops will sell automatically.</green>"
                        : "<yellow>✔ Chest Auto-Sell has been <bold>PAUSED</bold>. Drops will store in chest.</yellow>"
                  )
               );
               this.refresh();
            } else {
               boolean var21 = allowBuy && (var5 == ActiveChest.ChestAutoSellMode.BUYABLE || var5 == ActiveChest.ChestAutoSellMode.BOTH);
               boolean var22 = allowRedeem && (var5 == ActiveChest.ChestAutoSellMode.REDEEMABLE || var5 == ActiveChest.ChestAutoSellMode.BOTH);
               if (var22 && (var3.isRightClick() || !var21)) {
                  ItemStack var8 = null;
                  boolean var9 = false;
                  ItemStack var10 = var1.getItemOnCursor();
                  if (var10 != null) {
                     Plugin var12 = this.plugin;
                     if (this.plugin instanceof SitakoGenPawnersPlugin) {
                        SitakoGenPawnersPlugin var11 = (SitakoGenPawnersPlugin)var12;
                        if (var11.getPdcUtil().isAutoSellVoucher(var10)) {
                           var8 = var10;
                           var9 = true;
                        }
                     }
                  }

                  if (var8 == null) {
                     ItemStack[] var16;
                     for (ItemStack var13 : var16 = var1.getInventory().getContents()) {
                        if (var13 != null) {
                           Plugin var18 = this.plugin;
                           if (this.plugin instanceof SitakoGenPawnersPlugin) {
                              SitakoGenPawnersPlugin var17 = (SitakoGenPawnersPlugin)var18;
                              if (var17.getPdcUtil().isAutoSellVoucher(var13)) {
                                 var8 = var13;
                                 break;
                              }
                           }
                        }
                     }
                  }

                  if (var8 != null) {
                     Plugin var29 = this.plugin;
                     if (this.plugin instanceof SitakoGenPawnersPlugin) {
                        SitakoGenPawnersPlugin var28 = (SitakoGenPawnersPlugin)var29;
                        long var30 = var28.getPdcUtil().getVoucherDurationMillis(var8);
                        if (var9) {
                           var8.setAmount(var8.getAmount() - 1);
                           if (var8.getAmount() <= 0) {
                              var1.setItemOnCursor(null);
                           }
                        } else {
                           var8.setAmount(var8.getAmount() - 1);
                        }

                        this.chest.setAutoSellUnlocked(true);
                        this.chest.setAutoSellEnabled(true);
                        if (var30 > 0L) {
                           this.chest.setAutoSellExpirationMillis(System.currentTimeMillis() + var30);
                        } else {
                           this.chest.setAutoSellExpirationMillis(0L);
                        }

                        BlockState var32;
                        if ((var32 = this.chest.getLocation().getBlock().getState()) instanceof TileState) {
                           TileState var31 = (TileState)var32;
                           var28.getPdcUtil()
                              .applyChestToTile(
                                 var31,
                                 this.chest.getName(),
                                 this.chest.getMaxCapacity(),
                                 this.chest.getMaxConnectedBeacons(),
                                 this.chest.getAutoSellMode(),
                                 true,
                                 this.chest.getAutoSellBuyCost()
                              );
                        }

                        this.hologramManager.spawnOrUpdateChest(this.chest);
                        var1.playSound(var1.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 1.0F, 1.2F);
                        String var19 = var30 <= 0L ? "Permanent" : ItemFactory.formatDuration(var30);
                        var1.sendMessage(TextUtil.text("<green>⚡ <bold>Auto-Sell Unlocked (" + var19 + ")</bold> for this vacuum chest!</green>"));
                        this.refresh();
                        return;
                     }
                  }

                  if (!var21) {
                     var1.playSound(var1.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 1.0F, 0.8F);
                     var1.sendMessage(TextUtil.text("<yellow>Hold an Auto-Sell Voucher or click this slot with a voucher to redeem!</yellow>"));
                     return;
                  }
               }

               if (var21) {
                  double var23 = this.chest.getAutoSellBuyCost() > 0.0
                     ? this.chest.getAutoSellBuyCost()
                     : this.plugin.getConfig().getDouble("autosell.chest-buy-cost", this.plugin.getConfig().getDouble("autosell.buy-cost", 5000.0));
                  if (this.vaultHook == null || !this.vaultHook.hasEconomy()) {
                     var1.playSound(var1.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 1.0F, 0.8F);
                     var1.sendMessage(TextUtil.text("<red>✖ Vault economy is not enabled on this server.</red>"));
                  } else if (!this.vaultHook.has(var1, var23)) {
                     var1.playSound(var1.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 1.0F, 0.8F);
                     var1.sendMessage(
                        TextUtil.text("<red>✖ Insufficient funds! You need <gold>" + this.vaultHook.format(var23) + "</gold> to unlock Auto-Sell.</red>")
                     );
                  } else if (this.vaultHook.withdraw(var1, var23)) {
                     this.chest.setAutoSellUnlocked(true);
                     this.chest.setAutoSellEnabled(true);
                     this.chest.setAutoSellExpirationMillis(0L);
                     Plugin var25 = this.plugin;
                     if (this.plugin instanceof SitakoGenPawnersPlugin) {
                        SitakoGenPawnersPlugin var24 = (SitakoGenPawnersPlugin)var25;
                        BlockState var27;
                        if ((var27 = this.chest.getLocation().getBlock().getState()) instanceof TileState) {
                           TileState var26 = (TileState)var27;
                           var24.getPdcUtil()
                              .applyChestToTile(
                                 var26,
                                 this.chest.getName(),
                                 this.chest.getMaxCapacity(),
                                 this.chest.getMaxConnectedBeacons(),
                                 this.chest.getAutoSellMode(),
                                 true,
                                 this.chest.getAutoSellBuyCost()
                              );
                        }
                     }

                     this.hologramManager.spawnOrUpdateChest(this.chest);
                     var1.playSound(var1.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1.0F, 1.4F);
                     var1.sendMessage(
                        TextUtil.text("<green>✔ Purchased <bold>Permanent Auto-Sell</bold> for <gold>" + this.vaultHook.format(var23) + "</gold>!</green>")
                     );
                     this.refresh();
                  } else {
                     var1.sendMessage(TextUtil.text("<red>Transaction failed. Please check server logs.</red>"));
                  }
               }
            }
         }
      } else if (var2 == 47) {
         this.handleCollectAll(var1);
      } else if (var2 == 51) {
         this.handleSellAll(var1);
      } else if (var2 == 49) {
         if (this.generatorManager != null) {
            if (this.chest.getConnectedBeacons().size() >= this.chest.getMaxConnectedBeacons()) {
               var1.sendMessage(
                  TextUtil.text("<red>✖ This vacuum chest has reached its maximum linked generator limit (" + this.chest.getMaxConnectedBeacons() + ").</red>")
               );
               var1.playSound(var1.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 1.0F, 0.8F);
               return;
            }

            this.generatorManager.startChestLinking(var1, this.chest.getChestId());
            var1.closeInventory();
            var1.playSound(var1.getLocation(), Sound.BLOCK_BEACON_POWER_SELECT, 1.0F, 1.5F);
            var1.sendMessage(TextUtil.text("<gradient:#00f2fe:#4facfe><bold>⚡ DIRECT LINKING MODE ACTIVE ⚡</bold></gradient>"));
            var1.sendMessage(TextUtil.text("<yellow>Right-click any placed Generator block within 60s to connect it to this chest! (Sneak to cancel)</yellow>"));
         }
      } else {
         GeneratorRecipe var20 = this.slotRecipeMap.get(var2);
         if (var20 != null) {
            this.handleCollectSpecific(var1, var20, var3);
         }
      }
   }

   private void handleCollectAll(Player var1) {
      int var2 = this.chest.getTotalStored();
      if (var2 <= 0) {
         var1.playSound(var1.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 1.0F, 0.8F);
         var1.sendMessage(TextUtil.text("<yellow>Vacuum chest is currently empty!</yellow>"));
      } else {
         int var3 = 0;
         boolean var4 = false;

         for (Entry var5 : new HashMap<>(this.chest.getStoredByRecipe()).entrySet()) {
            GeneratorRecipe var7 = (GeneratorRecipe)var5.getKey();
            int var8 = (Integer)var5.getValue();
            if (var8 > 0) {
               int var9 = var8;
               int var10 = 0;
               int var11 = var7.getMaterial().getMaxStackSize();

               while (var9 > 0) {
                  int var12 = Math.min(var9, var11);
                  ItemStack var13 = var7.createDropItemStack(var12);
                  HashMap<Integer, ItemStack> var14 = var1.getInventory().addItem(new ItemStack[]{var13});
                  if (!var14.isEmpty()) {
                     int var15 = var14.values().stream().mapToInt(ItemStack::getAmount).sum();
                     int var16 = var12 - var15;
                     var10 += var16;
                     var4 = true;
                     break;
                  }

                  var10 += var12;
                  var9 -= var12;
               }

               if (var10 > 0) {
                  this.chest.removeStored(var7, var10);
                  var3 += var10;
               }

               if (var4) {
                  break;
               }
            }
         }

         this.hologramManager.spawnOrUpdateChest(this.chest);
         this.refresh();
         if (var3 > 0) {
            var1.playSound(var1.getLocation(), Sound.ENTITY_ITEM_PICKUP, 0.9F, 1.2F);
            var1.sendMessage(TextUtil.text("<green>✔ Collected <gold><bold>" + var3 + "</bold></gold> items from vacuum storage!</green>"));
         }

         if (var4) {
            var1.playSound(var1.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 1.0F, 0.8F);
            var1.sendMessage(TextUtil.text("<red>✖ Your inventory is full! Some items remain in the chest.</red>"));
         }
      }
   }

   private void handleCollectSpecific(Player var1, GeneratorRecipe var2, ClickType var3) {
      int var4 = this.chest.getStoredAmount(var2);
      if (var4 <= 0) {
         var1.playSound(var1.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 1.0F, 0.8F);
      } else {
         int var5 = var2.getMaterial().getMaxStackSize();
         int var6 = var3.isRightClick() ? var4 : Math.min(var5, var4);
         int var7 = var6;
         int var8 = 0;

         while (var7 > 0) {
            int var9 = Math.min(var7, var5);
            ItemStack var10 = var2.createDropItemStack(var9);
            HashMap<Integer, ItemStack> var11 = var1.getInventory().addItem(new ItemStack[]{var10});
            if (!var11.isEmpty()) {
               int var12 = var11.values().stream().mapToInt(ItemStack::getAmount).sum();
               int var13 = var9 - var12;
               var8 += var13;
               break;
            }

            var8 += var9;
            var7 -= var9;
         }

         if (var8 > 0) {
            this.chest.removeStored(var2, var8);
            this.hologramManager.spawnOrUpdateChest(this.chest);
            var1.playSound(var1.getLocation(), Sound.ENTITY_ITEM_PICKUP, 0.8F, 1.2F);
            var1.sendMessage(TextUtil.text("<green>✔ Collected <gold>" + var8 + "x " + var2.getFriendlyName() + "</gold>!</green>"));
            this.refresh();
         } else {
            var1.playSound(var1.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 1.0F, 0.8F);
            var1.sendMessage(TextUtil.text("<red>✖ Your inventory is full!</red>"));
         }
      }
   }

   private void handleSellAll(Player var1) {
      if (this.vaultHook != null && this.vaultHook.hasEconomy()) {
         int var2 = this.chest.getTotalStored();
         if (var2 <= 0) {
            var1.playSound(var1.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 1.0F, 0.8F);
            var1.sendMessage(TextUtil.text("<yellow>Nothing to sell — chest is empty!</yellow>"));
         } else {
            double var3 = 0.0;
            int var5 = 0;

            for (Entry var6 : new HashMap<>(this.chest.getStoredByRecipe()).entrySet()) {
               GeneratorRecipe var8 = (GeneratorRecipe)var6.getKey();
               int var9 = (Integer)var6.getValue();
               if (var9 > 0) {
                  double var10 = this.priceManager != null ? this.priceManager.getPrice(var8) : 10.0;
                  var3 += (double)var9 * var10;
                  var5 += var9;
               }
            }

            if (var3 > 0.0 && this.vaultHook.deposit(var1, var3)) {
               this.chest.clearStored();
               this.hologramManager.spawnOrUpdateChest(this.chest);
               var1.playSound(var1.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1.0F, 1.5F);
               var1.sendMessage(
                  TextUtil.text(
                     "<green>✔ Sold <gold><bold>"
                        + var5
                        + "</bold></gold> items for <gradient:#00ff87:#60efff><bold>"
                        + this.vaultHook.format(var3)
                        + "</bold></gradient>!</green>"
                  )
               );
               this.refresh();
            } else {
               var1.sendMessage(TextUtil.text("<red>✖ Failed to process payment.</red>"));
            }
         }
      } else {
         var1.sendMessage(TextUtil.text("<red>✖ Vault economy is required for selling items.</red>"));
      }
   }

   private String renderProgressBar(int var1, int var2, int var3) {
      if (var2 <= 0) {
         return "<dark_gray>" + "□".repeat(var3) + "</dark_gray>";
      } else {
         double var4 = Math.min(1.0, Math.max(0.0, (double)var1 / (double)var2));
         int var6 = (int)Math.round(var4 * (double)var3);
         int var7 = Math.max(0, var3 - var6);
         String var8 = var4 >= 0.9 ? "#ff4b4b" : (var4 >= 0.6 ? "#f7b731" : "#2ed573");
         return "<" + var8 + ">" + "■".repeat(var6) + "</" + var8 + "><dark_gray>" + "□".repeat(var7) + "</dark_gray>";
      }
   }
}
