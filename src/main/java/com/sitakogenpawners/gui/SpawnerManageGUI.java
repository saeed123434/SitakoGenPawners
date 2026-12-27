package com.sitakogenpawners.gui;

import com.sitakogenpawners.model.ActiveSpawner;
import com.sitakogenpawners.model.SpawnerDrop;
import com.sitakogenpawners.util.TextUtil;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public class SpawnerManageGUI implements InventoryHolder {
   private final ActiveSpawner spawner;
   private final Inventory inventory;

   public SpawnerManageGUI(ActiveSpawner var1) {
      this.spawner = var1;
      this.inventory = Bukkit.createInventory(this, 27, TextUtil.text("<gradient:#ff416c:#ff4b2b><bold>☠ SPAWNER STATUS ☠</bold></gradient>"));
      this.refresh();
   }

   public Inventory getInventory() {
      return this.inventory;
   }

   public ActiveSpawner getSpawner() {
      return this.spawner;
   }

   public static void open(Player var0, ActiveSpawner var1) {
      if (var0 != null && var1 != null) {
         SpawnerManageGUI var2 = new SpawnerManageGUI(var1);
         var0.openInventory(var2.getInventory());
      }
   }

   public void refresh() {
      this.inventory.clear();
      ItemStack var1 = this.createPane(Material.RED_STAINED_GLASS_PANE, "<red> </red>");

      for (int var2 = 0; var2 < 27; var2++) {
         this.inventory.setItem(var2, var1);
      }

      this.inventory.setItem(10, this.createMobInfoItem());
      this.inventory.setItem(12, this.createIntervalInfoItem());
      this.inventory.setItem(14, this.createStackInfoItem());
      this.inventory.setItem(16, this.createDropsInfoItem());
      this.inventory.setItem(22, this.createCloseButton());
   }

   private ItemStack createMobInfoItem() {
      Material var1 = SpawnerForgeGUI.getSpawnEggMaterial(this.spawner.getMobType());
      ItemStack var2 = new ItemStack(var1);
      ItemMeta var3 = var2.getItemMeta();
      if (var3 != null) {
         var3.displayName(TextUtil.text("<gradient:#ff416c:#ff4b2b><bold>Mob: " + this.spawner.getMobFriendlyName() + "</bold></gradient>"));
         ArrayList var4 = new ArrayList();
         var4.add(TextUtil.text("<gray>Owner: <yellow>" + this.spawner.getOwnerName() + "</yellow></gray>"));
         var4.add(
            TextUtil.text(
               "<gray>Location: <yellow>"
                  + this.spawner.getLocation().getBlockX()
                  + ", "
                  + this.spawner.getLocation().getBlockY()
                  + ", "
                  + this.spawner.getLocation().getBlockZ()
                  + "</yellow></gray>"
            )
         );
         double var5 = this.spawner.getMobHealth();
         String var7 = var5 == (double)((long)var5) ? String.format(Locale.US, "%.0f", var5) : String.format(Locale.US, "%.1f", var5);
         var4.add(TextUtil.text("<gray>Mob Health: <red><bold>❤ " + var7 + " HP</bold></red></gray>"));
         var3.lore(var4);
         var2.setItemMeta(var3);
      }

      return var2;
   }

   private ItemStack createIntervalInfoItem() {
      ItemStack var1 = new ItemStack(Material.CLOCK);
      ItemMeta var2 = var1.getItemMeta();
      if (var2 != null) {
         var2.displayName(TextUtil.text("<gradient:#ffd200:#f7971e><bold>Interval & Rate</bold></gradient>"));
         ArrayList var3 = new ArrayList();
         var3.add(TextUtil.text("<gray>Spawn Interval: <yellow><bold>" + this.spawner.getIntervalSeconds() + "s</bold></yellow></gray>"));
         var3.add(TextUtil.text("<gray>Base Rate: <yellow><bold>" + this.spawner.getMobsPerCycle() + " mob/cycle</bold></yellow></gray>"));
         var3.add(TextUtil.text("<gray>Next Spawn: <yellow><bold>" + this.spawner.getCurrentTimer() + "s</bold></yellow></gray>"));
         var2.lore(var3);
         var1.setItemMeta(var2);
      }

      return var1;
   }

   private ItemStack createStackInfoItem() {
      ItemStack var1 = new ItemStack(Material.MAGMA_BLOCK);
      ItemMeta var2 = var1.getItemMeta();
      if (var2 != null) {
         var2.displayName(TextUtil.text("<gradient:#f857a6:#ff5858><bold>Spawner Stack: x" + this.spawner.getStackCount() + "</bold></gradient>"));
         ArrayList var3 = new ArrayList();
         int var4 = this.spawner.getMobsPerCycle() * this.spawner.getStackCount();
         var3.add(TextUtil.text("<gray>Effective Spawns: <yellow><bold>" + var4 + " mobs</bold></yellow> per cycle</gray>"));
         var3.add(TextUtil.text("<dark_gray>------------------------</dark_gray>"));
         var3.add(TextUtil.text("<gray>Place matching spawner items to increase stack.</gray>"));
         var3.add(TextUtil.text("<gray>Break block to remove 1 stack (or sneak to break all).</gray>"));
         var2.lore(var3);
         var1.setItemMeta(var2);
      }

      return var1;
   }

   private ItemStack createDropsInfoItem() {
      ItemStack var1 = new ItemStack(Material.CHEST);
      ItemMeta var2 = var1.getItemMeta();
      if (var2 != null) {
         var2.displayName(TextUtil.text("<gradient:#ff416c:#ff4b2b><bold>Configured Drops</bold></gradient>"));
         ArrayList var3 = new ArrayList();
         List<SpawnerDrop> var4 = this.spawner.getDrops();
         if (var4.isEmpty()) {
            var3.add(TextUtil.text("<gray>Drops: <red>Vanilla Defaults</red></gray>"));
         } else {
            for (SpawnerDrop var5 : var4) {
               if (var5 != null) {
                  String var7 = var5.getChancePercent() == (double)((long)var5.getChancePercent())
                     ? String.format(Locale.US, "%.0f%%", var5.getChancePercent())
                     : String.format(Locale.US, "%.1f%%", var5.getChancePercent());
                  var3.add(
                     TextUtil.text(
                        " <dark_gray>•</dark_gray> <white>" + var5.getAmount() + "x " + var5.getDisplayName() + "</white> <yellow>(" + var7 + ")</yellow>"
                     )
                  );
               }
            }
         }

         var2.lore(var3);
         var1.setItemMeta(var2);
      }

      return var1;
   }

   private ItemStack createCloseButton() {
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
}
