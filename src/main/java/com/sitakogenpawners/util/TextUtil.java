package com.sitakogenpawners.util;

import java.util.Locale;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.format.TextDecoration.State;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Material;
import org.bukkit.entity.EntityType;
import org.bukkit.inventory.ItemStack;

public final class TextUtil {
   private static final MiniMessage MINI_MESSAGE = MiniMessage.miniMessage();

   private TextUtil() {
   }

   public static Component text(String var0) {
      return (Component)(var0 == null ? Component.empty() : MINI_MESSAGE.deserialize("<!italic>" + var0).decoration(TextDecoration.ITALIC, State.FALSE));
   }

   public static String getFriendlyMobName(EntityType var0) {
      if (var0 == null) {
         return "Unknown";
      } else {
         String var1 = var0.name().toLowerCase(Locale.ROOT);
         String[] var2 = var1.split("_");
         StringBuilder var3 = new StringBuilder();

         for (String var4 : var2) {
            if (!var4.isEmpty()) {
               var3.append(Character.toUpperCase(var4.charAt(0))).append(var4.substring(1)).append(" ");
            }
         }

         return var3.toString().trim();
      }
   }

   public static String getFriendlyMaterialName(Material var0) {
      if (var0 == null) {
         return "Air";
      } else {
         String var1 = var0.name().toLowerCase(Locale.ROOT);
         String[] var2 = var1.split("_");
         StringBuilder var3 = new StringBuilder();

         for (String var4 : var2) {
            if (!var4.isEmpty()) {
               var3.append(Character.toUpperCase(var4.charAt(0))).append(var4.substring(1)).append(" ");
            }
         }

         return var3.toString().trim();
      }
   }

   public static String getItemDisplayName(ItemStack var0) {
      if (var0 == null) {
         return "None";
      } else {
         return var0.hasItemMeta() && var0.getItemMeta().hasDisplayName()
            ? PlainTextComponentSerializer.plainText().serialize(var0.getItemMeta().displayName())
            : getFriendlyMaterialName(var0.getType());
      }
   }
}
