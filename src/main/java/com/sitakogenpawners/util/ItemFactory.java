package com.sitakogenpawners.util;

import com.sitakogenpawners.model.ActiveChest;
import com.sitakogenpawners.model.GeneratorRecipe;
import com.sitakogenpawners.model.SpawnerDrop;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.EntityType;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public class ItemFactory {
   private final PDCUtil pdcUtil;

   public ItemFactory(PDCUtil var1) {
      this.pdcUtil = var1;
   }

   public ItemStack createBeacon(int var1, List<GeneratorRecipe> var2) {
      return this.createBeacon(var1, var2, Collections.emptyMap(), false, 0L, 0, 1000);
   }

   public ItemStack createBeacon(int var1, List<GeneratorRecipe> var2, Map<Material, Integer> var3) {
      return this.createBeacon(var1, var2, var3, false, 0L, 0, 1000);
   }

   public ItemStack createBeacon(int var1, List<GeneratorRecipe> var2, boolean var3, long var4) {
      return this.createBeacon(var1, var2, Collections.emptyMap(), var3, var4, 0, 1000);
   }

   public ItemStack createBeacon(int var1, List<GeneratorRecipe> var2, Map<Material, Integer> var3, boolean var4, long var5) {
      return this.createBeacon(var1, var2, var3, var4, var5, 0, 1000);
   }

   public ItemStack createBeacon(int var1, List<GeneratorRecipe> var2, boolean var3, long var4, int var6, int var7) {
      return this.createBeacon(var1, var2, Collections.emptyMap(), var3, var4, var6, var7, 1);
   }

   public ItemStack createBeacon(int var1, List<GeneratorRecipe> var2, Map<Material, Integer> var3, boolean var4, long var5, int var7, int var8) {
      return this.createBeacon(var1, var2, var3, var4, var5, var7, var8, 1);
   }

   public ItemStack createBeacon(int var1, List<GeneratorRecipe> var2, boolean var3, long var4, int var6, int var7, int var8) {
      return this.createBeacon(var1, var2, Collections.emptyMap(), var3, var4, var6, var7, var8);
   }

   public ItemStack createBeacon(int var1, List<GeneratorRecipe> var2, Map<Material, Integer> var3, boolean var4, long var5, int var7, int var8, int var9) {
      ItemStack var10 = new ItemStack(Material.BEACON);
      ItemMeta var11 = var10.getItemMeta();
      if (var11 == null) {
         return var10;
      } else {
         var11.displayName(TextUtil.text("<gradient:#00f2fe:#4facfe><bold>⚡ Generator ⚡</bold></gradient>"));
         ArrayList var12 = new ArrayList();
         var12.add(TextUtil.text("<gray>Max Capacity: <gold><bold>" + var1 + "</bold></gold> items</gray>"));
         if (var4) {
            String var13 = var5 > 0L ? " (" + formatRemainingTime(var5) + ")" : " (Permanent)";
            var12.add(TextUtil.text("<gradient:#00ff87:#60efff><bold>⚡ Auto-Sell: UNLOCKED" + var13 + "</bold></gradient>"));
         }

         if (var7 > 0 || var8 != 1000 || var9 > 1) {
            String var16 = var9 > 1 ? " (Burn: " + var9 + "/drop)" : "";
            var12.add(
               TextUtil.text(
                  "<gray>Energy Reserve: <yellow><bold>" + var7 + "</bold></yellow><gray>/</gray><gold>" + var8 + "</gold> units" + var16 + "</gray>"
               )
            );
         }

         var12.add(TextUtil.text("<dark_gray>------------------------</dark_gray>"));
         var12.add(TextUtil.text("<yellow><bold>Generating (" + var2.size() + " types):</bold></yellow>"));

         for (GeneratorRecipe var17 : var2) {
            String var15 = var17.getChancePercent() == (double)((int)var17.getChancePercent())
               ? String.valueOf((int)var17.getChancePercent())
               : String.valueOf(var17.getChancePercent());
            var12.add(
               TextUtil.text(
                  " <gray>• <white>"
                     + var17.getAmount()
                     + "x "
                     + var17.getFriendlyName()
                     + "</white> every <gold>"
                     + var17.getIntervalSeconds()
                     + "s</gold> <dark_gray>(</dark_gray><aqua>"
                     + var15
                     + "%</aqua><dark_gray>)</dark_gray></gray>"
               )
            );
         }

         if (var3 != null && !var3.isEmpty()) {
            var12.add(TextUtil.text("<dark_gray>------------------------</dark_gray>"));
            int var18 = var3.values().stream().mapToInt(Integer::intValue).sum();
            var12.add(TextUtil.text("<yellow><bold>Stored Contents (" + var18 + "):</bold></yellow>"));

            for (Entry var19 : var3.entrySet()) {
               var12.add(TextUtil.text(" <gray>• <white>" + var19.getValue() + "x " + this.friendlyName((Material)var19.getKey()) + "</white></gray>"));
            }
         }

         var12.add(TextUtil.text("<dark_gray>------------------------</dark_gray>"));
         var12.add(TextUtil.text("<green>Place this generator to begin generating!</green>"));
         var12.add(TextUtil.text("<yellow>Right-click when placed to open collection GUI.</yellow>"));
         var11.lore(var12);
         var10.setItemMeta(var11);
         this.pdcUtil.applyToItem(var10, var1, var2, var3);
         if (var4) {
            this.pdcUtil.applyAutoSellToItem(var10, true, var5);
         }

         if (var7 > 0 || var8 != 1000 || var9 > 1) {
            this.pdcUtil.applyFuelToItem(var10, var7, var8, var9);
         }

         return var10;
      }
   }

   public void updateFuelCell(ItemStack var1, int var2) {
      if (var1 != null) {
         ItemMeta var3 = var1.getItemMeta();
         if (var3 != null) {
            var3.displayName(TextUtil.text("<gradient:#ffd700:#ff5500><bold>⚡ Energy Battery (" + var2 + " Units) ⚡</bold></gradient>"));
            ArrayList var4 = new ArrayList();
            var4.add(TextUtil.text("<gray>Type: <gold><bold>Generator Fuel Battery</bold></gold></gray>"));
            var4.add(TextUtil.text("<gray>Energy Value: <yellow><bold>+" + var2 + " Energy Units</bold></yellow></gray>"));
            var4.add(TextUtil.text("<dark_gray>------------------------</dark_gray>"));
            var4.add(TextUtil.text("<yellow>▶ Right-click a placed Generator</yellow>"));
            var4.add(TextUtil.text("<gray>or insert into its GUI Fuel Port to recharge!</gray>"));
            var4.add(TextUtil.text("<dark_gray>------------------------</dark_gray>"));
            var4.add(TextUtil.text("<green>✔ Consumable Energy Cell</green>"));
            var3.lore(var4);
            var1.setItemMeta(var3);
            this.pdcUtil.applyFuelData(var1, var2);
         }
      }
   }

   public ItemStack createFuelCell(Material var1, int var2) {
      Material var3 = var1 != null && var1.isItem() && var1 != Material.AIR ? var1 : Material.BLAZE_ROD;
      ItemStack var4 = new ItemStack(var3);
      this.updateFuelCell(var4, var2);
      return var4;
   }

   public ItemStack createCustomChest(String var1, int var2, int var3, boolean var4) {
      return this.createCustomChest(var1, var2, var3, var4 ? ActiveChest.ChestAutoSellMode.UNLOCKED : ActiveChest.ChestAutoSellMode.NONE);
   }

   public ItemStack createCustomChest(String var1, int var2, int var3, ActiveChest.ChestAutoSellMode var4) {
      return this.createCustomChest(var1, var2, var3, var4, 0.0);
   }

   public ItemStack createCustomChest(String var1, int var2, int var3, ActiveChest.ChestAutoSellMode var4, double var5) {
      ItemStack var7 = new ItemStack(Material.CHEST);
      ItemMeta var8 = var7.getItemMeta();
      if (var8 == null) {
         return var7;
      } else {
         String var9 = var1 != null && !var1.isBlank() ? var1 : "<gradient:#00f2fe:#4facfe><bold>⚡ Beacon Storage Chest ⚡</bold></gradient>";
         var8.displayName(TextUtil.text(var9));
         ArrayList<net.kyori.adventure.text.Component> var10 = new ArrayList<>();
         var10.add(TextUtil.text("<dark_gray>Custom Vacuum Storage Chest</dark_gray>"));
         var10.add(TextUtil.text("<dark_gray>------------------------</dark_gray>"));
         var10.add(TextUtil.text("<gray>Max Virtual Storage: <gold><bold>" + var2 + "</bold></gold> items</gray>"));
         var10.add(TextUtil.text("<gray>Max Connected Beacons: <aqua><bold>" + var3 + "</bold></aqua> beacons</gray>"));
         if (var4 == null) {
            var4 = ActiveChest.ChestAutoSellMode.NONE;
         }
         var10.add(TextUtil.text("<gray>Built-in Auto-Sell: " + switch (var4) {
            case BUYABLE -> {
               String var12 = var5 > 0.0 ? " ($" + String.format(Locale.ROOT, "%,.2f", var5) + ")" : "";
               yield "<gold><bold>Buyable in Chest GUI" + var12 + "</bold></gold>";
            }
            case REDEEMABLE -> "<aqua><bold>Redeemable via Voucher</bold></aqua>";
            case BOTH -> {
               String var11 = var5 > 0.0 ? " ($" + String.format(Locale.ROOT, "%,.2f", var5) + ")" : "";
               yield "<gradient:#00ff87:#60efff><bold>Buyable" + var11 + " or Voucher</bold></gradient>";
            }
            case UNLOCKED -> "<green><bold>Pre-Unlocked & Active</bold></green>";
            default -> "<red><bold>Disabled (Storage Only)</bold></red>";
         } + "</gray>"));
         var10.add(TextUtil.text("<dark_gray>------------------------</dark_gray>"));
         var10.add(TextUtil.text("<yellow>Place to spawn high-capacity vacuum chest.</yellow>"));
         var10.add(TextUtil.text("<green>Link beacons to pipe all generated loot here!</green>"));
         var8.lore(var10);
         var7.setItemMeta(var8);
         this.pdcUtil.applyChestToItem(var7, var1, var2, var3, var4, var5);
         return var7;
      }
   }

   public ItemStack createChestLinkerTool() {
      ItemStack var1 = new ItemStack(Material.RECOVERY_COMPASS);
      ItemMeta var2 = var1.getItemMeta();
      if (var2 == null) {
         return var1;
      } else {
         var2.displayName(TextUtil.text("<gradient:#00f2fe:#4facfe><bold>⚡ Beacon Chest Linker ⚡</bold></gradient>"));
         List var3 = List.of(
            TextUtil.text("<gray>Use to connect Beacon Generators to Custom Chests.</gray>"),
            TextUtil.text("<dark_gray>------------------------</dark_gray>"),
            TextUtil.text("<yellow>1. Shift + Right-Click</yellow> <gray>a placed Custom Chest to select it.</gray>"),
            TextUtil.text("<yellow>2. Right-Click</yellow> <gray>any of your placed Beacons to link them!</gray>"),
            TextUtil.text("<dark_gray>------------------------</dark_gray>"),
            TextUtil.text("<aqua>Pipes all generated items directly into the chest!</aqua>")
         );
         var2.lore(var3);
         var1.setItemMeta(var2);
         this.pdcUtil.markAsLinkerTool(var1);
         return var1;
      }
   }

   public ItemStack createAutoSellVoucher() {
      return this.createCustomVoucher("SINGLE", 0L);
   }

   public ItemStack createChestVoucher(long var1) {
      ItemStack var3 = new ItemStack(Material.NETHER_STAR);
      ItemMeta var4 = var3.getItemMeta();
      if (var4 == null) {
         return var3;
      } else {
         boolean var5 = var1 <= 0L;
         String var6 = var5 ? "Permanent" : formatDuration(var1);
         var4.displayName(TextUtil.text("<gradient:#00f2fe:#4facfe><bold>⚡ Vacuum Chest Auto-Sell Voucher (" + var6 + ") ⚡</bold></gradient>"));
         ArrayList var7 = new ArrayList();
         var7.add(TextUtil.text("<gray>Type: <gold><bold>Vacuum Chest Upgrade Voucher</bold></gold></gray>"));
         var7.add(TextUtil.text("<gray>Target: <aqua><bold>Single Vacuum Storage Chest</bold></aqua></gray>"));
         var7.add(
            TextUtil.text("<gray>Duration: " + (var5 ? "<green><bold>Permanent</bold></green>" : "<yellow><bold>" + var6 + "</bold></yellow>") + "</gray>")
         );
         var7.add(TextUtil.text("<dark_gray>------------------------</dark_gray>"));
         var7.add(TextUtil.text("<yellow>Right-click a placed Vacuum Chest (or inside its GUI)</yellow>"));
         var7.add(TextUtil.text("<gray>to unlock Auto-Sell for that specific chest!</gray>"));
         var7.add(TextUtil.text("<dark_gray>------------------------</dark_gray>"));
         var7.add(TextUtil.text("<green>✔ Consumable Chest Upgrade Voucher</green>"));
         var4.lore(var7);
         var4.addEnchant(Enchantment.DURABILITY, 1, true);
         var4.addItemFlags(new ItemFlag[]{ItemFlag.HIDE_ENCHANTS});
         var3.setItemMeta(var4);
         this.pdcUtil.applyVoucherData(var3, "CHEST", var1, "CHEST");
         return var3;
      }
   }

   public ItemStack createCustomVoucher(String var1, long var2) {
      ItemStack var4 = new ItemStack(Material.NETHER_STAR);
      ItemMeta var5 = var4.getItemMeta();
      if (var5 == null) {
         return var4;
      } else {
         boolean var6 = "GLOBAL".equalsIgnoreCase(var1);
         boolean var7 = var2 <= 0L;
         String var8 = var7 ? "Permanent" : formatDuration(var2);
         if (var6) {
            var5.displayName(TextUtil.text("<gradient:#ffd700:#ffaa00><bold>⚡ Auto-Sell Voucher (All Generators • " + var8 + ") ⚡</bold></gradient>"));
         } else {
            var5.displayName(TextUtil.text("<gradient:#00ff87:#60efff><bold>⚡ Auto-Sell Voucher (Single Generator • " + var8 + ") ⚡</bold></gradient>"));
         }

         ArrayList var9 = new ArrayList();
         var9.add(TextUtil.text("<gray>Type: <gold><bold>Auto-Sell Voucher</bold></gold></gray>"));
         var9.add(
            TextUtil.text(
               "<gray>Scope: "
                  + (var6 ? "<gold><bold>All Player Generators (Account Perk)</bold></gold>" : "<aqua><bold>Single Target Generator</bold></aqua>")
                  + "</gray>"
            )
         );
         var9.add(
            TextUtil.text("<gray>Duration: " + (var7 ? "<green><bold>Permanent</bold></green>" : "<yellow><bold>" + var8 + "</bold></yellow>") + "</gray>")
         );
         var9.add(TextUtil.text("<dark_gray>------------------------</dark_gray>"));
         if (var6) {
            var9.add(TextUtil.text("<yellow>Right-click in air to activate account-wide perk!</yellow>"));
            var9.add(TextUtil.text("<gray>Instantly unlocks Auto-Sell on ALL your generators.</gray>"));
         } else {
            var9.add(TextUtil.text("<yellow>Right-click a placed Generator (or inside its GUI)</yellow>"));
            var9.add(TextUtil.text("<gray>to unlock Auto-Sell for that specific generator!</gray>"));
         }

         var9.add(TextUtil.text("<dark_gray>------------------------</dark_gray>"));
         var9.add(TextUtil.text("<green>✔ Consumable Upgrade Voucher</green>"));
         var5.lore(var9);
         var4.setItemMeta(var5);
         this.pdcUtil.applyVoucherData(var4, var6 ? "GLOBAL" : "SINGLE", var2, var6 ? "GLOBAL" : "GENERATOR");
         return var4;
      }
   }

   public static String formatDuration(long var0) {
      long var2 = Math.max(0L, var0 / 1000L);
      if (var2 < 60L) {
         return var2 + "s";
      } else {
         long var4 = var2 / 60L;
         long var6 = var2 % 60L;
         if (var4 < 60L) {
            return var6 > 0L ? var4 + "m " + var6 + "s" : var4 + "m";
         } else {
            long var8 = var4 / 60L;
            long var10 = var4 % 60L;
            if (var8 < 24L) {
               return var10 > 0L ? var8 + "h " + var10 + "m" : var8 + "h";
            } else {
               long var12 = var8 / 24L;
               long var14 = var8 % 24L;
               return var14 > 0L ? var12 + "d " + var14 + "h" : var12 + "d";
            }
         }
      }
   }

   public static String formatRemainingTime(long var0) {
      long var2 = Math.max(0L, var0 - System.currentTimeMillis());
      return formatDuration(var2);
   }

   public ItemStack createSpawner(EntityType var1, int var2, int var3, int var4, List<?> var5) {
      return this.createSpawner(var1, var2, var3, var4, 20.0, var5);
   }

   public ItemStack createSpawner(EntityType var1, int var2, int var3, int var4, double var5, List<?> var7) {
      ItemStack var8 = new ItemStack(Material.SPAWNER);
      ItemMeta var9 = var8.getItemMeta();
      if (var9 == null) {
         return var8;
      } else {
         ArrayList<SpawnerDrop> var10 = new ArrayList<>();
         if (var7 != null) {
            for (Object var11 : var7) {
               if (var11 instanceof SpawnerDrop var13) {
                  var10.add(var13);
               } else if (var11 instanceof ItemStack) {
                  ItemStack var14 = (ItemStack)var11;
                  if (!var14.getType().isAir()) {
                     var10.add(new SpawnerDrop(var14, 100.0));
                  }
               }
            }
         }

         String var18 = TextUtil.getFriendlyMobName(var1);
         var9.displayName(TextUtil.text("<gradient:#ff416c:#ff4b2b><bold>☠ " + var18 + " Spawner ☠</bold></gradient>"));
         ArrayList var19 = new ArrayList();
         var19.add(
            TextUtil.text(
               "<gray>Spawns: <gold><bold>"
                  + var3
                  + "x "
                  + var18
                  + "</bold></gold> <dark_gray>•</dark_gray> <gray>Every <yellow><bold>"
                  + var2
                  + "s</bold></yellow></gray>"
            )
         );
         String var20 = var5 == (double)((long)var5) ? String.format(Locale.US, "%.0f", var5) : String.format(Locale.US, "%.1f", var5);
         var19.add(TextUtil.text("<gray>Mob Health: <red><bold>❤ " + var20 + " HP</bold></red></gray>"));
         var19.add(TextUtil.text("<gray>Spawner Stack: <gradient:#ff416c:#ff4b2b><bold>x" + var4 + "</bold></gradient></gray>"));
         var19.add(TextUtil.text("<dark_gray>------------------------</dark_gray>"));
         if (!var10.isEmpty()) {
            var19.add(TextUtil.text("<gradient:#f857a6:#ff5858><bold>Configured Drops:</bold></gradient>"));
            int var21 = 0;

            for (SpawnerDrop var15 : var10) {
               if (var21 >= 4) {
                  var19.add(TextUtil.text(" <dark_gray>•</dark_gray> <gray><i>+" + (var10.size() - var21) + " more items...</i></gray>"));
                  break;
               }

               String var17 = var15.getChancePercent() == (double)((long)var15.getChancePercent())
                  ? String.format(Locale.US, "%.0f%%", var15.getChancePercent())
                  : String.format(Locale.US, "%.1f%%", var15.getChancePercent());
               var19.add(
                  TextUtil.text(
                     " <dark_gray>•</dark_gray> <white>" + var15.getAmount() + "x " + var15.getDisplayName() + "</white> <yellow>(" + var17 + ")</yellow>"
                  )
               );
               var21++;
            }

            var19.add(TextUtil.text("<dark_gray>------------------------</dark_gray>"));
         }

         var19.add(TextUtil.text("<gold>✦ Zero Autonomous AI</gold> <dark_gray>(Pushes only)</dark_gray>"));
         var19.add(TextUtil.text("<gold>✦ Auto-merges nearby up to</gold> <yellow><bold>100x</bold></yellow>"));
         var19.add(TextUtil.text("<gold>✦ Despawns after</gold> <red><bold>120s</bold></red>"));
         var19.add(TextUtil.text("<dark_gray>------------------------</dark_gray>"));
         var19.add(TextUtil.text("<gray><i>Place against identical spawners to stack!</i></gray>"));
         var9.lore(var19);
         var8.setItemMeta(var9);
         this.pdcUtil.applySpawnerToItem(var8, var1, var2, var3, var4, var5, var10);
         return var8;
      }
   }

   private String friendlyName(Material var1) {
      return TextUtil.getFriendlyMaterialName(var1);
   }
}
