package com.sitakogenpawners.command;

import com.sitakogenpawners.SitakoGenPawnersPlugin;
import com.sitakogenpawners.gui.FuelCreatorGUI;
import com.sitakogenpawners.gui.FuelSettingsGUI;
import com.sitakogenpawners.util.TextUtil;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class GenFuelCommand extends Command implements CommandExecutor, TabCompleter {
   private final SitakoGenPawnersPlugin plugin;

   public GenFuelCommand(SitakoGenPawnersPlugin var1) {
      super("genfuel");
      this.plugin = var1;
      this.setDescription("Generator fuel and battery energy administration");
      this.setUsage("/genfuel [give|creator|settings] [player] [units] [amount] [material]");
      this.setAliases(List.of("gfuel", "fuel", "generatorfuel", "beaconfuel"));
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
         var1.sendMessage(TextUtil.text("<red>✖ You do not have permission to manage generator fuel systems.</red>"));
         return true;
      } else if (var3.length != 0 && (var3.length != 1 || !var3[0].equalsIgnoreCase("gui") && !var3[0].equalsIgnoreCase("settings"))) {
         String var13 = var3[0].toLowerCase(Locale.ROOT);
         if (!var13.equals("creator") && !var13.equals("create") && !var13.equals("forge")) {
            if (!var13.equals("give")) {
               this.sendHelp(var1);
               return true;
            } else if (var3.length < 3) {
               var1.sendMessage(TextUtil.text("<red>Usage: /genfuel give <player> <units> [amount] [material]</red>"));
               return true;
            } else {
               Player var14 = Bukkit.getPlayer(var3[1]);
               if (var14 != null && var14.isOnline()) {
                  int var6;
                  try {
                     var6 = Integer.parseInt(var3[2]);
                     if (var6 <= 0) {
                        var1.sendMessage(TextUtil.text("<red>Energy units must be greater than 0.</red>"));
                        return true;
                     }
                  } catch (NumberFormatException var12) {
                     var1.sendMessage(TextUtil.text("<red>Invalid energy units number: " + var3[2] + "</red>"));
                     return true;
                  }

                  int var7 = 1;
                  if (var3.length >= 4) {
                     try {
                        var7 = Integer.parseInt(var3[3]);
                        if (var7 <= 0) {
                           var7 = 1;
                        }
                     } catch (NumberFormatException var11) {
                     }
                  }

                  Material var8 = Material.BLAZE_ROD;
                  if (var3.length >= 5) {
                     Material var9 = Material.matchMaterial(var3[4].toUpperCase(Locale.ROOT));
                     if (var9 != null && var9.isItem() && !var9.isAir()) {
                        var8 = var9;
                     }
                  }

                  ItemStack var15 = this.plugin.getItemFactory().createFuelCell(var8, var6);
                  var15.setAmount(Math.min(64, var7));
                  HashMap<Integer, ItemStack> var10 = var14.getInventory().addItem(new ItemStack[]{var15});
                  if (!var10.isEmpty()) {
                     var14.getWorld().dropItemNaturally(var14.getLocation(), var15);
                  }

                  var14.playSound(var14.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1.0F, 1.4F);
                  var14.sendMessage(
                     TextUtil.text("<green>⚡ Received <gold><bold>" + var7 + "x Energy Battery</bold></gold> (+" + var6 + " units each)!</green>")
                  );
                  if (!var1.getName().equalsIgnoreCase(var14.getName())) {
                     var1.sendMessage(
                        TextUtil.text(
                           "<green>✔ Given <gold>"
                              + var7
                              + "x Energy Battery</gold> (+"
                              + var6
                              + " units) to <yellow>"
                              + var14.getName()
                              + "</yellow>!</green>"
                        )
                     );
                  }

                  return true;
               } else {
                  var1.sendMessage(TextUtil.text("<red>Player '" + var3[1] + "' is not online.</red>"));
                  return true;
               }
            }
         } else {
            if (var1 instanceof Player var5) {
               var5.openInventory(new FuelCreatorGUI(this.plugin, this.plugin.getItemFactory()).getInventory());
               var5.playSound(var5.getLocation(), Sound.BLOCK_ANVIL_USE, 0.8F, 1.2F);
            } else {
               var1.sendMessage(TextUtil.text("<red>Fuel Creator GUI can only be opened by players in-game.</red>"));
            }

            return true;
         }
      } else {
         if (var1 instanceof Player var4) {
            var4.openInventory(new FuelSettingsGUI(this.plugin).getInventory());
            var4.playSound(var4.getLocation(), Sound.BLOCK_CHEST_OPEN, 0.8F, 1.2F);
         } else {
            this.sendHelp(var1);
         }

         return true;
      }
   }

   private void sendHelp(CommandSender var1) {
      var1.sendMessage(TextUtil.text("<gradient:#ffd700:#ff5500><bold>=== GENERATOR FUEL COMMANDS ===</bold></gradient>"));
      var1.sendMessage(TextUtil.text("<yellow>/genfuel</yellow> <gray>- Open Fuel & Energy Settings GUI</gray>"));
      var1.sendMessage(TextUtil.text("<yellow>/genfuel creator</yellow> <gray>- Open Battery Creator GUI</gray>"));
      var1.sendMessage(TextUtil.text("<yellow>/genfuel give <player> <units> [amount] [material]</yellow> <gray>- Give fuel batteries</gray>"));
   }

   @NotNull
   public List<String> tabComplete(@NotNull CommandSender var1, @NotNull String var2, @NotNull String[] var3) {
      ArrayList var4 = new ArrayList();
      if (var3.length == 1) {
         String var5 = var3[0].toLowerCase(Locale.ROOT);

         for (String var6 : List.of("give", "creator", "settings", "help")) {
            if (var6.startsWith(var5)) {
               var4.add(var6);
            }
         }
      } else if (var3.length == 2 && var3[0].equalsIgnoreCase("give")) {
         String var11 = var3[1].toLowerCase(Locale.ROOT);

         for (Player var15 : Bukkit.getOnlinePlayers()) {
            if (var15.getName().toLowerCase(Locale.ROOT).startsWith(var11)) {
               var4.add(var15.getName());
            }
         }
      } else if (var3.length == 3 && var3[0].equalsIgnoreCase("give")) {
         String var10 = var3[2].toLowerCase(Locale.ROOT);

         for (String var14 : List.of("100", "250", "500", "1000", "2500", "5000", "10000")) {
            if (var14.startsWith(var10)) {
               var4.add(var14);
            }
         }
      } else if (var3.length == 4 && var3[0].equalsIgnoreCase("give")) {
         String var9 = var3[3].toLowerCase(Locale.ROOT);

         for (String var13 : List.of("1", "4", "16", "32", "64")) {
            if (var13.startsWith(var9)) {
               var4.add(var13);
            }
         }
      } else if (var3.length == 5 && var3[0].equalsIgnoreCase("give")) {
         String var8 = var3[4].toLowerCase(Locale.ROOT);

         for (String var12 : List.of("BLAZE_ROD", "COAL", "REDSTONE", "FIRE_CHARGE", "LAVA_BUCKET", "NETHER_STAR")) {
            if (var12.toLowerCase(Locale.ROOT).startsWith(var8)) {
               var4.add(var12);
            }
         }
      }

      return var4;
   }
}
