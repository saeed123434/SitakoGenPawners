package com.sitakogenpawners.gui;

import com.sitakogenpawners.SitakoGenPawnersPlugin;
import com.sitakogenpawners.display.HologramManager;
import com.sitakogenpawners.manager.GeneratorManager;
import com.sitakogenpawners.manager.PriceManager;
import com.sitakogenpawners.model.ForgeSession;
import com.sitakogenpawners.util.TextUtil;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.entity.Display.Billboard;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.Plugin;

public class BeaconSettingsGUI implements InventoryHolder {
   private final Plugin plugin;
   private final PriceManager priceManager;
   private final GeneratorManager generatorManager;
   private final HologramManager hologramManager;
   private final Inventory inventory;
   private int currentPage = 1;
   private final Map<Integer, Object> slotItemMap = new HashMap<>();

   public static Component getPageTitle(int var0) {
      return var0 == 2
         ? TextUtil.text("<dark_gray>⚙ <gradient:#00f2fe:#4facfe><bold>VISUAL ECONOMY (PAGE 2/2)</bold></gradient></dark_gray>")
         : TextUtil.text("<dark_gray>⚙ <gradient:#00f2fe:#4facfe><bold>SYSTEM SETTINGS (PAGE 1/2)</bold></gradient></dark_gray>");
   }

   public BeaconSettingsGUI(Plugin var1, PriceManager var2, GeneratorManager var3, HologramManager var4, int var5) {
      this.plugin = var1;
      SitakoGenPawnersPlugin var6 = var1 instanceof SitakoGenPawnersPlugin var7 ? var7 : null;
      this.priceManager = var2 != null ? var2 : (var6 != null ? var6.getPriceManager() : null);
      this.generatorManager = var3 != null ? var3 : (var6 != null ? var6.getGeneratorManager() : null);
      this.hologramManager = var4 != null ? var4 : (var6 != null ? var6.getHologramManager() : null);
      this.currentPage = Math.max(1, Math.min(2, var5));
      this.inventory = Bukkit.createInventory(this, 54, getPageTitle(this.currentPage));
      this.refresh();
   }

   public BeaconSettingsGUI(Plugin var1, PriceManager var2, GeneratorManager var3, HologramManager var4) {
      this(var1, var2, var3, var4, 1);
   }

   public BeaconSettingsGUI(Plugin var1, PriceManager var2, GeneratorManager var3) {
      this(var1, var2, var3, null, 1);
   }

   public Inventory getInventory() {
      return this.inventory;
   }

   public int getCurrentPage() {
      return this.currentPage;
   }

   public void setPage(int var1) {
      this.currentPage = Math.max(1, Math.min(2, var1));
      this.refresh();
   }

   public void refresh() {
      this.inventory.clear();
      this.slotItemMap.clear();
      ItemStack var1 = this.createPane(Material.BLACK_STAINED_GLASS_PANE, "<dark_gray> </dark_gray>");
      ItemStack var2 = this.createPane(Material.CYAN_STAINED_GLASS_PANE, "<dark_gray> </dark_gray>");

      for (int var3 = 0; var3 < 54; var3++) {
         this.inventory.setItem(var3, var1);
      }

      this.inventory.setItem(0, var2);
      this.inventory.setItem(8, var2);
      this.inventory.setItem(45, var2);
      this.inventory.setItem(53, var2);
      if (this.currentPage == 1) {
         this.renderPageOne();
      } else {
         this.renderPageTwo();
      }
   }

   private void renderPageOne() {
      ItemStack var1 = this.createPane(Material.GRAY_STAINED_GLASS_PANE, "<dark_gray> </dark_gray>");
      int[] var2 = new int[]{9, 17, 18, 26, 27, 35, 36, 44};

      for (int var3 : var2) {
         this.inventory.setItem(var3, var1);
      }

      this.inventory.setItem(4, this.createOverviewItem());
      this.inventory.setItem(10, this.createFastMiningItem());
      this.inventory.setItem(12, this.createDirectDeliveryItem());
      this.inventory.setItem(14, this.createRenderDistanceItem());
      this.inventory.setItem(16, this.createParticleFXItem());
      this.inventory.setItem(20, this.createAutoSellConfigItem());
      this.inventory.setItem(22, this.createFuelSettingsButton());
      this.inventory.setItem(24, this.createEconomyPageButton());
      this.inventory.setItem(29, this.createPlacementLimitItem());
      this.inventory.setItem(31, this.createChunkLimitItem());
      this.inventory.setItem(33, this.createTrustSettingItem());
      this.inventory.setItem(38, this.createChestCreatorButton());
      this.inventory.setItem(40, this.createVoucherCreatorButton());
      this.inventory.setItem(42, this.createHologramStyleItem());
      this.inventory.setItem(45, this.createCloseButton());
      this.inventory.setItem(49, this.createPageIndicatorItem(1, 2, "System Settings & Modules"));
      this.inventory.setItem(53, this.createNextPageButton());
   }

   private void renderPageTwo() {
      this.inventory.setItem(4, this.createEconomyHeaderItem());
      ArrayList var1 = new ArrayList();
      if (this.priceManager != null) {
         var1.addAll(this.priceManager.getAllCustomItems());
         var1.addAll(this.priceManager.getAllTrackedMaterials());
      }

      for (int var2 = 0; var2 < 36; var2++) {
         int var3 = 9 + var2;
         if (var2 < var1.size()) {
            Object var4 = var1.get(var2);
            if (var4 instanceof PriceManager.CustomPriceEntry var5) {
               this.inventory.setItem(var3, this.createCustomPriceItem(var5));
               this.slotItemMap.put(var3, var5);
            } else if (var4 instanceof Material var6) {
               this.inventory.setItem(var3, this.createPriceItem(var6));
               this.slotItemMap.put(var3, var6);
            }
         } else {
            this.inventory.setItem(var3, this.createPane(Material.GRAY_STAINED_GLASS_PANE, "<dark_gray> </dark_gray>"));
         }
      }

      this.inventory.setItem(45, this.createPrevPageButton());
      this.inventory.setItem(49, this.createPageIndicatorItem(2, 2, "Item Economy Prices"));
      this.inventory.setItem(53, this.createAddItemFromHandButton());
   }

   private ItemStack createOverviewItem() {
      ItemStack var1 = new ItemStack(Material.NETHER_STAR);
      ItemMeta var2 = var1.getItemMeta();
      if (var2 != null) {
         var2.displayName(TextUtil.text("<gradient:#00f2fe:#4facfe><bold>⚙ SYSTEM CONFIGURATION OVERVIEW ⚙</bold></gradient>"));
         int var3 = this.generatorManager != null ? this.generatorManager.getAllGenerators().size() : 0;
         int var4 = this.priceManager != null ? this.priceManager.getAllTrackedMaterials().size() + this.priceManager.getAllCustomItems().size() : 0;
         boolean var5 = this.plugin.getConfig().getBoolean("autosell.enabled", true);
         boolean var6 = this.plugin.getConfig().getBoolean("fuel.enabled", false);
         boolean var7 = this.plugin.getConfig().getBoolean("protection.trust-enabled", true);
         int var8 = this.plugin.getConfig().getInt("limits.max-generators-per-chunk", 0);
         List var9 = List.of(
            TextUtil.text("<gray>Engine Version: <aqua><bold>v1.5.0 Modern</bold></aqua></gray>"),
            TextUtil.text("<dark_gray>------------------------</dark_gray>"),
            TextUtil.text("<gray>• Active Placed Beacons: <yellow><bold>" + var3 + "</bold></yellow></gray>"),
            TextUtil.text("<gray>• Global Auto-Sell Engine: " + (var5 ? "<green><bold>ACTIVE</bold></green>" : "<red><bold>DISABLED</bold></red>") + "</gray>"),
            TextUtil.text(
               "<gray>• Energy Core & Fuel Engine: " + (var6 ? "<green><bold>ACTIVE</bold></green>" : "<red><bold>DISABLED</bold></red>") + "</gray>"
            ),
            TextUtil.text("<gray>• Island Trust Protection: " + (var7 ? "<green><bold>ACTIVE</bold></green>" : "<red><bold>DISABLED</bold></red>") + "</gray>"),
            TextUtil.text("<gray>• Chunk Density Limit: <yellow><bold>" + (var8 <= 0 ? "Unlimited" : var8 + "/chunk") + "</bold></yellow></gray>"),
            TextUtil.text("<gray>• Tracked Economy Prices: <gold><bold>" + var4 + " Items</bold></gold></gray>"),
            TextUtil.text("<dark_gray>------------------------</dark_gray>"),
            TextUtil.text("<green>✔ All sub-systems operational and synchronized.</green>")
         );
         var2.lore(var9);
         var1.setItemMeta(var2);
      }

      return var1;
   }

   private ItemStack createEconomyPageButton() {
      ItemStack var1 = new ItemStack(Material.EMERALD);
      ItemMeta var2 = var1.getItemMeta();
      if (var2 != null) {
         var2.displayName(TextUtil.text("<gradient:#00ff87:#60efff><bold>\ud83c\udff7 Visual Economy & Pricing (Page 2)</bold></gradient>"));
         int var3 = this.priceManager != null ? this.priceManager.getAllTrackedMaterials().size() + this.priceManager.getAllCustomItems().size() : 0;
         List var4 = List.of(
            TextUtil.text("<gray>Tracked Prices: <gold><bold>" + var3 + " Items</bold></gold></gray>"),
            TextUtil.text("<dark_gray>------------------------</dark_gray>"),
            TextUtil.text("<gray>Configure base prices for generator drops,</gray>"),
            TextUtil.text("<gray>sell-all values, and custom items in a live grid.</gray>"),
            TextUtil.text("<dark_gray>------------------------</dark_gray>"),
            TextUtil.text("<green>▶ Click to open Visual Economy (Page 2)</green>")
         );
         var2.lore(var4);
         var1.setItemMeta(var2);
      }

      return var1;
   }

   private ItemStack createVoucherCreatorButton() {
      ItemStack var1 = new ItemStack(Material.NETHER_STAR);
      ItemMeta var2 = var1.getItemMeta();
      if (var2 != null) {
         var2.displayName(TextUtil.text("<gradient:#ffd700:#ffaa00><bold>\ud83d\udcdc Auto-Sell Voucher Forge</bold></gradient>"));
         List var3 = List.of(
            TextUtil.text("<gray>Forge administrative Auto-Sell vouchers</gray>"),
            TextUtil.text("<gray>with Single-Target, Global, or Timed durations.</gray>"),
            TextUtil.text("<dark_gray>------------------------</dark_gray>"),
            TextUtil.text("<green>▶ Click to open Voucher Creator GUI</green>")
         );
         var2.lore(var3);
         var1.setItemMeta(var2);
      }

      return var1;
   }

   private ItemStack createFastMiningItem() {
      boolean var1 = this.plugin.getConfig().getBoolean("mining.instant", true);
      ItemStack var2 = new ItemStack(var1 ? Material.DIAMOND_PICKAXE : Material.WOODEN_PICKAXE);
      ItemMeta var3 = var2.getItemMeta();
      if (var3 != null) {
         var3.displayName(TextUtil.text("<gold><bold>Fast Instant Mining</bold></gold>"));
         List var4 = List.of(
            TextUtil.text("<gray>Status: " + (var1 ? "<green><bold>INSTANT BREAK</bold></green>" : "<red>VANILLA SPEED</red>") + "</gray>"),
            TextUtil.text("<gray>Placed beacon generators break instantly</gray>"),
            TextUtil.text("<gray>without slow vanilla mining delay.</gray>"),
            TextUtil.text("<dark_gray>------------------------</dark_gray>"),
            TextUtil.text("<yellow>▶ Click to toggle setting!</yellow>")
         );
         var3.lore(var4);
         var2.setItemMeta(var3);
      }

      return var2;
   }

   private ItemStack createDirectDeliveryItem() {
      boolean var1 = this.plugin.getConfig().getBoolean("mining.direct-delivery", true);
      ItemStack var2 = new ItemStack(var1 ? Material.CHEST : Material.BARREL);
      ItemMeta var3 = var2.getItemMeta();
      if (var3 != null) {
         var3.displayName(TextUtil.text("<gold><bold>Direct Delivery Mode</bold></gold>"));
         List var4 = List.of(
            TextUtil.text("<gray>Status: " + (var1 ? "<green><bold>DIRECT TO INVENTORY</bold></green>" : "<red>DROP ON GROUND</red>") + "</gray>"),
            TextUtil.text("<gray>When a beacon is broken, the beacon item</gray>"),
            TextUtil.text("<gray>deposits directly into player inventory.</gray>"),
            TextUtil.text("<dark_gray>------------------------</dark_gray>"),
            TextUtil.text("<yellow>▶ Click to toggle setting!</yellow>")
         );
         var3.lore(var4);
         var2.setItemMeta(var3);
      }

      return var2;
   }

   private ItemStack createUpgradeToggleItem() {
      boolean var1 = this.plugin.getConfig().getBoolean("upgrade.enabled", true);
      ItemStack var2 = new ItemStack(var1 ? Material.GOLD_BLOCK : Material.REDSTONE_BLOCK);
      ItemMeta var3 = var2.getItemMeta();
      if (var3 != null) {
         var3.displayName(TextUtil.text("<gradient:#ffd700:#ffaa00><bold>Storage Capacity Upgrades</bold></gradient>"));
         String var4 = var1 ? "<green><bold>ENABLED</bold></green>" : "<red><bold>DISABLED</bold></red>";
         List var5 = List.of(
            TextUtil.text("<gray>Status: " + var4 + "</gray>"),
            TextUtil.text("<gray>When enabled, players can spend money</gray>"),
            TextUtil.text("<gray>in GUI to upgrade beacon max storage.</gray>"),
            TextUtil.text("<gray>When disabled, capacity remains fixed.</gray>"),
            TextUtil.text("<dark_gray>------------------------</dark_gray>"),
            TextUtil.text("<yellow>▶ Click to toggle setting!</yellow>")
         );
         var3.lore(var5);
         var2.setItemMeta(var3);
      }

      return var2;
   }

   private ItemStack createRenderDistanceItem() {
      int var1 = this.plugin.getConfig().getInt("rendering.chunk-radius", 3);
      ItemStack var2 = new ItemStack(Material.SPYGLASS);
      ItemMeta var3 = var2.getItemMeta();
      if (var3 != null) {
         var3.displayName(TextUtil.text("<gradient:#00f2fe:#4facfe><bold>Beacon Render Distance</bold></gradient>"));
         List var4 = List.of(
            TextUtil.text("<gray>Current Radius: <yellow><bold>" + var1 + " Chunks</bold></yellow> (<white>" + var1 * 16 + " blocks</white>)</gray>"),
            TextUtil.text("<dark_gray>------------------------</dark_gray>"),
            TextUtil.text("<gray>Controls how far away beacon holograms</gray>"),
            TextUtil.text("<gray>render and are visible to players.</gray>"),
            TextUtil.text("<dark_gray>------------------------</dark_gray>"),
            TextUtil.text("<green>◀ Left-Click: <white>+1 Chunk</white></green>"),
            TextUtil.text("<red>▶ Right-Click: <white>-1 Chunk</white></red>"),
            TextUtil.text("<aqua>⇧ Shift-Click: <white>Reset to 3 Chunks</white></aqua>")
         );
         var3.lore(var4);
         var2.setItemMeta(var3);
      }

      return var2;
   }

   private ItemStack createParticleFXItem() {
      boolean var1 = this.plugin.getConfig().getBoolean("particles.helix-enabled", true);
      ItemStack var2 = new ItemStack(var1 ? Material.FIREWORK_ROCKET : Material.GUNPOWDER);
      ItemMeta var3 = var2.getItemMeta();
      if (var3 != null) {
         var3.displayName(TextUtil.text("<gradient:#f857a6:#ff5858><bold>Cyber Helix Particle FX</bold></gradient>"));
         List var4 = List.of(
            TextUtil.text("<gray>Status: " + (var1 ? "<green><bold>ENABLED</bold></green>" : "<red>DISABLED</red>") + "</gray>"),
            TextUtil.text("<gray>Spawns double-helix cyber particle</gray>"),
            TextUtil.text("<gray>rings around active generating beacons.</gray>"),
            TextUtil.text("<dark_gray>------------------------</dark_gray>"),
            TextUtil.text("<yellow>▶ Click to toggle setting!</yellow>")
         );
         var3.lore(var4);
         var2.setItemMeta(var3);
      }

      return var2;
   }

   private ItemStack createPlacementLimitItem() {
      int var1 = this.plugin.getConfig().getInt("limits.max-beacons-per-player", 0);
      ItemStack var2 = new ItemStack(Material.ARMOR_STAND);
      ItemMeta var3 = var2.getItemMeta();
      if (var3 != null) {
         var3.displayName(TextUtil.text("<gradient:#00ff87:#60efff><bold>Beacon Placement Limit</bold></gradient>"));
         String var4 = var1 <= 0 ? "<green><bold>UNLIMITED</bold></green>" : "<gold><bold>" + var1 + " Per Player</bold></gold>";
         List var5 = List.of(
            TextUtil.text("<gray>Default Limit: " + var4 + "</gray>"),
            TextUtil.text("<dark_gray>------------------------</dark_gray>"),
            TextUtil.text("<gray>Restricts default placed beacons per player.</gray>"),
            TextUtil.text("<gray>Individual limits can be upgraded via</gray>"),
            TextUtil.text("<yellow>/genlimit add <player> <amount></yellow>!"),
            TextUtil.text("<dark_gray>------------------------</dark_gray>"),
            TextUtil.text("<green>◀ Left-Click: <white>Cycle (Unlimited, 1, 3, 5, 10, 20)</white></green>"),
            TextUtil.text("<red>▶ Right-Click: <white>Reset to Unlimited</white></red>"),
            TextUtil.text("<aqua>⇧ Shift-Click: <white>Type exact limit in chat</white></aqua>")
         );
         var3.lore(var5);
         var2.setItemMeta(var3);
      }

      return var2;
   }

   private ItemStack createAutoSellConfigItem() {
      ItemStack var1 = new ItemStack(Material.GOLD_INGOT);
      ItemMeta var2 = var1.getItemMeta();
      if (var2 != null) {
         String var3 = this.plugin.getConfig().getString("autosell.mode", "BUYABLE").toUpperCase(Locale.ROOT);
         var2.displayName(TextUtil.text("<gradient:#00ff87:#60efff><bold>✦ Auto-Sell System Settings ✦</bold></gradient>"));
         List var4 = List.of(
            TextUtil.text("<gray>Current Mode: <gold><bold>" + var3 + "</bold></gold></gray>"),
            TextUtil.text("<gray>Configure Buyable, Voucher Redeemable,</gray>"),
            TextUtil.text("<gray>Rank Permissions, or Free for All!</gray>"),
            TextUtil.text("<dark_gray>------------------------</dark_gray>"),
            TextUtil.text("<yellow>▶ Click to open Auto-Sell Setup GUI</yellow>")
         );
         var2.lore(var4);
         var1.setItemMeta(var2);
      }

      return var1;
   }

   private ItemStack createChestCreatorButton() {
      ItemStack var1 = new ItemStack(Material.CHEST);
      ItemMeta var2 = var1.getItemMeta();
      if (var2 != null) {
         var2.displayName(TextUtil.text("<gradient:#00f2fe:#4facfe><bold>\ud83d\udee0 Forge Vacuum Storage Chest</bold></gradient>"));
         List var3 = List.of(
            TextUtil.text("<gray>Create custom vacuum chests with</gray>"),
            TextUtil.text("<gray>10,000 to 100,000+ virtual storage,</gray>"),
            TextUtil.text("<gray>and 5 distinct Auto-Sell unlock modes!</gray>"),
            TextUtil.text("<dark_gray>------------------------</dark_gray>"),
            TextUtil.text("<yellow>▶ Click to open Chest Forge GUI</yellow>")
         );
         var2.lore(var3);
         var1.setItemMeta(var2);
      }

      return var1;
   }

   private ItemStack createPresetsManagerButton() {
      boolean var1 = this.plugin.getConfig().getBoolean("presets.enabled", true);
      ItemStack var2 = new ItemStack(Material.BEACON);
      ItemMeta var3 = var2.getItemMeta();
      if (var3 != null) {
         var3.displayName(TextUtil.text("<gradient:#ffd200:#f7971e><bold>⚡ Beacon Presets & Store</bold></gradient>"));
         String var4 = var1 ? "<green><bold>ENABLED</bold></green>" : "<red><bold>DISABLED</bold></red>";
         List var5 = List.of(
            TextUtil.text("<gray>Preset Shop Status: " + var4 + "</gray>"),
            TextUtil.text("<dark_gray>------------------------</dark_gray>"),
            TextUtil.text("<gray>Browse saved presets, take items,</gray>"),
            TextUtil.text("<gray>and copy Tebex store commands.</gray>"),
            TextUtil.text("<dark_gray>------------------------</dark_gray>"),
            TextUtil.text("<green>◀ Left-Click: <white>Open Presets Browser</white></green>"),
            TextUtil.text("<yellow>▶ Right-Click: <white>Toggle Shop (" + (var1 ? "Disable" : "Enable") + ")</white></yellow>")
         );
         var3.lore(var5);
         var2.setItemMeta(var3);
      }

      return var2;
   }

   private ItemStack createFuelSettingsButton() {
      boolean var1 = this.plugin.getConfig().getBoolean("fuel.enabled", false);
      ItemStack var2 = new ItemStack(var1 ? Material.LAVA_BUCKET : Material.BUCKET);
      ItemMeta var3 = var2.getItemMeta();
      if (var3 != null) {
         var3.displayName(TextUtil.text("<gradient:#ffd700:#ff5500><bold>⚡ Fuel & Energy System ⚡</bold></gradient>"));
         List var4 = List.of(
            TextUtil.text("<gray>Status: " + (var1 ? "<green><bold>ENABLED</bold></green>" : "<red><bold>DISABLED</bold></red>") + "</gray>"),
            TextUtil.text("<gray>Configure fuel requirement toggles,</gray>"),
            TextUtil.text("<gray>Vault recharge costs & custom fuel batteries.</gray>"),
            TextUtil.text("<dark_gray>------------------------</dark_gray>"),
            TextUtil.text("<yellow>▶ Click to open Fuel Settings!</yellow>")
         );
         var3.lore(var4);
         var2.setItemMeta(var3);
      }

      return var2;
   }

   private ItemStack createTrustSettingItem() {
      boolean var1 = this.plugin.getConfig().getBoolean("protection.trust-enabled", true);
      ItemStack var2 = new ItemStack(var1 ? Material.SHIELD : Material.IRON_DOOR);
      ItemMeta var3 = var2.getItemMeta();
      if (var3 != null) {
         var3.displayName(TextUtil.text("<gradient:#4facfe:#00f2fe><bold>\ud83d\udee1 Beacon Trust & Protection</bold></gradient>"));
         String var4 = var1 ? "<green><bold>ENABLED (Protected)</bold></green>" : "<red><bold>DISABLED (Public / Anyone)</bold></red>";
         List var5 = List.of(
            TextUtil.text("<gray>Status: " + var4 + "</gray>"),
            TextUtil.text("<dark_gray>------------------------</dark_gray>"),
            TextUtil.text("<gray>When enabled, only trusted players and the</gray>"),
            TextUtil.text("<gray>owner can open or break placed beacons.</gray>"),
            TextUtil.text("<gray>Manage trusts via <white>/beacontrust <player></white>.</gray>"),
            TextUtil.text("<dark_gray>------------------------</dark_gray>"),
            TextUtil.text("<yellow>▶ Click to toggle setting!</yellow>")
         );
         var3.lore(var5);
         var2.setItemMeta(var3);
      }

      return var2;
   }

   private ItemStack createChunkLimitItem() {
      int var1 = this.plugin.getConfig().getInt("limits.max-generators-per-chunk", 0);
      ItemStack var2 = new ItemStack(Material.LODESTONE);
      ItemMeta var3 = var2.getItemMeta();
      if (var3 != null) {
         var3.displayName(TextUtil.text("<gradient:#ffd200:#f7971e><bold>⚡ Chunk Placement Limit</bold></gradient>"));
         String var4 = var1 == 0 ? "<green><bold>UNLIMITED</bold></green>" : "<gold><bold>" + var1 + " generators / chunk</bold></gold>";
         List var5 = List.of(
            TextUtil.text("<gray>Current Limit: " + var4 + "</gray>"),
            TextUtil.text("<dark_gray>------------------------</dark_gray>"),
            TextUtil.text("<gray>Prevents players from stacking too many</gray>"),
            TextUtil.text("<gray>generators in a single chunk (16x16 blocks).</gray>"),
            TextUtil.text("<dark_gray>------------------------</dark_gray>"),
            TextUtil.text("<green>◀ Left-Click: Cycle limits (0, 1, 2, 4, 8, 16)</green>"),
            TextUtil.text("<red>▶ Right-Click: Reset to Unlimited (0)</red>"),
            TextUtil.text("<aqua>⇧ Shift-Click: Type custom number in chat</aqua>")
         );
         var3.lore(var5);
         var2.setItemMeta(var3);
      }

      return var2;
   }

   private ItemStack createHologramStyleItem() {
      boolean var1 = this.hologramManager != null && this.hologramManager.isCompactMode();
      boolean var2 = this.hologramManager != null && this.hologramManager.getBillboard() == Billboard.VERTICAL;
      ItemStack var3 = new ItemStack(Material.ARMOR_STAND);
      ItemMeta var4 = var3.getItemMeta();
      if (var4 != null) {
         var4.displayName(TextUtil.text("<gradient:#00f2fe:#4facfe><bold>⚡ Hologram Appearance</bold></gradient>"));
         List var5 = List.of(
            TextUtil.text(
               "<gray>Compact Mode: "
                  + (var1 ? "<green><bold>COMPACT (3 Sleek Lines)</bold></green>" : "<yellow><bold>DETAILED (Full Stats)</bold></yellow>")
                  + "</gray>"
            ),
            TextUtil.text(
               "<gray>Billboard Angle: "
                  + (var2 ? "<green><bold>VERTICAL (No Tilt)</bold></green>" : "<aqua><bold>CENTER (Full Angle)</bold></aqua>")
                  + "</gray>"
            ),
            TextUtil.text("<dark_gray>------------------------</dark_gray>"),
            TextUtil.text("<gray>Compact & Vertical mode prevents overlapping</gray>"),
            TextUtil.text("<gray>when generators are placed side by side!</gray>"),
            TextUtil.text("<dark_gray>------------------------</dark_gray>"),
            TextUtil.text("<green>◀ Left-Click: Toggle Compact Mode</green>"),
            TextUtil.text("<yellow>▶ Right-Click: Toggle Billboard Angle</yellow>")
         );
         var4.lore(var5);
         var3.setItemMeta(var4);
      }

      return var3;
   }

   private ItemStack createEconomyHeaderItem() {
      ItemStack var1 = new ItemStack(Material.EMERALD_BLOCK);
      ItemMeta var2 = var1.getItemMeta();
      if (var2 != null) {
         var2.displayName(TextUtil.text("<gradient:#00ff87:#60efff><bold>✦ SYSTEM ECONOMY & PRICES ✦</bold></gradient>"));
         List var3 = List.of(
            TextUtil.text("<gray>Click materials or custom items below</gray>"),
            TextUtil.text("<gray>to configure their sell payout values!</gray>"),
            TextUtil.text("<dark_gray>------------------------</dark_gray>"),
            TextUtil.text("<green>◀ Left-Click: +$5</green> <dark_gray>|</dark_gray> <red>▶ Right-Click: -$5</red>"),
            TextUtil.text("<green>⇧ Shift + Left: +$25</green> <dark_gray>|</dark_gray> <red>⇧ Shift + Right: -$25</red>"),
            TextUtil.text("<aqua>◉ Middle-Click: +$100</aqua>")
         );
         var2.lore(var3);
         var1.setItemMeta(var2);
      }

      return var1;
   }

   private ItemStack createCustomPriceItem(PriceManager.CustomPriceEntry var1) {
      ItemStack var2 = var1.getTemplate();
      ItemMeta var3 = var2.getItemMeta();
      if (var3 != null) {
         var3.displayName(TextUtil.text("<gold><bold>" + var1.getName() + "</bold></gold>"));
         List var4 = List.of(
            TextUtil.text("<yellow>Unit Sell Price: <gold><bold>$" + String.format(Locale.ROOT, "%.2f", var1.getPrice()) + "</bold></gold></yellow>"),
            TextUtil.text("<light_purple>✦ Custom Item Price (Preserves NBT)</light_purple>"),
            TextUtil.text("<gray>Base Material: <white>" + this.friendlyName(var1.getMaterial()) + "</white></gray>"),
            TextUtil.text("<dark_gray>------------------------</dark_gray>"),
            TextUtil.text("<green>◀ Left-Click: <white>+$5.00</white></green>"),
            TextUtil.text("<red>▶ Right-Click: <white>-$5.00</white></red>"),
            TextUtil.text("<green>⇧ Shift + Left: <white>+$25.00</white></green>"),
            TextUtil.text("<red>⇧ Shift + Right: <white>-$25.00</white></red>")
         );
         var3.lore(var4);
         var2.setItemMeta(var3);
      }

      return var2;
   }

   private ItemStack createPriceItem(Material var1) {
      ItemStack var2 = new ItemStack(var1);
      ItemMeta var3 = var2.getItemMeta();
      if (var3 != null) {
         double var4 = this.priceManager.getPrice(var1);
         var3.displayName(TextUtil.text("<yellow><bold>" + this.friendlyName(var1) + "</bold></yellow>"));
         List var6 = List.of(
            TextUtil.text("<yellow>Unit Sell Price: <gold><bold>$" + String.format(Locale.ROOT, "%.2f", var4) + "</bold></gold></yellow>"),
            TextUtil.text("<gray>Vanilla Material Value</gray>"),
            TextUtil.text("<dark_gray>------------------------</dark_gray>"),
            TextUtil.text("<green>◀ Left-Click: <white>+$5.00</white></green>"),
            TextUtil.text("<red>▶ Right-Click: <white>-$5.00</white></red>"),
            TextUtil.text("<green>⇧ Shift + Left: <white>+$25.00</white></green>"),
            TextUtil.text("<red>⇧ Shift + Right: <white>-$25.00</white></red>")
         );
         var3.lore(var6);
         var2.setItemMeta(var3);
      }

      return var2;
   }

   private ItemStack createPageIndicatorItem(int var1, int var2, String var3) {
      ItemStack var4 = new ItemStack(Material.PAPER);
      ItemMeta var5 = var4.getItemMeta();
      if (var5 != null) {
         var5.displayName(TextUtil.text("<gradient:#ffd200:#f7971e><bold>Page " + var1 + " of " + var2 + "</bold></gradient>"));
         var5.lore(
            List.of(
               TextUtil.text("<gray>Section: <yellow>" + var3 + "</yellow></gray>"),
               TextUtil.text("<dark_gray>------------------------</dark_gray>"),
               TextUtil.text("<gray>Use arrows to navigate pages.</gray>")
            )
         );
         var4.setItemMeta(var5);
      }

      return var4;
   }

   private ItemStack createNextPageButton() {
      ItemStack var1 = new ItemStack(Material.ARROW);
      ItemMeta var2 = var1.getItemMeta();
      if (var2 != null) {
         var2.displayName(TextUtil.text("<gradient:#00ff87:#60efff><bold>Next Page: Economy & Prices ➡</bold></gradient>"));
         var2.lore(List.of(TextUtil.text("<gray>View and adjust individual item prices.</gray>")));
         var1.setItemMeta(var2);
      }

      return var1;
   }

   private ItemStack createPrevPageButton() {
      ItemStack var1 = new ItemStack(Material.ARROW);
      ItemMeta var2 = var1.getItemMeta();
      if (var2 != null) {
         var2.displayName(TextUtil.text("<gradient:#ffd200:#f7971e><bold>⬅ Previous Page: System Settings</bold></gradient>"));
         var2.lore(List.of(TextUtil.text("<gray>Return to toggles, rules, and modules.</gray>")));
         var1.setItemMeta(var2);
      }

      return var1;
   }

   private ItemStack createAddItemFromHandButton() {
      ItemStack var1 = new ItemStack(Material.HOPPER);
      ItemMeta var2 = var1.getItemMeta();
      if (var2 != null) {
         var2.displayName(TextUtil.text("<gradient:#00c6ff:#0072ff><bold>✦ Add Item From Hand / Inventory ✦</bold></gradient>"));
         var2.lore(
            List.of(
               TextUtil.text("<gray>Click any item in your bottom inventory</gray>"), TextUtil.text("<gray>while this GUI is open to track its price!</gray>")
            )
         );
         var1.setItemMeta(var2);
      }

      return var1;
   }

   private ItemStack createCloseButton() {
      ItemStack var1 = new ItemStack(Material.BARRIER);
      ItemMeta var2 = var1.getItemMeta();
      if (var2 != null) {
         var2.displayName(TextUtil.text("<red><bold>Close Interface</bold></red>"));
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
         if (this.currentPage == 2) {
            BeaconSettingsGUI var4 = new BeaconSettingsGUI(this.plugin, this.priceManager, this.generatorManager, this.hologramManager, 1);
            var1.openInventory(var4.getInventory());
            var1.playSound(var1.getLocation(), Sound.UI_BUTTON_CLICK, 0.7F, 1.0F);
         } else {
            var1.closeInventory();
         }
      } else if (var2 == 53 && this.currentPage == 1) {
         BeaconSettingsGUI var5 = new BeaconSettingsGUI(this.plugin, this.priceManager, this.generatorManager, this.hologramManager, 2);
         var1.openInventory(var5.getInventory());
         var1.playSound(var1.getLocation(), Sound.UI_BUTTON_CLICK, 0.7F, 1.2F);
      } else if (this.currentPage == 1) {
         this.handlePageOneClick(var1, var2, var3);
      } else {
         this.handlePageTwoClick(var1, var2, var3);
      }
   }

   private void handlePageOneClick(Player var1, int var2, ClickType var3) {
      if (var2 == 10) {
         boolean var4 = this.plugin.getConfig().getBoolean("mining.instant", true);
         boolean var5 = !var4;
         this.plugin.getConfig().set("mining.instant", var5);
         this.plugin.saveConfig();
         var1.playSound(var1.getLocation(), Sound.UI_BUTTON_CLICK, 0.7F, var5 ? 1.4F : 0.7F);
         var1.sendMessage(TextUtil.text("<yellow>Fast instant mining is now " + (var5 ? "<green>ENABLED</green>" : "<red>DISABLED</red>") + ".</yellow>"));
         this.refresh();
      } else if (var2 == 12) {
         boolean var9 = this.plugin.getConfig().getBoolean("mining.direct-delivery", true);
         boolean var22 = !var9;
         this.plugin.getConfig().set("mining.direct-delivery", var22);
         this.plugin.saveConfig();
         var1.playSound(var1.getLocation(), Sound.UI_BUTTON_CLICK, 0.7F, var22 ? 1.4F : 0.7F);
         var1.sendMessage(
            TextUtil.text("<yellow>Direct inventory delivery is now " + (var22 ? "<green>ENABLED</green>" : "<red>DISABLED</red>") + ".</yellow>")
         );
         this.refresh();
      } else if (var2 == 14) {
         int var10 = this.plugin.getConfig().getInt("rendering.chunk-radius", 3);
         if (var3.isShiftClick()) {
            var10 = 3;
         } else if (var3.isLeftClick()) {
            var10 = Math.min(16, var10 + 1);
         } else if (var3.isRightClick()) {
            var10 = Math.max(1, var10 - 1);
         }

         this.plugin.getConfig().set("rendering.chunk-radius", var10);
         this.plugin.saveConfig();
         if (this.hologramManager != null) {
            this.hologramManager.setChunkRenderDistance(var10);
         }

         var1.playSound(var1.getLocation(), Sound.UI_BUTTON_CLICK, 0.7F, 1.2F);
         var1.sendMessage(TextUtil.text("<aqua>Render distance set to <yellow><bold>" + var10 + " Chunks</bold></yellow>!</aqua>"));
         this.refresh();
      } else if (var2 == 16) {
         boolean var11 = this.plugin.getConfig().getBoolean("particles.helix-enabled", true);
         boolean var23 = !var11;
         this.plugin.getConfig().set("particles.helix-enabled", var23);
         this.plugin.saveConfig();
         var1.playSound(var1.getLocation(), Sound.UI_BUTTON_CLICK, 0.7F, var23 ? 1.4F : 0.7F);
         var1.sendMessage(TextUtil.text("<yellow>Cyber helix particle FX is now " + (var23 ? "<green>ENABLED</green>" : "<red>DISABLED</red>") + ".</yellow>"));
         this.refresh();
      } else if (var2 == 20) {
         Plugin var24 = this.plugin;
         if (this.plugin instanceof SitakoGenPawnersPlugin) {
            SitakoGenPawnersPlugin var12 = (SitakoGenPawnersPlugin)var24;
            var1.openInventory(new AutoSellSettingsGUI(this.plugin, var12.getItemFactory()).getInventory());
            var1.playSound(var1.getLocation(), Sound.BLOCK_CHEST_OPEN, 0.8F, 1.2F);
         }
      } else if (var2 == 22) {
         var1.openInventory(new FuelSettingsGUI(this.plugin).getInventory());
         var1.playSound(var1.getLocation(), Sound.BLOCK_CHEST_OPEN, 0.8F, 1.2F);
      } else if (var2 == 24) {
         this.setPage(2);
         var1.playSound(var1.getLocation(), Sound.UI_BUTTON_CLICK, 0.7F, 1.2F);
      } else if (var2 == 29) {
         if (var3.isShiftClick()) {
            Plugin var25 = this.plugin;
            if (this.plugin instanceof SitakoGenPawnersPlugin) {
               SitakoGenPawnersPlugin var13 = (SitakoGenPawnersPlugin)var25;
               ForgeSession var6 = var13.getForgeSessionManager().getOrCreateSession(var1);
               var6.setPromptState(ForgeSession.PromptState.PLACEMENT_LIMIT_INPUT);
               var1.closeInventory();
               var1.playSound(var1.getLocation(), Sound.BLOCK_NOTE_BLOCK_BELL, 0.8F, 1.2F);
               var1.sendMessage(TextUtil.text("<gradient:#00ff87:#60efff><bold>✦ BEACON PLACEMENT LIMIT ✦</bold></gradient>"));
               var1.sendMessage(
                  TextUtil.text(
                     "<yellow>Type the server-wide default maximum beacons per player in chat (e.g. <white>5</white>, or <white>0</white> for unlimited), or type '<red>cancel</red>':</yellow>"
                  )
               );
            }
         } else {
            int var14 = this.plugin.getConfig().getInt("limits.max-beacons-per-player", 0);
            int[] var26 = new int[]{0, 1, 3, 5, 10, 20};
            int var33 = 0;
            if (var3.isRightClick()) {
               var33 = 0;
            } else {
               int var7 = 0;

               for (int var8 = 0; var8 < var26.length; var8++) {
                  if (var26[var8] == var14) {
                     var7 = var8;
                     break;
                  }
               }

               var33 = var26[(var7 + 1) % var26.length];
            }

            this.plugin.getConfig().set("limits.max-beacons-per-player", var33);
            this.plugin.saveConfig();
            var1.playSound(var1.getLocation(), Sound.UI_BUTTON_CLICK, 0.7F, 1.2F);
            String var38 = var33 == 0 ? "UNLIMITED" : var33 + " per player";
            var1.sendMessage(TextUtil.text("<green>Beacon placement limit set to: <yellow><bold>" + var38 + "</bold></yellow>!</green>"));
            this.refresh();
         }
      } else if (var2 == 31) {
         if (var3.isShiftClick()) {
            Plugin var27 = this.plugin;
            if (this.plugin instanceof SitakoGenPawnersPlugin) {
               SitakoGenPawnersPlugin var15 = (SitakoGenPawnersPlugin)var27;
               ForgeSession var35 = var15.getForgeSessionManager().getOrCreateSession(var1);
               var35.setPromptState(ForgeSession.PromptState.CHUNK_LIMIT_INPUT);
               var1.closeInventory();
               var1.playSound(var1.getLocation(), Sound.BLOCK_NOTE_BLOCK_BELL, 0.8F, 1.2F);
               var1.sendMessage(TextUtil.text("<gradient:#ffd200:#f7971e><bold>✦ CHUNK GENERATOR LIMIT ✦</bold></gradient>"));
               var1.sendMessage(
                  TextUtil.text(
                     "<yellow>Type maximum generators allowed per chunk (e.g. <white>4</white>, or <white>0</white> for unlimited), or type '<red>cancel</red>':</yellow>"
                  )
               );
            }
         } else {
            int var16 = this.plugin.getConfig().getInt("limits.max-generators-per-chunk", 0);
            int[] var28 = new int[]{0, 1, 2, 4, 8, 16};
            int var36 = 0;
            if (var3.isRightClick()) {
               var36 = 0;
            } else {
               int var39 = 0;

               for (int var41 = 0; var41 < var28.length; var41++) {
                  if (var28[var41] == var16) {
                     var39 = var41;
                     break;
                  }
               }

               var36 = var28[(var39 + 1) % var28.length];
            }

            this.plugin.getConfig().set("limits.max-generators-per-chunk", var36);
            this.plugin.saveConfig();
            var1.playSound(var1.getLocation(), Sound.UI_BUTTON_CLICK, 0.7F, 1.2F);
            String var40 = var36 == 0 ? "UNLIMITED" : var36 + " per chunk";
            var1.sendMessage(TextUtil.text("<green>Chunk generator limit set to: <yellow><bold>" + var40 + "</bold></yellow>!</green>"));
            this.refresh();
         }
      } else if (var2 == 33) {
         boolean var17 = this.plugin.getConfig().getBoolean("protection.trust-enabled", true);
         boolean var29 = !var17;
         this.plugin.getConfig().set("protection.trust-enabled", var29);
         this.plugin.saveConfig();
         var1.playSound(var1.getLocation(), Sound.UI_BUTTON_CLICK, 0.7F, var29 ? 1.4F : 0.7F);
         var1.sendMessage(
            TextUtil.text("<yellow>Beacon Trust & Protection is now " + (var29 ? "<green>ENABLED</green>" : "<red>DISABLED</red>") + ".</yellow>")
         );
         this.refresh();
      } else if (var2 == 38) {
         Plugin var30 = this.plugin;
         if (this.plugin instanceof SitakoGenPawnersPlugin) {
            SitakoGenPawnersPlugin var18 = (SitakoGenPawnersPlugin)var30;
            var1.openInventory(new ChestCreatorGUI(this.plugin, var18.getItemFactory(), var1).getInventory());
            var1.playSound(var1.getLocation(), Sound.BLOCK_ANVIL_USE, 0.8F, 1.2F);
         }
      } else if (var2 == 40) {
         Plugin var31 = this.plugin;
         if (this.plugin instanceof SitakoGenPawnersPlugin) {
            SitakoGenPawnersPlugin var19 = (SitakoGenPawnersPlugin)var31;
            var1.openInventory(new VoucherCreatorGUI(this.plugin, var19.getItemFactory()).getInventory());
            var1.playSound(var1.getLocation(), Sound.BLOCK_CHEST_OPEN, 0.8F, 1.2F);
         }
      } else if (var2 == 42) {
         if (var3.isRightClick()) {
            Billboard var20 = this.hologramManager.getBillboard();
            Billboard var32 = var20 == Billboard.VERTICAL ? Billboard.CENTER : Billboard.VERTICAL;
            this.hologramManager.setBillboard(var32);
            this.plugin.getConfig().set("hologram.billboard", var32.name());
            this.plugin.saveConfig();
            var1.playSound(var1.getLocation(), Sound.UI_BUTTON_CLICK, 0.7F, 1.2F);
            var1.sendMessage(TextUtil.text("<yellow>Hologram billboard set to: <gold><bold>" + var32.name() + "</bold></gold>!</yellow>"));
         } else {
            boolean var21 = !this.hologramManager.isCompactMode();
            this.hologramManager.setCompactMode(var21);
            this.plugin.getConfig().set("hologram.compact-mode", var21);
            this.plugin.saveConfig();
            var1.playSound(var1.getLocation(), Sound.UI_BUTTON_CLICK, 0.7F, 1.2F);
            var1.sendMessage(TextUtil.text("<yellow>Hologram compact mode is now " + (var21 ? "<green>ENABLED</green>" : "<red>DISABLED</red>") + "!</yellow>"));
         }

         this.refresh();
      }
   }

   private void handlePageTwoClick(Player var1, int var2, ClickType var3) {
      Object var4 = this.slotItemMap.get(var2);
      if (var4 != null) {
         double var5 = 0.0;
         if (var3 == ClickType.MIDDLE) {
            var5 = 100.0;
         } else if (var3.isShiftClick()) {
            var5 = var3.isLeftClick() ? 25.0 : -25.0;
         } else {
            var5 = var3.isLeftClick() ? 5.0 : -5.0;
         }

         if (var4 instanceof PriceManager.CustomPriceEntry var7) {
            this.priceManager.adjustCustomPrice(var7.getName(), var5);
         } else if (var4 instanceof Material var8) {
            this.priceManager.adjustPrice(var8, var5);
         }

         var1.playSound(var1.getLocation(), Sound.UI_BUTTON_CLICK, 0.7F, 1.2F);
         this.refresh();
      }
   }

   public void handleBottomInventoryClick(Player var1, ItemStack var2) {
      if (var2 != null && var2.getType().isItem() && !var2.getType().isAir()) {
         if (var2.hasItemMeta() && var2.getItemMeta().hasDisplayName()) {
            String var3 = PlainTextComponentSerializer.plainText().serialize(var2.getItemMeta().displayName());
            this.priceManager.trackCustomItem(var3, var2.getType(), var2, 50.0);
            var1.playSound(var1.getLocation(), Sound.ENTITY_ITEM_PICKUP, 0.9F, 1.2F);
            var1.sendMessage(TextUtil.text("<green>Added custom item <gold><bold>" + var3 + "</bold></gold> to the price list!</green>"));
         } else {
            this.priceManager.trackMaterial(var2.getType());
            var1.playSound(var1.getLocation(), Sound.ENTITY_ITEM_PICKUP, 0.9F, 1.2F);
            var1.sendMessage(TextUtil.text("<green>Added <gold><bold>" + this.friendlyName(var2.getType()) + "</bold></gold> to the price list!</green>"));
         }

         this.refresh();
      }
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
