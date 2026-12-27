package com.sitakogenpawners.gui;

import com.sitakogenpawners.SitakoGenPawnersPlugin;
import com.sitakogenpawners.model.ForgeSession;
import com.sitakogenpawners.model.SpawnerForgeSession;
import com.sitakogenpawners.util.TextUtil;
import java.util.ArrayList;
import java.util.List;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public class GeneratorHubGUI implements InventoryHolder {
   private final SitakoGenPawnersPlugin plugin;
   private final Inventory inventory;

   public GeneratorHubGUI(SitakoGenPawnersPlugin var1) {
      this.plugin = var1;
      this.inventory = Bukkit.createInventory(
         this, 45, TextUtil.text("<dark_gray>⚡ <gradient:#00f2fe:#4facfe><bold>GENPAWNERS CONTROL CENTER</bold></gradient></dark_gray>")
      );
      this.refresh();
   }

   public Inventory getInventory() {
      return this.inventory;
   }

   public void refresh() {
      this.inventory.clear();
      ItemStack var1 = this.createPane(Material.BLACK_STAINED_GLASS_PANE, "<dark_gray> </dark_gray>");
      ItemStack var2 = this.createPane(Material.CYAN_STAINED_GLASS_PANE, "<dark_gray> </dark_gray>");

      for (int var3 = 0; var3 < 45; var3++) {
         this.inventory.setItem(var3, var1);
      }

      int[] var8 = new int[]{0, 1, 2, 3, 5, 6, 7, 8, 9, 17, 27, 35, 36, 37, 38, 39, 41, 42, 43, 44};

      for (int var4 : var8) {
         this.inventory.setItem(var4, var2);
      }

      this.inventory.setItem(4, this.createTelemetryItem());
      this.inventory.setItem(11, this.createForgeButton());
      this.inventory.setItem(13, this.createSettingsButton());
      this.inventory.setItem(15, this.createEconomyButton());
      this.inventory.setItem(20, this.createChestCrafterButton());
      this.inventory.setItem(22, this.createVoucherForgeButton());
      this.inventory.setItem(24, this.createSpawnerForgeButton());
      this.inventory.setItem(29, this.createTrustButton());
      this.inventory.setItem(31, this.createFuelSystemButton());
      this.inventory.setItem(33, this.createGuideButton());
      this.inventory.setItem(40, this.createCloseButton());
   }

   private ItemStack createTelemetryItem() {
      ItemStack var1 = new ItemStack(Material.NETHER_STAR);
      ItemMeta var2 = var1.getItemMeta();
      if (var2 != null) {
         var2.displayName(TextUtil.text("<gradient:#00f2fe:#4facfe><bold>✦ SYSTEM TELEMETRY ✦</bold></gradient>"));
         int var3 = this.plugin.getGeneratorManager() != null ? this.plugin.getGeneratorManager().getAllGenerators().size() : 0;
         int var4 = this.plugin.getChestManager() != null ? this.plugin.getChestManager().getAllChests().size() : 0;
         int var5 = this.plugin.getSpawnerManager() != null ? this.plugin.getSpawnerManager().getAllSpawners().size() : 0;
         int var6 = 0;
         if (this.plugin.getGeneratorManager() != null) {
            var6 = this.plugin.getGeneratorManager().getAllGenerators().stream().mapToInt(var0 -> var0.getTotalStored()).sum();
         }

         if (this.plugin.getChestManager() != null) {
            var6 += this.plugin.getChestManager().getAllChests().stream().mapToInt(var0 -> var0.getTotalStored()).sum();
         }

         ArrayList var7 = new ArrayList();
         var7.add(TextUtil.text("<gray>Active Generators: <gold><bold>" + var3 + "</bold></gold></gray>"));
         var7.add(TextUtil.text("<gray>Active Vacuum Chests: <aqua><bold>" + var4 + "</bold></aqua></gray>"));
         var7.add(TextUtil.text("<gray>Active Mob Spawners: <gradient:#ff416c:#ff4b2b><bold>" + var5 + "</bold></gradient></gray>"));
         var7.add(TextUtil.text("<gray>Total Items Held in Buffers: <green><bold>" + var6 + "</bold></green></gray>"));
         var7.add(TextUtil.text("<dark_gray>------------------------</dark_gray>"));
         boolean var8 = this.plugin.getVaultHook() != null && this.plugin.getVaultHook().hasEconomy();
         var7.add(TextUtil.text("<gray>Vault Economy: " + (var8 ? "<green><bold>CONNECTED</bold></green>" : "<red>DISABLED</red>") + "</gray>"));
         var7.add(
            TextUtil.text("<gray>Hologram Render Distance: <yellow>" + this.plugin.getHologramManager().getChunkRenderDistance() + " chunks</yellow></gray>")
         );
         var7.add(TextUtil.text("<dark_gray>------------------------</dark_gray>"));
         var7.add(TextUtil.text("<gray>Developer: <gold><bold>saeed1389</bold></gold></gray>"));
         var2.lore(var7);
         var1.setItemMeta(var2);
      }

      return var1;
   }

   private ItemStack createForgeButton() {
      ItemStack var1 = new ItemStack(Material.ANVIL);
      ItemMeta var2 = var1.getItemMeta();
      if (var2 != null) {
         var2.displayName(TextUtil.text("<gradient:#00ff87:#60efff><bold>\ud83d\udee0 Generator Forge (/genforge)</bold></gradient>"));
         var2.lore(
            List.of(
               TextUtil.text("<gray>Design custom multi-item generators.</gray>"),
               TextUtil.text("<gray>Configure drop intervals, chances, and storage.</gray>"),
               TextUtil.text("<dark_gray>------------------------</dark_gray>"),
               TextUtil.text("<yellow>▶ Click to open Generator Forge GUI</yellow>")
            )
         );
         var1.setItemMeta(var2);
      }

      return var1;
   }

   private ItemStack createSpawnerForgeButton() {
      ItemStack var1 = new ItemStack(Material.SPAWNER);
      ItemMeta var2 = var1.getItemMeta();
      if (var2 != null) {
         var2.displayName(TextUtil.text("<gradient:#ff416c:#ff4b2b><bold>☠ Mob Spawner Forge (/spawnerforge)</bold></gradient>"));
         var2.lore(
            List.of(
               TextUtil.text("<gray>Design custom mob spawners with zero-AI physics,</gray>"),
               TextUtil.text("<gray>automatic 100x mob stacking, and custom drop tables.</gray>"),
               TextUtil.text("<dark_gray>------------------------</dark_gray>"),
               TextUtil.text("<yellow>▶ Click to open Mob Spawner Forge GUI</yellow>")
            )
         );
         var1.setItemMeta(var2);
      }

      return var1;
   }

   private ItemStack createSettingsButton() {
      ItemStack var1 = new ItemStack(Material.COMPARATOR);
      ItemMeta var2 = var1.getItemMeta();
      if (var2 != null) {
         var2.displayName(TextUtil.text("<gradient:#ffd200:#f7971e><bold>⚙ System Settings (/gensetting)</bold></gradient>"));
         var2.lore(
            List.of(
               TextUtil.text("<gray>Configure mining rules, chunk limits, player</gray>"),
               TextUtil.text("<gray>limits, particle FX, render distance, and trust.</gray>"),
               TextUtil.text("<dark_gray>------------------------</dark_gray>"),
               TextUtil.text("<yellow>▶ Click to open System Settings GUI</yellow>")
            )
         );
         var1.setItemMeta(var2);
      }

      return var1;
   }

   private ItemStack createEconomyButton() {
      ItemStack var1 = new ItemStack(Material.EMERALD);
      ItemMeta var2 = var1.getItemMeta();
      if (var2 != null) {
         var2.displayName(TextUtil.text("<gradient:#00ff87:#60efff><bold>\ud83d\udcb0 Economy & Prices (/geneconomy)</bold></gradient>"));
         var2.lore(
            List.of(
               TextUtil.text("<gray>Manage sell payout valuations for all</gray>"),
               TextUtil.text("<gray>vanilla items and custom drop materials.</gray>"),
               TextUtil.text("<dark_gray>------------------------</dark_gray>"),
               TextUtil.text("<yellow>▶ Click to open Economy GUI</yellow>")
            )
         );
         var1.setItemMeta(var2);
      }

      return var1;
   }

   private ItemStack createChestCrafterButton() {
      ItemStack var1 = new ItemStack(Material.CHEST);
      ItemMeta var2 = var1.getItemMeta();
      if (var2 != null) {
         var2.displayName(TextUtil.text("<gradient:#00f2fe:#4facfe><bold>\ud83e\uddf0 Vacuum Storage Chest Crafter</bold></gradient>"));
         var2.lore(
            List.of(
               TextUtil.text("<gray>Craft high-capacity virtual vacuum chests.</gray>"),
               TextUtil.text("<gray>Configure capacity, max links, and 5 Auto-Sell modes:</gray>"),
               TextUtil.text("<dark_gray>• Disabled | Buyable | Redeemable | Both | Pre-Unlocked</dark_gray>"),
               TextUtil.text("<dark_gray>------------------------</dark_gray>"),
               TextUtil.text("<yellow>▶ Click to open Chest Crafter GUI</yellow>")
            )
         );
         var1.setItemMeta(var2);
      }

      return var1;
   }

   private ItemStack createFuelSystemButton() {
      ItemStack var1 = new ItemStack(Material.BLAZE_ROD);
      ItemMeta var2 = var1.getItemMeta();
      if (var2 != null) {
         var2.displayName(TextUtil.text("<gradient:#ffd700:#ff5500><bold>⚡ Energy & Fuel Core (/genfuel)</bold></gradient>"));
         var2.lore(
            List.of(
               TextUtil.text("<gray>Configure generator energy requirements,</gray>"),
               TextUtil.text("<gray>consumption burn rates, and create battery items.</gray>"),
               TextUtil.text("<dark_gray>------------------------</dark_gray>"),
               TextUtil.text("<yellow>• Fuel Settings, Battery Forge & Item Distribution</yellow>"),
               TextUtil.text("<green>▶ Click to open Fuel Settings GUI</green>")
            )
         );
         var1.setItemMeta(var2);
      }

      return var1;
   }

   private ItemStack createVoucherForgeButton() {
      ItemStack var1 = new ItemStack(Material.NETHER_STAR);
      ItemMeta var2 = var1.getItemMeta();
      if (var2 != null) {
         var2.displayName(TextUtil.text("<gradient:#ffd700:#ffaa00><bold>\ud83c\udfab Auto-Sell Voucher Forge</bold></gradient>"));
         var2.lore(
            List.of(
               TextUtil.text("<gray>Design single-generator or global vouchers</gray>"),
               TextUtil.text("<gray>with permanent or custom timed durations (e.g. 3-day).</gray>"),
               TextUtil.text("<dark_gray>------------------------</dark_gray>"),
               TextUtil.text("<yellow>▶ Click to open Voucher Forge GUI</yellow>")
            )
         );
         var1.setItemMeta(var2);
      }

      return var1;
   }

   private ItemStack createPresetsButton() {
      ItemStack var1 = new ItemStack(Material.BEACON);
      ItemMeta var2 = var1.getItemMeta();
      if (var2 != null) {
         var2.displayName(TextUtil.text("<gradient:#ffd200:#f7971e><bold>\ud83d\udcdc Presets & Store Manager</bold></gradient>"));
         var2.lore(
            List.of(
               TextUtil.text("<gray>Browse pre-configured generator packages</gray>"),
               TextUtil.text("<gray>and distribute via Tebex / Console / Store.</gray>"),
               TextUtil.text("<dark_gray>------------------------</dark_gray>"),
               TextUtil.text("<yellow>▶ Click to open Presets Browser</yellow>")
            )
         );
         var1.setItemMeta(var2);
      }

      return var1;
   }

   private ItemStack createTrustButton() {
      ItemStack var1 = new ItemStack(Material.SHIELD);
      ItemMeta var2 = var1.getItemMeta();
      if (var2 != null) {
         var2.displayName(TextUtil.text("<gradient:#38ef7d:#11998e><bold>\ud83d\udee1 Team Trust & Ownership</bold></gradient>"));
         var2.lore(
            List.of(
               TextUtil.text("<gray>Player anti-theft and protection system.</gray>"),
               TextUtil.text("<gray>Command: <white>/gentrust <add|remove|list> <player></white></gray>"),
               TextUtil.text("<dark_gray>------------------------</dark_gray>"),
               TextUtil.text("<yellow>▶ Click to view trust instructions</yellow>")
            )
         );
         var1.setItemMeta(var2);
      }

      return var1;
   }

   private ItemStack createGuideButton() {
      ItemStack var1 = new ItemStack(Material.BOOK);
      ItemMeta var2 = var1.getItemMeta();
      if (var2 != null) {
         var2.displayName(TextUtil.text("<gradient:#00c6ff:#0072ff><bold>❓ Interactive Guide (/genhelp)</bold></gradient>"));
         var2.lore(
            List.of(
               TextUtil.text("<gray>Directly opens the visual tutorial walkthrough</gray>"),
               TextUtil.text("<gray>covering all generator features and mechanics.</gray>"),
               TextUtil.text("<dark_gray>------------------------</dark_gray>"),
               TextUtil.text("<yellow>▶ Click to open Guide GUI</yellow>")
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
         var2.displayName(TextUtil.text("<red><bold>✖ Close Control Center</bold></red>"));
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

   public void handleClick(Player var1, int var2) {
      if (var2 == 40) {
         var1.closeInventory();
      } else if (var2 == 11) {
         ForgeSession var3 = this.plugin.getForgeSessionManager().getOrCreateSession(var1);
         var1.openInventory(new ForgeGUI(var3).getInventory());
         var1.playSound(var1.getLocation(), Sound.BLOCK_ANVIL_USE, 0.8F, 1.2F);
      } else if (var2 == 13) {
         var1.openInventory(
            new BeaconSettingsGUI(this.plugin, this.plugin.getPriceManager(), this.plugin.getGeneratorManager(), this.plugin.getHologramManager())
               .getInventory()
         );
         var1.playSound(var1.getLocation(), Sound.BLOCK_CHEST_OPEN, 0.8F, 1.2F);
      } else if (var2 == 15) {
         var1.openInventory(
            new BeaconEconomyGUI(this.plugin, this.plugin.getPriceManager(), this.plugin.getVaultHook(), this.plugin.getForgeSessionManager()).getInventory()
         );
         var1.playSound(var1.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 0.8F, 1.2F);
      } else if (var2 == 20) {
         var1.openInventory(new ChestCreatorGUI(this.plugin, this.plugin.getItemFactory(), var1).getInventory());
         var1.playSound(var1.getLocation(), Sound.BLOCK_ANVIL_USE, 0.8F, 1.2F);
      } else if (var2 == 22) {
         var1.openInventory(new VoucherCreatorGUI(this.plugin, this.plugin.getItemFactory()).getInventory());
         var1.playSound(var1.getLocation(), Sound.BLOCK_CHEST_OPEN, 0.8F, 1.2F);
      } else if (var2 == 24) {
         SpawnerForgeSession var4 = this.plugin.getSpawnerForgeSessionManager().getOrCreateSession(var1.getUniqueId());
         var1.openInventory(new SpawnerForgeGUI(var4).getInventory());
         var1.playSound(var1.getLocation(), Sound.BLOCK_ANVIL_USE, 0.8F, 1.2F);
      } else if (var2 == 29) {
         var1.closeInventory();
         var1.playSound(var1.getLocation(), Sound.UI_BUTTON_CLICK, 0.8F, 1.2F);
         var1.sendMessage(TextUtil.text("<gradient:#38ef7d:#11998e><bold>✦ GENERATOR TRUST SYSTEM ✦</bold></gradient>"));
         var1.sendMessage(TextUtil.text("<gray>Use <white>/gentrust add <player></white> to authorize a teammate.</gray>"));
         var1.sendMessage(TextUtil.text("<gray>Use <white>/gentrust remove <player></white> to revoke authorization.</gray>"));
         var1.sendMessage(TextUtil.text("<gray>Use <white>/gentrust list</white> to view all currently trusted players.</gray>"));
      } else if (var2 == 31) {
         var1.openInventory(new FuelSettingsGUI(this.plugin).getInventory());
         var1.playSound(var1.getLocation(), Sound.BLOCK_CHEST_OPEN, 0.8F, 1.2F);
      } else if (var2 == 33) {
         var1.openInventory(
            new BeaconHelpGUI(
                  this.plugin,
                  this.plugin.getForgeSessionManager(),
                  this.plugin.getPriceManager(),
                  this.plugin.getGeneratorManager(),
                  this.plugin.getVaultHook()
               )
               .getInventory()
         );
         var1.playSound(var1.getLocation(), Sound.ITEM_BOOK_PAGE_TURN, 0.8F, 1.2F);
      }
   }
}
