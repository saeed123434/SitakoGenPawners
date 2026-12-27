package com.sitakogenpawners.gui;

import com.sitakogenpawners.SitakoGenPawnersPlugin;
import com.sitakogenpawners.model.ForgeSession;
import com.sitakogenpawners.util.ItemFactory;
import com.sitakogenpawners.util.TextUtil;
import java.util.List;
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

public class VoucherCreatorGUI implements InventoryHolder {
   private final Plugin plugin;
   private final ItemFactory itemFactory;
   private final Inventory inventory;
   private static final long[] DURATION_PRESETS = new long[]{3600000L, 43200000L, 86400000L, 259200000L, 604800000L, 2592000000L};
   private boolean globalScope = false;
   private boolean permanent = true;
   private int durationPresetIndex = 3;

   public VoucherCreatorGUI(Plugin var1, ItemFactory var2) {
      this.plugin = var1;
      this.itemFactory = var2;
      this.inventory = Bukkit.createInventory(
         this, 45, TextUtil.text("<dark_gray>⚡ <gradient:#ffd700:#ffaa00><bold>AUTO-SELL VOUCHER FORGE</bold></gradient></dark_gray>")
      );
      this.refresh();
   }

   public Inventory getInventory() {
      return this.inventory;
   }

   public void setCustomDurationMillis(long var1) {
      this.permanent = false;
      this.refresh();
   }

   public void refresh() {
      this.inventory.clear();
      ItemStack var1 = this.createPane(Material.BLACK_STAINED_GLASS_PANE, "<dark_gray> </dark_gray>");
      ItemStack var2 = this.createPane(Material.YELLOW_STAINED_GLASS_PANE, "<dark_gray> </dark_gray>");

      for (int var3 = 0; var3 < 45; var3++) {
         this.inventory.setItem(var3, var1);
      }

      int[] var8 = new int[]{0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 17, 18, 26, 27, 35, 36, 37, 38, 39, 40, 41, 42, 43, 44};

      for (int var4 : var8) {
         this.inventory.setItem(var4, var2);
      }

      this.inventory.setItem(11, this.createScopeItem());
      this.inventory.setItem(13, this.createDurationModeItem());
      this.inventory.setItem(15, this.createPresetDurationItem());
      this.inventory.setItem(22, this.createPreviewItem());
      this.inventory.setItem(31, this.createForgeButton());
      this.inventory.setItem(36, this.createBackButton());
   }

   private ItemStack createScopeItem() {
      ItemStack var1 = new ItemStack(this.globalScope ? Material.BEACON : Material.DISPENSER);
      ItemMeta var2 = var1.getItemMeta();
      if (var2 != null) {
         if (this.globalScope) {
            var2.displayName(TextUtil.text("<gradient:#ffd700:#ffaa00><bold>Scope: ALL GENERATORS (Global Perk)</bold></gradient>"));
            var2.lore(
               List.of(
                  TextUtil.text("<gray>Voucher grants Auto-Sell to <gold><bold>EVERY</bold></gold> generator</gray>"),
                  TextUtil.text("<gray>placed and owned by the player.</gray>"),
                  TextUtil.text("<dark_gray>------------------------</dark_gray>"),
                  TextUtil.text("<yellow>▶ Click to switch to SINGLE GENERATOR</yellow>")
               )
            );
         } else {
            var2.displayName(TextUtil.text("<gradient:#00ff87:#60efff><bold>Scope: SINGLE GENERATOR</bold></gradient>"));
            var2.lore(
               List.of(
                  TextUtil.text("<gray>Voucher applies to only <aqua><bold>ONE</bold></aqua> specific generator</gray>"),
                  TextUtil.text("<gray>block it is redeemed on.</gray>"),
                  TextUtil.text("<dark_gray>------------------------</dark_gray>"),
                  TextUtil.text("<yellow>▶ Click to switch to ALL GENERATORS (Global)</yellow>")
               )
            );
         }

         var1.setItemMeta(var2);
      }

      return var1;
   }

   private ItemStack createDurationModeItem() {
      ItemStack var1 = new ItemStack(this.permanent ? Material.NETHER_STAR : Material.CLOCK);
      ItemMeta var2 = var1.getItemMeta();
      if (var2 != null) {
         if (this.permanent) {
            var2.displayName(TextUtil.text("<gradient:#00ff87:#60efff><bold>Duration Mode: PERMANENT</bold></gradient>"));
            var2.lore(
               List.of(
                  TextUtil.text("<gray>Voucher Auto-Sell will <green><bold>NEVER</bold></green> expire.</gray>"),
                  TextUtil.text("<dark_gray>------------------------</dark_gray>"),
                  TextUtil.text("<yellow>▶ Click to switch to TIMED BOOSTER</yellow>")
               )
            );
         } else {
            var2.displayName(TextUtil.text("<gradient:#ffd200:#f7971e><bold>Duration Mode: TIMED BOOSTER</bold></gradient>"));
            var2.lore(
               List.of(
                  TextUtil.text("<gray>Voucher Auto-Sell will expire after a set time.</gray>"),
                  TextUtil.text("<dark_gray>------------------------</dark_gray>"),
                  TextUtil.text("<yellow>▶ Click to switch to PERMANENT</yellow>")
               )
            );
         }

         var1.setItemMeta(var2);
      }

      return var1;
   }

   private ItemStack createPresetDurationItem() {
      ItemStack var1 = new ItemStack(Material.COMPASS);
      ItemMeta var2 = var1.getItemMeta();
      if (var2 != null) {
         long var3 = DURATION_PRESETS[this.durationPresetIndex];
         String var5 = ItemFactory.formatDuration(var3);
         if (this.permanent) {
            var2.displayName(TextUtil.text("<gray><bold>Duration: N/A (Permanent Active)</bold></gray>"));
            var2.lore(List.of(TextUtil.text("<dark_gray>Switch Duration Mode to Timed to configure duration.</dark_gray>")));
         } else {
            var2.displayName(TextUtil.text("<gradient:#ffd700:#ffaa00><bold>Active Duration: " + var5 + "</bold></gradient>"));
            var2.lore(
               List.of(
                  TextUtil.text("<gray>Current duration preset: <gold><bold>" + var5 + "</bold></gold></gray>"),
                  TextUtil.text("<dark_gray>------------------------</dark_gray>"),
                  TextUtil.text("<yellow>▶ Left-Click to cycle presets (1h, 12h, 1d, 3d, 7d, 30d)</yellow>"),
                  TextUtil.text("<yellow>▶ Shift-Click to type custom duration in chat</yellow>")
               )
            );
         }

         var1.setItemMeta(var2);
      }

      return var1;
   }

   private ItemStack createPreviewItem() {
      long var1 = this.permanent ? 0L : DURATION_PRESETS[this.durationPresetIndex];
      return this.itemFactory.createCustomVoucher(this.globalScope ? "GLOBAL" : "SINGLE", var1);
   }

   private ItemStack createForgeButton() {
      ItemStack var1 = new ItemStack(Material.ANVIL);
      ItemMeta var2 = var1.getItemMeta();
      if (var2 != null) {
         var2.displayName(TextUtil.text("<gradient:#00ff87:#60efff><bold>\ud83c\udf81 FORGE & RECEIVE VOUCHER \ud83c\udf81</bold></gradient>"));
         var2.lore(
            List.of(
               TextUtil.text("<gray>Generates this configured Auto-Sell voucher</gray>"),
               TextUtil.text("<gray>and places it directly into your inventory.</gray>"),
               TextUtil.text("<dark_gray>------------------------</dark_gray>"),
               TextUtil.text("<green>▶ Click to Forge Voucher</green>")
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
         var2.displayName(TextUtil.text("<red><bold>◀ Return to Auto-Sell Settings</bold></red>"));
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
      if (var2 == 36) {
         var1.openInventory(new AutoSellSettingsGUI(this.plugin, this.itemFactory).getInventory());
         var1.playSound(var1.getLocation(), Sound.UI_BUTTON_CLICK, 0.7F, 1.0F);
      } else if (var2 == 11) {
         this.globalScope = !this.globalScope;
         var1.playSound(var1.getLocation(), Sound.UI_BUTTON_CLICK, 0.8F, this.globalScope ? 1.4F : 1.0F);
         this.refresh();
      } else if (var2 == 13) {
         this.permanent = !this.permanent;
         var1.playSound(var1.getLocation(), Sound.UI_BUTTON_CLICK, 0.8F, this.permanent ? 1.4F : 1.0F);
         this.refresh();
      } else if (var2 == 15) {
         if (!this.permanent) {
            if (var3.isShiftClick()) {
               Plugin var5 = this.plugin;
               if (this.plugin instanceof SitakoGenPawnersPlugin) {
                  SitakoGenPawnersPlugin var4 = (SitakoGenPawnersPlugin)var5;
                  ForgeSession var6 = var4.getForgeSessionManager().getOrCreateSession(var1);
                  var6.setPromptState(ForgeSession.PromptState.CUSTOM_VOUCHER_DURATION);
                  var1.closeInventory();
                  var1.playSound(var1.getLocation(), Sound.BLOCK_NOTE_BLOCK_BELL, 0.8F, 1.2F);
                  var1.sendMessage(TextUtil.text("<gradient:#ffd700:#ffaa00><bold>✦ CUSTOM VOUCHER DURATION ✦</bold></gradient>"));
                  var1.sendMessage(
                     TextUtil.text(
                        "<yellow>Type the duration in chat (e.g. <white>3d</white>, <white>12h</white>, <white>30m</white>), or type '<red>cancel</red>':</yellow>"
                     )
                  );
               }
            } else {
               this.durationPresetIndex = (this.durationPresetIndex + 1) % DURATION_PRESETS.length;
               var1.playSound(var1.getLocation(), Sound.UI_BUTTON_CLICK, 0.8F, 1.2F);
               this.refresh();
            }
         }
      } else if (var2 == 31) {
         long var9 = this.permanent ? 0L : DURATION_PRESETS[this.durationPresetIndex];
         ItemStack var10 = this.itemFactory.createCustomVoucher(this.globalScope ? "GLOBAL" : "SINGLE", var9);
         var1.getInventory().addItem(new ItemStack[]{var10});
         var1.playSound(var1.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1.0F, 1.5F);
         String var7 = this.globalScope ? "All Generators" : "Single Generator";
         String var8 = this.permanent ? "Permanent" : ItemFactory.formatDuration(var9);
         var1.sendMessage(TextUtil.text("<green>✔ Successfully forged <gold><bold>Auto-Sell Voucher (" + var7 + " • " + var8 + ")</bold></gold>!</green>"));
      }
   }
}
