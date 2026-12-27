package com.sitakogenpawners.command;

import com.sitakogenpawners.SitakoGenPawnersPlugin;
import com.sitakogenpawners.gui.BeaconEconomyGUI;
import com.sitakogenpawners.gui.BeaconHelpGUI;
import com.sitakogenpawners.gui.BeaconSettingsGUI;
import com.sitakogenpawners.gui.ChestCreatorGUI;
import com.sitakogenpawners.gui.ForgeGUI;
import com.sitakogenpawners.gui.FuelSettingsGUI;
import com.sitakogenpawners.gui.GeneratorHubGUI;
import com.sitakogenpawners.gui.PresetManagerGUI;
import com.sitakogenpawners.gui.VoucherCreatorGUI;
import com.sitakogenpawners.util.TextUtil;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import org.bukkit.Sound;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class GeneratorsCommand extends Command implements CommandExecutor, TabCompleter {
   private final SitakoGenPawnersPlugin plugin;

   public GeneratorsCommand(SitakoGenPawnersPlugin var1) {
      super("generators");
      this.plugin = var1;
      this.setDescription("Master Generator administrative command and control center hub");
      this.setUsage("/generators [subcommand]");
      this.setAliases(List.of("generator", "gens", "gen"));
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
         var1.sendMessage(TextUtil.text("<red>✖ You do not have permission to use generator administrative commands.</red>"));
         return true;
      } else if (var3.length != 0 && (var3.length != 1 || !var3[0].equalsIgnoreCase("gui"))) {
         String var7 = var3[0].toLowerCase(Locale.ROOT);
         if (!(var1 instanceof Player var5)) {
            var1.sendMessage(TextUtil.text("<red>This sub-menu can only be opened by players in-game.</red>"));
            return true;
         } else {
            label194: {
               label195: {
                  label196: {
                     label197: {
                        label198: {
                           label199: {
                              label200: {
                                 label201: {
                                    switch (var7.hashCode()) {
                                       case -1911224770:
                                          if (var7.equals("economy")) {
                                             break label196;
                                          }
                                          break;
                                       case -1628878971:
                                          if (var7.equals("vouchers")) {
                                             break label198;
                                          }
                                          break;
                                       case -1352294148:
                                          if (var7.equals("create")) {
                                             break label194;
                                          }
                                          break;
                                       case -1298713976:
                                          if (var7.equals("energy")) {
                                             break label201;
                                          }
                                          break;
                                       case -1049375572:
                                          if (var7.equals("chestcrafter")) {
                                             break label197;
                                          }
                                          break;
                                       case -980098337:
                                          if (var7.equals("preset")) {
                                             break label199;
                                          }
                                          break;
                                       case -979994550:
                                          if (var7.equals("prices")) {
                                             break label196;
                                          }
                                          break;
                                       case -824080459:
                                          if (var7.equals("vacuum")) {
                                             break label197;
                                          }
                                          break;
                                       case -331239923:
                                          if (var7.equals("battery")) {
                                             break label201;
                                          }
                                          break;
                                       case -318277260:
                                          if (var7.equals("presets")) {
                                             break label199;
                                          }
                                          break;
                                       case 101:
                                          if (var7.equals("e")) {
                                             break label196;
                                          }
                                          break;
                                       case 102:
                                          if (var7.equals("f")) {
                                             break label194;
                                          }
                                          break;
                                       case 115:
                                          if (var7.equals("s")) {
                                             break label195;
                                          }
                                          break;
                                       case 100241:
                                          if (var7.equals("eco")) {
                                             break label196;
                                          }
                                          break;
                                       case 3154358:
                                          if (var7.equals("fuel")) {
                                             break label201;
                                          }
                                          break;
                                       case 3198785:
                                          if (var7.equals("help")) {
                                             break label200;
                                          }
                                          break;
                                       case 3322014:
                                          if (var7.equals("list")) {
                                             break label199;
                                          }
                                          break;
                                       case 94627585:
                                          if (var7.equals("chest")) {
                                             break label197;
                                          }
                                          break;
                                       case 97618791:
                                          if (var7.equals("forge")) {
                                             break label194;
                                          }
                                          break;
                                       case 98277021:
                                          if (var7.equals("gfuel")) {
                                             break label201;
                                          }
                                          break;
                                       case 98712316:
                                          if (var7.equals("guide")) {
                                             break label200;
                                          }
                                          break;
                                       case 102976443:
                                          if (var7.equals("limit")) {
                                             var5.performCommand(
                                                "genlimit " + (var3.length > 1 ? String.join(" ", Arrays.copyOfRange(var3, 1, var3.length)) : "")
                                             );
                                             return true;
                                          }
                                          break;
                                       case 106934601:
                                          if (var7.equals("price")) {
                                             break label196;
                                          }
                                          break;
                                       case 110640728:
                                          if (var7.equals("trust")) {
                                             var5.performCommand(
                                                "gentrust " + (var3.length > 1 ? String.join(" ", Arrays.copyOfRange(var3, 1, var3.length)) : "")
                                             );
                                             return true;
                                          }
                                          break;
                                       case 193276766:
                                          if (var7.equals("tutorial")) {
                                             break label200;
                                          }
                                          break;
                                       case 640192174:
                                          if (var7.equals("voucher")) {
                                             break label198;
                                          }
                                          break;
                                       case 1434631203:
                                          if (var7.equals("settings")) {
                                             break label195;
                                          }
                                          break;
                                       case 1985941072:
                                          if (var7.equals("setting")) {
                                             break label195;
                                          }
                                    }

                                    var5.sendMessage(TextUtil.text("<red>Unknown subcommand: " + var3[0] + ". Opening Master Hub...</red>"));
                                    var5.openInventory(new GeneratorHubGUI(this.plugin).getInventory());
                                    return true;
                                 }

                                 var5.openInventory(new FuelSettingsGUI(this.plugin).getInventory());
                                 var5.playSound(var5.getLocation(), Sound.BLOCK_CHEST_OPEN, 0.8F, 1.2F);
                                 return true;
                              }

                              var5.openInventory(
                                 new BeaconHelpGUI(
                                       this.plugin,
                                       this.plugin.getForgeSessionManager(),
                                       this.plugin.getPriceManager(),
                                       this.plugin.getGeneratorManager(),
                                       this.plugin.getVaultHook()
                                    )
                                    .getInventory()
                              );
                              var5.playSound(var5.getLocation(), Sound.ITEM_BOOK_PAGE_TURN, 0.8F, 1.2F);
                              return true;
                           }

                           var5.openInventory(
                              new PresetManagerGUI(this.plugin.getPresetManager(), this.plugin.getItemFactory(), this.plugin.getPdcUtil()).getInventory()
                           );
                           var5.playSound(var5.getLocation(), Sound.UI_BUTTON_CLICK, 0.8F, 1.2F);
                           return true;
                        }

                        var5.openInventory(new VoucherCreatorGUI(this.plugin, this.plugin.getItemFactory()).getInventory());
                        var5.playSound(var5.getLocation(), Sound.BLOCK_CHEST_OPEN, 0.8F, 1.2F);
                        return true;
                     }

                     var5.openInventory(new ChestCreatorGUI(this.plugin, this.plugin.getItemFactory(), var5).getInventory());
                     var5.playSound(var5.getLocation(), Sound.BLOCK_ANVIL_USE, 0.8F, 1.2F);
                     return true;
                  }

                  var5.openInventory(
                     new BeaconEconomyGUI(this.plugin, this.plugin.getPriceManager(), this.plugin.getVaultHook(), this.plugin.getForgeSessionManager())
                        .getInventory()
                  );
                  var5.playSound(var5.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 0.8F, 1.2F);
                  return true;
               }

               var5.openInventory(
                  new BeaconSettingsGUI(this.plugin, this.plugin.getPriceManager(), this.plugin.getGeneratorManager(), this.plugin.getHologramManager())
                     .getInventory()
               );
               var5.playSound(var5.getLocation(), Sound.BLOCK_CHEST_OPEN, 0.8F, 1.2F);
               return true;
            }

            var5.openInventory(new ForgeGUI(this.plugin.getForgeSessionManager().getOrCreateSession(var5)).getInventory());
            var5.playSound(var5.getLocation(), Sound.BLOCK_ANVIL_USE, 0.8F, 1.2F);
            return true;
         }
      } else {
         if (var1 instanceof Player var4) {
            var4.openInventory(new GeneratorHubGUI(this.plugin).getInventory());
            var4.playSound(var4.getLocation(), Sound.BLOCK_BEACON_ACTIVATE, 0.7F, 1.4F);
         } else {
            var1.sendMessage(TextUtil.text("<gradient:#00f2fe:#4facfe><bold>=== GENERATOR SYSTEM COMMANDS ===</bold></gradient>"));
            var1.sendMessage(TextUtil.text("<yellow>/generators forge</yellow> - Open Creator Forge"));
            var1.sendMessage(TextUtil.text("<yellow>/generators settings</yellow> - Open Settings"));
            var1.sendMessage(TextUtil.text("<yellow>/generators economy</yellow> - Open Economy Manager"));
            var1.sendMessage(TextUtil.text("<yellow>/generators chest</yellow> - Open Vacuum Chest Creator"));
            var1.sendMessage(TextUtil.text("<yellow>/generators voucher</yellow> - Open Voucher Creator"));
            var1.sendMessage(TextUtil.text("<yellow>/generators presets</yellow> - Open Presets Browser"));
            var1.sendMessage(TextUtil.text("<yellow>/generators help</yellow> - Open Tutorial Guide"));
            var1.sendMessage(TextUtil.text("<yellow>/givegenerator <player> <preset> [amount]</yellow> - Give preset"));
         }

         return true;
      }
   }

   @NotNull
   public List<String> tabComplete(@NotNull CommandSender var1, @NotNull String var2, @NotNull String[] var3) {
      ArrayList var4 = new ArrayList();
      if (var3.length == 1) {
         String var5 = var3[0].toLowerCase(Locale.ROOT);

         for (String var6 : List.of("gui", "forge", "settings", "economy", "chest", "voucher", "presets", "help", "trust", "limit")) {
            if (var6.startsWith(var5)) {
               var4.add(var6);
            }
         }
      }

      return var4;
   }
}
