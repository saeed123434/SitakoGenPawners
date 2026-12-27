package com.sitakogenpawners.model;

import com.sitakogenpawners.util.TextUtil;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Locale;
import java.util.Objects;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public class SpawnerDrop {
   private final ItemStack item;
   private double chancePercent;

   public SpawnerDrop(ItemStack var1, double var2) {
      this.item = Objects.requireNonNull(var1, "item cannot be null").clone();
      this.chancePercent = Math.max(0.1, Math.min(100.0, var2));
   }

   public SpawnerDrop(ItemStack var1) {
      this(var1, 100.0);
   }

   public ItemStack getItem() {
      return this.item.clone();
   }

   public double getChancePercent() {
      return this.chancePercent;
   }

   public void setChancePercent(double var1) {
      this.chancePercent = Math.max(0.1, Math.min(100.0, (double)Math.round(var1 * 10.0) / 10.0));
   }

   public int getAmount() {
      return this.item.getAmount();
   }

   public void setAmount(int var1) {
      this.item.setAmount(Math.max(1, Math.min(64, var1)));
   }

   public ItemStack createDisplayItem() {
      ItemStack var1 = this.item.clone();
      ItemMeta var2 = var1.getItemMeta();
      if (var2 != null) {
         ArrayList var3 = var2.hasLore() ? new ArrayList(var2.lore()) : new ArrayList();
         var3.add(TextUtil.text("<dark_gray>------------------------</dark_gray>"));
         String var4 = this.chancePercent == (double)((long)this.chancePercent)
            ? String.format(Locale.US, "%.0f%%", this.chancePercent)
            : String.format(Locale.US, "%.1f%%", this.chancePercent);
         var3.add(TextUtil.text("<gradient:#f857a6:#ff5858><bold>⚡ DROP CHANCE: " + var4 + " ⚡</bold></gradient>"));
         var3.add(TextUtil.text("<gray>Drop Count: <yellow><bold>" + this.item.getAmount() + "x</bold></yellow> per mob death</gray>"));
         var3.add(TextUtil.text("<dark_gray>------------------------</dark_gray>"));
         var3.add(
            TextUtil.text(
               "<yellow>Left-Click:</yellow> <white>+10% Chance</white> <dark_gray>|</dark_gray> <yellow>Right-Click:</yellow> <white>-10% Chance</white>"
            )
         );
         var3.add(
            TextUtil.text(
               "<yellow>Shift-Left:</yellow> <white>+1% Chance</white> <dark_gray>|</dark_gray> <yellow>Shift-Right:</yellow> <white>-1% Chance</white>"
            )
         );
         var3.add(TextUtil.text("<gold>Middle-Click:</gold> <white>+1 Amount (Cycle 1-64)</white>"));
         var3.add(TextUtil.text("<red>Press Q (Drop):</red> <white>Remove drop from list</white>"));
         var2.lore(var3);
         var1.setItemMeta(var2);
      }

      return var1;
   }

   public String getDisplayName() {
      return TextUtil.getItemDisplayName(this.item);
   }

   public String serialize() {
      try {
         byte[] var1 = this.item.serializeAsBytes();
         String var2 = Base64.getEncoder().encodeToString(var1);
         return var2 + ":" + this.chancePercent;
      } catch (Exception var3) {
         return null;
      }
   }

   public static SpawnerDrop deserialize(String var0) {
      if (var0 != null && !var0.isBlank()) {
         String[] var1 = var0.split(":", 2);

         try {
            byte[] var2 = Base64.getDecoder().decode(var1[0].trim());
            ItemStack var3 = ItemStack.deserializeBytes(var2);
            if (var3 == null) {
               return null;
            } else {
               double var4 = 100.0;
               if (var1.length > 1) {
                  try {
                     var4 = Double.parseDouble(var1[1].trim());
                  } catch (NumberFormatException var6) {
                  }
               }

               return new SpawnerDrop(var3, var4);
            }
         } catch (Exception var7) {
            return null;
         }
      } else {
         return null;
      }
   }

   public SpawnerDrop clone() {
      return new SpawnerDrop(this.item.clone(), this.chancePercent);
   }
}
