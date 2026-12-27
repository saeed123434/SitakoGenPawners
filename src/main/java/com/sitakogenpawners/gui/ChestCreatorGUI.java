package com.sitakogenpawners.gui;

import com.sitakogenpawners.SitakoGenPawnersPlugin;
import com.sitakogenpawners.model.ActiveChest;
import com.sitakogenpawners.model.ForgeSession;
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

public class ChestCreatorGUI implements InventoryHolder {
   private final Plugin plugin;
   private final ItemFactory itemFactory;
   private final ForgeSession session;
   private final Inventory inventory;
   private static final long[] DURATION_PRESETS = new long[]{3600000L, 43200000L, 86400000L, 259200000L, 604800000L, 2592000000L};

   public ChestCreatorGUI(Plugin var1, ItemFactory var2, ForgeSession var3) {
      this.plugin = var1;
      this.itemFactory = var2;
      this.session = var3;
      this.inventory = Bukkit.createInventory(
         this, 54, TextUtil.text("<dark_gray>\ud83d\udee0 <gradient:#00f2fe:#4facfe><bold>CUSTOM CHEST FORGE</bold></gradient></dark_gray>")
      );
      this.refresh();
   }

   public ChestCreatorGUI(Plugin var1, ItemFactory var2, Player var3) {
      this(var1, var2, (var1 instanceof SitakoGenPawnersPlugin var4 && var3 != null)
            ? var4.getForgeSessionManager().getOrCreateSession(var3)
            : null);
   }

   public ChestCreatorGUI(Plugin var1, ItemFactory var2) {
      this(var1, var2, (ForgeSession) null);
   }

   public Inventory getInventory() {
      return this.inventory;
   }

   private int getCapacity() {
      return this.session != null ? this.session.getChestCapacity() : 25000;
   }

   private int getMaxBeacons() {
      return this.session != null ? this.session.getChestMaxBeacons() : 10;
   }

   private ActiveChest.ChestAutoSellMode getAutoSellMode() {
      return this.session != null ? this.session.getChestAutoSellMode() : ActiveChest.ChestAutoSellMode.NONE;
   }

   private double getBuyCost() {
      return this.session != null ? this.session.getChestBuyCost() : 5000.0;
   }

   private boolean isVoucherPermanent() {
      return this.session == null || this.session.isChestVoucherPermanent();
   }

   private int getVoucherDurationIndex() {
      return this.session != null ? this.session.getChestVoucherDurationIndex() : 3;
   }

   private long getVoucherDurationMillis() {
      if (this.isVoucherPermanent()) {
         return 0L;
      } else {
         return this.session != null && this.session.getChestVoucherCustomDurationMillis() > 0L
            ? this.session.getChestVoucherCustomDurationMillis()
            : DURATION_PRESETS[this.getVoucherDurationIndex()];
      }
   }

   public void refresh() {
      this.inventory.clear();
      ItemStack var1 = this.createPane(Material.BLACK_STAINED_GLASS_PANE, "<dark_gray> </dark_gray>");
      ItemStack var2 = this.createPane(Material.CYAN_STAINED_GLASS_PANE, "<dark_gray> </dark_gray>");
      ItemStack var3 = this.createPane(Material.GRAY_STAINED_GLASS_PANE, "<dark_gray> </dark_gray>");

      for (int var4 = 0; var4 < 54; var4++) {
         this.inventory.setItem(var4, var1);
      }

      this.inventory.setItem(0, var2);
      this.inventory.setItem(8, var2);
      this.inventory.setItem(45, var2);
      this.inventory.setItem(53, var2);
      int[] var9 = new int[]{9, 17, 27, 35};

      for (int var5 : var9) {
         this.inventory.setItem(var5, var3);
      }

      this.inventory.setItem(4, this.createCapacityItem());
      this.inventory.setItem(20, this.createConnectedBeaconsItem());
      this.inventory.setItem(22, this.createAutoSellModeItem());
      this.inventory.setItem(24, this.createAutoSellPriceItem());
      this.inventory.setItem(29, this.createVoucherModeItem());
      this.inventory.setItem(31, this.createVoucherDurationItem());
      this.inventory.setItem(33, this.createForgeVoucherButtonItem());
      this.inventory.setItem(38, this.createChestPreviewItem());
      this.inventory.setItem(42, this.createVoucherPreviewItem());
      this.inventory.setItem(45, this.createBackButton());
      this.inventory.setItem(49, this.createForgeChestButton());
   }

   private ItemStack createCapacityItem() {
      ItemStack var1 = new ItemStack(Material.CHEST);
      ItemMeta var2 = var1.getItemMeta();
      if (var2 != null) {
         int var3 = this.getCapacity();
         var2.displayName(
            TextUtil.text("<gradient:#ffd700:#ffaa00><bold>Max Virtual Storage: " + String.format(Locale.ROOT, "%,d", var3) + " Items</bold></gradient>")
         );
         List var4 = List.of(
            TextUtil.text("<gray>Controls how many total items this chest can hold.</gray>"),
            TextUtil.text("<dark_gray>------------------------</dark_gray>"),
            TextUtil.text("<green>◀ Left-Click: <white>+1,000</white></green>"),
            TextUtil.text("<red>▶ Right-Click: <white>-1,000</white></red>"),
            TextUtil.text("<green>⇧ Left-Click: <white>+5,000</white></green>"),
            TextUtil.text("<red>⇧ Right-Click: <white>-5,000</white></red>"),
            TextUtil.text("<gold>✦ Middle-Click: <white>+25,000</white></gold>")
         );
         var2.lore(var4);
         var1.setItemMeta(var2);
      }

      return var1;
   }

   private ItemStack createConnectedBeaconsItem() {
      ItemStack var1 = new ItemStack(Material.BEACON);
      ItemMeta var2 = var1.getItemMeta();
      if (var2 != null) {
         int var3 = this.getMaxBeacons();
         var2.displayName(TextUtil.text("<gradient:#00f2fe:#4facfe><bold>Max Linked Beacons: " + var3 + " Beacons</bold></gradient>"));
         List var4 = List.of(
            TextUtil.text("<gray>Controls how many beacons can simultaneously pipe drops here.</gray>"),
            TextUtil.text("<dark_gray>------------------------</dark_gray>"),
            TextUtil.text("<green>◀ Left-Click: <white>+1 beacon</white></green>"),
            TextUtil.text("<red>▶ Right-Click: <white>-1 beacon</white></red>"),
            TextUtil.text("<green>⇧ Shift + Left: <white>+5 beacons</white></green>"),
            TextUtil.text("<red>⇧ Shift + Right: <white>-5 beacons</white></red>")
         );
         var2.lore(var4);
         var1.setItemMeta(var2);
      }

      return var1;
   }

   private ItemStack createAutoSellModeItem() {
      ActiveChest.ChestAutoSellMode var1 = this.getAutoSellMode();
      Material var2;
      String var3;
      String var4;
      switch (var1) {
         case BUYABLE:
            var2 = Material.GOLD_BLOCK;
            var3 = "<gold><bold>BUYABLE (In-GUI Vault Coins)</bold></gold>";
            var4 = "<gray>Owner must purchase auto-sell in the chest GUI.</gray>";
            break;
         case REDEEMABLE:
            var2 = Material.NETHER_STAR;
            var3 = "<aqua><bold>REDEEMABLE (Voucher Only)</bold></aqua>";
            var4 = "<gray>Auto-sell can only be unlocked via Auto-Sell Vouchers.</gray>";
            break;
         case BOTH:
            var2 = Material.AMETHYST_BLOCK;
            var3 = "<gradient:#00ff87:#60efff><bold>BOTH (Buyable or Voucher)</bold></gradient>";
            var4 = "<gray>Unlockable either with Vault coins OR vouchers.</gray>";
            break;
         case UNLOCKED:
            var2 = Material.EMERALD_BLOCK;
            var3 = "<green><bold>PRE-UNLOCKED & ACTIVE</bold></green>";
            var4 = "<gray>Chest is immediately active and auto-sells upon placement.</gray>";
            break;
         default:
            var2 = Material.REDSTONE_BLOCK;
            var3 = "<red><bold>DISABLED (Storage Only)</bold></red>";
            var4 = "<gray>No auto-sell capability. Pure high-capacity vacuum storage.</gray>";
      }

      ItemStack var5 = new ItemStack(var2);
      ItemMeta var6 = var5.getItemMeta();
      if (var6 != null) {
         var6.displayName(TextUtil.text("<gradient:#00ff87:#60efff><bold>Auto-Sell Unlock Mode</bold></gradient>"));
         ArrayList var7 = new ArrayList();
         var7.add(TextUtil.text("Status: " + var3));
         var7.add(TextUtil.text("<dark_gray>------------------------</dark_gray>"));
         var7.add(TextUtil.text(var4));
         var7.add(TextUtil.text("<dark_gray>------------------------</dark_gray>"));
         var7.add(TextUtil.text("<yellow>• Modes: Disabled | Buyable | Redeemable | Both | Pre-Unlocked</yellow>"));
         var7.add(TextUtil.text("<green>▶ Click to cycle through modes!</green>"));
         var6.lore(var7);
         var5.setItemMeta(var6);
      }

      return var5;
   }

   private ItemStack createAutoSellPriceItem() {
      ActiveChest.ChestAutoSellMode var1 = this.getAutoSellMode();
      boolean var2 = var1 == ActiveChest.ChestAutoSellMode.BUYABLE || var1 == ActiveChest.ChestAutoSellMode.BOTH;
      ItemStack var3 = new ItemStack(var2 ? Material.RAW_GOLD_BLOCK : Material.COPPER_BLOCK);
      ItemMeta var4 = var3.getItemMeta();
      if (var4 != null) {
         if (var2) {
            double var5 = this.getBuyCost();
            var4.displayName(
               TextUtil.text("<gradient:#ffd700:#ffaa00><bold>✦ Auto-Sell Buy Price: $" + String.format(Locale.ROOT, "%,.2f", var5) + " ✦</bold></gradient>")
            );
            List var7 = List.of(
               TextUtil.text("<gray>Configures the Vault money cost for players</gray>"),
               TextUtil.text("<gray>to purchase Auto-Sell inside this chest's GUI.</gray>"),
               TextUtil.text("<dark_gray>------------------------</dark_gray>"),
               TextUtil.text("<green>◀ Left-Click: <white>+$500</white></green>"),
               TextUtil.text("<red>▶ Right-Click: <white>-$500</white></red>"),
               TextUtil.text("<green>⇧ Shift + Left: <white>+$2,500</white></green>"),
               TextUtil.text("<red>⇧ Shift + Right: <white>-$2,500</white></red>"),
               TextUtil.text("<gold>✦ Middle-Click: <white>+$10,000</white></gold>"),
               TextUtil.text("<dark_gray>------------------------</dark_gray>"),
               TextUtil.text("<yellow>⌨ Shift-Click to type custom price in chat!</yellow>")
            );
            var4.lore(var7);
         } else {
            var4.displayName(TextUtil.text("<gray><bold>✦ Auto-Sell Buy Price: N/A ✦</bold></gray>"));
            var4.lore(
               List.of(
                  TextUtil.text("<dark_gray>Only active when Auto-Sell Mode is set to</dark_gray>"),
                  TextUtil.text("<yellow>BUYABLE</yellow> <dark_gray>or</dark_gray> <yellow>BOTH</yellow><dark_gray>.</dark_gray>"),
                  TextUtil.text("<dark_gray>------------------------</dark_gray>"),
                  TextUtil.text("<gray>Cycle Auto-Sell Mode at Slot 22 to enable price setup.</gray>")
               )
            );
         }

         var3.setItemMeta(var4);
      }

      return var3;
   }

   private ItemStack createVoucherModeItem() {
      boolean var1 = this.isVoucherPermanent();
      ItemStack var2 = new ItemStack(var1 ? Material.NETHER_STAR : Material.CLOCK);
      ItemMeta var3 = var2.getItemMeta();
      if (var3 != null) {
         var3.displayName(TextUtil.text("<gradient:#00f2fe:#4facfe><bold>✦ Chest Voucher Mode ✦</bold></gradient>"));
         List var4 = List.of(
            TextUtil.text("<gray>Mode: " + (var1 ? "<green><bold>PERMANENT UNLOCK</bold></green>" : "<yellow><bold>TIMED BOOSTER</bold></yellow>") + "</gray>"),
            TextUtil.text("<dark_gray>------------------------</dark_gray>"),
            TextUtil.text(
               var1
                  ? "<gray>Forges vouchers that grant permanent Auto-Sell to the chest.</gray>"
                  : "<gray>Forges vouchers that grant temporary Auto-Sell for a set time.</gray>"
            ),
            TextUtil.text("<dark_gray>------------------------</dark_gray>"),
            TextUtil.text("<yellow>▶ Click to toggle Permanent vs Timed!</yellow>")
         );
         var3.lore(var4);
         var2.setItemMeta(var3);
      }

      return var2;
   }

   private ItemStack createVoucherDurationItem() {
      boolean var1 = this.isVoucherPermanent();
      ItemStack var2 = new ItemStack(Material.COMPASS);
      ItemMeta var3 = var2.getItemMeta();
      if (var3 != null) {
         if (var1) {
            var3.displayName(TextUtil.text("<gray><bold>✦ Voucher Duration: Permanent ✦</bold></gray>"));
            var3.lore(
               List.of(
                  TextUtil.text("<dark_gray>Voucher mode is currently set to Permanent.</dark_gray>"),
                  TextUtil.text("<gray>Switch Mode at Slot 29 to Timed to configure duration.</gray>")
               )
            );
         } else {
            long var4 = this.getVoucherDurationMillis();
            String var6 = ItemFactory.formatDuration(var4);
            var3.displayName(TextUtil.text("<gradient:#ffd700:#ffaa00><bold>✦ Active Duration: " + var6 + " ✦</bold></gradient>"));
            var3.lore(
               List.of(
                  TextUtil.text("<gray>Presets: <yellow>1h, 12h, 1d, 3d, 7d, 30d</yellow></gray>"),
                  TextUtil.text("<dark_gray>------------------------</dark_gray>"),
                  TextUtil.text("<green>▶ Click to cycle duration presets!</green>"),
                  TextUtil.text("<yellow>⌨ Shift-Click to type custom duration in chat</yellow>"),
                  TextUtil.text("<gray>(e.g. 3d, 12h, 45m)</gray>")
               )
            );
         }

         var2.setItemMeta(var3);
      }

      return var2;
   }

   private ItemStack createForgeVoucherButtonItem() {
      ItemStack var1 = new ItemStack(Material.ANVIL);
      ItemMeta var2 = var1.getItemMeta();
      if (var2 != null) {
         long var3 = this.getVoucherDurationMillis();
         String var5 = var3 <= 0L ? "Permanent" : ItemFactory.formatDuration(var3);
         var2.displayName(TextUtil.text("<gradient:#00ff87:#60efff><bold>\ud83c\udf81 FORGE CHEST VOUCHER \ud83c\udf81</bold></gradient>"));
         var2.lore(
            List.of(
               TextUtil.text("<gray>Generates a dedicated <aqua><bold>Chest Auto-Sell Voucher</bold></aqua></gray>"),
               TextUtil.text("<gray>Duration: <yellow><bold>" + var5 + "</bold></yellow></gray>"),
               TextUtil.text("<dark_gray>------------------------</dark_gray>"),
               TextUtil.text("<green>▶ Click to receive voucher into inventory!</green>")
            )
         );
         var1.setItemMeta(var2);
      }

      return var1;
   }

   private ItemStack createChestPreviewItem() {
      return this.itemFactory == null
         ? this.createPane(Material.GRAY_STAINED_GLASS_PANE, "<gray>Chest Preview</gray>")
         : this.itemFactory.createCustomChest("⚡ Cyber Storage Chest", this.getCapacity(), this.getMaxBeacons(), this.getAutoSellMode(), this.getBuyCost());
   }

   private ItemStack createVoucherPreviewItem() {
      return this.itemFactory == null
         ? this.createPane(Material.GRAY_STAINED_GLASS_PANE, "<gray>Voucher Preview</gray>")
         : this.itemFactory.createChestVoucher(this.getVoucherDurationMillis());
   }

   private ItemStack createForgeChestButton() {
      ItemStack var1 = new ItemStack(Material.NETHERITE_UPGRADE_SMITHING_TEMPLATE);
      ItemMeta var2 = var1.getItemMeta();
      if (var2 != null) {
         double var3 = this.getBuyCost();
         var2.displayName(TextUtil.text("<gradient:#00ff88:#00aa44><bold>✔ Forge Custom Chest Item</bold></gradient>"));
         List var5 = List.of(
            TextUtil.text("<gray>Constructs the custom vacuum chest with:</gray>"),
            TextUtil.text("<gray>• Storage: <gold><bold>" + String.format(Locale.ROOT, "%,d", this.getCapacity()) + "</bold></gold> items</gray>"),
            TextUtil.text("<gray>• Max Beacons: <aqua><bold>" + this.getMaxBeacons() + "</bold></aqua> links</gray>"),
            TextUtil.text("<gray>• Auto-Sell Mode: <yellow><bold>" + this.getAutoSellMode().name() + "</bold></yellow></gray>"),
            TextUtil.text("<gray>• Buy Price: <gold><bold>$" + String.format(Locale.ROOT, "%,.2f", var3) + "</bold></gold></gray>"),
            TextUtil.text("<dark_gray>------------------------</dark_gray>"),
            TextUtil.text("<green>▶ Click to receive chest into inventory!</green>")
         );
         var2.lore(var5);
         var1.setItemMeta(var2);
      }

      return var1;
   }

   private ItemStack createBackButton() {
      ItemStack var1 = new ItemStack(Material.BARRIER);
      ItemMeta var2 = var1.getItemMeta();
      if (var2 != null) {
         var2.displayName(TextUtil.text("<red><bold>◀ Return</bold></red>"));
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
      if (var2 == 4) {
         int var4 = 0;
         if (var3 == ClickType.MIDDLE) {
            var4 = 25000;
         } else if (var3.isShiftClick()) {
            var4 = var3.isLeftClick() ? 5000 : -5000;
         } else {
            var4 = var3.isLeftClick() ? 1000 : -1000;
         }

         if (this.session != null) {
            this.session.adjustChestCapacity(var4);
         }

         var1.playSound(var1.getLocation(), Sound.UI_BUTTON_CLICK, 0.7F, 1.2F);
         this.refresh();
      } else if (var2 == 20) {
         int var11 = var3.isShiftClick() ? (var3.isLeftClick() ? 5 : -5) : (var3.isLeftClick() ? 1 : -1);
         if (this.session != null) {
            this.session.adjustChestMaxBeacons(var11);
         }

         var1.playSound(var1.getLocation(), Sound.UI_BUTTON_CLICK, 0.7F, 1.2F);
         this.refresh();
      } else if (var2 == 22) {
         ActiveChest.ChestAutoSellMode[] var12 = ActiveChest.ChestAutoSellMode.values();
         int var5 = this.getAutoSellMode().ordinal();
         if (var3.isRightClick()) {
            var5 = (var5 - 1 + var12.length) % var12.length;
         } else {
            var5 = (var5 + 1) % var12.length;
         }

         if (this.session != null) {
            this.session.setChestAutoSellMode(var12[var5]);
         }

         var1.playSound(var1.getLocation(), Sound.BLOCK_NOTE_BLOCK_BELL, 0.8F, 1.2F);
         this.refresh();
      } else if (var2 == 24) {
         ActiveChest.ChestAutoSellMode var13 = this.getAutoSellMode();
         if (var13 != ActiveChest.ChestAutoSellMode.BUYABLE && var13 != ActiveChest.ChestAutoSellMode.BOTH) {
            var1.playSound(var1.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 0.8F, 0.8F);
            var1.sendMessage(TextUtil.text("<yellow>Auto-Sell Price is only active when Mode is set to BUYABLE or BOTH!</yellow>"));
         } else if (var3.isShiftClick()) {
            if (this.session != null) {
               this.session.setPromptState(ForgeSession.PromptState.CHEST_BUY_PRICE_INPUT);
               var1.closeInventory();
               var1.playSound(var1.getLocation(), Sound.BLOCK_NOTE_BLOCK_PLING, 1.0F, 1.5F);
               var1.sendMessage(TextUtil.text("<gradient:#ffd700:#ffaa00><bold>✦ CUSTOM CHEST AUTO-SELL PRICE ✦</bold></gradient>"));
               var1.sendMessage(
                  TextUtil.text(
                     "<gray>Type the desired unlock price in chat (e.g. <yellow>5000</yellow>, <yellow>25000</yellow>) or '<red>cancel</red>':</gray>"
                  )
               );
            }
         } else {
            double var19;
            if (var3 == ClickType.MIDDLE) {
               var19 = 10000.0;
            } else if (var3.isRightClick()) {
               var19 = -500.0;
            } else {
               var19 = 500.0;
            }

            if (this.session != null) {
               this.session.adjustChestBuyCost(var19);
            }

            var1.playSound(var1.getLocation(), Sound.UI_BUTTON_CLICK, 0.8F, 1.3F);
            this.refresh();
         }
      } else if (var2 == 29) {
         if (this.session != null) {
            this.session.setChestVoucherPermanent(!this.session.isChestVoucherPermanent());
         }

         var1.playSound(var1.getLocation(), Sound.UI_BUTTON_CLICK, 0.8F, 1.2F);
         this.refresh();
      } else if (var2 == 31) {
         if (this.isVoucherPermanent()) {
            if (this.session != null) {
               this.session.setChestVoucherPermanent(false);
            }

            var1.playSound(var1.getLocation(), Sound.UI_BUTTON_CLICK, 0.8F, 1.2F);
            this.refresh();
         } else if (var3.isShiftClick()) {
            if (this.session != null) {
               this.session.setPromptState(ForgeSession.PromptState.CHEST_VOUCHER_DURATION_INPUT);
               var1.closeInventory();
               var1.playSound(var1.getLocation(), Sound.BLOCK_NOTE_BLOCK_PLING, 1.0F, 1.5F);
               var1.sendMessage(TextUtil.text("<gradient:#00f2fe:#4facfe><bold>✦ CUSTOM CHEST VOUCHER DURATION ✦</bold></gradient>"));
               var1.sendMessage(
                  TextUtil.text(
                     "<gray>Type the duration in chat (e.g. <yellow>3d</yellow>, <yellow>12h</yellow>, <yellow>45m</yellow>) or '<red>cancel</red>':</gray>"
                  )
               );
            }
         } else {
            if (this.session != null) {
               this.session.setChestVoucherCustomDurationMillis(0L);
               int var14 = (this.session.getChestVoucherDurationIndex() + 1) % DURATION_PRESETS.length;
               this.session.setChestVoucherDurationIndex(var14);
            }

            var1.playSound(var1.getLocation(), Sound.UI_BUTTON_CLICK, 0.8F, 1.3F);
            this.refresh();
         }
      } else if (var2 == 33) {
         if (this.itemFactory != null) {
            ItemStack var15 = this.itemFactory.createChestVoucher(this.getVoucherDurationMillis());
            var1.getInventory().addItem(new ItemStack[]{var15});
            var1.playSound(var1.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1.0F, 1.5F);
            String var20 = this.getVoucherDurationMillis() <= 0L ? "Permanent" : ItemFactory.formatDuration(this.getVoucherDurationMillis());
            var1.sendMessage(
               TextUtil.text("<green>✔ Forged <gradient:#00f2fe:#4facfe><bold>Vacuum Chest Auto-Sell Voucher</bold></gradient> (" + var20 + ")!</green>")
            );
         }
      } else if (var2 == 45) {
         var1.playSound(var1.getLocation(), Sound.UI_BUTTON_CLICK, 0.7F, 0.8F);
         Plugin var21 = this.plugin;
         if (this.plugin instanceof SitakoGenPawnersPlugin) {
            SitakoGenPawnersPlugin var16 = (SitakoGenPawnersPlugin)var21;
            var1.openInventory(new BeaconSettingsGUI(var16, var16.getPriceManager(), var16.getGeneratorManager(), var16.getHologramManager()).getInventory());
         } else {
            var1.closeInventory();
         }
      } else if (var2 == 49 && this.itemFactory != null) {
         int var17 = this.getCapacity();
         int var22 = this.getMaxBeacons();
         ActiveChest.ChestAutoSellMode var6 = this.getAutoSellMode();
         double var7 = this.getBuyCost();
         ItemStack var9 = this.itemFactory.createCustomChest("⚡ Cyber Storage Chest", var17, var22, var6, var7);
         var1.getInventory().addItem(new ItemStack[]{var9});
         var1.playSound(var1.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1.0F, 1.2F);
         var1.sendMessage(
            TextUtil.text(
               "<green>✔ Forged <gold><bold>Cyber Storage Chest</bold></gold> ("
                  + String.format(Locale.ROOT, "%,d", var17)
                  + " cap, Mode: <yellow>"
                  + var6.name()
                  + "</yellow>, Buy Price: <gold>$"
                  + String.format(Locale.ROOT, "%,.2f", var7)
                  + "</gold>)!</green>"
            )
         );
         var1.closeInventory();
      }
   }
}
