package com.sitakogenpawners.gui;

import com.sitakogenpawners.model.SpawnerDrop;
import com.sitakogenpawners.model.SpawnerForgeSession;
import com.sitakogenpawners.util.TextUtil;
import java.util.ArrayList;
import java.util.List;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public class SpawnerLootGUI implements InventoryHolder {
   private final SpawnerForgeSession session;
   private final Inventory inventory;
   private final List<SpawnerDrop> drops;

   public SpawnerLootGUI(SpawnerForgeSession var1) {
      this.session = var1;
      this.drops = new ArrayList<>(var1.getDrops());
      this.inventory = Bukkit.createInventory(this, 54, TextUtil.text("<gradient:#ff416c:#ff4b2b><bold>☠ SPAWNER LOOT CONFIGURATOR ☠</bold></gradient>"));
      this.refresh();
   }

   public Inventory getInventory() {
      return this.inventory;
   }

   public SpawnerForgeSession getSession() {
      return this.session;
   }

   public List<SpawnerDrop> getDrops() {
      return this.drops;
   }

   public void addDrop(ItemStack var1) {
      if (var1 != null && !var1.getType().isAir()) {
         if (this.drops.size() < 36) {
            this.drops.add(new SpawnerDrop(var1, 100.0));
         }
      }
   }

   public void refresh() {
      this.inventory.clear();
      ItemStack var1 = this.createPane(Material.RED_STAINED_GLASS_PANE, "<red> </red>");

      for (int var2 = 0; var2 < 9; var2++) {
         if (var2 == 4) {
            this.inventory.setItem(4, this.createInfoBanner());
         } else {
            this.inventory.setItem(var2, var1);
         }
      }

      for (int var3 = 45; var3 < 54; var3++) {
         if (var3 == 45) {
            this.inventory.setItem(45, this.createCancelButton());
         } else if (var3 == 49) {
            this.inventory.setItem(49, this.createConfirmButton());
         } else if (var3 == 53) {
            this.inventory.setItem(53, this.createClearButton());
         } else {
            this.inventory.setItem(var3, var1);
         }
      }

      this.refreshGrid();
   }

   public void refreshGrid() {
      for (int var1 = 9; var1 <= 44; var1++) {
         int var2 = var1 - 9;
         if (var2 < this.drops.size()) {
            SpawnerDrop var3 = this.drops.get(var2);
            this.inventory.setItem(var1, var3.createDisplayItem());
         } else {
            this.inventory.setItem(var1, null);
         }
      }
   }

   private ItemStack createInfoBanner() {
      ItemStack var1 = new ItemStack(Material.CHEST);
      ItemMeta var2 = var1.getItemMeta();
      if (var2 != null) {
         var2.displayName(TextUtil.text("<gradient:#ff416c:#ff4b2b><bold>✦ CUSTOM LOOT & DROP CHANCES ✦</bold></gradient>"));
         ArrayList var3 = new ArrayList();
         var3.add(TextUtil.text("<gray>Click items from your inventory to add them as drops.</gray>"));
         var3.add(TextUtil.text("<dark_gray>------------------------</dark_gray>"));
         var3.add(
            TextUtil.text(
               "<yellow>Left-Click:</yellow> <white>+10% Chance</white> <dark_gray>|</dark_gray> <yellow>Right-Click:</yellow> <white>-10% Chance</white>"
            )
         );
         var3.add(
            TextUtil.text(
               "<yellow>Shift-Left:</yellow> <white>+1% Chance</white> <dark_gray>|</dark_gray> <yellow>Shift-Right:</yellow> <white>-1% Chance</white>"
            )
         );
         var3.add(TextUtil.text("<gold>Middle-Click:</gold> <white>+1 Amount (Cycle 1-64)</white>"));
         var3.add(TextUtil.text("<red>Press Q (Drop):</red> <white>Remove drop from grid</white>"));
         var3.add(TextUtil.text("<dark_gray>------------------------</dark_gray>"));
         var3.add(TextUtil.text("<gold>Each mob in stack rolls drop chance independently!</gold>"));
         var3.add(TextUtil.text("<red>Vanilla Looting enchant has zero effect.</red>"));
         var2.lore(var3);
         var1.setItemMeta(var2);
      }

      return var1;
   }

   private ItemStack createCancelButton() {
      ItemStack var1 = new ItemStack(Material.BARRIER);
      ItemMeta var2 = var1.getItemMeta();
      if (var2 != null) {
         var2.displayName(TextUtil.text("<red><bold>✖ Discard & Return</bold></red>"));
         var2.lore(List.of(TextUtil.text("<gray>Exit without saving changes.</gray>")));
         var1.setItemMeta(var2);
      }

      return var1;
   }

   private ItemStack createConfirmButton() {
      ItemStack var1 = new ItemStack(Material.EMERALD);
      ItemMeta var2 = var1.getItemMeta();
      if (var2 != null) {
         var2.displayName(TextUtil.text("<gradient:#00ff87:#60efff><bold>✔ Save Drops & Return</bold></gradient>"));
         var2.lore(List.of(TextUtil.text("<gray>Save items and chances as custom mob drops.</gray>")));
         var1.setItemMeta(var2);
      }

      return var1;
   }

   private ItemStack createClearButton() {
      ItemStack var1 = new ItemStack(Material.LAVA_BUCKET);
      ItemMeta var2 = var1.getItemMeta();
      if (var2 != null) {
         var2.displayName(TextUtil.text("<red><bold>\ud83d\uddd1 Clear All Drops</bold></red>"));
         var2.lore(List.of(TextUtil.text("<gray>Removes all items from the loot grid.</gray>")));
         var1.setItemMeta(var2);
      }

      return var1;
   }

   public boolean isProtectedSlot(int var1) {
      return var1 >= 0 && var1 <= 8 || var1 >= 45 && var1 <= 53;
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
