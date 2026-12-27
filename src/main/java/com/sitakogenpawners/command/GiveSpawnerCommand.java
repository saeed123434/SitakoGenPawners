package com.sitakogenpawners.command;

import com.sitakogenpawners.SitakoGenPawnersPlugin;
import com.sitakogenpawners.manager.SpawnerPresetManager;
import com.sitakogenpawners.model.SpawnerPreset;
import com.sitakogenpawners.util.TextUtil;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class GiveSpawnerCommand extends Command implements CommandExecutor, TabCompleter {
   private final SitakoGenPawnersPlugin plugin;

   public GiveSpawnerCommand(SitakoGenPawnersPlugin var1) {
      super("givespawner");
      this.setDescription("Gives custom mob spawner item to a player");
      this.setUsage("/givespawner <player> <mob|preset> [interval] [mobs] [stack] [hp]");
      this.setAliases(List.of("gspawner", "givespawners"));
      this.plugin = var1;
   }

   public boolean onCommand(@NotNull CommandSender var1, @NotNull Command var2, @NotNull String var3, @NotNull String[] var4) {
      return this.execute(var1, var3, var4);
   }

   public boolean execute(@NotNull CommandSender var1, @NotNull String var2, @NotNull String[] var3) {
      if (!var1.isOp()
         && !(var1.hasPermission("sitakogenpawners.admin") || var1.hasPermission("genpawners.admin"))
         && !var1.hasPermission("beacongenerators.admin")
         && !var1.hasPermission("zenithgenerators.admin")
         && !var1.hasPermission("genpawners.givespawner")
         && !var1.hasPermission("beacongenerators.givespawner")
         && !var1.hasPermission("zenithgenerators.givespawner")) {
         var1.sendMessage(TextUtil.text("<red>You do not have permission to use this command.</red>"));
         return true;
      } else if (var3.length < 2) {
         var1.sendMessage(TextUtil.text("<red>Usage: /" + var2 + " <player> <mob|preset> [interval] [mobsPerCycle] [stack] [hp]</red>"));
         return true;
      } else {
         Player var4 = Bukkit.getPlayer(var3[0]);
         if (var4 != null && var4.isOnline()) {
            String var5 = var3[1].toLowerCase(Locale.ROOT);
            SpawnerPresetManager var6 = this.plugin.getSpawnerPresetManager();
            SpawnerPreset var7 = var6 != null ? var6.getPreset(var5) : null;
            ItemStack var8;
            if (var7 != null) {
               var8 = var6.createPresetSpawnerItem(var7.getId());
            } else {
               EntityType var9;
               try {
                  var9 = EntityType.valueOf(var3[1].toUpperCase(Locale.ROOT));
               } catch (Exception var19) {
                  var1.sendMessage(TextUtil.text("<red>Unknown mob type or preset '" + var3[1] + "'.</red>"));
                  return true;
               }

               int var10 = 5;
               if (var3.length >= 3) {
                  try {
                     var10 = Math.max(1, Integer.parseInt(var3[2]));
                  } catch (NumberFormatException var18) {
                     var1.sendMessage(TextUtil.text("<red>Invalid interval: " + var3[2] + "</red>"));
                     return true;
                  }
               }

               int var11 = 1;
               if (var3.length >= 4) {
                  try {
                     var11 = Math.max(1, Integer.parseInt(var3[3]));
                  } catch (NumberFormatException var17) {
                     var1.sendMessage(TextUtil.text("<red>Invalid mobs per cycle: " + var3[3] + "</red>"));
                     return true;
                  }
               }

               int var12 = 1;
               if (var3.length >= 5) {
                  try {
                     var12 = Math.max(1, Integer.parseInt(var3[4]));
                  } catch (NumberFormatException var16) {
                     var1.sendMessage(TextUtil.text("<red>Invalid stack count: " + var3[4] + "</red>"));
                     return true;
                  }
               }

               double var13 = 20.0;
               if (var3.length >= 6) {
                  try {
                     var13 = Math.max(1.0, Double.parseDouble(var3[5]));
                  } catch (NumberFormatException var15) {
                     var1.sendMessage(TextUtil.text("<red>Invalid mob health: " + var3[5] + "</red>"));
                     return true;
                  }
               }

               var8 = this.plugin.getItemFactory().createSpawner(var9, var10, var11, var12, var13, Collections.emptyList());
            }

            if (var8 == null) {
               var1.sendMessage(TextUtil.text("<red>Failed to generate spawner item.</red>"));
               return true;
            } else {
               HashMap<Integer, ItemStack> var20 = var4.getInventory().addItem(new ItemStack[]{var8});
               if (!var20.isEmpty()) {
                  for (ItemStack var21 : var20.values()) {
                     var4.getWorld().dropItemNaturally(var4.getLocation(), var21);
                  }
               }

               var1.sendMessage(TextUtil.text("<green>✔ Given custom mob spawner to <yellow>" + var4.getName() + "</yellow>!</green>"));
               var4.sendMessage(TextUtil.text("<gradient:#ff416c:#ff4b2b><bold>☠ You received a custom Mob Spawner! ☠</bold></gradient>"));
               var4.playSound(var4.getLocation(), Sound.ENTITY_ITEM_PICKUP, 0.8F, 1.2F);
               return true;
            }
         } else {
            var1.sendMessage(TextUtil.text("<red>Player '" + var3[0] + "' is not online.</red>"));
            return true;
         }
      }
   }

   @Nullable
   public List<String> onTabComplete(@NotNull CommandSender var1, @NotNull Command var2, @NotNull String var3, @NotNull String[] var4) {
      return this.tabComplete(var1, var3, var4);
   }

   @NotNull
   public List<String> tabComplete(@NotNull CommandSender var1, @NotNull String var2, @NotNull String[] var3) {
      if (var3.length == 1) {
         ArrayList var10 = new ArrayList();

         for (Player var11 : Bukkit.getOnlinePlayers()) {
            if (var11.getName().toLowerCase(Locale.ROOT).startsWith(var3[0].toLowerCase(Locale.ROOT))) {
               var10.add(var11.getName());
            }
         }

         return var10;
      } else if (var3.length != 2) {
         if (var3.length == 3) {
            return List.of("5", "10", "15", "30", "60");
         } else if (var3.length == 4) {
            return List.of("1", "2", "3", "5");
         } else if (var3.length == 5) {
            return List.of("1", "2", "4", "8", "16");
         } else {
            return var3.length == 6 ? List.of("20", "50", "100", "250", "500") : Collections.emptyList();
         }
      } else {
         ArrayList var4 = new ArrayList();
         String var5 = var3[1].toLowerCase(Locale.ROOT);
         if (this.plugin.getSpawnerPresetManager() != null) {
            for (SpawnerPreset var6 : this.plugin.getSpawnerPresetManager().getAllPresets()) {
               if (var6.getId().toLowerCase(Locale.ROOT).startsWith(var5)) {
                  var4.add(var6.getId());
               }
            }
         }

         EntityType[] var9;
         for (EntityType var12 : var9 = EntityType.values()) {
            if (var12.isAlive() && var12.name().toLowerCase(Locale.ROOT).startsWith(var5)) {
               var4.add(var12.name().toLowerCase(Locale.ROOT));
            }
         }

         return var4;
      }
   }
}
