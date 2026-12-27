package com.sitakogenpawners.gui;

import com.sitakogenpawners.SitakoGenPawnersPlugin;
import com.sitakogenpawners.util.TextUtil;
import java.util.ArrayList;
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

public class FuelSettingsGUI implements InventoryHolder {
   private final Plugin plugin;
   private final Inventory inventory;

   public FuelSettingsGUI(Plugin var1) {
      this.plugin = var1;
      this.inventory = Bukkit.createInventory(
         this, 45, TextUtil.text("<dark_gray>⚡ <gradient:#ffd700:#ff5500><bold>FUEL & ENERGY CONFIG</bold></gradient></dark_gray>")
      );
      this.refresh();
   }

   public Inventory getInventory() {
      return this.inventory;
   }

   public void refresh() {
      this.inventory.clear();
      ItemStack var1 = this.createPane(Material.BLACK_STAINED_GLASS_PANE, "<dark_gray> </dark_gray>");
      ItemStack var2 = this.createPane(Material.ORANGE_STAINED_GLASS_PANE, "<dark_gray> </dark_gray>");

      for (int var3 = 0; var3 < 45; var3++) {
         this.inventory.setItem(var3, var1);
      }

      this.inventory.setItem(0, var2);
      this.inventory.setItem(8, var2);
      this.inventory.setItem(36, var2);
      this.inventory.setItem(44, var2);
      this.inventory.setItem(11, this.createMasterToggleItem());
      this.inventory.setItem(13, this.createModeItem());
      this.inventory.setItem(15, this.createBurnRateItem());
      this.inventory.setItem(22, this.createOpenCreatorItem());
      this.inventory.setItem(31, this.createMoneySettingsItem());
      this.inventory.setItem(36, this.createReturnButton());
   }

   private ItemStack createMasterToggleItem() {
      boolean var1 = this.plugin.getConfig().getBoolean("fuel.enabled", false);
      ItemStack var2 = new ItemStack(var1 ? Material.LAVA_BUCKET : Material.BUCKET);
      ItemMeta var3 = var2.getItemMeta();
      if (var3 != null) {
         var3.displayName(TextUtil.text("<gold><bold>Fuel Requirement System</bold></gold>"));
         ArrayList var4 = new ArrayList();
         var4.add(
            TextUtil.text(
               "<gray>Status: " + (var1 ? "<green><bold>ENABLED (Required)</bold></green>" : "<red><bold>DISABLED (Unlimited)</bold></red>") + "</gray>"
            )
         );
         var4.add(TextUtil.text("<gray>When enabled, beacon generators consume fuel</gray>"));
         var4.add(TextUtil.text("<gray>and pause generation when energy reaches 0.</gray>"));
         var4.add(TextUtil.text("<dark_gray>------------------------</dark_gray>"));
         var4.add(TextUtil.text("<yellow>▶ Click to toggle setting!</yellow>"));
         var3.lore(var4);
         var2.setItemMeta(var3);
      }

      return var2;
   }

   private ItemStack createModeItem() {
      String var1 = this.plugin.getConfig().getString("fuel.mode", "BOTH").toUpperCase();
      ItemStack var2 = new ItemStack(Material.COMPARATOR);
      ItemMeta var3 = var2.getItemMeta();
      if (var3 != null) {
         var3.displayName(TextUtil.text("<yellow><bold>Fuel Acceptance Mode</bold></yellow>"));
         ArrayList var4 = new ArrayList();
         var4.add(TextUtil.text("<gray>Active Mode: <gold><bold>" + var1 + "</bold></gold></gray>"));
         var4.add(TextUtil.text("<dark_gray>------------------------</dark_gray>"));
         var4.add(TextUtil.text(" <gray>• <white>BOTH</white>: <aqua>Items & Vault Money recharge allowed</aqua></gray>"));
         var4.add(TextUtil.text(" <gray>• <white>ITEMS</white>: <green>Physical Fuel Batteries only</green></gray>"));
         var4.add(TextUtil.text(" <gray>• <white>MONEY</white>: <gold>Vault Currency recharge only</gold></gray>"));
         var4.add(TextUtil.text("<dark_gray>------------------------</dark_gray>"));
         var4.add(TextUtil.text("<yellow>▶ Click to cycle acceptance mode!</yellow>"));
         var3.lore(var4);
         var2.setItemMeta(var3);
      }

      return var2;
   }

   private ItemStack createBurnRateItem() {
      int var1 = this.plugin.getConfig().getInt("fuel.burn-per-drop", 1);
      ItemStack var2 = new ItemStack(Material.FLINT_AND_STEEL);
      ItemMeta var3 = var2.getItemMeta();
      if (var3 != null) {
         var3.displayName(TextUtil.text("<gold><bold>Energy Consumption Rate</bold></gold>"));
         ArrayList var4 = new ArrayList();
         var4.add(TextUtil.text("<gray>Burn Rate: <yellow><bold>" + var1 + " Unit(s)</bold></yellow> per drop event</gray>"));
         var4.add(TextUtil.text("<dark_gray>------------------------</dark_gray>"));
         var4.add(TextUtil.text("<green>◀ Left-Click: <white>+1 Unit</white></green>"));
         var4.add(TextUtil.text("<red>▶ Right-Click: <white>-1 Unit</white></red>"));
         var3.lore(var4);
         var2.setItemMeta(var3);
      }

      return var2;
   }

   private ItemStack createOpenCreatorItem() {
      ItemStack var1 = new ItemStack(Material.BLAZE_ROD);
      ItemMeta var2 = var1.getItemMeta();
      if (var2 != null) {
         var2.displayName(TextUtil.text("<gradient:#ffd700:#ff5500><bold>⚡ Forge Fuel Cells & Batteries ⚡</bold></gradient>"));
         ArrayList var3 = new ArrayList();
         var3.add(TextUtil.text("<gray>Open the interactive creator to forge custom</gray>"));
         var3.add(TextUtil.text("<gray>consumable Fuel Cells with custom energy values.</gray>"));
         var3.add(TextUtil.text("<dark_gray>------------------------</dark_gray>"));
         var3.add(TextUtil.text("<green>▶ Click to open Fuel Creator GUI!</green>"));
         var2.lore(var3);
         var1.setItemMeta(var2);
      }

      return var1;
   }

   private ItemStack createMoneySettingsItem() {
      double var1 = this.plugin.getConfig().getDouble("fuel.money-cost-per-charge", 500.0);
      int var3 = this.plugin.getConfig().getInt("fuel.energy-per-money-charge", 500);
      ItemStack var4 = new ItemStack(Material.GOLD_INGOT);
      ItemMeta var5 = var4.getItemMeta();
      if (var5 != null) {
         var5.displayName(TextUtil.text("<yellow><bold>Money Recharge Settings</bold></yellow>"));
         ArrayList var6 = new ArrayList();
         var6.add(TextUtil.text("<gray>Recharge Cost: <gold><bold>$" + String.format("%.2f", var1) + "</bold></gold></gray>"));
         var6.add(TextUtil.text("<gray>Units Granted: <aqua><bold>+" + var3 + " Units</bold></aqua></gray>"));
         var6.add(TextUtil.text("<dark_gray>------------------------</dark_gray>"));
         var6.add(TextUtil.text("<green>◀ Left-Click: <white>+$100 Cost</white></green>"));
         var6.add(TextUtil.text("<red>▶ Right-Click: <white>-$100 Cost</white></red>"));
         var5.lore(var6);
         var4.setItemMeta(var5);
      }

      return var4;
   }

   private ItemStack createReturnButton() {
      ItemStack var1 = new ItemStack(Material.ARROW);
      ItemMeta var2 = var1.getItemMeta();
      if (var2 != null) {
         var2.displayName(TextUtil.text("<red><bold>◀ Return to System Settings</bold></red>"));
         var1.setItemMeta(var2);
      }

      return var1;
   }

   public void handleClick(Player var1, int var2, ClickType var3) {
      if (var2 == 11) {
         boolean var4 = this.plugin.getConfig().getBoolean("fuel.enabled", false);
         this.plugin.getConfig().set("fuel.enabled", !var4);
         this.plugin.saveConfig();
         var1.playSound(var1.getLocation(), Sound.UI_BUTTON_CLICK, 0.8F, !var4 ? 1.5F : 0.8F);
         var1.sendMessage(
            TextUtil.text(
               !var4
                  ? "<green>✔ Fuel system is now <bold>ENABLED</bold> server-wide!</green>"
                  : "<yellow>✔ Fuel system has been <bold>DISABLED</bold>.</yellow>"
            )
         );
         this.refresh();
      } else if (var2 == 13) {
         String var10000;
         label63: {
            String var8 = this.plugin.getConfig().getString("fuel.mode", "BOTH").toUpperCase();
            switch (var8.hashCode()) {
               case 2044801:
                  if (var8.equals("BOTH")) {
                     var10000 = "ITEMS";
                     break label63;
                  }
                  break;
               case 69988256:
                  if (var8.equals("ITEMS")) {
                     var10000 = "MONEY";
                     break label63;
                  }
            }

            var10000 = "BOTH";
         }

         String var5 = var10000;
         this.plugin.getConfig().set("fuel.mode", var5);
         this.plugin.saveConfig();
         var1.playSound(var1.getLocation(), Sound.UI_BUTTON_CLICK, 0.8F, 1.2F);
         var1.sendMessage(TextUtil.text("<green>✔ Fuel mode set to <gold><bold>" + var5 + "</bold></gold>!</green>"));
         this.refresh();
      } else if (var2 == 15) {
         int var9 = this.plugin.getConfig().getInt("fuel.burn-per-drop", 1);
         int var13 = var3.isLeftClick() ? Math.min(20, var9 + 1) : Math.max(1, var9 - 1);
         this.plugin.getConfig().set("fuel.burn-per-drop", var13);
         this.plugin.saveConfig();
         var1.playSound(var1.getLocation(), Sound.UI_BUTTON_CLICK, 0.8F, 1.2F);
         this.refresh();
      } else if (var2 == 22) {
         Plugin var14 = this.plugin;
         if (this.plugin instanceof SitakoGenPawnersPlugin) {
            SitakoGenPawnersPlugin var10 = (SitakoGenPawnersPlugin)var14;
            var1.openInventory(new FuelCreatorGUI(var10, var10.getItemFactory()).getInventory());
            var1.playSound(var1.getLocation(), Sound.BLOCK_ANVIL_USE, 0.8F, 1.2F);
         }
      } else if (var2 == 31) {
         double var11 = this.plugin.getConfig().getDouble("fuel.money-cost-per-charge", 500.0);
         double var6 = var3.isLeftClick() ? var11 + 100.0 : Math.max(0.0, var11 - 100.0);
         this.plugin.getConfig().set("fuel.money-cost-per-charge", var6);
         this.plugin.saveConfig();
         var1.playSound(var1.getLocation(), Sound.UI_BUTTON_CLICK, 0.8F, 1.2F);
         this.refresh();
      } else if (var2 == 36) {
         Plugin var15 = this.plugin;
         if (this.plugin instanceof SitakoGenPawnersPlugin) {
            SitakoGenPawnersPlugin var12 = (SitakoGenPawnersPlugin)var15;
            var1.openInventory(new BeaconSettingsGUI(var12, var12.getPriceManager(), var12.getGeneratorManager(), var12.getHologramManager(), 1).getInventory());
            var1.playSound(var1.getLocation(), Sound.UI_BUTTON_CLICK, 0.8F, 0.9F);
         }
      }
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
}
