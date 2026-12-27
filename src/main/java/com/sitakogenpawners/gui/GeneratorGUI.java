package com.sitakogenpawners.gui;

import com.sitakogenpawners.SitakoGenPawnersPlugin;
import com.sitakogenpawners.display.HologramManager;
import com.sitakogenpawners.integration.VaultHook;
import com.sitakogenpawners.manager.GeneratorManager;
import com.sitakogenpawners.manager.PriceManager;
import com.sitakogenpawners.model.ActiveGenerator;
import com.sitakogenpawners.model.GeneratorRecipe;
import com.sitakogenpawners.util.ItemFactory;
import com.sitakogenpawners.util.TextUtil;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.block.BlockState;
import org.bukkit.block.TileState;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.Plugin;

public class GeneratorGUI implements InventoryHolder {
   private final ActiveGenerator generator;
   private final HologramManager hologramManager;
   private final VaultHook vaultHook;
   private final PriceManager priceManager;
   private final GeneratorManager generatorManager;
   private final Plugin plugin;
   private final Inventory inventory;
   private final Map<Integer, GeneratorRecipe> slotRecipeMap = new HashMap<>();

   public GeneratorGUI(ActiveGenerator var1, HologramManager var2, VaultHook var3, PriceManager var4, GeneratorManager var5, Plugin var6) {
      this.generator = var1;
      this.hologramManager = var2;
      this.vaultHook = var3;
      this.priceManager = var4;
      this.generatorManager = var5;
      this.plugin = var6;
      this.inventory = Bukkit.createInventory(
         this, 27, TextUtil.text("<dark_gray>⚡ <gradient:#00c6ff:#0072ff><bold>GENERATOR CORE</bold></gradient></dark_gray>")
      );
      this.refresh();
   }

   public GeneratorGUI(ActiveGenerator var1, HologramManager var2, VaultHook var3, PriceManager var4, Plugin var5) {
      this(var1, var2, var3, var4, null, var5);
   }

   public Inventory getInventory() {
      return this.inventory;
   }

   public ActiveGenerator getGenerator() {
      return this.generator;
   }

   public void refresh() {
      this.inventory.clear();
      this.slotRecipeMap.clear();
      ItemStack var1 = this.createBorderPane();
      boolean var2 = this.plugin.getConfig().getBoolean("fuel.enabled", false);

      for (int var3 = 0; var3 < 9; var3++) {
         if (var3 == 0 && var2) {
            this.inventory.setItem(0, this.createFuelGaugeItem());
         } else if (var3 == 1) {
            this.inventory.setItem(1, this.createAutoSellItem());
         } else if (var3 == 2) {
            this.inventory.setItem(2, this.createUpgradeItem());
         } else if (var3 == 4) {
            this.inventory.setItem(4, this.createSellAllItem());
         } else if (var3 == 6) {
            this.inventory.setItem(6, this.createCollectAllItem());
         } else if (var3 == 7) {
            this.inventory.setItem(7, this.createChestLinkItem());
         } else {
            this.inventory.setItem(var3, var1);
         }
      }

      this.populateMiddleRow();

      for (int var4 = 18; var4 < 27; var4++) {
         if (var4 == 22) {
            this.inventory.setItem(var4, this.createInfoItem());
         } else {
            this.inventory.setItem(var4, var1);
         }
      }
   }

   private void populateMiddleRow() {
      ItemStack var1 = this.createBorderPane();
      List var2 = this.generator.getRecipes();
      if (var2.isEmpty()) {
         for (int var3 = 9; var3 < 18; var3++) {
            if (var3 == 13) {
               ItemStack var4 = new ItemStack(Material.CLOCK);
               ItemMeta var5 = var4.getItemMeta();
               if (var5 != null) {
                  var5.displayName(TextUtil.text("<yellow><bold>No Active Recipes</bold></yellow>"));
                  var5.lore(List.of(TextUtil.text("<gray>This beacon generator has no drops configured.</gray>")));
                  var4.setItemMeta(var5);
               }

               this.inventory.setItem(13, var4);
            } else {
               this.inventory.setItem(var3, var1);
            }
         }
      } else {
         for (int var12 = 9; var12 < 18; var12++) {
            this.inventory.setItem(var12, var1);
         }

         int var13 = var2.size();
         int[] var14 = this.calculateTargetSlots(var13);

         for (int var15 = 0; var15 < var14.length && var15 < var13; var15++) {
            int var6 = var14[var15];
            GeneratorRecipe var7 = (GeneratorRecipe)var2.get(var15);
            int var8 = this.generator.getStoredAmount(var7);
            int var9 = this.generator.getElapsedSeconds(var7);
            int var10 = Math.max(0, var7.getIntervalSeconds() - var9);
            ItemStack var11 = this.createRecipeDisplayItem(var7, var8, var10);
            this.inventory.setItem(var6, var11);
            this.slotRecipeMap.put(var6, var7);
         }
      }
   }

   private int[] calculateTargetSlots(int var1) {
      if (var1 <= 1) {
         return new int[]{13};
      } else if (var1 == 2) {
         return new int[]{12, 14};
      } else if (var1 == 3) {
         return new int[]{11, 13, 15};
      } else if (var1 == 4) {
         return new int[]{10, 12, 14, 16};
      } else if (var1 == 5) {
         return new int[]{11, 12, 13, 14, 15};
      } else if (var1 == 6) {
         return new int[]{10, 11, 12, 14, 15, 16};
      } else if (var1 == 7) {
         return new int[]{10, 11, 12, 13, 14, 15, 16};
      } else {
         return var1 == 8 ? new int[]{9, 10, 11, 12, 14, 15, 16, 17} : new int[]{9, 10, 11, 12, 13, 14, 15, 16, 17};
      }
   }

   private ItemStack createRecipeDisplayItem(GeneratorRecipe var1, int var2, int var3) {
      ItemStack var4 = var1.createDropItemStack(var2);
      ItemMeta var5 = var4.getItemMeta();
      if (var5 != null) {
         var5.displayName(var1.getDisplayNameComponent());
         String var6 = var1.getChancePercent() == (double)((int)var1.getChancePercent())
            ? String.valueOf((int)var1.getChancePercent())
            : String.valueOf(var1.getChancePercent());
         double var7 = this.priceManager != null ? this.priceManager.getPrice(var1) : 0.0;
         ArrayList var9 = new ArrayList();
         var9.add(TextUtil.text("<yellow>Stored Quantity: <white><bold>" + var2 + "</bold></white></yellow>"));
         var9.add(TextUtil.text("<aqua>⏳ Next Drop in: <gradient:#ffd200:#f7971e><bold>" + var3 + "s</bold></gradient></aqua>"));
         var9.add(
            TextUtil.text(
               "<gray>Rate: <white>"
                  + var1.getAmount()
                  + "x</white> every <gold>"
                  + var1.getIntervalSeconds()
                  + "s</gold> <dark_gray>(</dark_gray><aqua>"
                  + var6
                  + "%</aqua><dark_gray>)</dark_gray></gray>"
            )
         );
         var9.add(TextUtil.text("<gray>Sell Value: <gold>$" + String.format(Locale.ROOT, "%.2f", var7) + "</gold> each</gray>"));
         if (var1.hasCustomTemplate()) {
            var9.add(TextUtil.text("<light_purple>✦ Custom Item (Unique Attributes Preserved)</light_purple>"));
         }

         var9.add(TextUtil.text("<dark_gray>------------------------</dark_gray>"));
         if (var2 > 0) {
            var9.add(TextUtil.text("<green>▶ Click to collect this item!</green>"));
            var9.add(TextUtil.text("<gray>Deposits safely into your inventory.</gray>"));
         } else {
            var9.add(TextUtil.text("<red>✖ No items accumulated yet.</red>"));
            var9.add(TextUtil.text("<gray>Generating in background...</gray>"));
         }

         var5.lore(var9);
         var4.setItemMeta(var5);
      }

      return var4;
   }

   private ItemStack createCollectAllItem() {
      ItemStack var1 = new ItemStack(Material.HOPPER_MINECART);
      ItemMeta var2 = var1.getItemMeta();
      if (var2 != null) {
         var2.displayName(TextUtil.text("<gradient:#ffd700:#ffaa00><bold>✦ COLLECT ALL STORED ITEMS ✦</bold></gradient>"));
         ArrayList var3 = new ArrayList();
         var3.add(TextUtil.text("<gray>Deposits all generated items into your inventory at once.</gray>"));
         var3.add(TextUtil.text("<dark_gray>------------------------</dark_gray>"));
         var3.add(
            TextUtil.text(
               "<yellow>Total Stored: <white><bold>"
                  + this.generator.getTotalStored()
                  + "</bold></white><gray>/</gray><gold>"
                  + this.generator.getMaxCapacity()
                  + "</gold></yellow>"
            )
         );
         var3.add(TextUtil.text("<dark_gray>------------------------</dark_gray>"));
         if (this.generator.getTotalStored() > 0) {
            var3.add(TextUtil.text("<green>▶ Click to collect all items!</green>"));
         } else {
            var3.add(TextUtil.text("<red>✖ Beacon storage is currently empty.</red>"));
         }

         var2.lore(var3);
         var1.setItemMeta(var2);
      }

      return var1;
   }

   private ItemStack createSellAllItem() {
      ItemStack var1 = new ItemStack(Material.EMERALD);
      ItemMeta var2 = var1.getItemMeta();
      if (var2 != null) {
         var2.displayName(TextUtil.text("<gradient:#00ff87:#60efff><bold>✦ SELL ALL TO VAULT ✦</bold></gradient>"));
         ArrayList var3 = new ArrayList();
         var3.add(TextUtil.text("<gray>Instantly sells all accumulated items in storage.</gray>"));
         var3.add(TextUtil.text("<dark_gray>------------------------</dark_gray>"));
         double var4 = 0.0;
         int var6 = 0;
         int var7 = 0;

         for (GeneratorRecipe var8 : this.generator.getRecipes()) {
            int var10 = this.generator.getStoredAmount(var8);
            if (var10 > 0) {
               double var11 = this.priceManager != null ? this.priceManager.getPrice(var8) : 0.0;
               double var13 = (double)var10 * var11;
               var4 += var13;
               var6 += var10;
               if (var7 < 4) {
                  String var15 = var8.getFriendlyName();
                  var3.add(
                     TextUtil.text(
                        " <gray>• <white>"
                           + var10
                           + "x "
                           + var15
                           + "</white> <dark_gray>(</dark_gray><gold>$"
                           + String.format(Locale.ROOT, "%.2f", var11)
                           + "</gold><dark_gray>)</dark_gray> = <green>$"
                           + String.format(Locale.ROOT, "%.2f", var13)
                           + "</green></gray>"
                     )
                  );
                  var7++;
               }
            }
         }

         if (var6 > var7) {
            var3.add(TextUtil.text(" <dark_gray>... and " + (var6 - var7) + " more items</dark_gray>"));
         }

         var3.add(TextUtil.text("<dark_gray>------------------------</dark_gray>"));
         String var16 = this.vaultHook != null && this.vaultHook.hasEconomy() ? this.vaultHook.format(var4) : String.format("$%.2f", var4);
         var3.add(TextUtil.text("<yellow>Total Value: <gold><bold>" + var16 + "</bold></gold></yellow>"));
         if (var6 > 0 && var4 > 0.0) {
            var3.add(TextUtil.text("<green>▶ Click to sell all stored items!</green>"));
         } else {
            var3.add(TextUtil.text("<red>✖ No sellable items in storage.</red>"));
         }

         var2.lore(var3);
         var1.setItemMeta(var2);
      }

      return var1;
   }

   private ItemStack createUpgradeItem() {
      boolean var1 = this.plugin.getConfig().getBoolean("upgrade.enabled", true);
      if (!var1) {
         ItemStack var12 = new ItemStack(Material.REDSTONE_BLOCK);
         ItemMeta var13 = var12.getItemMeta();
         if (var13 != null) {
            var13.displayName(TextUtil.text("<gradient:#ff5555:#aa0000><bold>✦ UPGRADE DISABLED ✦</bold></gradient>"));
            List var14 = List.of(
               TextUtil.text("<gray>Beacon capacity upgrades are</gray>"),
               TextUtil.text("<gray>disabled by the server administrator.</gray>"),
               TextUtil.text("<dark_gray>------------------------</dark_gray>"),
               TextUtil.text("<yellow>Current Capacity: <gold><bold>" + this.generator.getMaxCapacity() + "</bold></gold> items</yellow>")
            );
            var13.lore(var14);
            var12.setItemMeta(var13);
         }

         return var12;
      } else {
         ItemStack var2 = new ItemStack(Material.GOLD_BLOCK);
         ItemMeta var3 = var2.getItemMeta();
         if (var3 != null) {
            var3.displayName(TextUtil.text("<gradient:#f857a6:#ff5858><bold>✦ UPGRADE CAPACITY ✦</bold></gradient>"));
            int var4 = this.plugin.getConfig().getInt("upgrade.increment", 250);
            double var5 = this.plugin.getConfig().getDouble("upgrade.base-cost", 1000.0);
            double var7 = this.plugin.getConfig().getDouble("upgrade.cost-per-capacity", 2.0);
            double var9 = var5 + (double)this.generator.getMaxCapacity() * var7;
            ArrayList var11 = new ArrayList();
            var11.add(TextUtil.text("<gray>Current Capacity: <yellow><bold>" + this.generator.getMaxCapacity() + "</bold></yellow> items</gray>"));
            var11.add(
               TextUtil.text(
                  "<gray>Upgrade Step: <green><bold>+" + var4 + "</bold></green> (<white>" + (this.generator.getMaxCapacity() + var4) + "</white>)</gray>"
               )
            );
            var11.add(TextUtil.text("<dark_gray>------------------------</dark_gray>"));
            if (this.vaultHook != null && this.vaultHook.hasEconomy()) {
               var11.add(TextUtil.text("<gray>Cost: <gold><bold>" + this.vaultHook.format(var9) + "</bold></gold></gray>"));
               var11.add(TextUtil.text("<green>▶ Click to upgrade capacity!</green>"));
            } else {
               var11.add(TextUtil.text("<yellow>Vault economy required for upgrades.</yellow>"));
            }

            var3.lore(var11);
            var2.setItemMeta(var3);
         }

         return var2;
      }
   }

   private ItemStack createFuelGaugeItem() {
      int var1 = this.generator.getCurrentFuel();
      int var2 = this.generator.getMaxFuel();
      double var3 = var2 > 0 ? (double)var1 * 100.0 / (double)var2 : 0.0;
      Material var5 = var1 > 0 ? Material.BLAZE_POWDER : Material.COAL;
      ItemStack var6 = new ItemStack(var5);
      ItemMeta var7 = var6.getItemMeta();
      if (var7 != null) {
         var7.displayName(TextUtil.text("<gradient:#ffd200:#f7971e><bold>⚡ ENERGY CORE ⚡</bold></gradient>"));
         ArrayList var8 = new ArrayList();
         var8.add(
            TextUtil.text(
               "<gray>Energy Reserve: <yellow><bold>"
                  + var1
                  + "</bold></yellow><gray>/</gray><gold>"
                  + var2
                  + " units</gold> <dark_gray>("
                  + String.format(Locale.ROOT, "%.1f", var3)
                  + "%)</dark_gray></gray>"
            )
         );
         if (var1 <= 0) {
            var8.add(TextUtil.text("<red><bold>● OUT OF FUEL (Generation Paused)</bold></red>"));
         } else {
            var8.add(TextUtil.text("<green>● Operational (Consumes fuel on drop)</green>"));
         }

         var8.add(TextUtil.text("<dark_gray>------------------------</dark_gray>"));
         String var9 = this.plugin.getConfig().getString("fuel.mode", "BOTH").toUpperCase();
         boolean var10 = var9.equals("MONEY") || var9.equals("BOTH");
         boolean var11 = var9.equals("ITEMS") || var9.equals("BOTH");
         double var12 = this.plugin.getConfig().getDouble("fuel.money-cost-per-charge", 500.0);
         int var14 = this.plugin.getConfig().getInt("fuel.energy-per-money-charge", 500);
         if (var10) {
            String var15 = this.vaultHook != null && this.vaultHook.hasEconomy() ? this.vaultHook.format(var12) : String.format("$%.2f", var12);
            var8.add(TextUtil.text("<yellow>◀ Left-Click: <white>Recharge <green>+" + var14 + " units</green> (<gold>" + var15 + "</gold>)</white></yellow>"));
         }

         if (var11) {
            var8.add(TextUtil.text("<light_purple>▶ Right-Click: <white>Deposit Fuel Battery</white></light_purple>"));
         }

         var8.add(TextUtil.text("<dark_gray>------------------------</dark_gray>"));
         var8.add(TextUtil.text("<gray>Right-click in-world with battery also works!</gray>"));
         var7.lore(var8);
         var6.setItemMeta(var7);
      }

      return var6;
   }

   private ItemStack createInfoItem() {
      ItemStack var1 = new ItemStack(Material.BEACON);
      ItemMeta var2 = var1.getItemMeta();
      if (var2 != null) {
         var2.displayName(TextUtil.text("<gradient:#00f2fe:#4facfe><bold>⚡ BEACON GENERATOR CORE ⚡</bold></gradient>"));
         int var3 = this.generator.getTotalStored();
         int var4 = this.generator.getMaxCapacity();
         double var5 = var4 > 0 ? (double)var3 * 100.0 / (double)var4 : 0.0;
         List var7 = List.of(
            TextUtil.text(
               "<gray>Storage: <aqua><bold>"
                  + var3
                  + "</bold></aqua><dark_gray>/</dark_gray><dark_aqua><bold>"
                  + var4
                  + "</bold></dark_aqua> <dark_gray>("
                  + String.format(Locale.ROOT, "%.1f", var5)
                  + "%)</dark_gray></gray>"
            ),
            TextUtil.text("<gray>Active Recipes: <gold><bold>" + this.generator.getRecipes().size() + "</bold></gold> item types</gray>"),
            TextUtil.text("<gray>Next Drop: <gradient:#ffd200:#f7971e><bold>" + this.generator.getLowestTimeLeft() + "s</bold></gradient></gray>")
         );
         var2.lore(var7);
         var1.setItemMeta(var2);
      }

      return var1;
   }

   private ItemStack createChestLinkItem() {
      if (this.generator.hasLinkedChest()) {
         ItemStack var4 = new ItemStack(Material.CHEST);
         ItemMeta var5 = var4.getItemMeta();
         if (var5 != null) {
            var5.displayName(TextUtil.text("<gradient:#00f2fe:#4facfe><bold>✦ LINKED TO VACUUM CHEST ✦</bold></gradient>"));
            String var3 = this.generator.getLinkedChestId().toString().substring(0, 8);
            var5.lore(
               List.of(
                  TextUtil.text("<gray>Status: <green><bold>CONNECTED</bold></green></gray>"),
                  TextUtil.text("<gray>Chest ID: <white>" + var3 + "...</white></gray>"),
                  TextUtil.text("<dark_gray>------------------------</dark_gray>"),
                  TextUtil.text("<gray>All drops flow directly into</gray>"),
                  TextUtil.text("<gray>the linked vacuum storage chest!</gray>"),
                  TextUtil.text("<dark_gray>------------------------</dark_gray>"),
                  TextUtil.text("<red>▶ Shift-Right-Click to disconnect.</red>")
               )
            );
            var4.setItemMeta(var5);
         }

         return var4;
      } else {
         ItemStack var1 = new ItemStack(Material.HOPPER);
         ItemMeta var2 = var1.getItemMeta();
         if (var2 != null) {
            var2.displayName(TextUtil.text("<gradient:#ffd200:#f7971e><bold>✦ VACUUM CHEST LINK ✦</bold></gradient>"));
            var2.lore(
               List.of(
                  TextUtil.text("<gray>Status: <yellow>Not Linked</yellow></gray>"),
                  TextUtil.text("<dark_gray>------------------------</dark_gray>"),
                  TextUtil.text("<gray>Link this beacon to a vacuum chest</gray>"),
                  TextUtil.text("<gray>to store up to 100,000+ items!</gray>"),
                  TextUtil.text("<dark_gray>------------------------</dark_gray>"),
                  TextUtil.text("<green>▶ Click to start direct linking mode (60s)</green>")
               )
            );
            var1.setItemMeta(var2);
         }

         return var1;
      }
   }

   public static boolean hasAutoSellRankPermission(Player p) {
      if (p == null) return false;
      return p.isOp()
         || p.hasPermission("sitakogenpawners.autosell")
         || p.hasPermission("genpawners.autosell")
         || p.hasPermission("beacongenerators.autosell")
         || p.hasPermission("zenithgenerators.autosell")
         || p.hasPermission("sitakogenpawners.admin");
   }

   private ItemStack createAutoSellItem() {
      boolean var1 = this.plugin.getConfig().getBoolean("autosell.enabled", true);
      if (!var1) {
         ItemStack var14 = new ItemStack(Material.REDSTONE_BLOCK);
         ItemMeta var15 = var14.getItemMeta();
         if (var15 != null) {
            var15.displayName(TextUtil.text("<gradient:#ff5555:#aa0000><bold>✦ AUTO-SELL DISABLED ✦</bold></gradient>"));
            var15.lore(List.of(TextUtil.text("<gray>Auto-sell is disabled server-wide</gray>"), TextUtil.text("<gray>by the server administrator.</gray>")));
            var14.setItemMeta(var15);
         }

         return var14;
      } else {
         boolean var2 = this.plugin.getConfig().getBoolean("autosell.free-for-all", false);
         boolean var3 = this.generator.getOwnerUuid() != null
            && this.generatorManager != null
            && this.generatorManager.hasGlobalAutoSell(this.generator.getOwnerUuid());
         Player ownerOnline = this.generator.getOwnerUuid() != null ? Bukkit.getPlayer(this.generator.getOwnerUuid()) : null;
         boolean var4 = this.plugin.getConfig().getBoolean("autosell.allow-permission", true)
            && hasAutoSellRankPermission(ownerOnline);
         boolean allowBuyOrRedeem = this.plugin.getConfig().getBoolean("autosell.allow-buyable", false)
            || this.plugin.getConfig().getBoolean("autosell.allow-redeemable", false);
         boolean var5 = var2 || var3 || var4 || (allowBuyOrRedeem && this.generator.isAutoSellUnlocked() && !this.generator.isAutoSellExpired());
         if (var5) {
            boolean var16 = this.generator.isAutoSellEnabled();
            ItemStack var17 = new ItemStack(var16 ? Material.EMERALD : Material.REDSTONE);
            ItemMeta var18 = var17.getItemMeta();
            if (var18 != null) {
               var18.displayName(
                  TextUtil.text(
                     var16
                        ? "<gradient:#00ff87:#60efff><bold>✦ AUTO-SELL: ACTIVE ✦</bold></gradient>"
                        : "<gradient:#ffb347:#ffcc33><bold>✦ AUTO-SELL: OFF ✦</bold></gradient>"
                  )
               );
               ArrayList var19 = new ArrayList();
               var19.add(
                  TextUtil.text("<gray>Status: " + (var16 ? "<green><bold>SELLING AUTOMATICALLY</bold></green>" : "<yellow>PAUSED</yellow>") + "</gray>")
               );
               if (var3) {
                  long var10 = this.generatorManager.getGlobalAutoSellRemaining(this.generator.getOwnerUuid());
                  if (var10 == -1L) {
                     var19.add(TextUtil.text("<gold>⭐ Scope: <white><bold>Account Perk (Permanent)</bold></white></gold>"));
                  } else if (var10 > 0L) {
                     var19.add(
                        TextUtil.text("<gold>⭐ Scope: <yellow><bold>Account Perk (" + ItemFactory.formatDuration(var10) + " left)</bold></yellow></gold>")
                     );
                  }
               } else if (this.generator.getAutoSellExpirationMillis() > 0L) {
                  var19.add(
                     TextUtil.text(
                        "<aqua>⏳ Time Remaining: <yellow><bold>"
                           + ItemFactory.formatRemainingTime(this.generator.getAutoSellExpirationMillis())
                           + "</bold></yellow></aqua>"
                     )
                  );
               } else {
                  var19.add(TextUtil.text("<green>✦ Duration: <white><bold>Permanent</bold></white></green>"));
               }

               var19.add(TextUtil.text("<dark_gray>------------------------</dark_gray>"));
               var19.add(TextUtil.text("<gray>When active, drops are instantly</gray>"));
               var19.add(TextUtil.text("<gray>deposited into your Vault balance!</gray>"));
               var19.add(TextUtil.text("<dark_gray>------------------------</dark_gray>"));
               var19.add(TextUtil.text("<green>▶ Click to toggle ON/OFF!</green>"));
               var18.lore(var19);
               var17.setItemMeta(var18);
            }

            return var17;
         } else {
            boolean var6 = this.plugin.getConfig().getBoolean("autosell.allow-buyable", false);
            boolean var7 = this.plugin.getConfig().getBoolean("autosell.allow-redeemable", false);
            boolean var8 = this.plugin.getConfig().getBoolean("autosell.allow-permission", true);
            double var9 = this.plugin.getConfig().getDouble("autosell.buy-cost", 5000.0);
            ItemStack var11 = new ItemStack(Material.RAW_GOLD_BLOCK);
            ItemMeta var12 = var11.getItemMeta();
            if (var12 != null) {
               var12.displayName(TextUtil.text("<gradient:#ffd200:#f7971e><bold>✦ AUTO-SELL: LOCKED ✦</bold></gradient>"));
               ArrayList var13 = new ArrayList();
               var13.add(TextUtil.text("<gray>Automatically sells drops to Vault</gray>"));
               var13.add(TextUtil.text("<gray>and credits your account balance.</gray>"));
               var13.add(TextUtil.text("<dark_gray>------------------------</dark_gray>"));
               var13.add(TextUtil.text("<yellow><bold>Unlock Methods:</bold></yellow>"));
               if (var6) {
                  var13.add(TextUtil.text("<green>◀ Left-Click: <white>Buy for <gold>$" + String.format(Locale.ROOT, "%.2f", var9) + "</gold></white></green>"));
               }

               if (var7) {
                  var13.add(TextUtil.text("<light_purple>▶ Right-Click: <white>Redeem Core Voucher</white></light_purple>"));
               }

               if (var8) {
                  var13.add(TextUtil.text("<aqua>✦ Rank Required: <gradient:#D20000:#FF4444><bold>SUPREME</bold></gradient><white>+ Rank</white></aqua>"));
               }

               var12.lore(var13);
               var11.setItemMeta(var12);
            }

            return var11;
         }
      }
   }

   private ItemStack createBorderPane() {
      ItemStack var1 = new ItemStack(Material.GRAY_STAINED_GLASS_PANE);
      ItemMeta var2 = var1.getItemMeta();
      if (var2 != null) {
         var2.displayName(TextUtil.text("<dark_gray> </dark_gray>"));
         var1.setItemMeta(var2);
      }

      return var1;
   }

   public void handleClick(Player var1, int var2, ClickType var3) {
      if (this.generatorManager == null
         || this.generatorManager.getGenerator(this.generator.getLocation()) != null && this.generator.getLocation().getBlock().getType() == Material.BEACON) {
         if (var2 == 0) {
            this.handleFuelInteraction(var1, var3);
         } else if (var2 == 1) {
            this.handleAutoSellClick(var1, var3);
         } else if (var2 == 2) {
            this.handleUpgrade(var1);
         } else if (var2 == 4) {
            this.handleSellAll(var1);
         } else if (var2 == 6) {
            this.handleCollectAll(var1);
         } else if (var2 == 7) {
            if (this.generator.hasLinkedChest()) {
               if (var3.isShiftClick() && var3.isRightClick()) {
                  if (this.generatorManager != null && this.generatorManager.getChestManager() != null) {
                     this.generatorManager.getChestManager().unlinkBeacon(this.generator);
                  } else {
                     this.generator.setLinkedChestId(null);
                  }

                  var1.playSound(var1.getLocation(), Sound.BLOCK_ANVIL_BREAK, 0.8F, 1.2F);
                  var1.sendMessage(TextUtil.text("<yellow>✔ Disconnected beacon from vacuum storage chest.</yellow>"));
                  this.refresh();
               } else {
                  var1.sendMessage(TextUtil.text("<yellow>Shift-Right-Click this slot to disconnect the linked vacuum chest.</yellow>"));
               }
            } else if (this.generatorManager != null) {
               this.generatorManager.startBeaconLinking(var1, this.generator.getLocation());
               var1.closeInventory();
               var1.playSound(var1.getLocation(), Sound.BLOCK_BEACON_POWER_SELECT, 1.0F, 1.5F);
               var1.sendMessage(TextUtil.text("<gradient:#00f2fe:#4facfe><bold>⚡ DIRECT LINKING MODE ACTIVE ⚡</bold></gradient>"));
               var1.sendMessage(
                  TextUtil.text("<yellow>Right-click any placed Vacuum Storage Chest within 60s to connect this beacon to it! (Sneak to cancel)</yellow>")
               );
            }
         } else {
            GeneratorRecipe var4 = this.slotRecipeMap.get(var2);
            if (var4 != null) {
               this.handleCollectSpecific(var1, var4);
            }
         }
      } else {
         var1.closeInventory();
         var1.sendMessage(TextUtil.text("<red>✖ This beacon generator has been dismantled!</red>"));
      }
   }

   private void handleSellAll(Player var1) {
      if (this.vaultHook != null && this.vaultHook.hasEconomy()) {
         double var2 = 0.0;
         int var4 = 0;

         for (GeneratorRecipe var5 : this.generator.getRecipes()) {
            int var7 = this.generator.getStoredAmount(var5);
            if (var7 > 0) {
               double var8 = this.priceManager != null ? this.priceManager.getPrice(var5) : 0.0;
               var2 += (double)var7 * var8;
               var4 += var7;
            }
         }

         if (var4 <= 0 || var2 <= 0.0) {
            var1.playSound(var1.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 1.0F, 0.8F);
            var1.sendMessage(TextUtil.text("<yellow>No sellable items in beacon storage!</yellow>"));
         } else if (this.vaultHook.deposit(var1, var2)) {
            this.generator.clearStored();
            var1.playSound(var1.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1.0F, 1.2F);
            var1.sendMessage(
               TextUtil.text(
                  "<green>✔ Sold <gold><bold>" + var4 + "</bold></gold> items for <gold><bold>" + this.vaultHook.format(var2) + "</bold></gold>!</green>"
               )
            );
            this.hologramManager.spawnOrUpdate(this.generator);
            this.refresh();
         } else {
            var1.sendMessage(TextUtil.text("<red>Transaction failed. Please check server logs.</red>"));
         }
      } else {
         var1.playSound(var1.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 1.0F, 0.8F);
         var1.sendMessage(TextUtil.text("<yellow>Vault economy is not enabled on this server.</yellow>"));
      }
   }

   private void handleUpgrade(Player var1) {
      if (!this.plugin.getConfig().getBoolean("upgrade.enabled", true)) {
         var1.playSound(var1.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 1.0F, 0.8F);
         var1.sendMessage(TextUtil.text("<red>✖ Beacon capacity upgrades are disabled on this server.</red>"));
      } else if (this.vaultHook != null && this.vaultHook.hasEconomy()) {
         int var2 = this.plugin.getConfig().getInt("upgrade.increment", 250);
         double var3 = this.plugin.getConfig().getDouble("upgrade.base-cost", 1000.0);
         double var5 = this.plugin.getConfig().getDouble("upgrade.cost-per-capacity", 2.0);
         double var7 = var3 + (double)this.generator.getMaxCapacity() * var5;
         if (!this.vaultHook.has(var1, var7)) {
            var1.playSound(var1.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 1.0F, 0.8F);
            var1.sendMessage(TextUtil.text("<red>Insufficient funds! You need <gold>" + this.vaultHook.format(var7) + "</gold> to upgrade.</red>"));
         } else if (this.vaultHook.withdraw(var1, var7)) {
            this.generator.setMaxCapacity(this.generator.getMaxCapacity() + var2);
            var1.playSound(var1.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1.0F, 1.2F);
            var1.sendMessage(
               TextUtil.text("<green>⚡ Upgraded beacon capacity to <gold><bold>" + this.generator.getMaxCapacity() + "</bold></gold> items!</green>")
            );
            this.hologramManager.spawnOrUpdate(this.generator);
            this.refresh();
         }
      } else {
         var1.playSound(var1.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 1.0F, 0.8F);
         var1.sendMessage(TextUtil.text("<yellow>Economy is not enabled on this server.</yellow>"));
      }
   }

   private void handleAutoSellClick(Player var1, ClickType var2) {
      boolean var3 = this.plugin.getConfig().getBoolean("autosell.enabled", true);
      if (!var3) {
         var1.playSound(var1.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 1.0F, 0.8F);
         var1.sendMessage(TextUtil.text("<red>✖ Auto-sell is disabled on this server.</red>"));
      } else {
         boolean var4 = this.plugin.getConfig().getBoolean("autosell.free-for-all", false);
         boolean var5 = this.generator.getOwnerUuid() != null
            && this.generatorManager != null
            && this.generatorManager.hasGlobalAutoSell(this.generator.getOwnerUuid());
         boolean hasRankPerm = this.plugin.getConfig().getBoolean("autosell.allow-permission", true)
            && hasAutoSellRankPermission(var1);
         if (!var4 && !var5 && !hasRankPerm && !this.plugin.getConfig().getBoolean("autosell.allow-buyable", false)
            && !this.plugin.getConfig().getBoolean("autosell.allow-redeemable", false)) {
            if (this.generator.isAutoSellEnabled()) {
               this.generator.setAutoSellEnabled(false);
               var1.playSound(var1.getLocation(), Sound.UI_BUTTON_CLICK, 0.8F, 0.8F);
               var1.sendMessage(TextUtil.text("<yellow>✔ Auto-Sell has been <bold>PAUSED</bold>.</yellow>"));
               this.hologramManager.spawnOrUpdate(this.generator);
               this.refresh();
               return;
            }
            var1.playSound(var1.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 1.0F, 0.8F);
            var1.sendMessage(TextUtil.text("<red>✖ Generator Auto-Sell requires <gradient:#D20000:#FF4444><bold>SUPREME</bold></gradient><red> rank or higher!</red>"));
            return;
         }
         boolean var6 = hasRankPerm;
         if (!var4 && !var5 && !var6 && !this.generator.isAutoSellUnlocked()) {
            boolean var22 = this.plugin.getConfig().getBoolean("autosell.allow-buyable", false);
            boolean var23 = this.plugin.getConfig().getBoolean("autosell.allow-redeemable", false);
            boolean var24 = this.plugin.getConfig().getBoolean("autosell.allow-permission", true);
            ItemStack var25 = null;
            boolean var26 = false;
            ItemStack var12 = var1.getItemOnCursor();
            if (var12 != null && var12.getType() == Material.NETHER_STAR && var12.hasItemMeta()) {
               Plugin var14 = this.plugin;
               if (this.plugin instanceof SitakoGenPawnersPlugin) {
                  SitakoGenPawnersPlugin var13 = (SitakoGenPawnersPlugin)var14;
                  if (var13.getPdcUtil().isAutoSellVoucher(var12)) {
                     var25 = var12;
                     var26 = true;
                  }
               }
            }

            if (var25 == null) {
               ItemStack[] var18;
               for (ItemStack var15 : var18 = var1.getInventory().getContents()) {
                  if (var15 != null && var15.getType() == Material.NETHER_STAR && var15.hasItemMeta()) {
                     Plugin var20 = this.plugin;
                     if (this.plugin instanceof SitakoGenPawnersPlugin) {
                        SitakoGenPawnersPlugin var19 = (SitakoGenPawnersPlugin)var20;
                        if (var19.getPdcUtil().isAutoSellVoucher(var15)) {
                           var25 = var15;
                           break;
                        }
                     }
                  }
               }
            }

            if (var23 && (var2.isRightClick() || !var22)) {
               if (var25 != null) {
                  Plugin var30 = this.plugin;
                  if (this.plugin instanceof SitakoGenPawnersPlugin) {
                     SitakoGenPawnersPlugin var29 = (SitakoGenPawnersPlugin)var30;
                     String var34 = var29.getPdcUtil().getVoucherScope(var25);
                     long var37 = var29.getPdcUtil().getVoucherDurationMillis(var25);
                     if ("GLOBAL".equalsIgnoreCase(var34)) {
                        if (var26) {
                           var25.setAmount(var25.getAmount() - 1);
                           if (var25.getAmount() <= 0) {
                              var1.setItemOnCursor(null);
                           }
                        } else {
                           var25.setAmount(var25.getAmount() - 1);
                        }

                        if (this.generatorManager != null) {
                           this.generatorManager.setGlobalAutoSell(var1.getUniqueId(), var37);
                        }

                        this.generator.setAutoSellEnabled(true);
                        var1.playSound(var1.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 1.0F, 1.2F);
                        if (var37 <= 0L) {
                           var1.sendMessage(TextUtil.text("<gradient:#00f2fe:#4facfe><bold>⭐ PERMANENT GLOBAL AUTO-SELL UNLOCKED! ⭐</bold></gradient>"));
                           var1.sendMessage(TextUtil.text("<gray>All your placed generators will now automatically sell items!</gray>"));
                        } else {
                           var1.sendMessage(TextUtil.text("<gradient:#00f2fe:#4facfe><bold>⭐ GLOBAL AUTO-SELL ACTIVATED! ⭐</bold></gradient>"));
                           var1.sendMessage(
                              TextUtil.text("<gray>Unlocked for all your generators for <yellow>" + ItemFactory.formatDuration(var37) + "</yellow>!</gray>")
                           );
                        }

                        this.hologramManager.spawnOrUpdate(this.generator);
                        this.refresh();
                        return;
                     }

                     if (this.generator.isAutoSellUnlocked() && this.generator.getAutoSellExpirationMillis() == 0L) {
                        var1.sendMessage(TextUtil.text("<yellow>This generator already has permanent Auto-Sell unlocked!</yellow>"));
                        var1.playSound(var1.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 1.0F, 0.8F);
                        return;
                     }

                     if (var26) {
                        var25.setAmount(var25.getAmount() - 1);
                        if (var25.getAmount() <= 0) {
                           var1.setItemOnCursor(null);
                        }
                     } else {
                        var25.setAmount(var25.getAmount() - 1);
                     }

                     this.generator.setAutoSellUnlocked(true);
                     this.generator.setAutoSellEnabled(true);
                     if (var37 > 0L) {
                        this.generator.setAutoSellExpirationMillis(System.currentTimeMillis() + var37);
                     } else {
                        this.generator.setAutoSellExpirationMillis(0L);
                     }

                     BlockState var21;
                     if ((var21 = this.generator.getLocation().getBlock().getState()) instanceof TileState) {
                        TileState var40 = (TileState)var21;
                        var29.getPdcUtil().applyToTile(var40, this.generator);
                     }

                     var1.playSound(var1.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1.0F, 1.5F);
                     if (var37 <= 0L) {
                        var1.sendMessage(
                           TextUtil.text("<gradient:#00ff88:#00aa44><bold>⚡ PERMANENT AUTO-SELL UNLOCKED</bold></gradient> <gray>for this generator!</gray>")
                        );
                     } else {
                        var1.sendMessage(
                           TextUtil.text(
                              "<gradient:#00ff88:#00aa44><bold>⚡ AUTO-SELL UNLOCKED</bold></gradient> <gray>for this generator for <yellow>"
                                 + ItemFactory.formatDuration(var37)
                                 + "</yellow>!</gray>"
                           )
                        );
                     }

                     this.hologramManager.spawnOrUpdate(this.generator);
                     this.refresh();
                     return;
                  }
               }

               if (!var22) {
                  var1.playSound(var1.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 1.0F, 0.8F);
                  var1.sendMessage(TextUtil.text("<red>✖ You need an 'Auto-Sell Activation Core' voucher in your inventory to unlock!</red>"));
                  return;
               }
            }

            if (var22) {
               if (this.vaultHook == null || !this.vaultHook.hasEconomy()) {
                  var1.sendMessage(TextUtil.text("<yellow>Vault economy is required for purchasing auto-sell.</yellow>"));
                  return;
               }

               double var27 = this.plugin.getConfig().getDouble("autosell.buy-cost", 5000.0);
               if (!this.vaultHook.has(var1, var27)) {
                  var1.playSound(var1.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 1.0F, 0.8F);
                  var1.sendMessage(
                     TextUtil.text("<red>✖ Insufficient funds! You need <gold>" + this.vaultHook.format(var27) + "</gold> to unlock Auto-Sell.</red>")
                  );
                  return;
               }

               if (this.vaultHook.withdraw(var1, var27)) {
                  this.generator.setAutoSellUnlocked(true);
                  this.generator.setAutoSellEnabled(true);
                  this.generator.setAutoSellExpirationMillis(0L);
                  BlockState var36;
                  if ((var36 = this.generator.getLocation().getBlock().getState()) instanceof TileState) {
                     TileState var33 = (TileState)var36;
                     Plugin var39 = this.plugin;
                     if (this.plugin instanceof SitakoGenPawnersPlugin) {
                        SitakoGenPawnersPlugin var38 = (SitakoGenPawnersPlugin)var39;
                        var38.getPdcUtil().applyToTile(var33, this.generator);
                     }
                  }

                  var1.playSound(var1.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1.0F, 1.2F);
                  var1.sendMessage(
                     TextUtil.text(
                        "<green>✔ Purchased Auto-Sell for <gold>" + this.vaultHook.format(var27) + "</gold>! Drops will now sell automatically.</green>"
                     )
                  );
                  this.hologramManager.spawnOrUpdate(this.generator);
                  this.refresh();
                  return;
               }
            }

            if (!var24) {
               var1.playSound(var1.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 1.0F, 0.8F);
               var1.sendMessage(TextUtil.text("<red>✖ No valid unlock methods are currently active for you.</red>"));
            } else if (!hasAutoSellRankPermission(var1)) {
               var1.playSound(var1.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 1.0F, 0.8F);
               var1.sendMessage(TextUtil.text("<red>✖ Generator Auto-Sell requires <gradient:#D20000:#FF4444><bold>SUPREME</bold></gradient><red> rank or higher!</red>"));
            } else {
               this.generator.setAutoSellUnlocked(true);
               this.generator.setAutoSellEnabled(true);
               this.generator.setAutoSellExpirationMillis(0L);
               BlockState var31;
               if ((var31 = this.generator.getLocation().getBlock().getState()) instanceof TileState) {
                  TileState var28 = (TileState)var31;
                  Plugin var35 = this.plugin;
                  if (this.plugin instanceof SitakoGenPawnersPlugin) {
                     SitakoGenPawnersPlugin var32 = (SitakoGenPawnersPlugin)var35;
                     var32.getPdcUtil().applyToTile(var28, this.generator);
                  }
               }

               var1.playSound(var1.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1.0F, 1.2F);
               var1.sendMessage(TextUtil.text("<green>✔ Permission verified! Auto-Sell unlocked and activated.</green>"));
               this.hologramManager.spawnOrUpdate(this.generator);
               this.refresh();
            }
         } else {
            boolean var7 = !this.generator.isAutoSellEnabled();
            this.generator.setAutoSellEnabled(var7);
            var1.playSound(var1.getLocation(), Sound.UI_BUTTON_CLICK, 0.8F, var7 ? 1.5F : 0.8F);
            var1.sendMessage(
               TextUtil.text(
                  var7
                     ? "<green>✔ Auto-Sell is now <bold>ACTIVE</bold> for this beacon!</green>"
                     : "<yellow>✔ Auto-Sell has been <bold>PAUSED</bold>.</yellow>"
               )
            );
            BlockState var9;
            if ((var9 = this.generator.getLocation().getBlock().getState()) instanceof TileState) {
               TileState var8 = (TileState)var9;
               Plugin var11 = this.plugin;
               if (this.plugin instanceof SitakoGenPawnersPlugin) {
                  SitakoGenPawnersPlugin var10 = (SitakoGenPawnersPlugin)var11;
                  var10.getPdcUtil().applyToTile(var8, this.generator);
               }
            }

            this.hologramManager.spawnOrUpdate(this.generator);
            this.refresh();
         }
      }
   }

   private void handleCollectSpecific(Player var1, GeneratorRecipe var2) {
      int var3 = this.generator.getStoredAmount(var2);
      if (var3 <= 0) {
         var1.playSound(var1.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 1.0F, 0.8F);
         var1.sendMessage(TextUtil.text("<yellow>No " + var2.getFriendlyName() + " stored yet! Next drop is generating in background.</yellow>"));
      } else {
         int var4 = var3;
         int var5 = 0;
         int var6 = var2.getMaterial().getMaxStackSize();

         while (var4 > 0) {
            int var7 = Math.min(var4, var6);
            ItemStack var8 = var2.createDropItemStack(var7);
            HashMap<Integer, ItemStack> var9 = var1.getInventory().addItem(new ItemStack[]{var8});
            if (!var9.isEmpty()) {
               int var10 = var9.values().stream().mapToInt(ItemStack::getAmount).sum();
               int var11 = var7 - var10;
               var5 += var11;
               break;
            }

            var5 += var7;
            var4 -= var7;
         }

         if (var5 > 0) {
            this.generator.removeStored(var2, var5);
            var1.playSound(var1.getLocation(), Sound.ENTITY_ITEM_PICKUP, 1.0F, 1.2F);
            var1.sendMessage(TextUtil.text("<green>✔ Collected <white><bold>" + var5 + "x " + var2.getFriendlyName() + "</bold></white>!</green>"));
            if (var5 < var3) {
               var1.sendMessage(TextUtil.text("<yellow>Your inventory filled up! Remaining items stayed in the beacon.</yellow>"));
            }

            this.hologramManager.spawnOrUpdate(this.generator);
            this.refresh();
         } else {
            var1.playSound(var1.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 1.0F, 0.8F);
            var1.sendMessage(TextUtil.text("<red>✖ Your inventory is completely full!</red>"));
         }
      }
   }

   private void handleCollectAll(Player var1) {
      int var2 = this.generator.getTotalStored();
      if (var2 <= 0) {
         var1.playSound(var1.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 1.0F, 0.8F);
         var1.sendMessage(TextUtil.text("<yellow>Beacon storage is empty!</yellow>"));
      } else {
         int var3 = 0;
         boolean var4 = false;

         for (GeneratorRecipe var5 : this.generator.getRecipes()) {
            int var7 = this.generator.getStoredAmount(var5);
            if (var7 > 0) {
               int var8 = var7;
               int var9 = 0;
               int var10 = var5.getMaterial().getMaxStackSize();

               while (var8 > 0) {
                  int var11 = Math.min(var8, var10);
                  ItemStack var12 = var5.createDropItemStack(var11);
                  HashMap<Integer, ItemStack> var13 = var1.getInventory().addItem(new ItemStack[]{var12});
                  if (!var13.isEmpty()) {
                     int var14 = var13.values().stream().mapToInt(ItemStack::getAmount).sum();
                     int var15 = var11 - var14;
                     var9 += var15;
                     var4 = true;
                     break;
                  }

                  var9 += var11;
                  var8 -= var11;
               }

               if (var9 > 0) {
                  this.generator.removeStored(var5, var9);
                  var3 += var9;
               }

               if (var4) {
                  break;
               }
            }
         }

         if (var3 > 0) {
            var1.playSound(var1.getLocation(), Sound.ENTITY_ITEM_PICKUP, 1.0F, 1.0F);
            var1.sendMessage(TextUtil.text("<green>✔ Collected <white><bold>" + var3 + "</bold></white> items from the beacon!</green>"));
         }

         if (var4) {
            var1.sendMessage(TextUtil.text("<yellow>Your inventory filled up! Remaining items stayed in the beacon storage.</yellow>"));
         }

         this.hologramManager.spawnOrUpdate(this.generator);
         this.refresh();
      }
   }

   private void handleFuelInteraction(Player var1, ClickType var2) {
      boolean var3 = this.plugin.getConfig().getBoolean("fuel.enabled", false);
      if (var3) {
         String var4 = this.plugin.getConfig().getString("fuel.mode", "BOTH").toUpperCase();
         boolean var5 = var4.equals("MONEY") || var4.equals("BOTH");
         boolean var6 = var4.equals("ITEMS") || var4.equals("BOTH");
         if (this.generator.getCurrentFuel() >= this.generator.getMaxFuel()) {
            var1.playSound(var1.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 1.0F, 0.8F);
            var1.sendMessage(TextUtil.text("<yellow>Generator fuel tank is already completely full!</yellow>"));
         } else {
            if (var6 && (var2.isRightClick() || !var5)) {
               ItemStack var7 = var1.getItemOnCursor();
               ItemStack var8 = null;
               boolean var9 = false;
               Plugin var12 = this.plugin;
               SitakoGenPawnersPlugin var10000;
               if (this.plugin instanceof SitakoGenPawnersPlugin) {
                  SitakoGenPawnersPlugin var11 = (SitakoGenPawnersPlugin)var12;
                  var10000 = var11;
               } else {
                  var10000 = null;
               }

               SitakoGenPawnersPlugin var10 = var10000;
               if (var10 != null) {
                  if (var7 != null && var10.getPdcUtil().isFuelItem(var7)) {
                     var8 = var7;
                     var9 = true;
                  }

                  if (var8 == null) {
                     ItemStack[] var16;
                     for (ItemStack var13 : var16 = var1.getInventory().getContents()) {
                        if (var13 != null && var10.getPdcUtil().isFuelItem(var13)) {
                           var8 = var13;
                           break;
                        }
                     }
                  }

                  if (var8 != null) {
                     int var27 = var10.getPdcUtil().getFuelUnits(var8);
                     int var29 = this.generator.getMaxFuel() - this.generator.getCurrentFuel();
                     int var30 = Math.min(var27, var29);
                     int var31 = this.generator.addFuel(var30);
                     int var17 = var27 - var30;
                     if (var17 <= 0) {
                        if (var9) {
                           var8.setAmount(var8.getAmount() - 1);
                           if (var8.getAmount() <= 0) {
                              var1.setItemOnCursor(null);
                           }
                        } else {
                           var8.setAmount(var8.getAmount() - 1);
                        }
                     } else if (var9) {
                        if (var8.getAmount() == 1) {
                           var10.getItemFactory().updateFuelCell(var8, var17);
                        } else {
                           var8.setAmount(var8.getAmount() - 1);
                           ItemStack var18 = var10.getItemFactory().createFuelCell(var8.getType(), var17);
                           HashMap<Integer, ItemStack> var19 = var1.getInventory().addItem(new ItemStack[]{var18});
                           if (!var19.isEmpty()) {
                              for (ItemStack var20 : var19.values()) {
                                 var1.getWorld().dropItemNaturally(var1.getLocation(), var20);
                              }
                           }
                        }
                     } else if (var8.getAmount() == 1) {
                        var10.getItemFactory().updateFuelCell(var8, var17);
                     } else {
                        var8.setAmount(var8.getAmount() - 1);
                        ItemStack var32 = var10.getItemFactory().createFuelCell(var8.getType(), var17);
                        HashMap<Integer, ItemStack> var33 = var1.getInventory().addItem(new ItemStack[]{var32});
                        if (!var33.isEmpty()) {
                           for (ItemStack var34 : var33.values()) {
                              var1.getWorld().dropItemNaturally(var1.getLocation(), var34);
                           }
                        }
                     }

                     this.updateTile();
                     this.hologramManager.spawnOrUpdate(this.generator);
                     var1.playSound(var1.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1.0F, 1.5F);
                     var1.sendMessage(
                        TextUtil.text(
                           "<green>⚡ Recharged <yellow><bold>+"
                              + var31
                              + "</bold></yellow> energy! (<gold>"
                              + this.generator.getCurrentFuel()
                              + "/"
                              + this.generator.getMaxFuel()
                              + "</gold>)</green>"
                        )
                     );
                     if (var17 > 0) {
                        var1.sendMessage(TextUtil.text("<gray>Remaining fuel in battery: <yellow><bold>" + var17 + " units</bold></yellow>.</gray>"));
                     }

                     this.refresh();
                     return;
                  }

                  if (!var5) {
                     var1.playSound(var1.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 1.0F, 0.8F);
                     var1.sendMessage(TextUtil.text("<red>✖ You need a Generator Fuel Battery in your inventory to recharge!</red>"));
                     return;
                  }
               }
            }

            if (var5) {
               if (this.vaultHook == null || !this.vaultHook.hasEconomy()) {
                  var1.sendMessage(TextUtil.text("<yellow>Vault economy is not enabled on this server.</yellow>"));
                  return;
               }

               double var22 = this.plugin.getConfig().getDouble("fuel.money-cost-per-charge", 500.0);
               int var23 = this.plugin.getConfig().getInt("fuel.energy-per-money-charge", 500);
               int var24 = this.generator.getMaxFuel() - this.generator.getCurrentFuel();
               int var25 = Math.min(var24, var23);
               double var26 = var23 > 0 ? var22 * ((double)var25 / (double)var23) : var22;
               if (!this.vaultHook.has(var1, var26)) {
                  var1.playSound(var1.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 1.0F, 0.8F);
                  var1.sendMessage(
                     TextUtil.text("<red>✖ Insufficient funds! You need <gold>" + this.vaultHook.format(var26) + "</gold> to purchase energy.</red>")
                  );
                  return;
               }

               if (this.vaultHook.withdraw(var1, var26)) {
                  int var28 = this.generator.addFuel(var25);
                  this.updateTile();
                  this.hologramManager.spawnOrUpdate(this.generator);
                  var1.playSound(var1.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1.0F, 1.4F);
                  var1.sendMessage(
                     TextUtil.text(
                        "<green>⚡ Purchased <yellow><bold>+"
                           + var28
                           + "</bold></yellow> energy units for <gold>"
                           + this.vaultHook.format(var26)
                           + "</gold>! (<gold>"
                           + this.generator.getCurrentFuel()
                           + "/"
                           + this.generator.getMaxFuel()
                           + "</gold>)</green>"
                     )
                  );
                  this.refresh();
                  return;
               }
            }
         }
      }
   }

   private void updateTile() {
      BlockState var2;
      if ((var2 = this.generator.getLocation().getBlock().getState()) instanceof TileState) {
         TileState var1 = (TileState)var2;
         Plugin var4 = this.plugin;
         if (this.plugin instanceof SitakoGenPawnersPlugin) {
            SitakoGenPawnersPlugin var3 = (SitakoGenPawnersPlugin)var4;
            var3.getPdcUtil().applyToTile(var1, this.generator);
         }
      }
   }
}
