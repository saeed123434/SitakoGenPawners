package com.sitakogenpawners.command;

import com.sitakogenpawners.SitakoGenPawnersPlugin;
import com.sitakogenpawners.gui.SpawnerForgeGUI;
import com.sitakogenpawners.model.SpawnerForgeSession;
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

public class SpawnerForgeCommand extends Command implements CommandExecutor, TabCompleter {
   private final SitakoGenPawnersPlugin plugin;

   public SpawnerForgeCommand(SitakoGenPawnersPlugin var1) {
      super("spawnerforge");
      this.setDescription("Opens the 54-slot Mob Spawner Forge creator GUI");
      this.setUsage("/spawnerforge");
      this.setAliases(List.of("sf", "sforge", "mobspawnerforge"));
      this.plugin = var1;
   }

   public boolean onCommand(@NotNull CommandSender var1, @NotNull Command var2, @NotNull String var3, @NotNull String[] var4) {
      return this.execute(var1, var3, var4);
   }

   public boolean execute(@NotNull CommandSender var1, @NotNull String var2, @NotNull String[] var3) {
      if (var1 instanceof Player var4) {
         if (!var4.isOp()
            && !(var4.hasPermission("sitakogenpawners.admin") || var4.hasPermission("genpawners.admin"))
            && !var4.hasPermission("beacongenerators.admin")
            && !var4.hasPermission("zenithgenerators.admin")
            && !var4.hasPermission("genpawners.spawnerforge")
            && !var4.hasPermission("beacongenerators.spawnerforge")
            && !var4.hasPermission("zenithgenerators.spawnerforge")) {
            var4.sendMessage(TextUtil.text("<red>You do not have permission to use the Spawner Forge.</red>"));
            return true;
         } else {
            SpawnerForgeSession var5 = this.plugin.getSpawnerForgeSessionManager().getOrCreateSession(var4.getUniqueId());
            var4.openInventory(new SpawnerForgeGUI(var5).getInventory());
            var4.playSound(var4.getLocation(), Sound.BLOCK_ANVIL_USE, 0.8F, 1.2F);
            return true;
         }
      } else {
         var1.sendMessage(TextUtil.text("<red>Only players can open the Spawner Forge GUI.</red>"));
         return true;
      }
   }

   @Nullable
   public List<String> onTabComplete(@NotNull CommandSender var1, @NotNull Command var2, @NotNull String var3, @NotNull String[] var4) {
      return Collections.emptyList();
   }

   @NotNull
   public List<String> tabComplete(@NotNull CommandSender var1, @NotNull String var2, @NotNull String[] var3) {
      return Collections.emptyList();
   }
}
