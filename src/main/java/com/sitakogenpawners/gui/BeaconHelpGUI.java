package com.sitakogenpawners.gui;

import com.sitakogenpawners.SitakoGenPawnersPlugin;
import com.sitakogenpawners.command.BeaconHelpCommand;
import com.sitakogenpawners.integration.VaultHook;
import com.sitakogenpawners.manager.ForgeSessionManager;
import com.sitakogenpawners.manager.GeneratorManager;
import com.sitakogenpawners.manager.PriceManager;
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

public class BeaconHelpGUI implements InventoryHolder {
   private final Plugin plugin;
   private final ForgeSessionManager sessionManager;
   private final PriceManager priceManager;
   private final GeneratorManager generatorManager;
   private final VaultHook vaultHook;
   private final Inventory inventory;

   public BeaconHelpGUI(Plugin var1, ForgeSessionManager var2, PriceManager var3, GeneratorManager var4, VaultHook var5) {
      this.plugin = var1;
      this.sessionManager = var2;
      this.priceManager = var3;
      this.generatorManager = var4;
      this.vaultHook = var5;
      this.inventory = Bukkit.createInventory(
         this, 54, TextUtil.text("<dark_gray>\ud83d\udcd6 <gradient:#00f2fe:#4facfe><bold>GENERATOR MASTER GUIDE</bold></gradient></dark_gray>")
      );
      this.refresh();
   }

   public BeaconHelpGUI(Plugin var1) {
      this(var1, null, null, null, null);
   }

   public Inventory getInventory() {
      return this.inventory;
   }

   public void refresh() {
      this.inventory.clear();
      ItemStack var1 = this.createPane(Material.BLACK_STAINED_GLASS_PANE, "<dark_gray> </dark_gray>");
      ItemStack var2 = this.createPane(Material.CYAN_STAINED_GLASS_PANE, "<dark_gray> </dark_gray>");

      for (int var3 = 0; var3 < 54; var3++) {
         this.inventory.setItem(var3, var1);
      }

      this.inventory.setItem(4, this.createOverviewItem());
      this.inventory.setItem(11, this.createStep1ForgeItem());
      this.inventory.setItem(13, this.createStep2PlaceItem());
      this.inventory.setItem(15, this.createStep3VacuumChestItem());
      this.inventory.setItem(29, this.createStep4FuelItem());
      this.inventory.setItem(31, this.createStep5SettingsItem());
      this.inventory.setItem(33, this.createStep6EconomyItem());
      this.inventory.setItem(9, var2);
      this.inventory.setItem(17, var2);
      this.inventory.setItem(27, var2);
      this.inventory.setItem(35, var2);
      this.inventory
         .setItem(45, this.createNavButton(Material.ANVIL, "<gradient:#00f2fe:#4facfe><bold>\ud83d\udee0 Generator Forge</bold></gradient>", "Run /genforge"));
      this.inventory
         .setItem(47, this.createNavButton(Material.COMPARATOR, "<gradient:#a18cd1:#fbc2eb><bold>⚙ System Settings</bold></gradient>", "Run /gensetting"));
      this.inventory.setItem(49, this.createCloseButton());
      this.inventory
         .setItem(51, this.createNavButton(Material.BLAZE_ROD, "<gradient:#ffd700:#ff5500><bold>⚡ Energy & Fuel Core</bold></gradient>", "Run /genfuel"));
      this.inventory
         .setItem(53, this.createNavButton(Material.NETHER_STAR, "<gradient:#00ff87:#60efff><bold>✦ Master Hub</bold></gradient>", "Run /generators"));
   }

   private ItemStack createOverviewItem() {
      ItemStack var1 = new ItemStack(Material.NETHER_STAR);
      ItemMeta var2 = var1.getItemMeta();
      if (var2 != null) {
         var2.displayName(TextUtil.text("<gradient:#00f2fe:#4facfe><bold>✦ ⚡ GENPAWNERS MASTER GUIDE ⚡ ✦</bold></gradient>"));
         List var3 = List.of(
            TextUtil.text("<gray>Welcome to SitakoGenPawners! A high-performance,</gray>"),
            TextUtil.text("<gray>modular generator & spawner suite by <gold><bold>saeed1389</bold></gold>.</gray>"),
            TextUtil.text("<dark_gray>----------------------------------------</dark_gray>"),
            TextUtil.text("<yellow>• Multi-Drop Generator Forge with Fuel & Burn Rates.</yellow>"),
            TextUtil.text("<yellow>• Custom Mob Spawners with Stacking & Drop Chances.</yellow>"),
            TextUtil.text("<yellow>• Vacuum Storage Chests with 5 Auto-Sell unlock modes.</yellow>"),
            TextUtil.text("<yellow>• Consumable Energy Batteries & Partial Recharging.</yellow>"),
            TextUtil.text("<yellow>• Live dynamic 3D holograms & anti-theft trust.</yellow>"),
            TextUtil.text("<dark_gray>----------------------------------------</dark_gray>"),
            TextUtil.text("<gray>Developer: <gold><bold>saeed1389</bold></gold></gray>")
         );
         var2.lore(var3);
         var1.setItemMeta(var2);
      }

      return var1;
   }

   private ItemStack createStep1ForgeItem() {
      ItemStack var1 = new ItemStack(Material.ANVIL);
      ItemMeta var2 = var1.getItemMeta();
      if (var2 != null) {
         var2.displayName(TextUtil.text("<gradient:#00f2fe:#4facfe><bold>1. Generator Forge (/genforge)</bold></gradient>"));
         List var3 = List.of(
            TextUtil.text("<gray>Type <yellow>/genforge</yellow> (or <yellow>/forge</yellow>) to create custom blueprints.</gray>"),
            TextUtil.text("<dark_gray>----------------------------------------</dark_gray>"),
            TextUtil.text("<white>• Page 1:</white> <gray>Configure capacity, drops, interval & % chance.</gray>"),
            TextUtil.text("<white>• Page 2:</white> <gray>Configure Max Fuel units and Burn Rate per drop.</gray>"),
            TextUtil.text("<white>• Custom Inputs:</white> <gray>Shift-Click to type exact values in chat!</gray>"),
            TextUtil.text("<white>• Store Presets:</white> <gray>Slot 51 saves blueprint directly to /givegenerator.</gray>"),
            TextUtil.text("<dark_gray>----------------------------------------</dark_gray>"),
            TextUtil.text("<green>▶ Click to open /genforge now!</green>")
         );
         var2.lore(var3);
         var1.setItemMeta(var2);
      }

      return var1;
   }

   private ItemStack createStep2PlaceItem() {
      ItemStack var1 = new ItemStack(Material.BEACON);
      ItemMeta var2 = var1.getItemMeta();
      if (var2 != null) {
         var2.displayName(TextUtil.text("<gradient:#00ff88:#00aa44><bold>2. Placing & Holograms</bold></gradient>"));
         List var3 = List.of(
            TextUtil.text("<gray>Place the custom generator block anywhere in the world.</gray>"),
            TextUtil.text("<dark_gray>----------------------------------------</dark_gray>"),
            TextUtil.text("<white>• 3D Hologram:</white> <gray>Dynamic progress bar and drop timer.</gray>"),
            TextUtil.text("<white>• Fuel Reserve:</white> <gray>Displays remaining energy units and burn state.</gray>"),
            TextUtil.text("<white>• Instant Mining:</white> <gray>Instant break with direct inventory delivery.</gray>"),
            TextUtil.text("<white>• Chunk Limits:</white> <gray>Prevents lag by enforcing max units per chunk.</gray>"),
            TextUtil.text("<dark_gray>----------------------------------------</dark_gray>"),
            TextUtil.text("<aqua>All metadata, fuel, and drops are 100% preserved!</aqua>")
         );
         var2.lore(var3);
         var1.setItemMeta(var2);
      }

      return var1;
   }

   private ItemStack createStep3VacuumChestItem() {
      ItemStack var1 = new ItemStack(Material.CHEST);
      ItemMeta var2 = var1.getItemMeta();
      if (var2 != null) {
         var2.displayName(TextUtil.text("<gradient:#ffd700:#ffaa00><bold>3. Vacuum Chests & Auto-Sell</bold></gradient>"));
         List var3 = List.of(
            TextUtil.text("<gray>High-capacity storage chests that accept multi-beacon pipes.</gray>"),
            TextUtil.text("<dark_gray>----------------------------------------</dark_gray>"),
            TextUtil.text("<white>• 5 Auto-Sell Modes:</white>"),
            TextUtil.text("<gray>  1. Disabled (Storage Only) | 2. Buyable (via Coins)</gray>"),
            TextUtil.text("<gray>  3. Redeemable (via Voucher) | 4. Both | 5. Pre-Unlocked</gray>"),
            TextUtil.text("<white>• 1-Click Linking:</white> <gray>Click Link in GUI, then right-click generator.</gray>"),
            TextUtil.text("<white>• Liquidate / Collect:</white> <gray>Sell All to Vault or collect loot instantly.</gray>"),
            TextUtil.text("<dark_gray>----------------------------------------</dark_gray>"),
            TextUtil.text("<green>Craft chests via /generators chest or settings menu!</green>")
         );
         var2.lore(var3);
         var1.setItemMeta(var2);
      }

      return var1;
   }

   private ItemStack createStep4FuelItem() {
      ItemStack var1 = new ItemStack(Material.BLAZE_ROD);
      ItemMeta var2 = var1.getItemMeta();
      if (var2 != null) {
         var2.displayName(TextUtil.text("<gradient:#ffd700:#ff5500><bold>4. Energy Batteries & Fuel (/genfuel)</bold></gradient>"));
         List var3 = List.of(
            TextUtil.text("<gray>Generators consume fuel energy units upon generating drops.</gray>"),
            TextUtil.text("<dark_gray>----------------------------------------</dark_gray>"),
            TextUtil.text("<white>• Recharging:</white> <gray>Right-click placed generator with battery,</gray>"),
            TextUtil.text("<gray>  or insert into GUI Fuel Port (Slot 0).</gray>"),
            TextUtil.text("<white>• Partial Recharging:</white> <gray>Batteries only deduct needed units,</gray>"),
            TextUtil.text("<gray>  remaining charge stays safely on the battery item!</gray>"),
            TextUtil.text("<white>• Command:</white> <yellow>/genfuel give <player> <units> [amt] [mat]</yellow>"),
            TextUtil.text("<dark_gray>----------------------------------------</dark_gray>"),
            TextUtil.text("<green>▶ Click to open /genfuel now!</green>")
         );
         var2.lore(var3);
         var1.setItemMeta(var2);
      }

      return var1;
   }

   private ItemStack createStep5SettingsItem() {
      ItemStack var1 = new ItemStack(Material.COMPARATOR);
      ItemMeta var2 = var1.getItemMeta();
      if (var2 != null) {
         var2.displayName(TextUtil.text("<gradient:#a18cd1:#fbc2eb><bold>5. System Settings (/gensetting)</bold></gradient>"));
         List var3 = List.of(
            TextUtil.text("<gray>Type <yellow>/gensetting</yellow> to manage server-wide generator settings.</gray>"),
            TextUtil.text("<dark_gray>----------------------------------------</dark_gray>"),
            TextUtil.text("<white>• Chunk & Player Limits:</white> <gray>Control maximum placed units.</gray>"),
            TextUtil.text("<white>• Fuel & Energy Controls:</white> <gray>Toggle fuel system globally.</gray>"),
            TextUtil.text("<white>• Hologram Distance:</white> <gray>Adjust render distance (1-16 chunks).</gray>"),
            TextUtil.text("<white>• Protection & Trust:</white> <gray>Prevent griefing and theft.</gray>"),
            TextUtil.text("<dark_gray>----------------------------------------</dark_gray>"),
            TextUtil.text("<green>▶ Click to open /gensetting now!</green>")
         );
         var2.lore(var3);
         var1.setItemMeta(var2);
      }

      return var1;
   }

   private ItemStack createStep6EconomyItem() {
      ItemStack var1 = new ItemStack(Material.EMERALD);
      ItemMeta var2 = var1.getItemMeta();
      if (var2 != null) {
         var2.displayName(TextUtil.text("<gradient:#00ff87:#60efff><bold>6. Economy & Vouchers (/geneconomy)</bold></gradient>"));
         List var3 = List.of(
            TextUtil.text("<gray>Manage sell payouts and create Auto-Sell Vouchers.</gray>"),
            TextUtil.text("<dark_gray>----------------------------------------</dark_gray>"),
            TextUtil.text("<white>• Item Pricing:</white> <gray>Set prices for all vanilla & custom items.</gray>"),
            TextUtil.text("<white>• Vouchers:</white> <gray>Create permanent or timed vouchers (e.g. 3-day)</gray>"),
            TextUtil.text("<gray>  for single generators or account-wide global perks.</gray>"),
            TextUtil.text("<white>• Presets:</white> <gray>Distribute pre-configured generators via Tebex.</gray>"),
            TextUtil.text("<dark_gray>----------------------------------------</dark_gray>"),
            TextUtil.text("<green>▶ Click to open /geneconomy now!</green>")
         );
         var2.lore(var3);
         var1.setItemMeta(var2);
      }

      return var1;
   }

   private ItemStack createNavButton(Material var1, String var2, String var3) {
      ItemStack var4 = new ItemStack(var1);
      ItemMeta var5 = var4.getItemMeta();
      if (var5 != null) {
         var5.displayName(TextUtil.text(var2));
         List var6 = List.of(
            TextUtil.text("<gray>" + var3 + "</gray>"),
            TextUtil.text("<dark_gray>------------------------</dark_gray>"),
            TextUtil.text("<yellow>▶ Click to activate</yellow>")
         );
         var5.lore(var6);
         var4.setItemMeta(var5);
      }

      return var4;
   }

   private ItemStack createCloseButton() {
      ItemStack var1 = new ItemStack(Material.BARRIER);
      ItemMeta var2 = var1.getItemMeta();
      if (var2 != null) {
         var2.displayName(TextUtil.text("<red><bold>✖ Close Guide</bold></red>"));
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
      if (var2 == 49) {
         var1.playSound(var1.getLocation(), Sound.UI_BUTTON_CLICK, 0.7F, 0.8F);
         var1.closeInventory();
      } else if (var2 == 11 || var2 == 45) {
         var1.playSound(var1.getLocation(), Sound.UI_BUTTON_CLICK, 0.7F, 1.2F);
         ForgeSessionManager var8 = this.sessionManager != null ? this.sessionManager : new ForgeSessionManager();
         var1.openInventory(new ForgeGUI(var8.getOrCreateSession(var1)).getInventory());
      } else if (var2 == 31 || var2 == 47) {
         var1.playSound(var1.getLocation(), Sound.UI_BUTTON_CLICK, 0.7F, 1.2F);
         PriceManager var7 = this.priceManager != null ? this.priceManager : new PriceManager(this.plugin);
         var1.openInventory(new BeaconSettingsGUI(this.plugin, var7, this.generatorManager, null).getInventory());
      } else if (var2 == 29 || var2 == 51) {
         var1.playSound(var1.getLocation(), Sound.UI_BUTTON_CLICK, 0.7F, 1.2F);
         var1.openInventory(new FuelSettingsGUI(this.plugin).getInventory());
      } else if (var2 == 33) {
         var1.playSound(var1.getLocation(), Sound.UI_BUTTON_CLICK, 0.7F, 1.2F);
         PriceManager var4 = this.priceManager != null ? this.priceManager : new PriceManager(this.plugin);
         var1.openInventory(new BeaconEconomyGUI(this.plugin, var4, this.vaultHook, this.sessionManager).getInventory());
      } else if (var2 == 53) {
         Plugin var5 = this.plugin;
         if (this.plugin instanceof SitakoGenPawnersPlugin) {
            SitakoGenPawnersPlugin var6 = (SitakoGenPawnersPlugin)var5;
            var1.openInventory(new GeneratorHubGUI(var6).getInventory());
            var1.playSound(var1.getLocation(), Sound.BLOCK_BEACON_ACTIVATE, 0.8F, 1.3F);
         } else {
            var1.closeInventory();
            BeaconHelpCommand.sendChatHelp(var1);
         }
      }
   }
}
