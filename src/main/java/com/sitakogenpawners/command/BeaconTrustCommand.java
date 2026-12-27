package com.sitakogenpawners.command;

import com.sitakogenpawners.manager.ChestManager;
import com.sitakogenpawners.manager.GeneratorManager;
import com.sitakogenpawners.model.ActiveChest;
import com.sitakogenpawners.model.ActiveGenerator;
import com.sitakogenpawners.util.TextUtil;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class BeaconTrustCommand extends Command implements CommandExecutor, TabCompleter {
   private final GeneratorManager generatorManager;
   private final ChestManager chestManager;

   public BeaconTrustCommand(GeneratorManager var1, ChestManager var2) {
      super("gentrust");
      this.generatorManager = var1;
      this.chestManager = var2;
      this.setDescription("Trusts a friend or teammate to access your generators and storage chests");
      this.setUsage("/gentrust <add|remove|list> [player]");
      this.setAliases(List.of("gtrust", "trust", "beacontrust", "btrust"));
   }

   public boolean onCommand(@NotNull CommandSender var1, @NotNull Command var2, @NotNull String var3, @NotNull String[] var4) {
      return this.execute(var1, var3, var4);
   }

   @Nullable
   public List<String> onTabComplete(@NotNull CommandSender var1, @NotNull Command var2, @NotNull String var3, @NotNull String[] var4) {
      return this.tabComplete(var1, var3, var4);
   }

   public boolean execute(@NotNull CommandSender var1, @NotNull String var2, @NotNull String[] var3) {
      if (var1 instanceof Player var4) {
         if (var3.length != 0 && !var3[0].equalsIgnoreCase("help")) {
            String var5 = var3[0].toLowerCase(Locale.ROOT);
            if (var5.equals("list")) {
               this.handleList(var4);
               return true;
            } else if (var3.length < 2) {
               var4.sendMessage(TextUtil.text("<yellow>Usage: /" + var2 + " " + var5 + " <player></yellow>"));
               return true;
            } else {
               String var6 = var3[1];
               OfflinePlayer var7 = Bukkit.getOfflinePlayer(var6);
               if (var7.getUniqueId() == null) {
                  var4.sendMessage(TextUtil.text("<red>✖ Player '<yellow>" + var6 + "</yellow>' could not be resolved.</red>"));
                  return true;
               } else if (var7.getUniqueId().equals(var4.getUniqueId())) {
                  var4.sendMessage(TextUtil.text("<yellow>You already own all your beacons and chests!</yellow>"));
                  return true;
               } else {
                  if (var5.equals("add")) {
                     this.handleAdd(var4, var7);
                  } else if (var5.equals("remove")) {
                     this.handleRemove(var4, var7);
                  } else {
                     this.sendHelp(var4, var2);
                  }

                  return true;
               }
            }
         } else {
            this.sendHelp(var4, var2);
            return true;
         }
      } else {
         var1.sendMessage(TextUtil.text("<red>This command can only be executed by in-game players.</red>"));
         return true;
      }
   }

   private void handleAdd(Player var1, OfflinePlayer var2) {
      UUID var3 = var1.getUniqueId();
      int var4 = 0;
      int var5 = 0;

      for (ActiveGenerator var6 : this.generatorManager.getAllGenerators()) {
         if (var3.equals(var6.getOwnerUuid())) {
            var6.trust(var2.getUniqueId());
            var4++;
         }
      }

      if (this.chestManager != null) {
         for (ActiveChest var8 : this.chestManager.getAllChests()) {
            if (var3.equals(var8.getOwnerUuid())) {
               var8.trust(var2.getUniqueId());
               var5++;
            }
         }
      }

      this.generatorManager.saveData();
      if (this.chestManager != null) {
         this.chestManager.saveData();
      }

      var1.sendMessage(
         TextUtil.text(
            "<green>✔ Successfully trusted <yellow><bold>"
               + var2.getName()
               + "</bold></yellow> on <aqua>"
               + var4
               + "</aqua> beacons and <aqua>"
               + var5
               + "</aqua> vacuum chests!</green>"
         )
      );
      if (var2.isOnline() && var2.getPlayer() != null) {
         var2.getPlayer()
            .sendMessage(
               TextUtil.text("<green>⚡ <yellow>" + var1.getName() + "</yellow> added you as a trusted member to their beacon generators and chests!</green>")
            );
      }
   }

   private void handleRemove(Player var1, OfflinePlayer var2) {
      UUID var3 = var1.getUniqueId();

      for (ActiveGenerator var4 : this.generatorManager.getAllGenerators()) {
         if (var3.equals(var4.getOwnerUuid())) {
            var4.untrust(var2.getUniqueId());
         }
      }

      if (this.chestManager != null) {
         for (ActiveChest var6 : this.chestManager.getAllChests()) {
            if (var3.equals(var6.getOwnerUuid())) {
               var6.untrust(var2.getUniqueId());
            }
         }
      }

      this.generatorManager.saveData();
      if (this.chestManager != null) {
         this.chestManager.saveData();
      }

      var1.sendMessage(TextUtil.text("<yellow>✔ Untrusted <white><bold>" + var2.getName() + "</bold></white> from all your beacons and chests.</yellow>"));
   }

   private void handleList(Player var1) {
      UUID var2 = var1.getUniqueId();
      HashSet<UUID> var3 = new HashSet<>();

      for (ActiveGenerator var4 : this.generatorManager.getAllGenerators()) {
         if (var2.equals(var4.getOwnerUuid())) {
            var3.addAll(var4.getTrustedMembers());
         }
      }

      if (this.chestManager != null) {
         for (ActiveChest var8 : this.chestManager.getAllChests()) {
            if (var2.equals(var8.getOwnerUuid())) {
               var3.addAll(var8.getTrustedMembers());
            }
         }
      }

      if (var3.isEmpty()) {
         var1.sendMessage(TextUtil.text("<gray>You currently have no trusted players on your beacons.</gray>"));
      } else {
         var1.sendMessage(TextUtil.text("<gradient:#00c6ff:#0072ff><bold>⚡ Trusted Teammates (" + var3.size() + "):</bold></gradient>"));

         for (UUID var9 : var3) {
            OfflinePlayer var6 = Bukkit.getOfflinePlayer(var9);
            String var7 = var6.getName() != null ? var6.getName() : var9.toString();
            var1.sendMessage(
               TextUtil.text(
                  " <gray>• <yellow>"
                     + var7
                     + "</yellow> <dark_gray>("
                     + (var6.isOnline() ? "<green>Online</green>" : "<red>Offline</red>")
                     + ")</dark_gray></gray>"
               )
            );
         }
      }
   }

   private void sendHelp(Player var1, String var2) {
      var1.sendMessage(TextUtil.text("<gradient:#00ffff:#0088ff><bold>⚡ Beacon Trust Commands:</bold></gradient>"));
      var1.sendMessage(TextUtil.text("<yellow>/" + var2 + " add <player></yellow> <gray>- Authorizes a teammate to access your beacons & chests</gray>"));
      var1.sendMessage(TextUtil.text("<yellow>/" + var2 + " remove <player></yellow> <gray>- Revokes access from a teammate</gray>"));
      var1.sendMessage(TextUtil.text("<yellow>/" + var2 + " list</yellow> <gray>- Lists all teammates currently trusted</gray>"));
   }

   @NotNull
   public List<String> tabComplete(@NotNull CommandSender var1, @NotNull String var2, @NotNull String[] var3) {
      ArrayList var4 = new ArrayList();
      if (var3.length == 1) {
         String var5 = var3[0].toLowerCase(Locale.ROOT);

         for (String var6 : List.of("add", "remove", "list")) {
            if (var6.startsWith(var5)) {
               var4.add(var6);
            }
         }
      } else if (var3.length == 2 && (var3[0].equalsIgnoreCase("add") || var3[0].equalsIgnoreCase("remove"))) {
         String var8 = var3[1].toLowerCase(Locale.ROOT);

         for (Player var9 : Bukkit.getOnlinePlayers()) {
            if (var9.getName().toLowerCase(Locale.ROOT).startsWith(var8)) {
               var4.add(var9.getName());
            }
         }
      }

      return var4;
   }
}
