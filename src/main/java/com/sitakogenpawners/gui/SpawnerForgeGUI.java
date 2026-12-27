package com.sitakogenpawners.gui;

import com.sitakogenpawners.model.SpawnerDrop;
import com.sitakogenpawners.model.SpawnerForgeSession;
import com.sitakogenpawners.util.TextUtil;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.EntityType;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public class SpawnerForgeGUI implements InventoryHolder {
   private final SpawnerForgeSession session;
   private final Inventory inventory;

   public SpawnerForgeGUI(SpawnerForgeSession var1) {
      this.session = var1;
      this.inventory = Bukkit.createInventory(this, 54, TextUtil.text("<gradient:#ff416c:#ff4b2b><bold>☠ MOB SPAWNER FORGE ☠</bold></gradient>"));
      this.refresh();
   }

   public Inventory getInventory() {
      return this.inventory;
   }

   public SpawnerForgeSession getSession() {
      return this.session;
   }

   public void refresh() {
      this.inventory.clear();
      ItemStack var1 = this.createPane(Material.RED_STAINED_GLASS_PANE, "<red> </red>");
      ItemStack var2 = this.createPane(Material.BLACK_STAINED_GLASS_PANE, "<dark_gray> </dark_gray>");

      for (int var3 = 0; var3 < 54; var3++) {
         this.inventory.setItem(var3, var2);
      }

      int[] var8 = new int[]{0, 1, 2, 3, 5, 6, 7, 8, 9, 17, 18, 26, 27, 35, 36, 44, 46, 47, 48, 50, 51, 52, 53};

      for (int var4 : var8) {
         this.inventory.setItem(var4, var1);
      }

      this.inventory.setItem(4, this.createBannerItem());
      this.inventory.setItem(11, this.createMobSelectorButton());
      this.inventory.setItem(13, this.createIntervalButton());
      this.inventory.setItem(15, this.createMobsPerCycleButton());
      this.inventory.setItem(22, this.createMobHealthButton());
      this.inventory.setItem(29, this.createStackButton());
      this.inventory.setItem(31, this.createLootConfigButton());
      this.inventory.setItem(33, this.createSavePresetButton());
      this.inventory.setItem(45, this.createBackButton());
      this.inventory.setItem(49, this.createForgeButton());
   }

   private ItemStack createBannerItem() {
      ItemStack var1 = new ItemStack(Material.SPAWNER);
      ItemMeta var2 = var1.getItemMeta();
      if (var2 != null) {
         var2.displayName(TextUtil.text("<gradient:#ff416c:#ff4b2b><bold>☠ MOB SPAWNER FORGE ☠</bold></gradient>"));
         ArrayList var3 = new ArrayList();
         var3.add(TextUtil.text("<gray>Create custom mob spawners with zero-AI physics,</gray>"));
         var3.add(TextUtil.text("<gray>automatic 100x mob stacking, and custom drop tables.</gray>"));
         var3.add(TextUtil.text("<dark_gray>------------------------</dark_gray>"));
         var3.add(TextUtil.text("<gold>✦ Zero Autonomous AI</gold> <dark_gray>(Pushed by water/pistons/lava)</dark_gray>"));
         var3.add(TextUtil.text("<gold>✦ Auto-merges nearby up to</gold> <yellow><bold>100x</bold></yellow>"));
         var3.add(TextUtil.text("<gold>✦ Despawns after</gold> <red><bold>120s</bold></red>"));
         var3.add(TextUtil.text("<gold>✦ Looting blocked</gold> <dark_gray>(Drop amount scales strictly with stack)</dark_gray>"));
         var3.add(TextUtil.text("<dark_gray>------------------------</dark_gray>"));
         var3.add(TextUtil.text("<gray>Developer: <gradient:#ff416c:#ff4b2b><bold>saeed1389</bold></gradient></gray>"));
         var2.lore(var3);
         var1.setItemMeta(var2);
      }

      return var1;
   }

   private ItemStack createMobSelectorButton() {
      Material var1 = getSpawnEggMaterial(this.session.getMobType());
      ItemStack var2 = new ItemStack(var1);
      ItemMeta var3 = var2.getItemMeta();
      if (var3 != null) {
         String var4 = TextUtil.getFriendlyMobName(this.session.getMobType());
         var3.displayName(TextUtil.text("<gradient:#ff416c:#ff4b2b><bold>Mob Type: " + var4 + "</bold></gradient>"));
         ArrayList var5 = new ArrayList();
         var5.add(TextUtil.text("<gray>Current Mob: <yellow><bold>" + var4 + "</bold></yellow></gray>"));
         var5.add(TextUtil.text("<dark_gray>------------------------</dark_gray>"));
         var5.add(TextUtil.text("<yellow>▶ Click to select a different mob/animal</yellow>"));
         var3.lore(var5);
         var2.setItemMeta(var3);
      }

      return var2;
   }

   private ItemStack createIntervalButton() {
      ItemStack var1 = new ItemStack(Material.CLOCK);
      ItemMeta var2 = var1.getItemMeta();
      if (var2 != null) {
         var2.displayName(TextUtil.text("<gradient:#ffd200:#f7971e><bold>⏱ Spawn Interval: " + this.session.getIntervalSeconds() + "s</bold></gradient>"));
         ArrayList var3 = new ArrayList();
         var3.add(TextUtil.text("<gray>How often mobs are spawned by the spawner.</gray>"));
         var3.add(TextUtil.text("<dark_gray>------------------------</dark_gray>"));
         var3.add(TextUtil.text("<yellow>Left-Click:</yellow> <white>-1s</white>"));
         var3.add(TextUtil.text("<yellow>Right-Click:</yellow> <white>+1s</white>"));
         var3.add(TextUtil.text("<yellow>Shift-Left:</yellow> <white>-5s</white>"));
         var3.add(TextUtil.text("<yellow>Shift-Right:</yellow> <white>+5s</white>"));
         var2.lore(var3);
         var1.setItemMeta(var2);
      }

      return var1;
   }

   private ItemStack createMobsPerCycleButton() {
      ItemStack var1 = new ItemStack(Material.BLAZE_POWDER);
      ItemMeta var2 = var1.getItemMeta();
      if (var2 != null) {
         var2.displayName(TextUtil.text("<gradient:#ff416c:#ff4b2b><bold>⚔ Mobs Per Cycle: " + this.session.getMobsPerCycle() + "</bold></gradient>"));
         ArrayList var3 = new ArrayList();
         var3.add(TextUtil.text("<gray>Number of mobs spawned each cycle.</gray>"));
         var3.add(TextUtil.text("<dark_gray>------------------------</dark_gray>"));
         var3.add(TextUtil.text("<yellow>Left-Click:</yellow> <white>-1 mob</white>"));
         var3.add(TextUtil.text("<yellow>Right-Click:</yellow> <white>+1 mob</white>"));
         var3.add(TextUtil.text("<yellow>Shift-Left:</yellow> <white>-5 mobs</white>"));
         var3.add(TextUtil.text("<yellow>Shift-Right:</yellow> <white>+5 mobs</white>"));
         var2.lore(var3);
         var1.setItemMeta(var2);
      }

      return var1;
   }

   private ItemStack createMobHealthButton() {
      ItemStack var1 = new ItemStack(Material.GOLDEN_APPLE);
      ItemMeta var2 = var1.getItemMeta();
      if (var2 != null) {
         double var3 = this.session.getMobHealth();
         String var5 = var3 == (double)((long)var3) ? String.format(Locale.US, "%.0f", var3) : String.format(Locale.US, "%.1f", var3);
         var2.displayName(TextUtil.text("<gradient:#ff416c:#ff4b2b><bold>❤ Mob Health: " + var5 + " HP</bold></gradient>"));
         ArrayList var6 = new ArrayList();
         var6.add(TextUtil.text("<gray>Maximum health assigned to spawned mobs.</gray>"));
         var6.add(TextUtil.text("<gray>Vanilla standard is usually 20 HP (10 hearts).</gray>"));
         var6.add(TextUtil.text("<dark_gray>------------------------</dark_gray>"));
         var6.add(TextUtil.text("<yellow>Left-Click:</yellow> <white>-5 HP</white>"));
         var6.add(TextUtil.text("<yellow>Right-Click:</yellow> <white>+5 HP</white>"));
         var6.add(TextUtil.text("<yellow>Shift-Left:</yellow> <white>-20 HP</white>"));
         var6.add(TextUtil.text("<yellow>Shift-Right:</yellow> <white>+20 HP</white>"));
         var6.add(TextUtil.text("<yellow>Middle-Click:</yellow> <white>Type exact HP in chat</white>"));
         var2.lore(var6);
         var1.setItemMeta(var2);
      }

      return var1;
   }

   private ItemStack createStackButton() {
      ItemStack var1 = new ItemStack(Material.MAGMA_BLOCK);
      ItemMeta var2 = var1.getItemMeta();
      if (var2 != null) {
         var2.displayName(TextUtil.text("<gradient:#f857a6:#ff5858><bold>⚡ Initial Spawner Stack: x" + this.session.getStackCount() + "</bold></gradient>"));
         ArrayList var3 = new ArrayList();
         var3.add(TextUtil.text("<gray>Stacked spawners spawn multiplied mobs</gray>"));
         var3.add(TextUtil.text("<gray>in a single spawn cycle!</gray>"));
         var3.add(TextUtil.text("<dark_gray>------------------------</dark_gray>"));
         var3.add(TextUtil.text("<yellow>Left-Click:</yellow> <white>-1 stack</white>"));
         var3.add(TextUtil.text("<yellow>Right-Click:</yellow> <white>+1 stack</white>"));
         var3.add(TextUtil.text("<yellow>Shift-Left:</yellow> <white>-5 stack</white>"));
         var3.add(TextUtil.text("<yellow>Shift-Right:</yellow> <white>+5 stack</white>"));
         var2.lore(var3);
         var1.setItemMeta(var2);
      }

      return var1;
   }

   private ItemStack createLootConfigButton() {
      ItemStack var1 = new ItemStack(Material.CHEST);
      ItemMeta var2 = var1.getItemMeta();
      if (var2 != null) {
         var2.displayName(TextUtil.text("<gradient:#ff416c:#ff4b2b><bold>\ud83d\udce6 Configure Custom Drops</bold></gradient>"));
         ArrayList var3 = new ArrayList();
         var3.add(TextUtil.text("<gray>Configure the items dropped upon mob death.</gray>"));
         var3.add(TextUtil.text("<dark_gray>------------------------</dark_gray>"));
         List<SpawnerDrop> var4 = this.session.getDrops();
         if (var4.isEmpty()) {
            var3.add(TextUtil.text("<gray>Current Drops: <red>Vanilla Defaults</red></gray>"));
         } else {
            var3.add(TextUtil.text("<gradient:#f857a6:#ff5858><bold>Configured Drops:</bold></gradient>"));
            int var5 = 0;

            for (SpawnerDrop var6 : var4) {
               if (var5 >= 4) {
                  var3.add(TextUtil.text(" <dark_gray>•</dark_gray> <gray><i>+" + (var4.size() - var5) + " more items...</i></gray>"));
                  break;
               }

               String var8 = var6.getChancePercent() == (double)((long)var6.getChancePercent())
                  ? String.format(Locale.US, "%.0f%%", var6.getChancePercent())
                  : String.format(Locale.US, "%.1f%%", var6.getChancePercent());
               var3.add(
                  TextUtil.text(
                     " <dark_gray>•</dark_gray> <white>" + var6.getAmount() + "x " + var6.getDisplayName() + "</white> <yellow>(" + var8 + ")</yellow>"
                  )
               );
               var5++;
            }
         }

         var3.add(TextUtil.text("<dark_gray>------------------------</dark_gray>"));
         var3.add(TextUtil.text("<yellow>▶ Click to open Drop Configurator</yellow>"));
         var2.lore(var3);
         var1.setItemMeta(var2);
      }

      return var1;
   }

   private ItemStack createSavePresetButton() {
      ItemStack var1 = new ItemStack(Material.BOOK);
      ItemMeta var2 = var1.getItemMeta();
      if (var2 != null) {
         var2.displayName(TextUtil.text("<gold><bold>\ud83d\udcbe Save As Preset</bold></gold>"));
         ArrayList var3 = new ArrayList();
         var3.add(TextUtil.text("<gray>Save this configuration as a reusable preset.</gray>"));
         var3.add(TextUtil.text("<dark_gray>------------------------</dark_gray>"));
         var3.add(TextUtil.text("<yellow>▶ Click to save current config as a preset</yellow>"));
         var2.lore(var3);
         var1.setItemMeta(var2);
      }

      return var1;
   }

   private ItemStack createBackButton() {
      ItemStack var1 = new ItemStack(Material.ARROW);
      ItemMeta var2 = var1.getItemMeta();
      if (var2 != null) {
         var2.displayName(TextUtil.text("<red><bold>← Close / Back</bold></red>"));
         var2.lore(List.of(TextUtil.text("<gray>Return or close GUI</gray>")));
         var1.setItemMeta(var2);
      }

      return var1;
   }

   private ItemStack createForgeButton() {
      ItemStack var1 = new ItemStack(Material.NETHER_STAR);
      ItemMeta var2 = var1.getItemMeta();
      if (var2 != null) {
         var2.displayName(TextUtil.text("<gradient:#00ff87:#60efff><bold>⚡ FORGE MOB SPAWNER ⚡</bold></gradient>"));
         ArrayList var3 = new ArrayList();
         String var4 = TextUtil.getFriendlyMobName(this.session.getMobType());
         var3.add(TextUtil.text("<gray>Click to forge and claim this custom spawner item!</gray>"));
         var3.add(TextUtil.text("<dark_gray>------------------------</dark_gray>"));
         var3.add(TextUtil.text("<gray>Type: <gradient:#ff416c:#ff4b2b><bold>" + var4 + "</bold></gradient></gray>"));
         var3.add(
            TextUtil.text(
               "<gray>Rate: <yellow><bold>"
                  + this.session.getMobsPerCycle()
                  + " mob(s)</bold></yellow> every <yellow><bold>"
                  + this.session.getIntervalSeconds()
                  + "s</bold></yellow></gray>"
            )
         );
         var3.add(TextUtil.text("<gray>Spawner Stack: <gold><bold>x" + this.session.getStackCount() + "</bold></gold></gray>"));
         var3.add(TextUtil.text("<dark_gray>------------------------</dark_gray>"));
         var3.add(TextUtil.text("<green><bold>▶ CLICK TO FORGE!</bold></green>"));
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

   public static Material getSpawnEggMaterial(EntityType var0) {
      if (var0 == null) {
         return Material.SPAWNER;
      } else {
         String var1 = var0.name() + "_SPAWN_EGG";
         Material var2 = Material.matchMaterial(var1);
         return var2 != null ? var2 : Material.SPAWNER;
      }
   }
}
