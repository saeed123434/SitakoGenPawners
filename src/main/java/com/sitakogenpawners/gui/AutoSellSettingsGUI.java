package com.sitakogenpawners.gui;

import com.sitakogenpawners.SitakoGenPawnersPlugin;
import com.sitakogenpawners.util.ItemFactory;
import com.sitakogenpawners.util.TextUtil;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.Plugin;

public class AutoSellSettingsGUI implements InventoryHolder {
   private final Plugin plugin;
   private final ItemFactory itemFactory;
   private final Inventory inventory;

   public AutoSellSettingsGUI(Plugin var1, ItemFactory var2) {
      this.plugin = var1;
      this.itemFactory = var2;
      this.inventory = Bukkit.createInventory(
         this, 54, TextUtil.text("<dark_gray>⚙ <gradient:#00ff87:#60efff><bold>AUTO-SELL SYSTEM SETTINGS</bold></gradient></dark_gray>")
      );
      this.refresh();
   }

   public Inventory getInventory() {
      return this.inventory;
   }

   public void refresh() {
      this.inventory.clear();
      ItemStack var1 = this.createPane(Material.BLACK_STAINED_GLASS_PANE, "<dark_gray> </dark_gray>");
      ItemStack var2 = this.createPane(Material.CYAN_STAINED_GLASS_PANE, "<dark_gray> </dark_gray>");

      for (int var3 = 0; var3 < 54; var3++) {
         this.inventory.setItem(var3, var1);
      }

      this.inventory.setItem(0, var2);
      this.inventory.setItem(8, var2);
      this.inventory.setItem(45, var2);
      this.inventory.setItem(53, var2);
      this.inventory.setItem(4, this.createOverviewItem());
      boolean var8 = this.plugin.getConfig().getBoolean("autosell.enabled", true);
      this.inventory.setItem(20, this.createMasterSwitchItem(var8));
      boolean var4 = this.plugin.getConfig().getBoolean("autosell.allow-buyable", true);
      boolean var5 = this.plugin.getConfig().getBoolean("autosell.allow-redeemable", true);
      boolean var6 = this.plugin.getConfig().getBoolean("autosell.allow-permission", false);
      boolean var7 = this.plugin.getConfig().getBoolean("autosell.free-for-all", false);
      this.inventory
         .setItem(
            21,
            this.createToggleItem(
               Material.GOLD_INGOT,
               "<gold><bold>Unlock: In-GUI Buyable ($)</bold></gold>",
               "Players can purchase Auto-Sell in GUI with Vault balance.",
               var4,
               var8
            )
         );
      this.inventory
         .setItem(
            22,
            this.createToggleItem(
               Material.NETHER_STAR,
               "<yellow><bold>Unlock: Voucher Core Redeemable</bold></yellow>",
               "Players can redeem an 'Auto-Sell Activation Core' voucher.",
               var5,
               var8
            )
         );
      this.inventory
         .setItem(
            23,
            this.createToggleItem(
               Material.NAME_TAG,
               "<light_purple><bold>Unlock: Rank Permission</bold></light_purple>",
               "Allows players with permission 'zenithgenerators.autosell'.",
               var6,
               var8
            )
         );
      this.inventory
         .setItem(
            24,
            this.createToggleItem(
               Material.EMERALD_BLOCK,
               "<green><bold>Unlock: Free For Everyone</bold></green>",
               "Auto-Sell is unlocked automatically for all players.",
               var7,
               var8
            )
         );
      this.inventory.setItem(29, this.createNotificationModeItem());
      this.inventory.setItem(31, this.createPriceConfigItem());
      this.inventory.setItem(33, this.createGiveVoucherItem());
      this.inventory.setItem(49, this.createBackButton());
   }

   private ItemStack createOverviewItem() {
      ItemStack var1 = new ItemStack(Material.BEACON);
      ItemMeta var2 = var1.getItemMeta();
      if (var2 != null) {
         boolean var3 = this.plugin.getConfig().getBoolean("autosell.enabled", true);
         boolean var4 = this.plugin.getConfig().getBoolean("autosell.allow-buyable", true);
         boolean var5 = this.plugin.getConfig().getBoolean("autosell.allow-redeemable", true);
         double var6 = this.plugin.getConfig().getDouble("autosell.buy-cost", 5000.0);
         var2.displayName(TextUtil.text("<gradient:#00ff87:#60efff><bold>✦ Auto-Sell System Overview ✦</bold></gradient>"));
         List var8 = List.of(
            TextUtil.text("<gray>Master Status: " + (var3 ? "<green><bold>ACTIVE</bold></green>" : "<red><bold>DISABLED</bold></red>") + "</gray>"),
            TextUtil.text(
               "<gray>In-GUI Buyable: " + (var4 ? "<green>YES ($" + String.format(Locale.ROOT, "%.2f", var6) + ")</green>" : "<red>NO</red>") + "</gray>"
            ),
            TextUtil.text("<gray>Voucher Redeemable: " + (var5 ? "<green>YES</green>" : "<red>NO</red>") + "</gray>"),
            TextUtil.text("<dark_gray>------------------------</dark_gray>"),
            TextUtil.text("<gray>Players can use both buyable cash AND</gray>"),
            TextUtil.text("<gray>voucher cores simultaneously if enabled!</gray>")
         );
         var2.lore(var8);
         var1.setItemMeta(var2);
      }

      return var1;
   }

   private ItemStack createMasterSwitchItem(boolean var1) {
      ItemStack var2 = new ItemStack(var1 ? Material.EMERALD : Material.REDSTONE_BLOCK);
      ItemMeta var3 = var2.getItemMeta();
      if (var3 != null) {
         var3.displayName(
            TextUtil.text(var1 ? "<green><bold>⚡ Auto-Sell System: ENABLED</bold></green>" : "<red><bold>✖ Auto-Sell System: DISABLED</bold></red>")
         );
         List var4 = List.of(
            TextUtil.text("<gray>Master server-wide toggle for Auto-Sell.</gray>"),
            TextUtil.text("<gray>When disabled, all auto-selling is suspended.</gray>"),
            TextUtil.text("<dark_gray>------------------------</dark_gray>"),
            TextUtil.text("<yellow>▶ Click to toggle Master Auto-Sell!</yellow>")
         );
         var3.lore(var4);
         var2.setItemMeta(var3);
      }

      return var2;
   }

   private ItemStack createToggleItem(Material var1, String var2, String var3, boolean var4, boolean var5) {
      ItemStack var6 = new ItemStack(var1);
      ItemMeta var7 = var6.getItemMeta();
      if (var7 != null) {
         var7.displayName(TextUtil.text(var2));
         String var8 = !var5 ? "<red>DISABLED (Master Off)</red>" : (var4 ? "<green><bold>✔ ENABLED</bold></green>" : "<dark_gray>✖ DISABLED</dark_gray>");
         List var9 = List.of(
            TextUtil.text("<gray>" + var3 + "</gray>"),
            TextUtil.text("<dark_gray>------------------------</dark_gray>"),
            TextUtil.text("Status: " + var8),
            TextUtil.text("<yellow>▶ Click to toggle option!</yellow>")
         );
         var7.lore(var9);
         var6.setItemMeta(var7);
      }

      return var6;
   }

   private ItemStack createPriceConfigItem() {
      ItemStack var1 = new ItemStack(Material.GOLD_BLOCK);
      ItemMeta var2 = var1.getItemMeta();
      if (var2 != null) {
         double var3 = this.plugin.getConfig().getDouble("autosell.buy-cost", 5000.0);
         var2.displayName(
            TextUtil.text("<gradient:#ffd700:#ffaa00><bold>Auto-Sell Buy Cost: $" + String.format(Locale.ROOT, "%.2f", var3) + "</bold></gradient>")
         );
         List var5 = List.of(
            TextUtil.text("<gray>Price paid by players when Buyable is enabled.</gray>"),
            TextUtil.text("<dark_gray>------------------------</dark_gray>"),
            TextUtil.text("<green>◀ Left-Click: <white>+$500.00</white></green>"),
            TextUtil.text("<red>▶ Right-Click: <white>-$500.00</white></red>"),
            TextUtil.text("<green>⇧ Left-Click: <white>+$2,500.00</white></green>"),
            TextUtil.text("<red>⇧ Right-Click: <white>-$2,500.00</white></red>"),
            TextUtil.text("<gold>✦ Middle-Click: <white>+$10,000.00</white></gold>")
         );
         var2.lore(var5);
         var1.setItemMeta(var2);
      }

      return var1;
   }

   private ItemStack createNotificationModeItem() {
      String var1 = this.plugin.getConfig().getString("autosell.notification-mode", "ACTIONBAR").toUpperCase();
      Material var2 = "ACTIONBAR".equals(var1) ? Material.BELL : ("CHAT".equals(var1) ? Material.PAPER : Material.BARRIER);
      ItemStack var3 = new ItemStack(var2);
      ItemMeta var4 = var3.getItemMeta();
      if (var4 != null) {
         var4.displayName(TextUtil.text("<gradient:#00f2fe:#4facfe><bold>Payout Alerts: " + var1 + "</bold></gradient>"));
         ArrayList var5 = new ArrayList();
         var5.add(TextUtil.text("<gray>Controls where Auto-Sell earnings notifications display.</gray>"));
         var5.add(TextUtil.text("<dark_gray>------------------------</dark_gray>"));
         var5.add(
            TextUtil.text(
               "<gray>• <white>ACTIONBAR</white>: "
                  + ("ACTIONBAR".equals(var1) ? "<green><bold>SELECTED (Clean, No Chat Spam)</bold></green>" : "<dark_gray>Smooth bar alerts</dark_gray>")
                  + "</gray>"
            )
         );
         var5.add(
            TextUtil.text(
               "<gray>• <white>CHAT</white>: "
                  + ("CHAT".equals(var1) ? "<yellow><bold>SELECTED (Chat Messages)</bold></yellow>" : "<dark_gray>Legacy chat alerts</dark_gray>")
                  + "</gray>"
            )
         );
         var5.add(
            TextUtil.text(
               "<gray>• <white>NONE</white>: "
                  + ("NONE".equals(var1) ? "<red><bold>SELECTED (Muted)</bold></red>" : "<dark_gray>Completely silent</dark_gray>")
                  + "</gray>"
            )
         );
         var5.add(TextUtil.text("<dark_gray>------------------------</dark_gray>"));
         var5.add(TextUtil.text("<yellow>▶ Click to cycle notification mode</yellow>"));
         var4.lore(var5);
         var3.setItemMeta(var4);
      }

      return var3;
   }

   private ItemStack createGiveVoucherItem() {
      ItemStack var1 = new ItemStack(Material.ANVIL);
      ItemMeta var2 = var1.getItemMeta();
      if (var2 != null) {
         var2.displayName(TextUtil.text("<gradient:#ffd700:#ffaa00><bold>⚡ Auto-Sell Voucher Forge ⚡</bold></gradient>"));
         List var3 = List.of(
            TextUtil.text("<gray>Opens the Voucher Forge creator to design</gray>"),
            TextUtil.text("<gray>single or global, permanent or timed vouchers.</gray>"),
            TextUtil.text("<dark_gray>------------------------</dark_gray>"),
            TextUtil.text("<yellow>▶ Click to open Voucher Forge GUI</yellow>")
         );
         var2.lore(var3);
         var1.setItemMeta(var2);
      }

      return var1;
   }

   private ItemStack createBackButton() {
      ItemStack var1 = new ItemStack(Material.BARRIER);
      ItemMeta var2 = var1.getItemMeta();
      if (var2 != null) {
         var2.displayName(TextUtil.text("<red><bold>◀ Return to Settings</bold></red>"));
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
      if (var2 == 20) {
         boolean var4 = this.plugin.getConfig().getBoolean("autosell.enabled", true);
         boolean var5 = !var4;
         this.plugin.getConfig().set("autosell.enabled", var5);
         this.plugin.saveConfig();
         var1.playSound(var1.getLocation(), Sound.UI_BUTTON_CLICK, 0.7F, var5 ? 1.4F : 0.7F);
         var1.sendMessage(TextUtil.text("<yellow>Master Auto-Sell system is now " + (var5 ? "<green>ENABLED</green>" : "<red>DISABLED</red>") + ".</yellow>"));
         this.refresh();
      } else if (var2 == 21) {
         boolean var10 = this.plugin.getConfig().getBoolean("autosell.allow-buyable", true);
         boolean var17 = !var10;
         this.plugin.getConfig().set("autosell.allow-buyable", var17);
         if (var17) {
            this.plugin.getConfig().set("autosell.enabled", true);
         }

         this.plugin.saveConfig();
         var1.playSound(var1.getLocation(), Sound.UI_BUTTON_CLICK, 0.7F, 1.2F);
         var1.sendMessage(TextUtil.text("<yellow>In-GUI Buyable Auto-Sell is now " + (var17 ? "<green>ENABLED</green>" : "<red>DISABLED</red>") + ".</yellow>"));
         this.refresh();
      } else if (var2 == 22) {
         boolean var11 = this.plugin.getConfig().getBoolean("autosell.allow-redeemable", true);
         boolean var18 = !var11;
         this.plugin.getConfig().set("autosell.allow-redeemable", var18);
         if (var18) {
            this.plugin.getConfig().set("autosell.enabled", true);
         }

         this.plugin.saveConfig();
         var1.playSound(var1.getLocation(), Sound.UI_BUTTON_CLICK, 0.7F, 1.2F);
         var1.sendMessage(
            TextUtil.text("<yellow>Voucher Core Redeemable Auto-Sell is now " + (var18 ? "<green>ENABLED</green>" : "<red>DISABLED</red>") + ".</yellow>")
         );
         this.refresh();
      } else if (var2 == 23) {
         boolean var12 = this.plugin.getConfig().getBoolean("autosell.allow-permission", false);
         boolean var19 = !var12;
         this.plugin.getConfig().set("autosell.allow-permission", var19);
         this.plugin.saveConfig();
         var1.playSound(var1.getLocation(), Sound.UI_BUTTON_CLICK, 0.7F, 1.2F);
         var1.sendMessage(
            TextUtil.text("<yellow>Rank Permission Auto-Sell is now " + (var19 ? "<green>ENABLED</green>" : "<red>DISABLED</red>") + ".</yellow>")
         );
         this.refresh();
      } else if (var2 == 24) {
         boolean var13 = this.plugin.getConfig().getBoolean("autosell.free-for-all", false);
         boolean var20 = !var13;
         this.plugin.getConfig().set("autosell.free-for-all", var20);
         if (var20) {
            this.plugin.getConfig().set("autosell.enabled", true);
         }

         this.plugin.saveConfig();
         var1.playSound(var1.getLocation(), Sound.UI_BUTTON_CLICK, 0.7F, 1.2F);
         var1.sendMessage(TextUtil.text("<yellow>Free For All Auto-Sell is now " + (var20 ? "<green>ENABLED</green>" : "<red>DISABLED</red>") + ".</yellow>"));
         this.refresh();
      } else if (var2 == 31) {
         double var14 = this.plugin.getConfig().getDouble("autosell.buy-cost", 5000.0);
         double var6 = 0.0;
         if (var3 == ClickType.MIDDLE) {
            var6 = 10000.0;
         } else if (var3.isShiftClick()) {
            var6 = var3.isLeftClick() ? 2500.0 : -2500.0;
         } else {
            var6 = var3.isLeftClick() ? 500.0 : -500.0;
         }

         double var8 = Math.max(0.0, var14 + var6);
         this.plugin.getConfig().set("autosell.buy-cost", var8);
         this.plugin.saveConfig();
         var1.playSound(var1.getLocation(), Sound.UI_BUTTON_CLICK, 0.7F, 1.2F);
         this.refresh();
      } else if (var2 == 29) {
         String var15 = this.plugin.getConfig().getString("autosell.notification-mode", "ACTIONBAR").toUpperCase();
         String var21 = "ACTIONBAR".equals(var15) ? "CHAT" : ("CHAT".equals(var15) ? "NONE" : "ACTIONBAR");
         this.plugin.getConfig().set("autosell.notification-mode", var21);
         this.plugin.saveConfig();
         var1.playSound(var1.getLocation(), Sound.UI_BUTTON_CLICK, 0.7F, 1.2F);
         var1.sendMessage(TextUtil.text("<yellow>Auto-Sell notification mode set to <gold><bold>" + var21 + "</bold></gold>!</yellow>"));
         this.refresh();
      } else if (var2 == 33) {
         var1.openInventory(new VoucherCreatorGUI(this.plugin, this.itemFactory).getInventory());
         var1.playSound(var1.getLocation(), Sound.BLOCK_CHEST_OPEN, 0.8F, 1.2F);
      } else if (var2 == 49) {
         var1.playSound(var1.getLocation(), Sound.UI_BUTTON_CLICK, 0.7F, 0.8F);
         Plugin var22 = this.plugin;
         if (this.plugin instanceof SitakoGenPawnersPlugin) {
            SitakoGenPawnersPlugin var16 = (SitakoGenPawnersPlugin)var22;
            var1.openInventory(new BeaconSettingsGUI(var16, var16.getPriceManager(), var16.getGeneratorManager(), var16.getHologramManager()).getInventory());
         } else {
            var1.closeInventory();
         }
      }
   }
}
