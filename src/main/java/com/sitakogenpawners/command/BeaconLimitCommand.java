package com.sitakogenpawners.command;

import com.sitakogenpawners.manager.GeneratorManager;
import com.sitakogenpawners.util.TextUtil;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class BeaconLimitCommand extends Command implements CommandExecutor, TabCompleter {
   private final GeneratorManager generatorManager;

   public BeaconLimitCommand(GeneratorManager var1) {
      super("genlimit");
      this.generatorManager = var1;
      this.setDescription("Manages and upgrades player generator placement limits (OP/Console/Store)");
      this.setUsage("/genlimit <add|set|get|reset> <player> [amount]");
      this.setAliases(List.of("glimit", "limit", "beaconlimit", "blimit"));
   }

   public boolean onCommand(@NotNull CommandSender var1, @NotNull Command var2, @NotNull String var3, @NotNull String[] var4) {
      return this.execute(var1, var3, var4);
   }

   @Nullable
   public List<String> onTabComplete(@NotNull CommandSender var1, @NotNull Command var2, @NotNull String var3, @NotNull String[] var4) {
      return this.tabComplete(var1, var3, var4);
   }

   public boolean execute(@NotNull CommandSender var1, @NotNull String var2, @NotNull String[] var3) {
      if (var1 instanceof Player var4
         && !var4.isOp()
         && !(var4.hasPermission("sitakogenpawners.admin") || var4.hasPermission("genpawners.admin"))
         && !var4.hasPermission("beacongenerators.admin")
         && !var4.hasPermission("zenithgenerators.admin")) {
         var1.sendMessage(TextUtil.text("<red>✖ You do not have permission to use this command.</red>"));
         return true;
      }

      if (var3.length < 2) {
         var1.sendMessage(TextUtil.text("<yellow>Usage: /" + var2 + " <add|set|get|reset> <player> [amount]</yellow>"));
         return true;
      } else {
         String var5 = var3[0].toLowerCase(Locale.ROOT);
         String var6 = var3[1];
         OfflinePlayer var7 = Bukkit.getOfflinePlayer(var6);
         if (var7.getUniqueId() == null) {
            var1.sendMessage(TextUtil.text("<red>✖ Player '<yellow>" + var6 + "</yellow>' could not be resolved.</red>"));
            return true;
         } else if (var5.equals("get")) {
            int var14 = this.generatorManager.getPlayerCustomLimit(var7.getUniqueId());
            int var15 = this.generatorManager.getPlacedBeaconsCount(var7.getUniqueId());
            String var10 = var14 >= 0 ? String.valueOf(var14) : "Default Config Limit";
            var1.sendMessage(TextUtil.text("<gradient:#00f2fe:#4facfe><bold>⚡ Beacon Limits for " + var7.getName() + ":</bold></gradient>"));
            var1.sendMessage(TextUtil.text(" <gray>• Active Placed Beacons: <yellow><bold>" + var15 + "</bold></yellow></gray>"));
            var1.sendMessage(TextUtil.text(" <gray>• Custom Player Limit: <gold><bold>" + var10 + "</bold></gold></gray>"));
            if (var7.isOnline() && var7.getPlayer() != null) {
               int var11 = this.generatorManager.getEffectivePlacementLimit(var7.getPlayer());
               String var12 = var11 == Integer.MAX_VALUE ? "Unlimited" : String.valueOf(var11);
               var1.sendMessage(TextUtil.text(" <gray>• Effective Limit (Rank/Bonus): <green><bold>" + var12 + "</bold></green></gray>"));
            }

            return true;
         } else if (var5.equals("reset")) {
            this.generatorManager.resetPlayerLimit(var7.getUniqueId());
            var1.sendMessage(TextUtil.text("<green>✔ Reset beacon placement limit for <yellow>" + var7.getName() + "</yellow> to server defaults.</green>"));
            if (var7.isOnline() && var7.getPlayer() != null) {
               var7.getPlayer().sendMessage(TextUtil.text("<yellow>⚡ Your beacon placement limit was reset to server defaults.</yellow>"));
            }

            return true;
         } else if (var3.length < 3) {
            var1.sendMessage(TextUtil.text("<yellow>Usage: /" + var2 + " " + var5 + " " + var6 + " <amount></yellow>"));
            return true;
         } else {
            int var8;
            try {
               var8 = Integer.parseInt(var3[2]);
            } catch (NumberFormatException var13) {
               var1.sendMessage(TextUtil.text("<red>✖ Invalid number: " + var3[2] + "</red>"));
               return true;
            }

            if (var5.equals("set")) {
               this.generatorManager.setPlayerLimit(var7.getUniqueId(), Math.max(0, var8));
               var1.sendMessage(
                  TextUtil.text(
                     "<green>✔ Set beacon placement limit for <yellow>" + var7.getName() + "</yellow> to <gold><bold>" + var8 + "</bold></gold>!</green>"
                  )
               );
               if (var7.isOnline() && var7.getPlayer() != null) {
                  var7.getPlayer()
                     .sendMessage(TextUtil.text("<green>⚡ Your beacon placement limit is now <gold><bold>" + var8 + "</bold></gold> beacons!</green>"));
               }

               return true;
            } else if (var5.equals("add")) {
               this.generatorManager.addPlayerLimitBonus(var7.getUniqueId(), var8);
               int var9 = this.generatorManager.getPlayerCustomLimit(var7.getUniqueId());
               var1.sendMessage(
                  TextUtil.text(
                     "<green>✔ Upgraded <yellow>"
                        + var7.getName()
                        + "</yellow>'s beacon limit by <white>+"
                        + var8
                        + "</white> (Total: <gold><bold>"
                        + var9
                        + "</bold></gold>)!</green>"
                  )
               );
               if (var7.isOnline() && var7.getPlayer() != null) {
                  var7.getPlayer()
                     .sendMessage(
                        TextUtil.text(
                           "<green>⚡ Upgraded beacon limit! You can now place <gold><bold>+"
                              + var8
                              + "</bold></gold> more beacons (Total: <gold><bold>"
                              + var9
                              + "</bold></gold>)!</green>"
                        )
                     );
               }

               return true;
            } else {
               var1.sendMessage(TextUtil.text("<red>✖ Unknown subcommand. Use <yellow>add, set, get, or reset</yellow>.</red>"));
               return true;
            }
         }
      }
   }

   @NotNull
   public List<String> tabComplete(@NotNull CommandSender var1, @NotNull String var2, @NotNull String[] var3) {
      ArrayList var4 = new ArrayList();
      if (var3.length == 1) {
         String var5 = var3[0].toLowerCase(Locale.ROOT);

         for (String var6 : List.of("add", "set", "get", "reset")) {
            if (var6.startsWith(var5)) {
               var4.add(var6);
            }
         }
      } else if (var3.length == 2) {
         String var8 = var3[1].toLowerCase(Locale.ROOT);

         for (Player var9 : Bukkit.getOnlinePlayers()) {
            if (var9.getName().toLowerCase(Locale.ROOT).startsWith(var8)) {
               var4.add(var9.getName());
            }
         }
      } else if (var3.length == 3 && (var3[0].equalsIgnoreCase("add") || var3[0].equalsIgnoreCase("set"))) {
         var4.addAll(List.of("1", "3", "5", "10", "20"));
      }

      return var4;
   }
}
