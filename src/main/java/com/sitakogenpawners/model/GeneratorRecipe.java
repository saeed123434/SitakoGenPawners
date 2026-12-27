package com.sitakogenpawners.model;

import com.sitakogenpawners.util.TextUtil;
import java.util.Base64;
import java.util.Locale;
import java.util.Objects;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

public class GeneratorRecipe {
   private final Material material;
   private final int amount;
   private final int intervalSeconds;
   private final double chancePercent;
   private final ItemStack itemTemplate;
   private final String customName;

   public GeneratorRecipe(Material var1, int var2, int var3, double var4) {
      this(var1, var2, var3, var4, null, null);
   }

   public GeneratorRecipe(Material var1, int var2, int var3, double var4, ItemStack var6) {
      this(var1, var2, var3, var4, var6, extractCustomName(var6));
   }

   public GeneratorRecipe(Material var1, int var2, int var3, double var4, ItemStack var6, String var7) {
      this.material = Objects.requireNonNull(var1, "Material cannot be null");
      this.amount = var2;
      this.intervalSeconds = var3;
      this.chancePercent = var4;
      this.itemTemplate = var6 != null ? var6.clone() : null;
      this.customName = var7;
   }

   public Material getMaterial() {
      return this.material;
   }

   public int getAmount() {
      return this.amount;
   }

   public int getIntervalSeconds() {
      return this.intervalSeconds;
   }

   public double getChancePercent() {
      return this.chancePercent;
   }

   public ItemStack getItemTemplate() {
      return this.itemTemplate != null ? this.itemTemplate.clone() : null;
   }

   public boolean hasCustomTemplate() {
      return this.itemTemplate != null;
   }

   public String getCustomName() {
      return this.customName;
   }

   public ItemStack createDropItemStack(int var1) {
      int var2 = Math.max(1, var1);
      if (this.itemTemplate != null) {
         ItemStack var3 = this.itemTemplate.clone();
         var3.setAmount(var2);
         return var3;
      } else {
         return new ItemStack(this.material, var2);
      }
   }

   public Component getDisplayNameComponent() {
      return this.itemTemplate != null && this.itemTemplate.hasItemMeta() && this.itemTemplate.getItemMeta().hasDisplayName()
         ? this.itemTemplate.getItemMeta().displayName()
         : TextUtil.text("<gold><bold>" + this.getFriendlyName() + "</bold></gold>");
   }

   public static GeneratorRecipe parse(String var0) throws IllegalArgumentException {
      if (var0 != null && !var0.isBlank()) {
         String[] var1 = var0.split(":", 5);
         if (var1.length < 4) {
            throw new IllegalArgumentException("Expected format: MATERIAL:AMOUNT:INTERVAL:CHANCE[:BASE64] (got: " + var0 + ")");
         } else {
            Material var2 = Material.matchMaterial(var1[0].trim().toUpperCase(Locale.ROOT));
            if (var2 != null && var2.isItem() && !var2.isAir()) {
               int var3;
               try {
                  var3 = Integer.parseInt(var1[1].trim());
                  if (var3 <= 0) {
                     throw new IllegalArgumentException("Amount must be greater than 0");
                  }
               } catch (NumberFormatException var12) {
                  throw new IllegalArgumentException("Invalid amount number: " + var1[1]);
               }

               int var4;
               try {
                  var4 = Integer.parseInt(var1[2].trim());
                  if (var4 <= 0) {
                     throw new IllegalArgumentException("Interval must be greater than 0 seconds");
                  }
               } catch (NumberFormatException var10) {
                  throw new IllegalArgumentException("Invalid interval number: " + var1[2]);
               }

               double var5;
               try {
                  var5 = Double.parseDouble(var1[3].trim());
                  if (var5 <= 0.0 || var5 > 100.0) {
                     throw new IllegalArgumentException("Chance percentage must be between 0 and 100");
                  }
               } catch (NumberFormatException var11) {
                  throw new IllegalArgumentException("Invalid chance percentage: " + var1[3]);
               }

               ItemStack var7 = null;
               if (var1.length == 5 && !var1[4].isBlank()) {
                  try {
                     byte[] var8 = Base64.getDecoder().decode(var1[4].trim());
                     var7 = ItemStack.deserializeBytes(var8);
                  } catch (Exception var9) {
                  }
               }

               return new GeneratorRecipe(var2, var3, var4, var5, var7);
            } else {
               throw new IllegalArgumentException("Unknown or invalid item material: " + var1[0]);
            }
         }
      } else {
         throw new IllegalArgumentException("Recipe argument cannot be empty");
      }
   }

   public String serialize() {
      String var1 = this.material.name() + ":" + this.amount + ":" + this.intervalSeconds + ":" + this.chancePercent;
      if (this.itemTemplate != null) {
         try {
            byte[] var2 = this.itemTemplate.serializeAsBytes();
            String var3 = Base64.getEncoder().encodeToString(var2);
            return var1 + ":" + var3;
         } catch (Exception var4) {
         }
      }

      return var1;
   }

   public String getFriendlyName() {
      if (this.customName != null && !this.customName.isBlank()) {
         return this.customName;
      } else if (this.itemTemplate != null && this.itemTemplate.hasItemMeta() && this.itemTemplate.getItemMeta().hasDisplayName()) {
         return PlainTextComponentSerializer.plainText().serialize(this.itemTemplate.getItemMeta().displayName());
      } else {
         String[] var1 = this.material.name().toLowerCase(Locale.ROOT).split("_");
         StringBuilder var2 = new StringBuilder();

         for (String var3 : var1) {
            if (!var3.isEmpty()) {
               var2.append(Character.toUpperCase(var3.charAt(0))).append(var3.substring(1)).append(" ");
            }
         }

         return var2.toString().trim();
      }
   }

   private static String extractCustomName(ItemStack var0) {
      return var0 != null && var0.hasItemMeta() && var0.getItemMeta().hasDisplayName()
         ? PlainTextComponentSerializer.plainText().serialize(var0.getItemMeta().displayName())
         : null;
   }

   @Override
   public boolean equals(Object var1) {
      if (this == var1) {
         return true;
      } else {
         return var1 instanceof GeneratorRecipe var2
            ? this.amount == var2.amount
               && this.intervalSeconds == var2.intervalSeconds
               && Double.compare(var2.chancePercent, this.chancePercent) == 0
               && this.material == var2.material
               && Objects.equals(this.customName, var2.customName)
            : false;
      }
   }

   @Override
   public int hashCode() {
      return Objects.hash(this.material, this.amount, this.intervalSeconds, this.chancePercent, this.customName);
   }
}
