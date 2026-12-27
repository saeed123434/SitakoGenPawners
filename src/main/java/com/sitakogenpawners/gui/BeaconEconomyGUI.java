package com.sitakogenpawners.gui;

import com.sitakogenpawners.integration.VaultHook;
import com.sitakogenpawners.manager.ForgeSessionManager;
import com.sitakogenpawners.manager.PriceManager;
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
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.Plugin;

public class BeaconEconomyGUI implements InventoryHolder {
   private final Plugin plugin;
   private final PriceManager priceManager;
   private final VaultHook vaultHook;
   private final ForgeSessionManager sessionManager;
   private final Inventory inventory;
   private int page = 0;
   private final Map<Integer, Object> slotItemMap = new HashMap<>();

   public BeaconEconomyGUI(Plugin var1, PriceManager var2, VaultHook var3, ForgeSessionManager var4) {
      this.plugin = var1;
      this.priceManager = var2;
      this.vaultHook = var3;
      this.sessionManager = var4;
      this.inventory = Bukkit.createInventory(
         this, 54, TextUtil.text("<dark_gray>⚡ <gradient:#00f2fe:#4facfe><bold>BEACON ECONOMY MANAGER</bold></gradient></dark_gray>")
      );
      this.refresh();
   }

   public BeaconEconomyGUI(Plugin var1, PriceManager var2, VaultHook var3) {
      this(var1, var2, var3, null);
   }

   public Inventory getInventory() {
      return this.inventory;
   }

   public void refresh() {
      this.inventory.clear();
      this.slotItemMap.clear();
      ItemStack var1 = this.createPane(Material.BLACK_STAINED_GLASS_PANE, "<dark_gray> </dark_gray>");
      ItemStack var2 = this.createPane(Material.GRAY_STAINED_GLASS_PANE, "<dark_gray> </dark_gray>");

      for (int var3 = 0; var3 < 9; var3++) {
         this.inventory.setItem(var3, var1);
      }

      for (int var14 = 45; var14 < 54; var14++) {
         this.inventory.setItem(var14, var1);
      }

      this.inventory.setItem(2, this.createReloadButton());
      this.inventory.setItem(4, this.createOverviewItem());
      this.inventory.setItem(6, this.createResetButton());
      ArrayList var15 = new ArrayList();
      var15.addAll(this.priceManager.getAllCustomItems());
      var15.addAll(this.priceManager.getAllTrackedMaterials());
      byte var4 = 36;
      int var5 = Math.max(1, (int)Math.ceil((double)var15.size() / (double)var4));
      if (this.page >= var5) {
         this.page = var5 - 1;
      }

      if (this.page < 0) {
         this.page = 0;
      }

      int var6 = this.page * var4;
      int var7 = Math.min(var6 + var4, var15.size());

      for (int var8 = 0; var8 < var4; var8++) {
         int var9 = 9 + var8;
         int var10 = var6 + var8;
         if (var10 < var7) {
            Object var11 = var15.get(var10);
            if (var11 instanceof PriceManager.CustomPriceEntry var12) {
               this.inventory.setItem(var9, this.createCustomPriceItem(var12));
               this.slotItemMap.put(var9, var12);
            } else if (var11 instanceof Material var13) {
               this.inventory.setItem(var9, this.createPriceItem(var13));
               this.slotItemMap.put(var9, var13);
            }
         } else {
            this.inventory.setItem(var9, var2);
         }
      }

      if (this.page > 0) {
         this.inventory.setItem(45, this.createPageButton(false));
      } else {
         this.inventory
            .setItem(
               45,
               this.createShortcutButton(
                  Material.COMPARATOR, "<gradient:#a18cd1:#fbc2eb><bold>⚙ Open System Settings</bold></gradient>", "Jump to /beaconsetting"
               )
            );
      }

      this.inventory.setItem(48, this.createPageIndicatorItem(var5));
      this.inventory.setItem(49, this.createCloseButton());
      this.inventory
         .setItem(
            50,
            this.createShortcutButton(
               Material.ANVIL, "<gradient:#00f2fe:#4facfe><bold>\ud83d\udee0 Open Beacon Forge</bold></gradient>", "Jump to /beaconforge"
            )
         );
      this.inventory.setItem(52, this.createAddItemFromHandButton());
      if (this.page < var5 - 1) {
         this.inventory.setItem(53, this.createPageButton(true));
      }
   }

   private ItemStack createOverviewItem() {
      ItemStack var1 = new ItemStack(Material.NETHER_STAR);
      ItemMeta var2 = var1.getItemMeta();
      if (var2 != null) {
         var2.displayName(TextUtil.text("<gradient:#00f2fe:#4facfe><bold>✦ ⚡ BEACON ECONOMY STATUS ⚡ ✦</bold></gradient>"));
         boolean var3 = this.vaultHook != null && this.vaultHook.hasEconomy();
         String var4 = var3
            ? "<green><bold>CONNECTED (" + this.vaultHook.getEconomy().getName() + ")</bold></green>"
            : "<red><bold>DISCONNECTED (Vault not found)</bold></red>";
         int var5 = this.priceManager.getAllTrackedMaterials().size();
         int var6 = this.priceManager.getAllCustomItems().size();
         double var7 = 0.0;

         for (double var9 : this.priceManager.getPriceMap().values()) {
            var7 += var9;
         }

         for (PriceManager.CustomPriceEntry var13 : this.priceManager.getAllCustomItems()) {
            var7 += var13.getPrice();
         }

         int var14 = var5 + var6;
         double var15 = var14 > 0 ? var7 / (double)var14 : 0.0;
         List var12 = List.of(
            TextUtil.text("<gray>• Vault Hook: " + var4 + "</gray>"),
            TextUtil.text("<gray>• Tracked Vanilla Materials: <yellow><bold>" + var5 + "</bold></yellow></gray>"),
            TextUtil.text("<gray>• Tracked Custom Items: <gold><bold>" + var6 + "</bold></gold></gray>"),
            TextUtil.text("<gray>• Average Item Value: <gold><bold>$" + String.format(Locale.ROOT, "%.2f", var15) + "</bold></gold></gray>"),
            TextUtil.text("<dark_gray>------------------------</dark_gray>"),
            TextUtil.text("<green>Operator controls active.</green>")
         );
         var2.lore(var12);
         var1.setItemMeta(var2);
      }

      return var1;
   }

   private ItemStack createReloadButton() {
      ItemStack var1 = new ItemStack(Material.COMPASS);
      ItemMeta var2 = var1.getItemMeta();
      if (var2 != null) {
         var2.displayName(TextUtil.text("<gradient:#56ab2f:#a8e063><bold>↻ Reload Prices from Disk</bold></gradient>"));
         List var3 = List.of(
            TextUtil.text("<gray>Reloads <gold>plugins/BeaconGenerators/prices.yml</gold></gray>"),
            TextUtil.text("<gray>directly from server storage.</gray>"),
            TextUtil.text("<dark_gray>------------------------</dark_gray>"),
            TextUtil.text("<green>▶ Click to reload prices</green>")
         );
         var2.lore(var3);
         var1.setItemMeta(var2);
      }

      return var1;
   }

   private ItemStack createResetButton() {
      ItemStack var1 = new ItemStack(Material.REDSTONE);
      ItemMeta var2 = var1.getItemMeta();
      if (var2 != null) {
         var2.displayName(TextUtil.text("<gradient:#ff512f:#dd2476><bold>⚠ Reset to Default Prices</bold></gradient>"));
         List var3 = List.of(
            TextUtil.text("<gray>Resets all vanilla materials to default</gray>"),
            TextUtil.text("<gray>recommended server values.</gray>"),
            TextUtil.text("<dark_gray>------------------------</dark_gray>"),
            TextUtil.text("<red>▶ Click to reset prices</red>")
         );
         var2.lore(var3);
         var1.setItemMeta(var2);
      }

      return var1;
   }

   private ItemStack createPageIndicatorItem(int var1) {
      ItemStack var2 = new ItemStack(Material.BOOK);
      ItemMeta var3 = var2.getItemMeta();
      if (var3 != null) {
         var3.displayName(TextUtil.text("<aqua><bold>Page " + (this.page + 1) + " of " + var1 + "</bold></aqua>"));
         List var4 = List.of(
            TextUtil.text(
               "<gray>Total Items: <yellow><bold>"
                  + (this.priceManager.getAllTrackedMaterials().size() + this.priceManager.getAllCustomItems().size())
                  + "</bold></yellow></gray>"
            )
         );
         var3.lore(var4);
         var2.setItemMeta(var3);
      }

      return var2;
   }

   private ItemStack createPageButton(boolean var1) {
      ItemStack var2 = new ItemStack(Material.ARROW);
      ItemMeta var3 = var2.getItemMeta();
      if (var3 != null) {
         var3.displayName(
            TextUtil.text(
               var1 ? "<gradient:#00f2fe:#4facfe><bold>Next Page ▶</bold></gradient>" : "<gradient:#00f2fe:#4facfe><bold>◀ Previous Page</bold></gradient>"
            )
         );
         var2.setItemMeta(var3);
      }

      return var2;
   }

   private ItemStack createShortcutButton(Material var1, String var2, String var3) {
      ItemStack var4 = new ItemStack(var1);
      ItemMeta var5 = var4.getItemMeta();
      if (var5 != null) {
         var5.displayName(TextUtil.text(var2));
         List var6 = List.of(
            TextUtil.text("<gray>" + var3 + "</gray>"),
            TextUtil.text("<dark_gray>------------------------</dark_gray>"),
            TextUtil.text("<yellow>▶ Click to switch GUI</yellow>")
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
         var2.displayName(TextUtil.text("<red><bold>✖ Close Manager</bold></red>"));
         var1.setItemMeta(var2);
      }

      return var1;
   }

   private ItemStack createAddItemFromHandButton() {
      ItemStack var1 = new ItemStack(Material.HOPPER);
      ItemMeta var2 = var1.getItemMeta();
      if (var2 != null) {
         var2.displayName(TextUtil.text("<gradient:#ffd700:#ffaa00><bold>✦ Register Item into Economy ✦</bold></gradient>"));
         List var3 = List.of(
            TextUtil.text("<gray>Click any item in your bottom inventory</gray>"),
            TextUtil.text("<gray>to instantly add it to this price list!</gray>"),
            TextUtil.text("<dark_gray>------------------------</dark_gray>"),
            TextUtil.text("<yellow>• Supports custom items, names, and lore</yellow>"),
            TextUtil.text("<yellow>• Default initial price: $50.00</yellow>")
         );
         var2.lore(var3);
         var1.setItemMeta(var2);
      }

      return var1;
   }

   private ItemStack createPriceItem(Material var1) {
      ItemStack var2 = new ItemStack(var1);
      ItemMeta var3 = var2.getItemMeta();
      if (var3 != null) {
         double var4 = this.priceManager.getPrice(var1);
         String var6 = this.vaultHook != null && this.vaultHook.hasEconomy() ? this.vaultHook.format(var4) : String.format(Locale.ROOT, "$%.2f", var4);
         var3.displayName(TextUtil.text("<gold><bold>" + this.friendlyName(var1) + "</bold></gold>"));
         List var7 = List.of(
            TextUtil.text("<dark_gray>Vanilla Material</dark_gray>"),
            TextUtil.text("<dark_gray>------------------------</dark_gray>"),
            TextUtil.text("<yellow>Sell Price: <gold><bold>" + var6 + "</bold></gold> each</yellow>"),
            TextUtil.text("<dark_gray>------------------------</dark_gray>"),
            TextUtil.text("<green>◀ Left-Click: <white>+$5.00</white></green>"),
            TextUtil.text("<red>▶ Right-Click: <white>-$5.00</white></red>"),
            TextUtil.text("<green>⇧ Left-Click: <white>+$25.00</white></green>"),
            TextUtil.text("<red>⇧ Right-Click: <white>-$25.00</white></red>"),
            TextUtil.text("<gold>✦ Middle-Click: <white>+$100.00</white></gold>")
         );
         var3.lore(var7);
         var2.setItemMeta(var3);
      }

      return var2;
   }

   private ItemStack createCustomPriceItem(PriceManager.CustomPriceEntry var1) {
      ItemStack var2 = var1.getTemplate();
      ItemMeta var3 = var2.getItemMeta();
      if (var3 != null) {
         double var4 = var1.getPrice();
         String var6 = this.vaultHook != null && this.vaultHook.hasEconomy() ? this.vaultHook.format(var4) : String.format(Locale.ROOT, "$%.2f", var4);
         Component var7 = var3.hasDisplayName() ? var3.displayName() : TextUtil.text("<gold><bold>" + var1.getName() + "</bold></gold>");
         var3.displayName(var7);
         ArrayList var8 = new ArrayList();
         if (var3.hasLore() && var3.lore() != null) {
            var8.addAll(var3.lore());
         }

         var8.add(TextUtil.text("<dark_gray>------------------------</dark_gray>"));
         var8.add(TextUtil.text("<aqua>✦ Custom Registered Item</aqua>"));
         var8.add(TextUtil.text("<yellow>Sell Price: <gold><bold>" + var6 + "</bold></gold> each</yellow>"));
         var8.add(TextUtil.text("<dark_gray>------------------------</dark_gray>"));
         var8.add(TextUtil.text("<green>◀ Left-Click: <white>+$5.00</white></green>"));
         var8.add(TextUtil.text("<red>▶ Right-Click: <white>-$5.00</white></red>"));
         var8.add(TextUtil.text("<green>⇧ Left-Click: <white>+$25.00</white></green>"));
         var8.add(TextUtil.text("<red>⇧ Right-Click: <white>-$25.00</white></red>"));
         var8.add(TextUtil.text("<gold>✦ Middle-Click: <white>+$100.00</white></gold>"));
         var3.lore(var8);
         var2.setItemMeta(var3);
      }

      return var2;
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
      } else if (var2 == 2) {
         this.priceManager.load();
         var1.playSound(var1.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1.0F, 1.2F);
         var1.sendMessage(TextUtil.text("<green>✔ Successfully reloaded <gold>prices.yml</gold> from disk!</green>"));
         this.refresh();
      } else if (var2 == 6) {
         this.priceManager.load();
         this.priceManager.save();
         var1.playSound(var1.getLocation(), Sound.BLOCK_NOTE_BLOCK_BELL, 1.0F, 1.0F);
         var1.sendMessage(TextUtil.text("<yellow>✔ Reset item sell prices to default configuration!</yellow>"));
         this.refresh();
      } else if (var2 == 45 && this.page > 0) {
         this.page--;
         var1.playSound(var1.getLocation(), Sound.UI_BUTTON_CLICK, 0.7F, 1.0F);
         this.refresh();
      } else {
         if (var2 == 53) {
            ArrayList var4 = new ArrayList();
            var4.addAll(this.priceManager.getAllCustomItems());
            var4.addAll(this.priceManager.getAllTrackedMaterials());
            int var5 = Math.max(1, (int)Math.ceil((double)var4.size() / 36.0));
            if (this.page < var5 - 1) {
               this.page++;
               var1.playSound(var1.getLocation(), Sound.UI_BUTTON_CLICK, 0.7F, 1.0F);
               this.refresh();
               return;
            }
         }

         if (var2 == 45 && this.page == 0) {
            var1.playSound(var1.getLocation(), Sound.UI_BUTTON_CLICK, 0.7F, 1.2F);
            var1.openInventory(new BeaconSettingsGUI(this.plugin, this.priceManager, null, null).getInventory());
         } else if (var2 == 50) {
            var1.playSound(var1.getLocation(), Sound.UI_BUTTON_CLICK, 0.7F, 1.2F);
            ForgeSessionManager var9 = this.sessionManager != null ? this.sessionManager : new ForgeSessionManager();
            var1.openInventory(new ForgeGUI(var9.getOrCreateSession(var1)).getInventory());
         } else {
            Object var10 = this.slotItemMap.get(var2);
            if (var10 != null) {
               double var11 = 0.0;
               if (var3 == ClickType.MIDDLE) {
                  var11 = 100.0;
               } else if (var3.isShiftClick()) {
                  var11 = var3.isLeftClick() ? 25.0 : -25.0;
               } else {
                  var11 = var3.isLeftClick() ? 5.0 : -5.0;
               }

               if (var10 instanceof PriceManager.CustomPriceEntry var7) {
                  this.priceManager.adjustCustomPrice(var7.getName(), var11);
               } else if (var10 instanceof Material var8) {
                  this.priceManager.adjustPrice(var8, var11);
               }

               var1.playSound(var1.getLocation(), Sound.UI_BUTTON_CLICK, 0.7F, 1.2F);
               this.refresh();
            }
         }
      }
   }

   public void handleBottomInventoryClick(Player var1, ItemStack var2) {
      if (var2 != null && var2.getType().isItem() && !var2.getType().isAir()) {
         if (var2.hasItemMeta() && var2.getItemMeta().hasDisplayName()) {
            String var3 = PlainTextComponentSerializer.plainText().serialize(var2.getItemMeta().displayName());
            this.priceManager.trackCustomItem(var3, var2.getType(), var2, 50.0);
            var1.playSound(var1.getLocation(), Sound.ENTITY_ITEM_PICKUP, 0.9F, 1.2F);
            var1.sendMessage(TextUtil.text("<green>✔ Added custom item <gold><bold>" + var3 + "</bold></gold> to the economy price list!</green>"));
         } else {
            this.priceManager.trackMaterial(var2.getType());
            var1.playSound(var1.getLocation(), Sound.ENTITY_ITEM_PICKUP, 0.9F, 1.2F);
            var1.sendMessage(
               TextUtil.text("<green>✔ Added <gold><bold>" + this.friendlyName(var2.getType()) + "</bold></gold> to the economy price list!</green>")
            );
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
