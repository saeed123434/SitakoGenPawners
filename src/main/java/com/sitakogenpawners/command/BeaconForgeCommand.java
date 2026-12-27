package com.sitakogenpawners.command;

import com.sitakogenpawners.gui.ForgeGUI;
import com.sitakogenpawners.manager.ForgeSessionManager;
import com.sitakogenpawners.model.ForgeSession;
import com.sitakogenpawners.util.TextUtil;
import java.util.Collections;
import java.util.List;
import org.bukkit.Sound;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class BeaconForgeCommand extends Command implements CommandExecutor, TabCompleter {
   private final ForgeSessionManager sessionManager;

   public BeaconForgeCommand(ForgeSessionManager var1) {
      super("genforge");
      this.setDescription("Opens the 54-slot Generator Forge to configure and forge custom generators");
      this.setUsage("/genforge");
      this.setAliases(List.of("gf", "gforge", "forge", "beaconforge", "bf"));
      this.sessionManager = var1;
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
         ForgeSession var5 = this.sessionManager.getOrCreateSession(var4);
         var4.openInventory(new ForgeGUI(var5).getInventory());
         var4.playSound(var4.getLocation(), Sound.BLOCK_CHEST_OPEN, 0.8F, 1.2F);
         var4.sendMessage(TextUtil.text("<dark_aqua>Opened the <gradient:#00f2fe:#4facfe><bold>Beacon Forge</bold></gradient>!</dark_aqua>"));
         return true;
      } else {
         var1.sendMessage(TextUtil.text("<red>✖ The Beacon Forge GUI can only be opened by players in-game.</red>"));
         return true;
      }
   }

   @NotNull
   public List<String> tabComplete(@NotNull CommandSender var1, @NotNull String var2, @NotNull String[] var3) {
      return Collections.emptyList();
   }
}
