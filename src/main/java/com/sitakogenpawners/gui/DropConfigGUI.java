package com.sitakogenpawners.gui;

import com.sitakogenpawners.manager.PriceManager;
import com.sitakogenpawners.model.ForgeSession;
import com.sitakogenpawners.model.GeneratorRecipe;
import com.sitakogenpawners.util.TextUtil;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public class DropConfigGUI implements InventoryHolder {
   private final ForgeSession session;
   private final PriceManager priceManager;
   private final Inventory inventory;
   private Material material = Material.DIAMOND;
   private ItemStack templateItem = null;
   private int amount = 1;
   private int intervalSeconds = 5;
   private double chancePercent = 100.0;
   private static final Map<Integer, Material> QUICK_MATERIALS = new LinkedHashMap<>();

   static {
      QUICK_MATERIALS.put(27, Material.COAL);
      QUICK_MATERIALS.put(28, Material.IRON_INGOT);
      QUICK_MATERIALS.put(29, Material.GOLD_INGOT);
      QUICK_MATERIALS.put(30, Material.REDSTONE);
      QUICK_MATERIALS.put(31, Material.LAPIS_LAZULI);
      QUICK_MATERIALS.put(32, Material.DIAMOND);
      QUICK_MATERIALS.put(33, Material.EMERALD);
      QUICK_MATERIALS.put(34, Material.NETHERITE_INGOT);
      QUICK_MATERIALS.put(35, Material.NETHER_STAR);
   }

   public DropConfigGUI(ForgeSession var1, PriceManager var2) {
      this.session = var1;
      this.priceManager = var2;
      this.inventory = Bukkit.createInventory(
         this, 54, TextUtil.text("<dark_gray>⚙ <gradient:#ff7e5f:#feb47b><bold>DROP ROSTER CONFIGURATOR</bold></gradient></dark_gray>")
      );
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
      ItemStack var1 = this.createPane(Material.BLACK_STAINED_GLASS_PANE, "<dark_gray> </dark_gray>");

      for (int var2 = 0; var2 < 54; var2++) {
         this.inventory.setItem(var2, var1);
      }

      this.inventory.setItem(4, this.createPreviewItem());
      this.inventory.setItem(10, this.createMaterialInfoItem());
      this.inventory.setItem(12, this.createAmountControlItem());
      this.inventory.setItem(14, this.createIntervalControlItem());
      this.inventory.setItem(16, this.createChanceControlItem());
      this.inventory
         .setItem(
            19,
            this.createActionButton(
               Material.RED_STAINED_GLASS_PANE, "<red><bold>-1 Amount</bold></red>", List.of(TextUtil.text("<gray>Decrease amount by 1</gray>"))
            )
         );
      this.inventory
         .setItem(
            20,
            this.createActionButton(
               Material.LIME_STAINED_GLASS_PANE, "<green><bold>+1 Amount</bold></green>", List.of(TextUtil.text("<gray>Increase amount by 1</gray>"))
            )
         );
      this.inventory
         .setItem(
            21, this.createActionButton(Material.EMERALD, "<green><bold>+5 Amount</bold></green>", List.of(TextUtil.text("<gray>Increase amount by 5</gray>")))
         );
      this.inventory
         .setItem(
            23,
            this.createActionButton(
               Material.RED_STAINED_GLASS_PANE, "<red><bold>-5s Time</bold></red>", List.of(TextUtil.text("<gray>Decrease interval by 5 seconds</gray>"))
            )
         );
      this.inventory
         .setItem(
            24,
            this.createActionButton(
               Material.LIME_STAINED_GLASS_PANE, "<green><bold>+5s Time</bold></green>", List.of(TextUtil.text("<gray>Increase interval by 5 seconds</gray>"))
            )
         );
      this.inventory
         .setItem(
            25,
            this.createActionButton(
               Material.CLOCK, "<aqua><bold>+30s Time</bold></aqua>", List.of(TextUtil.text("<gray>Increase interval by 30 seconds</gray>"))
            )
         );

      for (Entry var4 : QUICK_MATERIALS.entrySet()) {
         this.inventory.setItem((Integer)var4.getKey(), this.createQuickPickItem((Material)var4.getValue()));
      }

      this.inventory
         .setItem(36, this.createPresetButton(Material.FEATHER, "<yellow><bold>1s</bold></yellow> <gray>(Ultra-Fast)</gray>", "Set interval to 1 second"));
      this.inventory.setItem(37, this.createPresetButton(Material.SUGAR, "<yellow><bold>5s</bold></yellow> <gray>(Fast)</gray>", "Set interval to 5 seconds"));
      this.inventory
         .setItem(38, this.createPresetButton(Material.COMPASS, "<yellow><bold>10s</bold></yellow> <gray>(Standard)</gray>", "Set interval to 10 seconds"));
      this.inventory
         .setItem(39, this.createPresetButton(Material.REPEATER, "<yellow><bold>30s</bold></yellow> <gray>(Moderate)</gray>", "Set interval to 30 seconds"));
      this.inventory
         .setItem(40, this.createPresetButton(Material.COMPARATOR, "<yellow><bold>60s</bold></yellow> <gray>(Slow)</gray>", "Set interval to 60 seconds"));
      this.inventory
         .setItem(
            41, this.createPresetButton(Material.EXPERIENCE_BOTTLE, "<aqua><bold>100%</bold></aqua> <gray>Chance</gray>", "Guaranteed drop every interval")
         );
      this.inventory
         .setItem(42, this.createPresetButton(Material.EXPERIENCE_BOTTLE, "<aqua><bold>75%</bold></aqua> <gray>Chance</gray>", "High probability (3 in 4)"));
      this.inventory
         .setItem(43, this.createPresetButton(Material.EXPERIENCE_BOTTLE, "<aqua><bold>50%</bold></aqua> <gray>(Half)</gray>", "Medium probability (1 in 2)"));
      this.inventory
         .setItem(44, this.createPresetButton(Material.EXPERIENCE_BOTTLE, "<aqua><bold>10%</bold></aqua> <gray>(Rare)</gray>", "Rare probability (1 in 10)"));
      this.inventory.setItem(45, this.createCancelButton());
      this.inventory.setItem(49, this.createConfirmButton());
   }

   private ItemStack createPreviewItem() {
      ItemStack var1 = this.templateItem != null ? this.templateItem.clone() : new ItemStack(this.material);
      var1.setAmount(Math.max(1, Math.min(64, this.amount)));
      ItemMeta var2 = var1.getItemMeta();
      if (var2 != null) {
         String var3 = this.getSelectedName();
         var2.displayName(TextUtil.text("<gradient:#00ffff:#0088ff><bold>⭐ PREVIEW: " + var3 + "</bold></gradient>"));
         ArrayList var4 = new ArrayList();
         var4.add(TextUtil.text("<gray>Amount: <white><bold>" + this.amount + "x</bold></white></gray>"));
         var4.add(TextUtil.text("<gray>Interval: <gold><bold>" + this.intervalSeconds + "s</bold></gold></gray>"));
         var4.add(TextUtil.text("<gray>Drop Chance: <aqua><bold>" + this.formatChance(this.chancePercent) + "%</bold></aqua></gray>"));
         if (this.templateItem != null && this.templateItem.hasItemMeta() && this.templateItem.getItemMeta().hasDisplayName()) {
            var4.add(TextUtil.text("<light_purple>• Custom Item Name & Metadata Preserved!</light_purple>"));
         }

         var4.add(TextUtil.text("<dark_gray>------------------------</dark_gray>"));
         var4.add(
            TextUtil.text(
               "<yellow>Summary: <white>Spawns "
                  + this.amount
                  + "x "
                  + var3
                  + " every "
                  + this.intervalSeconds
                  + "s ("
                  + this.formatChance(this.chancePercent)
                  + "% chance)</white></yellow>"
            )
         );
         var4.add(TextUtil.text("<dark_gray>------------------------</dark_gray>"));
         var4.add(TextUtil.text("<green>✔ Click 'Confirm & Add Drop' below when ready!</green>"));
         var2.lore(var4);
         var1.setItemMeta(var2);
      }

      return var1;
   }

   private ItemStack createMaterialInfoItem() {
      ItemStack var1 = this.templateItem != null ? this.templateItem.clone() : new ItemStack(this.material);
      ItemMeta var2 = var1.getItemMeta();
      if (var2 != null) {
         String var3 = this.getSelectedName();
         var2.displayName(TextUtil.text("<gold><bold>Selected Item: " + var3 + "</bold></gold>"));
         ArrayList var4 = new ArrayList();
         var4.add(TextUtil.text("<gray>Current Material: <yellow>" + this.material.name() + "</yellow></gray>"));
         if (this.templateItem != null && this.templateItem.hasItemMeta() && this.templateItem.getItemMeta().hasDisplayName()) {
            var4.add(TextUtil.text("<light_purple>• Custom Name: " + var3 + "</light_purple>"));
         }

         var4.add(TextUtil.text("<dark_gray>------------------------</dark_gray>"));
         var4.add(TextUtil.text("<aqua>▶ Click ANY item in your inventory below</aqua>"));
         var4.add(TextUtil.text("<gray>to select custom items with custom names!</gray>"));
         var4.add(TextUtil.text("<dark_gray>------------------------</dark_gray>"));
         var4.add(TextUtil.text("<yellow>Or click any popular preset on Row 4.</yellow>"));
         var2.lore(var4);
         var1.setItemMeta(var2);
      }

      return var1;
   }

   private ItemStack createAmountControlItem() {
      ItemStack var1 = new ItemStack(Material.HOPPER);
      var1.setAmount(Math.max(1, Math.min(64, this.amount)));
      ItemMeta var2 = var1.getItemMeta();
      if (var2 != null) {
         var2.displayName(TextUtil.text("<gold><bold>Drop Amount: " + this.amount + "x</bold></gold>"));
         ArrayList var3 = new ArrayList();
         var3.add(TextUtil.text("<gray>Controls how many items spawn per cycle.</gray>"));
         var3.add(TextUtil.text("<dark_gray>------------------------</dark_gray>"));
         var3.add(TextUtil.text("<green>◀ Left-Click: <white>+1</white></green>"));
         var3.add(TextUtil.text("<red>▶ Right-Click: <white>-1</white></red>"));
         var3.add(TextUtil.text("<green>⇧ Shift + Left: <white>+5</white></green>"));
         var3.add(TextUtil.text("<red>⇧ Shift + Right: <white>-5</white></red>"));
         var2.lore(var3);
         var1.setItemMeta(var2);
      }

      return var1;
   }

   private ItemStack createIntervalControlItem() {
      ItemStack var1 = new ItemStack(Material.CLOCK);
      ItemMeta var2 = var1.getItemMeta();
      if (var2 != null) {
         var2.displayName(TextUtil.text("<gold><bold>Drop Interval: " + this.intervalSeconds + "s</bold></gold>"));
         ArrayList var3 = new ArrayList();
         var3.add(TextUtil.text("<gray>Frequency of drop attempts in seconds.</gray>"));
         var3.add(TextUtil.text("<dark_gray>------------------------</dark_gray>"));
         var3.add(TextUtil.text("<green>◀ Left-Click: <white>+1s</white></green>"));
         var3.add(TextUtil.text("<red>▶ Right-Click: <white>-1s</white></red>"));
         var3.add(TextUtil.text("<green>⇧ Shift + Left: <white>+5s</white></green>"));
         var3.add(TextUtil.text("<red>⇧ Shift + Right: <white>-5s</white></red>"));
         var3.add(TextUtil.text("<aqua>Middle-Click: <white>+30s</white></aqua>"));
         var2.lore(var3);
         var1.setItemMeta(var2);
      }

      return var1;
   }

   private ItemStack createChanceControlItem() {
      ItemStack var1 = new ItemStack(Material.EXPERIENCE_BOTTLE);
      ItemMeta var2 = var1.getItemMeta();
      if (var2 != null) {
         var2.displayName(TextUtil.text("<aqua><bold>Drop Chance: " + this.formatChance(this.chancePercent) + "%</bold></aqua>"));
         ArrayList var3 = new ArrayList();
         var3.add(TextUtil.text("<gray>Probability that the item spawns on each cycle.</gray>"));
         var3.add(TextUtil.text("<dark_gray>------------------------</dark_gray>"));
         var3.add(TextUtil.text("<green>◀ Left-Click: <white>+5%</white></green>"));
         var3.add(TextUtil.text("<red>▶ Right-Click: <white>-5%</white></red>"));
         var3.add(TextUtil.text("<green>⇧ Shift + Left: <white>+25%</white></green>"));
         var3.add(TextUtil.text("<red>⇧ Shift + Right: <white>-25%</white></red>"));
         var2.lore(var3);
         var1.setItemMeta(var2);
      }

      return var1;
   }

   private ItemStack createQuickPickItem(Material var1) {
      ItemStack var2 = new ItemStack(var1);
      ItemMeta var3 = var2.getItemMeta();
      if (var3 != null) {
         var3.displayName(TextUtil.text("<gold><bold>" + this.friendlyName(var1) + "</bold></gold>"));
         ArrayList var4 = new ArrayList();
         var4.add(TextUtil.text("<gray>Quick-picker preset item.</gray>"));
         var4.add(TextUtil.text("<dark_gray>------------------------</dark_gray>"));
         if (this.material == var1 && this.templateItem == null) {
            var4.add(TextUtil.text("<green>✔ Currently Selected!</green>"));
         } else {
            var4.add(TextUtil.text("<yellow>▶ Click to select this material</yellow>"));
         }

         var3.lore(var4);
         var2.setItemMeta(var3);
      }

      return var2;
   }

   private ItemStack createActionButton(Material var1, String var2, List<Component> var3) {
      ItemStack var4 = new ItemStack(var1);
      ItemMeta var5 = var4.getItemMeta();
      if (var5 != null) {
         var5.displayName(TextUtil.text(var2));
         var5.lore(var3);
         var4.setItemMeta(var5);
      }

      return var4;
   }

   private ItemStack createPresetButton(Material var1, String var2, String var3) {
      ItemStack var4 = new ItemStack(var1);
      ItemMeta var5 = var4.getItemMeta();
      if (var5 != null) {
         var5.displayName(TextUtil.text(var2));
         ArrayList var6 = new ArrayList();
         var6.add(TextUtil.text("<gray>" + var3 + "</gray>"));
         var6.add(TextUtil.text("<yellow>▶ Click to apply preset</yellow>"));
         var5.lore(var6);
         var4.setItemMeta(var5);
      }

      return var4;
   }

   private ItemStack createCancelButton() {
      ItemStack var1 = new ItemStack(Material.RED_CONCRETE);
      ItemMeta var2 = var1.getItemMeta();
      if (var2 != null) {
         var2.displayName(TextUtil.text("<red><bold>✖ Cancel & Return</bold></red>"));
         List var3 = List.of(
            TextUtil.text("<gray>Return to Beacon Forge without adding a drop.</gray>"),
            TextUtil.text("<dark_gray>------------------------</dark_gray>"),
            TextUtil.text("<red>▶ Click to return</red>")
         );
         var2.lore(var3);
         var1.setItemMeta(var2);
      }

      return var1;
   }

   private ItemStack createConfirmButton() {
      ItemStack var1 = new ItemStack(Material.EMERALD_BLOCK);
      ItemMeta var2 = var1.getItemMeta();
      if (var2 != null) {
         var2.displayName(TextUtil.text("<gradient:#00ff88:#00aa44><bold>✔ Confirm & Add Drop</bold></gradient>"));
         List var3 = List.of(
            TextUtil.text("<gray>Adds <white><bold>" + this.amount + "x " + this.getSelectedName() + "</bold></white> to the roster.</gray>"),
            TextUtil.text(
               "<gray>Interval: <gold>" + this.intervalSeconds + "s</gold> | Chance: <aqua>" + this.formatChance(this.chancePercent) + "%</aqua></gray>"
            ),
            TextUtil.text("<dark_gray>------------------------</dark_gray>"),
            TextUtil.text("<green>▶ Click to finalize and return to Forge</green>")
         );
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

   public void handleClick(Player var1, int var2, ClickType var3) {
      if (var2 == 45) {
         var1.playSound(var1.getLocation(), Sound.UI_BUTTON_CLICK, 0.7F, 0.8F);
         var1.openInventory(new ForgeGUI(this.session).getInventory());
      } else if (var2 != 49) {
         if (var2 == 12) {
            if (var3.isShiftClick()) {
               this.adjustAmount(var3.isLeftClick() ? 5 : -5);
            } else {
               this.adjustAmount(var3.isLeftClick() ? 1 : -1);
            }

            var1.playSound(var1.getLocation(), Sound.UI_BUTTON_CLICK, 0.7F, 1.2F);
            this.refresh();
         } else if (var2 == 14) {
            if (var3 == ClickType.MIDDLE) {
               this.adjustInterval(30);
            } else if (var3.isShiftClick()) {
               this.adjustInterval(var3.isLeftClick() ? 5 : -5);
            } else {
               this.adjustInterval(var3.isLeftClick() ? 1 : -1);
            }

            var1.playSound(var1.getLocation(), Sound.UI_BUTTON_CLICK, 0.7F, 1.2F);
            this.refresh();
         } else if (var2 == 16) {
            if (var3.isShiftClick()) {
               this.adjustChance(var3.isLeftClick() ? 25.0 : -25.0);
            } else {
               this.adjustChance(var3.isLeftClick() ? 5.0 : -5.0);
            }

            var1.playSound(var1.getLocation(), Sound.UI_BUTTON_CLICK, 0.7F, 1.2F);
            this.refresh();
         } else if (var2 == 19) {
            this.adjustAmount(-1);
            var1.playSound(var1.getLocation(), Sound.UI_BUTTON_CLICK, 0.7F, 0.9F);
            this.refresh();
         } else if (var2 == 20) {
            this.adjustAmount(1);
            var1.playSound(var1.getLocation(), Sound.UI_BUTTON_CLICK, 0.7F, 1.2F);
            this.refresh();
         } else if (var2 == 21) {
            this.adjustAmount(5);
            var1.playSound(var1.getLocation(), Sound.UI_BUTTON_CLICK, 0.7F, 1.4F);
            this.refresh();
         } else if (var2 == 23) {
            this.adjustInterval(-5);
            var1.playSound(var1.getLocation(), Sound.UI_BUTTON_CLICK, 0.7F, 0.9F);
            this.refresh();
         } else if (var2 == 24) {
            this.adjustInterval(5);
            var1.playSound(var1.getLocation(), Sound.UI_BUTTON_CLICK, 0.7F, 1.2F);
            this.refresh();
         } else if (var2 == 25) {
            this.adjustInterval(30);
            var1.playSound(var1.getLocation(), Sound.UI_BUTTON_CLICK, 0.7F, 1.4F);
            this.refresh();
         } else if (QUICK_MATERIALS.containsKey(var2)) {
            this.material = QUICK_MATERIALS.get(var2);
            this.templateItem = null;
            if (this.priceManager != null) {
               this.priceManager.trackMaterial(this.material);
            }

            var1.playSound(var1.getLocation(), Sound.ENTITY_ITEM_PICKUP, 0.8F, 1.2F);
            this.refresh();
         } else if (var2 == 36) {
            this.setInterval(1);
            var1.playSound(var1.getLocation(), Sound.UI_BUTTON_CLICK, 0.7F, 1.2F);
            this.refresh();
         } else if (var2 == 37) {
            this.setInterval(5);
            var1.playSound(var1.getLocation(), Sound.UI_BUTTON_CLICK, 0.7F, 1.2F);
            this.refresh();
         } else if (var2 == 38) {
            this.setInterval(10);
            var1.playSound(var1.getLocation(), Sound.UI_BUTTON_CLICK, 0.7F, 1.2F);
            this.refresh();
         } else if (var2 == 39) {
            this.setInterval(30);
            var1.playSound(var1.getLocation(), Sound.UI_BUTTON_CLICK, 0.7F, 1.2F);
            this.refresh();
         } else if (var2 == 40) {
            this.setInterval(60);
            var1.playSound(var1.getLocation(), Sound.UI_BUTTON_CLICK, 0.7F, 1.2F);
            this.refresh();
         } else if (var2 == 41) {
            this.setChance(100.0);
            var1.playSound(var1.getLocation(), Sound.UI_BUTTON_CLICK, 0.7F, 1.2F);
            this.refresh();
         } else if (var2 == 42) {
            this.setChance(75.0);
            var1.playSound(var1.getLocation(), Sound.UI_BUTTON_CLICK, 0.7F, 1.2F);
            this.refresh();
         } else if (var2 == 43) {
            this.setChance(50.0);
            var1.playSound(var1.getLocation(), Sound.UI_BUTTON_CLICK, 0.7F, 1.2F);
            this.refresh();
         } else if (var2 == 44) {
            this.setChance(10.0);
            var1.playSound(var1.getLocation(), Sound.UI_BUTTON_CLICK, 0.7F, 1.2F);
            this.refresh();
         }
      } else {
         GeneratorRecipe var4 = new GeneratorRecipe(this.material, this.amount, this.intervalSeconds, this.chancePercent, this.templateItem);
         this.session.addDrop(var4);
         if (this.priceManager != null) {
            if (!var4.hasCustomTemplate() && var4.getCustomName() == null) {
               this.priceManager.trackMaterial(this.material);
            } else {
               this.priceManager.trackCustomItem(var4.getFriendlyName(), this.material, this.templateItem, 50.0);
            }
         }

         var1.playSound(var1.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1.0F, 1.4F);
         var1.sendMessage(
            TextUtil.text(
               "<green>✔ Added <gold><bold>"
                  + this.amount
                  + "x "
                  + var4.getFriendlyName()
                  + "</bold></gold> every <yellow><bold>"
                  + this.intervalSeconds
                  + "s</bold></yellow> (<aqua><bold>"
                  + this.formatChance(this.chancePercent)
                  + "%</bold></aqua>) to the drop roster!</green>"
            )
         );
         var1.openInventory(new ForgeGUI(this.session).getInventory());
      }
   }

   public void handleBottomInventoryClick(Player var1, ItemStack var2) {
      if (var2 != null && var2.getType().isItem() && !var2.getType().isAir()) {
         this.templateItem = var2.clone();
         this.material = var2.getType();
         if (this.priceManager != null) {
            if (var2.hasItemMeta() && var2.getItemMeta().hasDisplayName()) {
               String var3 = PlainTextComponentSerializer.plainText().serialize(var2.getItemMeta().displayName());
               this.priceManager.trackCustomItem(var3, this.material, this.templateItem, 50.0);
            } else {
               this.priceManager.trackMaterial(this.material);
            }
         }

         var1.playSound(var1.getLocation(), Sound.ENTITY_ITEM_PICKUP, 0.9F, 1.2F);
         var1.sendMessage(TextUtil.text("<green>Selected item: <gold><bold>" + this.getSelectedName() + "</bold></gold></green>"));
         this.refresh();
      }
   }

   private void adjustAmount(int var1) {
      this.amount = Math.max(1, Math.min(64, this.amount + var1));
   }

   private void adjustInterval(int var1) {
      this.intervalSeconds = Math.max(1, this.intervalSeconds + var1);
   }

   private void setInterval(int var1) {
      this.intervalSeconds = Math.max(1, var1);
   }

   private void adjustChance(double var1) {
      this.chancePercent = Math.max(1.0, Math.min(100.0, this.chancePercent + var1));
   }

   private void setChance(double var1) {
      this.chancePercent = Math.max(1.0, Math.min(100.0, var1));
   }

   private String formatChance(double var1) {
      return var1 == (double)((int)var1) ? String.valueOf((int)var1) : String.format(Locale.ROOT, "%.1f", var1);
   }

   private String getSelectedName() {
      return this.templateItem != null && this.templateItem.hasItemMeta() && this.templateItem.getItemMeta().hasDisplayName()
         ? PlainTextComponentSerializer.plainText().serialize(this.templateItem.getItemMeta().displayName())
         : this.friendlyName(this.material);
   }

   private String friendlyName(Material var1) {
      String[] var2 = var1.name().toLowerCase(Locale.ROOT).split("_");
      StringBuilder var3 = new StringBuilder();

      for (String var4 : var2) {
         if (!var4.isEmpty()) {
            var3.append(Character.toUpperCase(var4.charAt(0))).append(var4.substring(1)).append(" ");
         }
      }

      return var3.toString().trim();
   }
}
