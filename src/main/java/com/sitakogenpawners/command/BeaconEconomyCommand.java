package com.sitakogenpawners.command;

import com.sitakogenpawners.gui.BeaconEconomyGUI;
import com.sitakogenpawners.integration.VaultHook;
import com.sitakogenpawners.manager.ForgeSessionManager;
import com.sitakogenpawners.manager.PriceManager;
import com.sitakogenpawners.util.TextUtil;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.util.StringUtil;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class BeaconEconomyCommand extends Command implements CommandExecutor, TabCompleter {
   private final Plugin plugin;
   private final PriceManager priceManager;
   private final VaultHook vaultHook;
   private final ForgeSessionManager sessionManager;

   public BeaconEconomyCommand(Plugin var1, PriceManager var2, VaultHook var3, ForgeSessionManager var4) {
      super("geneconomy");
      this.setDescription("Manages Generator item sell prices and Vault economy integration (OP-Only)");
      this.setUsage("/geneconomy [gui|info|get|set|reload|reset] [args]");
      this.setAliases(List.of("ge", "geconomy", "economy", "beaconeconomy", "be"));
      this.plugin = var1;
      this.priceManager = var2;
      this.vaultHook = var3;
      this.sessionManager = var4;
   }

   public BeaconEconomyCommand(PriceManager var1, VaultHook var2) {
      this(null, var1, var2, null);
   }

   public boolean onCommand(@NotNull CommandSender var1, @NotNull Command var2, @NotNull String var3, @NotNull String[] var4) {
      return this.execute(var1, var3, var4);
   }

   @Nullable
   public List<String> onTabComplete(@NotNull CommandSender var1, @NotNull Command var2, @NotNull String var3, @NotNull String[] var4) {
      return this.tabComplete(var1, var3, var4);
   }

   public boolean execute(@NotNull CommandSender var1, @NotNull String var2, @NotNull String[] var3) {
      if (!var1.isOp()
         && !(var1.hasPermission("sitakogenpawners.admin") || var1.hasPermission("genpawners.admin"))
         && !var1.hasPermission("beacongenerators.admin")
         && !var1.hasPermission("zenithgenerators.admin")) {
         var1.sendMessage(TextUtil.text("<red>✖ You do not have permission to use this command!</red>"));
         return true;
      } else if (var3.length != 0 && !var3[0].equalsIgnoreCase("gui")) {
         if (!var3[0].equalsIgnoreCase("info") && !var3[0].equalsIgnoreCase("status")) {
            String var13 = var3[0].toLowerCase(Locale.ROOT);
            if (var13.equals("reload")) {
               this.priceManager.load();
               var1.sendMessage(TextUtil.text("<green>✔ Successfully reloaded <gold>prices.yml</gold> from disk!</green>"));
               return true;
            } else if (var13.equals("reset")) {
               this.priceManager.load();
               this.priceManager.save();
               var1.sendMessage(TextUtil.text("<green>✔ Reset item sell prices to default configuration!</green>"));
               return true;
            } else if (var13.equals("get")) {
               if (var3.length < 2) {
                  var1.sendMessage(TextUtil.text("<red>Usage: /beaconeconomy get <material|custom_name></red>"));
                  return true;
               } else {
                  String var14 = String.join(" ", Arrays.copyOfRange(var3, 1, var3.length)).trim();
                  if (var14.startsWith("\"") && var14.endsWith("\"") && var14.length() >= 2) {
                     var14 = var14.substring(1, var14.length() - 1).trim();
                  }

                  PriceManager.CustomPriceEntry var15 = this.priceManager.getCustomItem(var14);
                  if (var15 != null) {
                     double var16 = var15.getPrice();
                     String var18 = this.vaultHook != null && this.vaultHook.hasEconomy()
                        ? this.vaultHook.format(var16)
                        : String.format(Locale.ROOT, "$%.2f", var16);
                     var1.sendMessage(
                        TextUtil.text(
                           "<green>• Price for Custom Item <gold><bold>"
                              + var15.getName()
                              + "</bold></gold> (<gray>"
                              + var15.getMaterial().name()
                              + "</gray>): <yellow><bold>"
                              + var18
                              + "</bold></yellow> each</green>"
                        )
                     );
                     return true;
                  } else {
                     Material var7 = Material.matchMaterial(var3[1].toUpperCase(Locale.ROOT));
                     if (var7 != null && var7.isItem()) {
                        double var17 = this.priceManager.getPrice(var7);
                        String var20 = this.vaultHook != null && this.vaultHook.hasEconomy()
                           ? this.vaultHook.format(var17)
                           : String.format(Locale.ROOT, "$%.2f", var17);
                        var1.sendMessage(
                           TextUtil.text(
                              "<green>• Price for <gold><bold>" + var7.name() + "</bold></gold>: <yellow><bold>" + var20 + "</bold></yellow> each</green>"
                           )
                        );
                        return true;
                     } else {
                        var1.sendMessage(TextUtil.text("<red>Unknown item material or custom item '<yellow>" + var14 + "</yellow>'.</red>"));
                        return true;
                     }
                  }
               }
            } else if (!var13.equals("set")) {
               var1.sendMessage(TextUtil.text("<yellow>Unknown subcommand. Available: <white>info, get, set, reload, reset</white></yellow>"));
               return true;
            } else if (var3.length < 3) {
               var1.sendMessage(TextUtil.text("<red>Usage: /beaconeconomy set <material|custom_name> <price></red>"));
               return true;
            } else {
               String var5 = var3[var3.length - 1];

               double var6;
               try {
                  var6 = Double.parseDouble(var5);
                  if (var6 < 0.0) {
                     var1.sendMessage(TextUtil.text("<red>Price cannot be negative!</red>"));
                     return true;
                  }
               } catch (NumberFormatException var12) {
                  var1.sendMessage(TextUtil.text("<red>Invalid price number '<yellow>" + var5 + "</yellow>'.</red>"));
                  return true;
               }

               String var8 = String.join(" ", Arrays.copyOfRange(var3, 1, var3.length - 1)).trim();
               if (var8.startsWith("\"") && var8.endsWith("\"") && var8.length() >= 2) {
                  var8 = var8.substring(1, var8.length() - 1).trim();
               }

               PriceManager.CustomPriceEntry var9 = this.priceManager.getCustomItem(var8);
               if (var9 != null) {
                  this.priceManager.setCustomPrice(var8, var6);
                  String var19 = this.vaultHook != null && this.vaultHook.hasEconomy()
                     ? this.vaultHook.format(var6)
                     : String.format(Locale.ROOT, "$%.2f", var6);
                  var1.sendMessage(
                     TextUtil.text(
                        "<green>✔ Set sell price for Custom Item <gold><bold>"
                           + var9.getName()
                           + "</bold></gold> to <yellow><bold>"
                           + var19
                           + "</bold></yellow> each!</green>"
                     )
                  );
                  return true;
               } else {
                  Material var10 = Material.matchMaterial(var8.toUpperCase(Locale.ROOT));
                  if (var10 != null && var10.isItem()) {
                     this.priceManager.setPrice(var10, var6);
                     String var11 = this.vaultHook != null && this.vaultHook.hasEconomy()
                        ? this.vaultHook.format(var6)
                        : String.format(Locale.ROOT, "$%.2f", var6);
                     var1.sendMessage(
                        TextUtil.text(
                           "<green>✔ Set sell price for <gold><bold>"
                              + var10.name()
                              + "</bold></gold> to <yellow><bold>"
                              + var11
                              + "</bold></yellow> each!</green>"
                        )
                     );
                     return true;
                  } else {
                     var1.sendMessage(TextUtil.text("<red>Unknown item material or custom item '<yellow>" + var8 + "</yellow>'.</red>"));
                     return true;
                  }
               }
            }
         } else {
            this.sendEconomyInfo(var1);
            return true;
         }
      } else {
         if (var1 instanceof Player var4 && this.plugin != null) {
            var4.openInventory(new BeaconEconomyGUI(this.plugin, this.priceManager, this.vaultHook, this.sessionManager).getInventory());
            var4.playSound(var4.getLocation(), Sound.BLOCK_CHEST_OPEN, 0.8F, 1.2F);
            var4.sendMessage(TextUtil.text("<dark_aqua>Opened the <gradient:#00f2fe:#4facfe><bold>Beacon Economy</bold></gradient> manager GUI!</dark_aqua>"));
            return true;
         }

         this.sendEconomyInfo(var1);
         return true;
      }
   }

   private void sendEconomyInfo(CommandSender var1) {
      boolean var2 = this.vaultHook != null && this.vaultHook.hasEconomy();
      String var3 = var2
         ? "<green><bold>CONNECTED (" + this.vaultHook.getEconomy().getName() + ")</bold></green>"
         : "<red><bold>DISCONNECTED (Vault not found)</bold></red>";
      int var4 = this.priceManager.getAllTrackedMaterials().size();
      int var5 = this.priceManager.getAllCustomItems().size();
      double var6 = 0.0;

      for (double var8 : this.priceManager.getPriceMap().values()) {
         var6 += var8;
      }

      for (PriceManager.CustomPriceEntry var14 : this.priceManager.getAllCustomItems()) {
         var6 += var14.getPrice();
      }

      int var15 = var4 + var5;
      double var16 = var15 > 0 ? var6 / (double)var15 : 0.0;
      var1.sendMessage(TextUtil.text("<gradient:#00f2fe:#4facfe><bold>✦ ⚡ BEACON ECONOMY STATUS ⚡ ✦</bold></gradient>"));
      var1.sendMessage(TextUtil.text("<dark_gray>━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━</dark_gray>"));
      var1.sendMessage(TextUtil.text("<gray>• Vault Hook: " + var3 + "</gray>"));
      var1.sendMessage(TextUtil.text("<gray>• Registered Vanilla Prices: <yellow><bold>" + var4 + "</bold></yellow> materials</gray>"));
      var1.sendMessage(TextUtil.text("<gray>• Registered Custom Items: <gold><bold>" + var5 + "</bold></gold> items</gray>"));
      var1.sendMessage(TextUtil.text("<gray>• Average Item Value: <gold><bold>$" + String.format(Locale.ROOT, "%.2f", var16) + "</bold></gold></gray>"));
      if (!this.priceManager.getAllCustomItems().isEmpty()) {
         var1.sendMessage(TextUtil.text("<aqua><bold>Custom Items Registered:</bold></aqua>"));

         for (PriceManager.CustomPriceEntry var11 : this.priceManager.getAllCustomItems()) {
            String var13 = this.vaultHook != null && this.vaultHook.hasEconomy()
               ? this.vaultHook.format(var11.getPrice())
               : String.format(Locale.ROOT, "$%.2f", var11.getPrice());
            var1.sendMessage(
               TextUtil.text(
                  "  <gray>▪ <white>"
                     + var11.getName()
                     + "</white> (<dark_gray>"
                     + var11.getMaterial().name()
                     + "</dark_gray>): <yellow><bold>"
                     + var13
                     + "</bold></yellow></gray>"
               )
            );
         }
      }

      var1.sendMessage(TextUtil.text("<dark_gray>━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━</dark_gray>"));
      var1.sendMessage(
         TextUtil.text("<aqua>Commands: <white>/be get <name></white> | <white>/be set <name> <price></white> | <white>/be reload</white></aqua>")
      );
   }

   @NotNull
   public List<String> tabComplete(@NotNull CommandSender var1, @NotNull String var2, @NotNull String[] var3) {
      if (!var1.isOp()) {
         return Collections.emptyList();
      } else if (var3.length == 1) {
         List var9 = List.of("gui", "info", "get", "set", "reload", "reset");
         return (List<String>)StringUtil.copyPartialMatches(var3[0], var9, new ArrayList());
      } else if (var3.length != 2 || !var3[0].equalsIgnoreCase("get") && !var3[0].equalsIgnoreCase("set")) {
         return var3.length == 3 && var3[0].equalsIgnoreCase("set") ? List.of("1.0", "5.0", "10.0", "25.0", "50.0", "100.0") : Collections.emptyList();
      } else {
         ArrayList var4 = new ArrayList();

         for (PriceManager.CustomPriceEntry var5 : this.priceManager.getAllCustomItems()) {
            var4.add(var5.getName());
            if (var5.getName().contains(" ")) {
               var4.add("\"" + var5.getName() + "\"");
            }
         }

         Material[] var8;
         for (Material var10 : var8 = Material.values()) {
            if (var10.isItem() && !var10.isAir()) {
               var4.add(var10.name());
            }
         }

         return (List<String>)StringUtil.copyPartialMatches(var3[1], var4, new ArrayList());
      }
   }
}
