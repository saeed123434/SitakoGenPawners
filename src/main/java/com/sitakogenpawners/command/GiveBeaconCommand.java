package com.sitakogenpawners.command;

import com.sitakogenpawners.SitakoGenPawnersPlugin;
import com.sitakogenpawners.gui.ForgeGUI;
import com.sitakogenpawners.manager.PresetManager;
import com.sitakogenpawners.model.BeaconPreset;
import com.sitakogenpawners.model.ForgeSession;
import com.sitakogenpawners.util.TextUtil;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class GiveBeaconCommand extends Command implements CommandExecutor, TabCompleter {
   private final PresetManager presetManager;

   public GiveBeaconCommand(PresetManager var1) {
      super("givegenerator");
      this.presetManager = var1;
      this.setDescription("Gives a preset generator to a player or manages presets (OP/Console/Store)");
      this.setUsage("/givegenerator <player|create|save|remove> [args]");
      this.setAliases(List.of("givebeacon", "gengive", "givegen", "gb"));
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

      if (var3.length >= 1 && var3[0].equalsIgnoreCase("create")) {
         if (var1 instanceof Player var12) {
            SitakoGenPawnersPlugin var15 = SitakoGenPawnersPlugin.getInstance();
            ForgeSession var17 = var15.getForgeSessionManager().getOrCreateSession(var12);
            var12.openInventory(new ForgeGUI(var17).getInventory());
            var12.sendMessage(TextUtil.text("<green>✔ Opened Generator Forge Creator GUI!</green>"));
         } else {
            var1.sendMessage(TextUtil.text("<red>Only players can use /" + var2 + " create.</red>"));
         }

         return true;
      } else if (var3.length >= 1 && var3[0].equalsIgnoreCase("save")) {
         if (var1 instanceof Player var11) {
            if (var3.length < 2) {
               var11.sendMessage(TextUtil.text("<yellow>Usage: /" + var2 + " save <preset_name></yellow>"));
               return true;
            }

            String var14 = var3[1].trim().replace(" ", "_").toLowerCase(Locale.ROOT);
            ItemStack var16 = var11.getInventory().getItemInMainHand();
            if (var16.getType().isAir() || !this.presetManager.getPdcUtil().isGenerator(var16)) {
               var11.sendMessage(TextUtil.text("<red>✖ You must be holding a custom Generator item in your main hand to save it as a preset!</red>"));
               return true;
            }

            boolean var8 = this.presetManager.savePresetFromItem(var14, var16, false);
            if (var8) {
               var11.sendMessage(
                  TextUtil.text(
                     "<green>✔ Successfully saved preset '<gold><bold>"
                        + var14
                        + "</bold></gold>' from held generator! Use <yellow>/"
                        + var2
                        + " <player> "
                        + var14
                        + "</yellow> to spawn it.</green>"
                  )
               );
            } else {
               var11.sendMessage(TextUtil.text("<red>✖ Failed to save preset. Check console logs.</red>"));
            }
         } else {
            var1.sendMessage(TextUtil.text("<red>Only players holding a generator can use /" + var2 + " save.</red>"));
         }

         return true;
      } else if (var3.length < 1 || !var3[0].equalsIgnoreCase("remove") && !var3[0].equalsIgnoreCase("delete")) {
         if (var3.length < 2) {
            var1.sendMessage(TextUtil.text("<yellow>Usage: /" + var2 + " <player> <preset> [amount]</yellow>"));
            var1.sendMessage(
               TextUtil.text(
                  "<gray>Or use: <white>/"
                     + var2
                     + " create</white>, <white>/"
                     + var2
                     + " save <preset_name></white>, or <white>/"
                     + var2
                     + " remove <preset_name></white></gray>"
               )
            );
            return true;
         } else {
            Player var10 = Bukkit.getPlayer(var3[0]);
            if (var10 != null && var10.isOnline()) {
               String var13 = var3[1].toLowerCase(Locale.ROOT);
               int var7 = 1;
               if (var3.length >= 3) {
                  try {
                     var7 = Math.max(1, Integer.parseInt(var3[2]));
                  } catch (NumberFormatException var9) {
                     var1.sendMessage(TextUtil.text("<red>✖ Invalid amount number: " + var3[2] + "</red>"));
                     return true;
                  }
               }

               this.presetManager.givePreset(var1, var10, var13, var7);
               return true;
            } else {
               var1.sendMessage(TextUtil.text("<red>✖ Player '<yellow>" + var3[0] + "</yellow>' is not online.</red>"));
               return true;
            }
         }
      } else if (var3.length < 2) {
         var1.sendMessage(TextUtil.text("<yellow>Usage: /" + var2 + " remove <preset_name></yellow>"));
         return true;
      } else {
         String var5 = var3[1].trim().toLowerCase(Locale.ROOT);
         boolean var6 = this.presetManager.deletePreset(var5);
         if (var6) {
            var1.sendMessage(TextUtil.text("<green>✔ Successfully deleted preset '<gold><bold>" + var5 + "</bold></gold>'.</green>"));
         } else {
            var1.sendMessage(TextUtil.text("<red>✖ Preset '<yellow>" + var5 + "</yellow>' was not found.</red>"));
         }

         return true;
      }
   }

   @NotNull
   public List<String> tabComplete(@NotNull CommandSender var1, @NotNull String var2, @NotNull String[] var3) {
      ArrayList var4 = new ArrayList();
      if (var3.length == 1) {
         String var5 = var3[0].toLowerCase(Locale.ROOT);
         if ("create".startsWith(var5)) {
            var4.add("create");
         }

         if ("save".startsWith(var5)) {
            var4.add("save");
         }

         if ("remove".startsWith(var5)) {
            var4.add("remove");
         }

         for (Player var6 : Bukkit.getOnlinePlayers()) {
            if (var6.getName().toLowerCase(Locale.ROOT).startsWith(var5)) {
               var4.add(var6.getName());
            }
         }
      } else if (var3.length == 2) {
         if (var3[0].equalsIgnoreCase("save")) {
            var4.add("<preset_name>");
         } else if (!var3[0].equalsIgnoreCase("remove") && !var3[0].equalsIgnoreCase("delete")) {
            if (!var3[0].equalsIgnoreCase("create")) {
               String var9 = var3[1].toLowerCase(Locale.ROOT);

               for (BeaconPreset var11 : this.presetManager.getAllPresets()) {
                  if (var11.getName().toLowerCase(Locale.ROOT).startsWith(var9)) {
                     var4.add(var11.getName().toLowerCase(Locale.ROOT));
                  }
               }
            }
         } else {
            String var8 = var3[1].toLowerCase(Locale.ROOT);

            for (BeaconPreset var10 : this.presetManager.getAllPresets()) {
               if (var10.getName().toLowerCase(Locale.ROOT).startsWith(var8)) {
                  var4.add(var10.getName().toLowerCase(Locale.ROOT));
               }
            }
         }
      } else if (var3.length == 3
         && !var3[0].equalsIgnoreCase("save")
         && !var3[0].equalsIgnoreCase("create")
         && !var3[0].equalsIgnoreCase("remove")
         && !var3[0].equalsIgnoreCase("delete")) {
         var4.addAll(List.of("1", "4", "16", "64"));
      }

      return var4;
   }
}
