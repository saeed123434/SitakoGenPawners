package com.sitakogenpawners.gui;

import com.sitakogenpawners.model.ForgeSession;
import com.sitakogenpawners.model.GeneratorRecipe;
import com.sitakogenpawners.util.TextUtil;
import java.util.ArrayList;
import java.util.List;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public class ForgeGUI implements InventoryHolder {
   private final ForgeSession session;
   private final Inventory inventory;

   public static Component getPageTitle(int var0) {
      return var0 == 2
         ? TextUtil.text("<dark_gray>⚡ <gradient:#ffd700:#ffaa00><bold>BEACON FORGE (PAGE 2: FUEL & ENERGY)</bold></gradient></dark_gray>")
         : TextUtil.text("<dark_gray>\ud83d\udee0 <gradient:#00f2fe:#4facfe><bold>BEACON FORGE (PAGE 1: DROPS & STORAGE)</bold></gradient></dark_gray>");
   }

   public ForgeGUI(ForgeSession var1) {
      this.session = var1;
      this.inventory = Bukkit.createInventory(this, 54, getPageTitle(var1.getPage()));
      this.refresh();
   }

   public Inventory getInventory() {
      return this.inventory;
   }

   public ForgeSession getSession() {
      return this.session;
   }

   public void refresh() {
      this.inventory.clear();
      if (this.session.getPage() == 1) {
         this.renderPageOne();
      } else {
         this.renderPageTwo();
      }
   }

   private void renderPageOne() {
      ItemStack var1 = this.createPane(Material.GRAY_STAINED_GLASS_PANE, "<dark_gray> </dark_gray>");
      ItemStack var2 = this.createPane(Material.BLACK_STAINED_GLASS_PANE, "<dark_gray> </dark_gray>");

      for (int var3 = 0; var3 < 18; var3++) {
         if (var3 == 4) {
            this.inventory.setItem(4, this.createCapacityItem());
         } else {
            this.inventory.setItem(var3, var3 % 2 == 0 ? var1 : var2);
         }
      }

      List var6 = this.session.getDropRoster();

      for (int var4 = 0; var4 < 18; var4++) {
         int var5 = 18 + var4;
         if (var4 < var6.size()) {
            this.inventory.setItem(var5, this.createDropItem((GeneratorRecipe)var6.get(var4), var4));
         } else {
            this.inventory.setItem(var5, this.createPane(Material.LIGHT_GRAY_STAINED_GLASS_PANE, "<dark_gray>[Empty Drop Slot]</dark_gray>"));
         }
      }

      for (int var7 = 36; var7 < 54; var7++) {
         if (var7 == 49) {
            this.inventory.setItem(49, this.createForgeBeaconItem());
         } else if (var7 == 51) {
            this.inventory.setItem(51, this.createSavePresetButton());
         } else if (var7 == 52) {
            this.inventory.setItem(52, this.createNextPageButton());
         } else if (var7 == 53) {
            this.inventory.setItem(53, this.createAddDropItem());
         } else {
            this.inventory.setItem(var7, var7 % 2 == 0 ? var1 : var2);
         }
      }
   }

   private void renderPageTwo() {
      ItemStack var1 = this.createPane(Material.ORANGE_STAINED_GLASS_PANE, "<dark_gray> </dark_gray>");
      ItemStack var2 = this.createPane(Material.BLACK_STAINED_GLASS_PANE, "<dark_gray> </dark_gray>");

      for (int var3 = 0; var3 < 54; var3++) {
         this.inventory.setItem(var3, var2);
      }

      for (int var4 = 0; var4 < 9; var4++) {
         if (var4 == 4) {
            this.inventory.setItem(4, this.createFuelOverviewItem());
         } else {
            this.inventory.setItem(var4, var1);
         }
      }

      this.inventory.setItem(20, this.createMaxFuelItem());
      this.inventory.setItem(22, this.createQuickFuelPresetsItem());
      this.inventory.setItem(24, this.createBurnRateItem());

      for (int var5 = 45; var5 < 54; var5++) {
         this.inventory.setItem(var5, var1);
      }

      this.inventory.setItem(45, this.createPreviousPageButton());
      this.inventory.setItem(49, this.createForgeBeaconItem());
      this.inventory.setItem(51, this.createSavePresetButton());
   }

   private ItemStack createFuelOverviewItem() {
      ItemStack var1 = new ItemStack(Material.NETHER_STAR);
      ItemMeta var2 = var1.getItemMeta();
      if (var2 != null) {
         var2.displayName(TextUtil.text("<gradient:#ffd700:#ffaa00><bold>⚡ GENERATOR ENERGY SYSTEM ⚡</bold></gradient>"));
         ArrayList var3 = new ArrayList();
         var3.add(TextUtil.text("<gray>Configure fuel requirements and burn rates</gray>"));
         var3.add(TextUtil.text("<gray>for this beacon generator blueprint.</gray>"));
         var3.add(TextUtil.text("<dark_gray>------------------------</dark_gray>"));
         var3.add(TextUtil.text("<yellow>Storage Capacity: <white><bold>" + this.session.getMaxCapacity() + "</bold></white> items</yellow>"));
         var3.add(TextUtil.text("<yellow>Max Fuel Capacity: <gold><bold>" + this.session.getMaxFuel() + "</bold></gold> energy units</yellow>"));
         var3.add(TextUtil.text("<yellow>Burn Rate: <red><bold>" + this.session.getBurnRate() + "</bold></red> unit(s) consumed per drop</yellow>"));
         var3.add(TextUtil.text("<dark_gray>------------------------</dark_gray>"));
         var3.add(TextUtil.text("<aqua>Adjust settings below using buttons or custom input!</aqua>"));
         var3.add(TextUtil.text("<gray>Developer: <gold><bold>saeed1389</bold></gold></gray>"));
         var2.lore(var3);
         var1.setItemMeta(var2);
      }

      return var1;
   }

   private ItemStack createMaxFuelItem() {
      ItemStack var1 = new ItemStack(Material.BLAZE_ROD);
      ItemMeta var2 = var1.getItemMeta();
      if (var2 != null) {
         var2.displayName(TextUtil.text("<gradient:#ffd700:#ff5500><bold>Max Fuel Capacity: " + this.session.getMaxFuel() + " Units</bold></gradient>"));
         ArrayList var3 = new ArrayList();
         var3.add(TextUtil.text("<gray>Controls the total energy this generator can hold.</gray>"));
         var3.add(TextUtil.text("<dark_gray>------------------------</dark_gray>"));
         var3.add(TextUtil.text("<green>◀ Left-Click: <white>+500 units</white></green>"));
         var3.add(TextUtil.text("<red>▶ Right-Click: <white>-500 units</white></red>"));
         var3.add(TextUtil.text("<aqua>⇧ Shift-Click: <white>Type custom number in chat</white></aqua>"));
         var2.lore(var3);
         var1.setItemMeta(var2);
      }

      return var1;
   }

   private ItemStack createBurnRateItem() {
      ItemStack var1 = new ItemStack(Material.FIRE_CHARGE);
      ItemMeta var2 = var1.getItemMeta();
      if (var2 != null) {
         var2.displayName(TextUtil.text("<gradient:#ff5500:#ff2200><bold>Fuel Usage Rate: " + this.session.getBurnRate() + " Unit(s) / Drop</bold></gradient>"));
         ArrayList var3 = new ArrayList();
         var3.add(TextUtil.text("<gray>Controls how much energy is consumed</gray>"));
         var3.add(TextUtil.text("<gray>each time this generator generates items.</gray>"));
         var3.add(TextUtil.text("<dark_gray>------------------------</dark_gray>"));
         var3.add(TextUtil.text("<green>◀ Left-Click: <white>+1 unit</white></green>"));
         var3.add(TextUtil.text("<red>▶ Right-Click: <white>-1 unit</white></red>"));
         var3.add(TextUtil.text("<aqua>⇧ Shift-Click: <white>Type custom number in chat</white></aqua>"));
         var2.lore(var3);
         var1.setItemMeta(var2);
      }

      return var1;
   }

   private ItemStack createQuickFuelPresetsItem() {
      ItemStack var1 = new ItemStack(Material.REDSTONE_BLOCK);
      ItemMeta var2 = var1.getItemMeta();
      if (var2 != null) {
         var2.displayName(TextUtil.text("<gradient:#00f2fe:#4facfe><bold>✦ Quick Energy Presets ✦</bold></gradient>"));
         ArrayList var3 = new ArrayList();
         var3.add(TextUtil.text("<gray>Quickly apply standard energy setups:</gray>"));
         var3.add(TextUtil.text("<dark_gray>------------------------</dark_gray>"));
         var3.add(TextUtil.text("<yellow>• Standard Eco: <white>1,000 max / 1 burn</white></yellow>"));
         var3.add(TextUtil.text("<yellow>• High-Capacity: <white>5,000 max / 2 burn</white></yellow>"));
         var3.add(TextUtil.text("<yellow>• Industrial Core: <white>25,000 max / 5 burn</white></yellow>"));
         var3.add(TextUtil.text("<dark_gray>------------------------</dark_gray>"));
         var3.add(TextUtil.text("<green>▶ Click to cycle through presets!</green>"));
         var2.lore(var3);
         var1.setItemMeta(var2);
      }

      return var1;
   }

   private ItemStack createNextPageButton() {
      ItemStack var1 = new ItemStack(Material.ARROW);
      ItemMeta var2 = var1.getItemMeta();
      if (var2 != null) {
         var2.displayName(TextUtil.text("<gradient:#ffd700:#ffaa00><bold>Next Page: Fuel & Energy Core ➡</bold></gradient>"));
         List var3 = List.of(
            TextUtil.text("<gray>Configure max fuel units and energy</gray>"),
            TextUtil.text("<gray>consumption burn rate for this blueprint.</gray>"),
            TextUtil.text("<dark_gray>------------------------</dark_gray>"),
            TextUtil.text("<yellow>▶ Click to view Page 2</yellow>")
         );
         var2.lore(var3);
         var1.setItemMeta(var2);
      }

      return var1;
   }

   private ItemStack createPreviousPageButton() {
      ItemStack var1 = new ItemStack(Material.ARROW);
      ItemMeta var2 = var1.getItemMeta();
      if (var2 != null) {
         var2.displayName(TextUtil.text("<gradient:#00f2fe:#4facfe><bold>⬅ Previous Page: Drops & Storage</bold></gradient>"));
         List var3 = List.of(
            TextUtil.text("<gray>Return to drop roster and capacity settings.</gray>"),
            TextUtil.text("<dark_gray>------------------------</dark_gray>"),
            TextUtil.text("<yellow>▶ Click to return to Page 1</yellow>")
         );
         var2.lore(var3);
         var1.setItemMeta(var2);
      }

      return var1;
   }

   private ItemStack createSavePresetButton() {
      ItemStack var1 = new ItemStack(Material.NETHER_STAR);
      ItemMeta var2 = var1.getItemMeta();
      if (var2 != null) {
         var2.displayName(TextUtil.text("<gradient:#ffd200:#f7971e><bold>✦ Save as Store Preset ✦</bold></gradient>"));
         ArrayList var3 = new ArrayList();
         var3.add(TextUtil.text("<gray>Save current beacon configuration</gray>"));
         var3.add(TextUtil.text("<gray>directly into /givebeacon presets!</gray>"));
         var3.add(TextUtil.text("<dark_gray>------------------------</dark_gray>"));
         var3.add(TextUtil.text("<yellow>Planned Capacity: <white><bold>" + this.session.getMaxCapacity() + "</bold></white></yellow>"));
         var3.add(TextUtil.text("<yellow>Configured Drops: <white><bold>" + this.session.getDropRoster().size() + "</bold></white> types</yellow>"));
         var3.add(
            TextUtil.text(
               "<yellow>Max Fuel: <gold><bold>" + this.session.getMaxFuel() + "</bold></gold> units (Burn: " + this.session.getBurnRate() + "/drop)</yellow>"
            )
         );
         var3.add(TextUtil.text("<dark_gray>------------------------</dark_gray>"));
         var3.add(TextUtil.text("<green>▶ Click to name & save preset</green>"));
         var2.lore(var3);
         var1.setItemMeta(var2);
      }

      return var1;
   }

   private ItemStack createCapacityItem() {
      ItemStack var1 = new ItemStack(Material.CHEST);
      ItemMeta var2 = var1.getItemMeta();
      if (var2 != null) {
         var2.displayName(TextUtil.text("<gradient:#ffd700:#ffaa00><bold>Max Storage Capacity</bold></gradient>"));
         ArrayList var3 = new ArrayList();
         var3.add(TextUtil.text("<gray>Configured Capacity: <yellow><bold>" + this.session.getMaxCapacity() + "</bold></yellow> items</gray>"));
         var3.add(TextUtil.text("<dark_gray>------------------------</dark_gray>"));
         var3.add(TextUtil.text("<green>◀ Left-Click: <white>+100</white></green>"));
         var3.add(TextUtil.text("<red>▶ Right-Click: <white>-100</white></red>"));
         var3.add(TextUtil.text("<aqua>⇧ Shift-Click: <white>Type custom number in chat</white></aqua>"));
         var2.lore(var3);
         var1.setItemMeta(var2);
      }

      return var1;
   }

   private ItemStack createDropItem(GeneratorRecipe var1, int var2) {
      ItemStack var3 = var1.hasCustomTemplate() ? var1.getItemTemplate() : new ItemStack(var1.getMaterial());
      var3.setAmount(Math.max(1, Math.min(64, var1.getAmount())));
      ItemMeta var4 = var3.getItemMeta();
      if (var4 != null) {
         var4.displayName(var1.getDisplayNameComponent());
         ArrayList var5 = new ArrayList();
         var5.add(
            TextUtil.text(
               "<yellow>Drop Rate: <white><bold>"
                  + var1.getAmount()
                  + "x</bold></white> every <gold><bold>"
                  + var1.getIntervalSeconds()
                  + "s</bold></gold></yellow>"
            )
         );
         var5.add(TextUtil.text("<aqua>Probability: <white><bold>" + var1.getChancePercent() + "%</bold></white></aqua>"));
         if (var1.hasCustomTemplate()) {
            var5.add(TextUtil.text("<light_purple>✦ Custom Item (Metadata & NBT Preserved)</light_purple>"));
         }

         var5.add(TextUtil.text("<dark_gray>------------------------</dark_gray>"));
         var5.add(TextUtil.text("<red>▶ Click to remove from roster</red>"));
         var4.lore(var5);
         var3.setItemMeta(var4);
      }

      return var3;
   }

   private ItemStack createForgeBeaconItem() {
      ItemStack var1 = new ItemStack(Material.BEACON);
      ItemMeta var2 = var1.getItemMeta();
      if (var2 != null) {
         var2.displayName(TextUtil.text("<gradient:#55ffff:#00aaff><bold>Forge & Receive Beacon</bold></gradient>"));
         ArrayList var3 = new ArrayList();
         var3.add(TextUtil.text("<gray>Finalize configuration and receive</gray>"));
         var3.add(TextUtil.text("<gray>the custom generator item.</gray>"));
         var3.add(TextUtil.text("<dark_gray>------------------------</dark_gray>"));
         var3.add(TextUtil.text("<yellow>Planned Capacity: <white><bold>" + this.session.getMaxCapacity() + "</bold></white></yellow>"));
         var3.add(TextUtil.text("<yellow>Configured Drops: <white><bold>" + this.session.getDropRoster().size() + "</bold></white> types</yellow>"));
         var3.add(
            TextUtil.text(
               "<yellow>Max Fuel: <gold><bold>" + this.session.getMaxFuel() + "</bold></gold> units (Burn: " + this.session.getBurnRate() + "/drop)</yellow>"
            )
         );
         var3.add(TextUtil.text("<dark_gray>------------------------</dark_gray>"));
         var3.add(TextUtil.text("<green>▶ Click to forge beacon!</green>"));
         var2.lore(var3);
         var1.setItemMeta(var2);
      }

      return var1;
   }

   private ItemStack createAddDropItem() {
      ItemStack var1 = new ItemStack(Material.EMERALD);
      ItemMeta var2 = var1.getItemMeta();
      if (var2 != null) {
         var2.displayName(TextUtil.text("<green><bold>+ Add New Drop</bold></green>"));
         ArrayList var3 = new ArrayList();
         var3.add(TextUtil.text("<gray>Click to open the interactive Drop Editor!</gray>"));
         var3.add(TextUtil.text("<dark_gray>------------------------</dark_gray>"));
         var3.add(TextUtil.text("<yellow>• Select item from inventory or presets</yellow>"));
         var3.add(TextUtil.text("<yellow>• Configure amount, time & chance</yellow>"));
         var3.add(TextUtil.text("<yellow>• Live preview before adding</yellow>"));
         var3.add(TextUtil.text("<dark_gray>------------------------</dark_gray>"));
         var3.add(TextUtil.text("<green>▶ Click to configure drop</green>"));
         var2.lore(var3);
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
}
