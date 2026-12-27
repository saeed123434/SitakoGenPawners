package com.sitakogenpawners.gui;

import com.sitakogenpawners.SitakoGenPawnersPlugin;
import com.sitakogenpawners.model.ForgeSession;
import com.sitakogenpawners.util.ItemFactory;
import com.sitakogenpawners.util.TextUtil;
import java.util.ArrayList;
import java.util.HashMap;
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

public class FuelCreatorGUI implements InventoryHolder {
   private static final Material[] PRESET_MATERIALS = new Material[]{
      Material.BLAZE_ROD,
      Material.COAL,
      Material.CHARCOAL,
      Material.REDSTONE_BLOCK,
      Material.NETHER_STAR,
      Material.ENDER_PEARL,
      Material.AMETHYST_SHARD,
      Material.PRISMARINE_CRYSTALS,
      Material.GLOWSTONE_DUST,
      Material.MAGMA_CREAM
   };
   private static final int[] PRESET_CAPACITIES = new int[]{100, 250, 500, 1000, 2500, 5000, 10000};
   private static final int[] PRESET_QUANTITIES = new int[]{1, 4, 8, 16, 32, 64};
   private final Plugin plugin;
   private final ItemFactory itemFactory;
   private final Inventory inventory;
   private int materialIndex = 0;
   private int capacityIndex = 2;
   private int customCapacity = -1;
   private int quantityIndex = 0;

   public FuelCreatorGUI(Plugin var1, ItemFactory var2) {
      this.plugin = var1;
      this.itemFactory = var2;
      this.inventory = Bukkit.createInventory(
         this, 45, TextUtil.text("<dark_gray>⚡ <gradient:#ffd700:#ff5500><bold>FUEL BATTERY FORGE</bold></gradient></dark_gray>")
      );
      this.refresh();
   }

   public Inventory getInventory() {
      return this.inventory;
   }

   public void setCustomCapacity(int var1) {
      this.customCapacity = Math.max(1, var1);
      this.refresh();
   }

   public int getEffectiveCapacity() {
      return this.customCapacity > 0 ? this.customCapacity : PRESET_CAPACITIES[this.capacityIndex];
   }

   public Material getSelectedMaterial() {
      return PRESET_MATERIALS[this.materialIndex];
   }

   public int getQuantity() {
      return PRESET_QUANTITIES[this.quantityIndex];
   }

   public void refresh() {
      this.inventory.clear();
      ItemStack var1 = this.createPane(Material.BLACK_STAINED_GLASS_PANE, "<dark_gray> </dark_gray>");
      ItemStack var2 = this.createPane(Material.ORANGE_STAINED_GLASS_PANE, "<dark_gray> </dark_gray>");

      for (int var3 = 0; var3 < 45; var3++) {
         this.inventory.setItem(var3, var1);
      }

      int[] var8 = new int[]{0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 17, 18, 26, 27, 35, 36, 37, 38, 39, 40, 41, 42, 43, 44};

      for (int var4 : var8) {
         this.inventory.setItem(var4, var2);
      }

      this.inventory.setItem(11, this.createMaterialSelectorItem());
      this.inventory.setItem(13, this.createCapacitySelectorItem());
      this.inventory.setItem(15, this.createQuantitySelectorItem());
      this.inventory.setItem(22, this.createPreviewItem());
      this.inventory.setItem(31, this.createForgeButton());
      this.inventory.setItem(36, this.createBackButton());
   }

   private ItemStack createMaterialSelectorItem() {
      Material var1 = this.getSelectedMaterial();
      ItemStack var2 = new ItemStack(var1);
      ItemMeta var3 = var2.getItemMeta();
      if (var3 != null) {
         var3.displayName(TextUtil.text("<yellow><bold>Battery Material / Icon</bold></yellow>"));
         ArrayList var4 = new ArrayList();
         var4.add(TextUtil.text("<gray>Selected: <gold><bold>" + var1.name() + "</bold></gold></gray>"));
         var4.add(TextUtil.text("<dark_gray>------------------------</dark_gray>"));
         var4.add(TextUtil.text("<green>◀ Left-Click: <white>Next Material</white></green>"));
         var4.add(TextUtil.text("<red>▶ Right-Click: <white>Previous Material</white></red>"));
         var3.lore(var4);
         var2.setItemMeta(var3);
      }

      return var2;
   }

   private ItemStack createCapacitySelectorItem() {
      ItemStack var1 = new ItemStack(Material.REDSTONE);
      ItemMeta var2 = var1.getItemMeta();
      if (var2 != null) {
         var2.displayName(TextUtil.text("<gold><bold>Energy Capacity Units</bold></gold>"));
         ArrayList var3 = new ArrayList();
         var3.add(TextUtil.text("<gray>Energy Charge: <yellow><bold>+" + this.getEffectiveCapacity() + " Units</bold></yellow></gray>"));
         var3.add(TextUtil.text("<dark_gray>------------------------</dark_gray>"));
         var3.add(TextUtil.text("<green>◀ Left-Click: <white>Next Preset</white></green>"));
         var3.add(TextUtil.text("<red>▶ Right-Click: <white>Previous Preset</white></red>"));
         var3.add(TextUtil.text("<aqua>⇧ Shift-Click: <white>Type Custom Amount in Chat</white></aqua>"));
         var2.lore(var3);
         var1.setItemMeta(var2);
      }

      return var1;
   }

   private ItemStack createQuantitySelectorItem() {
      ItemStack var1 = new ItemStack(Material.DISPENSER);
      ItemMeta var2 = var1.getItemMeta();
      if (var2 != null) {
         var2.displayName(TextUtil.text("<yellow><bold>Quantity to Forge</bold></yellow>"));
         ArrayList var3 = new ArrayList();
         var3.add(TextUtil.text("<gray>Give Count: <gold><bold>" + this.getQuantity() + "x</bold></gold></gray>"));
         var3.add(TextUtil.text("<dark_gray>------------------------</dark_gray>"));
         var3.add(TextUtil.text("<yellow>▶ Click to cycle quantity</yellow>"));
         var2.lore(var3);
         var1.setItemMeta(var2);
      }

      return var1;
   }

   private ItemStack createPreviewItem() {
      ItemStack var1 = this.itemFactory.createFuelCell(this.getSelectedMaterial(), this.getEffectiveCapacity());
      var1.setAmount(Math.max(1, Math.min(64, this.getQuantity())));
      return var1;
   }

   private ItemStack createForgeButton() {
      ItemStack var1 = new ItemStack(Material.ANVIL);
      ItemMeta var2 = var1.getItemMeta();
      if (var2 != null) {
         var2.displayName(TextUtil.text("<gradient:#00ff87:#60efff><bold>✦ FORGE & RECEIVE FUEL CELLS ✦</bold></gradient>"));
         ArrayList var3 = new ArrayList();
         var3.add(
            TextUtil.text("<gray>Forges <gold><bold>" + this.getQuantity() + "x " + this.getEffectiveCapacity() + " Unit</bold></gold> Energy Cells</gray>")
         );
         var3.add(TextUtil.text("<gray>and places them directly in your inventory.</gray>"));
         var3.add(TextUtil.text("<dark_gray>------------------------</dark_gray>"));
         var3.add(TextUtil.text("<green>▶ Click to forge fuel!</green>"));
         var2.lore(var3);
         var1.setItemMeta(var2);
      }

      return var1;
   }

   private ItemStack createBackButton() {
      ItemStack var1 = new ItemStack(Material.ARROW);
      ItemMeta var2 = var1.getItemMeta();
      if (var2 != null) {
         var2.displayName(TextUtil.text("<red><bold>◀ Return to Fuel Settings</bold></red>"));
         var1.setItemMeta(var2);
      }

      return var1;
   }

   public void handleClick(Player var1, int var2, ClickType var3) {
      if (var2 == 11) {
         if (var3.isRightClick()) {
            this.materialIndex = (this.materialIndex - 1 + PRESET_MATERIALS.length) % PRESET_MATERIALS.length;
         } else {
            this.materialIndex = (this.materialIndex + 1) % PRESET_MATERIALS.length;
         }

         var1.playSound(var1.getLocation(), Sound.UI_BUTTON_CLICK, 0.8F, 1.2F);
         this.refresh();
      } else if (var2 == 13) {
         if (var3.isShiftClick()) {
            Plugin var5 = this.plugin;
            if (this.plugin instanceof SitakoGenPawnersPlugin) {
               SitakoGenPawnersPlugin var4 = (SitakoGenPawnersPlugin)var5;
               ForgeSession var6 = var4.getForgeSessionManager().getOrCreateSession(var1);
               var6.setPromptState(ForgeSession.PromptState.CUSTOM_FUEL_UNITS);
               var6.setFuelCreatorMaterial(this.getSelectedMaterial());
               var1.closeInventory();
               var1.playSound(var1.getLocation(), Sound.BLOCK_NOTE_BLOCK_BELL, 0.8F, 1.2F);
               var1.sendMessage(TextUtil.text("<gradient:#ffd700:#ff5500><bold>✦ CUSTOM FUEL CAPACITY INPUT ✦</bold></gradient>"));
               var1.sendMessage(
                  TextUtil.text("<yellow>Enter the exact energy units in chat (e.g. <white><bold>750</bold></white>) or type '<red>cancel</red>':</yellow>")
               );
            }
         } else {
            this.customCapacity = -1;
            if (var3.isRightClick()) {
               this.capacityIndex = (this.capacityIndex - 1 + PRESET_CAPACITIES.length) % PRESET_CAPACITIES.length;
            } else {
               this.capacityIndex = (this.capacityIndex + 1) % PRESET_CAPACITIES.length;
            }

            var1.playSound(var1.getLocation(), Sound.UI_BUTTON_CLICK, 0.8F, 1.2F);
            this.refresh();
         }
      } else if (var2 == 15) {
         this.quantityIndex = (this.quantityIndex + 1) % PRESET_QUANTITIES.length;
         var1.playSound(var1.getLocation(), Sound.UI_BUTTON_CLICK, 0.8F, 1.2F);
         this.refresh();
      } else if (var2 == 31) {
         int var7 = this.getQuantity();
         ItemStack var8 = this.itemFactory.createFuelCell(this.getSelectedMaterial(), this.getEffectiveCapacity());
         var8.setAmount(var7);
         HashMap<Integer, ItemStack> var9 = var1.getInventory().addItem(new ItemStack[]{var8});
         if (!var9.isEmpty()) {
            var1.getWorld().dropItemNaturally(var1.getLocation(), var8);
         }

         var1.playSound(var1.getLocation(), Sound.BLOCK_ANVIL_USE, 1.0F, 1.2F);
         var1.sendMessage(
            TextUtil.text(
               "<green>✔ Forged and received <gold><bold>"
                  + var7
                  + "x</bold></gold> Energy Batteries (<yellow>+"
                  + this.getEffectiveCapacity()
                  + " Units</yellow>)!</green>"
            )
         );
      } else if (var2 == 36) {
         var1.openInventory(new FuelSettingsGUI(this.plugin).getInventory());
         var1.playSound(var1.getLocation(), Sound.UI_BUTTON_CLICK, 0.8F, 0.9F);
      }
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
