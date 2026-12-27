package com.sitakogenpawners.gui;

import com.sitakogenpawners.manager.PresetManager;
import com.sitakogenpawners.model.BeaconPreset;
import com.sitakogenpawners.model.GeneratorRecipe;
import com.sitakogenpawners.util.ItemFactory;
import com.sitakogenpawners.util.PDCUtil;
import com.sitakogenpawners.util.TextUtil;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public class PresetManagerGUI implements InventoryHolder {
   private final PresetManager presetManager;
   private final ItemFactory itemFactory;
   private final PDCUtil pdcUtil;
   private final Inventory inventory;
   private final Map<Integer, BeaconPreset> slotPresetMap = new HashMap<>();

   public PresetManagerGUI(PresetManager var1, ItemFactory var2, PDCUtil var3) {
      this.presetManager = var1;
      this.itemFactory = var2;
      this.pdcUtil = var3;
      this.inventory = Bukkit.createInventory(
         this, 54, TextUtil.text("<dark_gray>⚡ <gradient:#ffd200:#f7971e><bold>BEACON PRESETS BROWSER</bold></gradient></dark_gray>")
      );
      this.refresh();
   }

   public Inventory getInventory() {
      return this.inventory;
   }

   public void refresh() {
      this.inventory.clear();
      this.slotPresetMap.clear();
      ItemStack var1 = this.createPane(Material.BLACK_STAINED_GLASS_PANE, "<dark_gray> </dark_gray>");
      ItemStack var2 = this.createPane(Material.YELLOW_STAINED_GLASS_PANE, "<dark_gray> </dark_gray>");

      for (int var3 = 0; var3 < 54; var3++) {
         this.inventory.setItem(var3, var1);
      }

      this.inventory.setItem(0, var2);
      this.inventory.setItem(8, var2);
      this.inventory.setItem(45, var2);
      this.inventory.setItem(53, var2);
      this.inventory.setItem(4, this.createOverviewItem());
      int[] var8 = new int[]{10, 11, 12, 13, 14, 15, 16, 19, 20, 21, 22, 23, 24, 25, 28, 29, 30, 31, 32, 33, 34};
      ArrayList var4 = new ArrayList<>(this.presetManager.getAllPresets());

      for (int var5 = 0; var5 < var8.length && var5 < var4.size(); var5++) {
         int var6 = var8[var5];
         BeaconPreset var7 = (BeaconPreset)var4.get(var5);
         this.inventory.setItem(var6, this.createPresetItem(var7));
         this.slotPresetMap.put(var6, var7);
      }

      this.inventory.setItem(45, this.createBackButton());
      this.inventory.setItem(49, this.createSaveFromHandItem());
      this.inventory.setItem(53, this.createWebstoreHelpItem());
   }

   private ItemStack createOverviewItem() {
      ItemStack var1 = new ItemStack(Material.NETHER_STAR);
      ItemMeta var2 = var1.getItemMeta();
      if (var2 != null) {
         var2.displayName(TextUtil.text("<gradient:#ffd200:#f7971e><bold>✦ BEACON PRESETS SYSTEM ✦</bold></gradient>"));
         List var3 = List.of(
            TextUtil.text("<gray>Total Presets: <gold><bold>" + this.presetManager.getAllPresets().size() + "</bold></gold></gray>"),
            TextUtil.text("<dark_gray>------------------------</dark_gray>"),
            TextUtil.text("<gray>Presets are permanent templates for</gray>"),
            TextUtil.text("<gray>in-game rewards, crate loots, or</gray>"),
            TextUtil.text("<aqua>Tebex / Webstore</aqua> <gray>purchases!</gray>")
         );
         var2.lore(var3);
         var1.setItemMeta(var2);
      }

      return var1;
   }

   private ItemStack createPresetItem(BeaconPreset var1) {
      ItemStack var2 = new ItemStack(Material.BEACON);
      ItemMeta var3 = var2.getItemMeta();
      if (var3 != null) {
         var3.displayName(TextUtil.text("<gradient:#00ffff:#0088ff><bold>⚡ " + var1.getName().toUpperCase(Locale.ROOT) + " PRESET</bold></gradient>"));
         ArrayList var4 = new ArrayList();
         var4.add(TextUtil.text("<gray>Max Capacity: <yellow><bold>" + var1.getMaxCapacity() + "</bold></yellow> items</gray>"));
         var4.add(TextUtil.text("<gray>Auto-Sell: " + (var1.isAutoSellUnlocked() ? "<green><bold>UNLOCKED</bold></green>" : "<red>LOCKED</red>") + "</gray>"));
         var4.add(TextUtil.text("<gray>Drop Types: <gold><bold>" + var1.getRecipes().size() + "</bold></gold></gray>"));
         var4.add(TextUtil.text("<dark_gray>------------------------</dark_gray>"));
         int var5 = 0;

         for (GeneratorRecipe var6 : var1.getRecipes()) {
            if (var5 < 3) {
               var4.add(
                  TextUtil.text(
                     " <gray>• <white>"
                        + var6.getFriendlyName()
                        + "</white> <dark_gray>("
                        + var6.getAmount()
                        + "x/"
                        + var6.getIntervalSeconds()
                        + "s)</dark_gray></gray>"
                  )
               );
               var5++;
            }
         }

         if (var1.getRecipes().size() > 3) {
            var4.add(TextUtil.text(" <dark_gray>... and " + (var1.getRecipes().size() - 3) + " more drops</dark_gray>"));
         }

         var4.add(TextUtil.text("<dark_gray>------------------------</dark_gray>"));
         var4.add(TextUtil.text("<green>▶ Left-Click to give yourself this beacon!</green>"));
         var4.add(TextUtil.text("<red>▶ Shift-Right-Click to delete this preset.</red>"));
         var3.lore(var4);
         var2.setItemMeta(var3);
      }

      return var2;
   }

   private ItemStack createSaveFromHandItem() {
      ItemStack var1 = new ItemStack(Material.ANVIL);
      ItemMeta var2 = var1.getItemMeta();
      if (var2 != null) {
         var2.displayName(TextUtil.text("<gradient:#00ff87:#60efff><bold>✦ SAVE BEACON IN HAND ✦</bold></gradient>"));
         var2.lore(
            List.of(
               TextUtil.text("<gray>Hold a configured beacon in your hand</gray>"),
               TextUtil.text("<gray>and click here to save it as a new preset!</gray>"),
               TextUtil.text("<dark_gray>------------------------</dark_gray>"),
               TextUtil.text("<yellow>▶ Click to save held beacon.</yellow>")
            )
         );
         var1.setItemMeta(var2);
      }

      return var1;
   }

   private ItemStack createWebstoreHelpItem() {
      ItemStack var1 = new ItemStack(Material.BOOK);
      ItemMeta var2 = var1.getItemMeta();
      if (var2 != null) {
         var2.displayName(TextUtil.text("<gradient:#f857a6:#ff5858><bold>✦ WEBSTORE / TEBEX COMMAND ✦</bold></gradient>"));
         var2.lore(
            List.of(
               TextUtil.text("<gray>Distribute presets via console/RCON:</gray>"),
               TextUtil.text("<yellow>/givebeacon <player> <preset> [amount]</yellow>"),
               TextUtil.text("<dark_gray>------------------------</dark_gray>"),
               TextUtil.text("<green>Works 100% reliably in automation!</green>")
            )
         );
         var1.setItemMeta(var2);
      }

      return var1;
   }

   private ItemStack createBackButton() {
      ItemStack var1 = new ItemStack(Material.BARRIER);
      ItemMeta var2 = var1.getItemMeta();
      if (var2 != null) {
         var2.displayName(TextUtil.text("<red><bold>Close</bold></red>"));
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
      } else if (var2 == 49) {
         this.handleSaveFromHand(var1);
      } else {
         BeaconPreset var4 = this.slotPresetMap.get(var2);
         if (var4 != null) {
            if (var3.isShiftClick() && var3.isRightClick()) {
               this.presetManager.deletePreset(var4.getName());
               var1.playSound(var1.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 1.0F, 0.7F);
               var1.sendMessage(TextUtil.text("<red>✔ Deleted preset '<yellow>" + var4.getName() + "</yellow>'.</red>"));
               this.refresh();
            } else {
               this.presetManager.givePreset(var1, var1, var4.getName(), 1);
               var1.playSound(var1.getLocation(), Sound.ENTITY_ITEM_PICKUP, 1.0F, 1.2F);
            }
         }
      }
   }

   private void handleSaveFromHand(Player var1) {
      ItemStack var2 = var1.getInventory().getItemInMainHand();
      if (var2.getType() == Material.BEACON && this.pdcUtil.isGenerator(var2)) {
         int var3 = this.pdcUtil.getMaxCapacity(var2);
         List var4 = this.pdcUtil.getRecipes(var2);
         if (var4.isEmpty()) {
            var1.sendMessage(TextUtil.text("<red>✖ Held beacon has no configured drops.</red>"));
         } else {
            String var5 = "preset_" + (this.presetManager.getAllPresets().size() + 1);
            this.presetManager.savePreset(var5, var3, var4, false);
            var1.playSound(var1.getLocation(), Sound.BLOCK_ANVIL_USE, 1.0F, 1.2F);
            var1.sendMessage(TextUtil.text("<green>✔ Saved held beacon as new preset '<gold><bold>" + var5 + "</bold></gold>'!</green>"));
            this.refresh();
         }
      } else {
         var1.playSound(var1.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 1.0F, 0.8F);
         var1.sendMessage(TextUtil.text("<red>✖ You must hold a configured Beacon Generator in your main hand!</red>"));
      }
   }
}
