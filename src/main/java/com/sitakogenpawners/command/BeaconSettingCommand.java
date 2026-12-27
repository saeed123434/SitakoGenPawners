package com.sitakogenpawners.command;

import com.sitakogenpawners.display.HologramManager;
import com.sitakogenpawners.gui.BeaconSettingsGUI;
import com.sitakogenpawners.manager.GeneratorManager;
import com.sitakogenpawners.manager.PriceManager;
import com.sitakogenpawners.util.TextUtil;
import java.util.Collections;
import java.util.List;
import org.bukkit.Sound;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class BeaconSettingCommand extends Command implements CommandExecutor, TabCompleter {
   private final Plugin plugin;
   private final PriceManager priceManager;
   private final GeneratorManager generatorManager;
   private final HologramManager hologramManager;

   public BeaconSettingCommand(Plugin var1, PriceManager var2, GeneratorManager var3, HologramManager var4) {
      super("gensetting");
      this.setDescription("Opens the 2-page Generator Settings & Price Manager GUI (OP-Only)");
      this.setUsage("/gensetting");
      this.setAliases(List.of("gs", "gsetting", "setting", "settings", "beaconsetting", "bs"));
      this.plugin = var1;
      this.priceManager = var2;
      this.generatorManager = var3;
      this.hologramManager = var4;
   }

   public BeaconSettingCommand(Plugin var1, PriceManager var2, GeneratorManager var3) {
      this(var1, var2, var3, null);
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
      } else if (var1 instanceof Player var4) {
         var4.openInventory(new BeaconSettingsGUI(this.plugin, this.priceManager, this.generatorManager, this.hologramManager).getInventory());
         var4.playSound(var4.getLocation(), Sound.BLOCK_CHEST_OPEN, 0.8F, 1.2F);
         var4.sendMessage(
            TextUtil.text("<dark_aqua>Opened the <gradient:#a18cd1:#fbc2eb><bold>System Settings & Prices</bold></gradient> manager!</dark_aqua>")
         );
         return true;
      } else {
         var1.sendMessage(TextUtil.text("<red>✖ This command can only be executed by players in-game.</red>"));
         return true;
      }
   }

   @NotNull
   public List<String> tabComplete(@NotNull CommandSender var1, @NotNull String var2, @NotNull String[] var3) {
      return Collections.emptyList();
   }
}
