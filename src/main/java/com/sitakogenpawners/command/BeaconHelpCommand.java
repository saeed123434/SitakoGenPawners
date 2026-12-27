package com.sitakogenpawners.command;

import com.sitakogenpawners.gui.BeaconHelpGUI;
import com.sitakogenpawners.integration.VaultHook;
import com.sitakogenpawners.manager.ForgeSessionManager;
import com.sitakogenpawners.manager.GeneratorManager;
import com.sitakogenpawners.manager.PriceManager;
import com.sitakogenpawners.util.TextUtil;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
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

public class BeaconHelpCommand extends Command implements CommandExecutor, TabCompleter {
   private final Plugin plugin;
   private final ForgeSessionManager sessionManager;
   private final PriceManager priceManager;
   private final GeneratorManager generatorManager;
   private final VaultHook vaultHook;

   public BeaconHelpCommand(Plugin var1, ForgeSessionManager var2, PriceManager var3, GeneratorManager var4, VaultHook var5) {
      super("genhelp");
      this.setDescription("Directly opens the interactive tutorial guide GUI (OP-Only)");
      this.setUsage("/genhelp [chat]");
      this.setAliases(List.of("gphelp", "gh", "ghelp", "help", "beaconhelp", "bh", "bhelp"));
      this.plugin = var1;
      this.sessionManager = var2;
      this.priceManager = var3;
      this.generatorManager = var4;
      this.vaultHook = var5;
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
         && !var1.hasPermission("zenithgenerators.admin")
         && !var1.hasPermission("beacongenerators.admin")) {
         var1.sendMessage(TextUtil.text("<red>✖ You must be a server Operator (OP) to use this command!</red>"));
         return true;
      } else if (var3.length > 0 && var3[0].equalsIgnoreCase("chat")) {
         sendChatHelp(var1);
         if (var1 instanceof Player var5) {
            var5.playSound(var5.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 0.8F, 1.2F);
         }

         return true;
      } else {
         if (var1 instanceof Player var4 && this.plugin != null) {
            var4.openInventory(new BeaconHelpGUI(this.plugin, this.sessionManager, this.priceManager, this.generatorManager, this.vaultHook).getInventory());
            var4.playSound(var4.getLocation(), Sound.ITEM_BOOK_PAGE_TURN, 0.8F, 1.2F);
            return true;
         }

         sendChatHelp(var1);
         return true;
      }
   }

   public static void sendChatHelp(CommandSender var0) {
      var0.sendMessage(TextUtil.text(" "));
      var0.sendMessage(TextUtil.text("<gradient:#00f2fe:#4facfe><bold>✦ ⚡ GENPAWNERS — MASTER OPERATOR GUIDE ⚡ ✦</bold></gradient>"));
      var0.sendMessage(TextUtil.text("<dark_gray>━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━</dark_gray>"));
      var0.sendMessage(TextUtil.text("<gray>Modular generator & mob spawner engine created by saeed1389.</gray>"));
      var0.sendMessage(
         TextUtil.text(
            " <click:run_command:/genhelp><hover:show_text:'<gold>Click to open the interactive 54-slot Tutorial GUI</gold>'><yellow><bold>▶ [CLICK HERE TO OPEN INTERACTIVE GUIDE GUI]</bold></yellow></click>"
         )
      );
      var0.sendMessage(TextUtil.text(" "));
      var0.sendMessage(TextUtil.text("<aqua><bold>✦ 1. CORE OPERATOR COMMANDS (OP-ONLY):</bold></aqua>"));
      var0.sendMessage(
         TextUtil.text(
            " <white>• <yellow>/generators</yellow> (or <yellow>/gen</yellow>)</white> <click:run_command:/generators><hover:show_text:'<green>Click to open Master Hub</green>'><gold><bold>[MASTER HUB]</bold></gold></click>"
         )
      );
      var0.sendMessage(TextUtil.text("   <gray>Unified Control Center for all generator systems & GUIs.</gray>"));
      var0.sendMessage(
         TextUtil.text(
            " <white>• <yellow>/genforge</yellow> (or <yellow>/forge</yellow>)</white> <click:run_command:/genforge><hover:show_text:'<green>Click to run /genforge</green>'><aqua><bold>[OPEN FORGE]</bold></aqua></click>"
         )
      );
      var0.sendMessage(TextUtil.text("   <gray>2-Page Creator Forge: drops & capacity (P1), fuel & burn rates (P2).</gray>"));
      var0.sendMessage(
         TextUtil.text(
            " <white>• <yellow>/gensetting</yellow> (or <yellow>/settings</yellow>)</white> <click:run_command:/gensetting><hover:show_text:'<green>Click to run /gensetting</green>'><light_purple><bold>[OPEN SETTINGS]</bold></light_purple></click>"
         )
      );
      var0.sendMessage(TextUtil.text("   <gray>Chunk limits, render distance, fast mining, delivery & protection.</gray>"));
      var0.sendMessage(
         TextUtil.text(
            " <white>• <yellow>/geneconomy</yellow> (or <yellow>/economy</yellow>)</white> <click:run_command:/geneconomy><hover:show_text:'<green>Click to run /geneconomy</green>'><green><bold>[OPEN ECONOMY]</bold></green></click>"
         )
      );
      var0.sendMessage(TextUtil.text("   <gray>Manage sell valuations and item pricing for Vault payouts.</gray>"));
      var0.sendMessage(
         TextUtil.text(
            " <white>• <yellow>/genfuel</yellow> (or <yellow>/fuel</yellow>)</white> <click:run_command:/genfuel><hover:show_text:'<green>Click to run /genfuel</green>'><red><bold>[FUEL & BATTERY]</bold></red></click>"
         )
      );
      var0.sendMessage(TextUtil.text("   <gray>Fuel settings, battery forge & /genfuel give distribution.</gray>"));
      var0.sendMessage(TextUtil.text(" <white>• <yellow>/givegenerator <player> <preset> [amount]</yellow></white>"));
      var0.sendMessage(TextUtil.text("   <gray>Gives saved preset generators to players (Store ready).</gray>"));
      var0.sendMessage(TextUtil.text(" <white>• <yellow>/gentrust <add|remove|list> <player></yellow></white>"));
      var0.sendMessage(TextUtil.text("   <gray>Trusts teammates to access and collect from your units.</gray>"));
      var0.sendMessage(TextUtil.text("<dark_gray>━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━</dark_gray>"));
      var0.sendMessage(TextUtil.text("<gray>SitakoGenPawners Suite • Developed by <gold><bold>saeed1389</bold></gold></gray>"));
   }

   @NotNull
   public List<String> tabComplete(@NotNull CommandSender var1, @NotNull String var2, @NotNull String[] var3) {
      if (!var1.isOp()) {
         return Collections.emptyList();
      } else {
         return var3.length == 1 ? (List)StringUtil.copyPartialMatches(var3[0], List.of("gui"), new ArrayList()) : Collections.emptyList();
      }
   }
}
