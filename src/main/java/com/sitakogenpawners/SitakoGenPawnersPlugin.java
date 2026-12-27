package com.sitakogenpawners;

import com.sitakogenpawners.command.BeaconEconomyCommand;
import com.sitakogenpawners.command.BeaconForgeCommand;
import com.sitakogenpawners.command.BeaconHelpCommand;
import com.sitakogenpawners.command.BeaconLimitCommand;
import com.sitakogenpawners.command.BeaconSettingCommand;
import com.sitakogenpawners.command.BeaconTrustCommand;
import com.sitakogenpawners.command.GenFuelCommand;
import com.sitakogenpawners.command.GeneratorsCommand;
import com.sitakogenpawners.command.GiveBeaconCommand;
import com.sitakogenpawners.command.GiveSpawnerCommand;
import com.sitakogenpawners.command.SpawnerForgeCommand;
import com.sitakogenpawners.display.HologramManager;
import com.sitakogenpawners.integration.VaultHook;
import com.sitakogenpawners.listener.ForgeListener;
import com.sitakogenpawners.listener.GeneratorListener;
import com.sitakogenpawners.listener.SpawnerMobListener;
import com.sitakogenpawners.manager.ChestManager;
import com.sitakogenpawners.manager.ForgeSessionManager;
import com.sitakogenpawners.manager.GeneratorManager;
import com.sitakogenpawners.manager.PresetManager;
import com.sitakogenpawners.manager.PriceManager;
import com.sitakogenpawners.manager.SpawnerForgeSessionManager;
import com.sitakogenpawners.manager.SpawnerManager;
import com.sitakogenpawners.manager.SpawnerPresetManager;
import com.sitakogenpawners.util.ItemFactory;
import com.sitakogenpawners.util.PDCUtil;
import java.util.List;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class SitakoGenPawnersPlugin extends JavaPlugin {
   private static SitakoGenPawnersPlugin instance;
   private PDCUtil pdcUtil;
   private ItemFactory itemFactory;
   private HologramManager hologramManager;
   private GeneratorManager generatorManager;
   private ChestManager chestManager;
   private PresetManager presetManager;
   private SpawnerManager spawnerManager;
   private SpawnerPresetManager spawnerPresetManager;
   private SpawnerForgeSessionManager spawnerForgeSessionManager;
   private VaultHook vaultHook;
   private PriceManager priceManager;
   private ForgeSessionManager forgeSessionManager;
   private GeneratorsCommand generatorsCommand;
   private BeaconForgeCommand beaconForgeCommand;
   private BeaconSettingCommand beaconSettingCommand;
   private BeaconEconomyCommand beaconEconomyCommand;
   private BeaconHelpCommand beaconHelpCommand;
   private GiveBeaconCommand giveBeaconCommand;
   private BeaconTrustCommand beaconTrustCommand;
   private BeaconLimitCommand beaconLimitCommand;
   private SpawnerForgeCommand spawnerForgeCommand;
   private GiveSpawnerCommand giveSpawnerCommand;

   public static SitakoGenPawnersPlugin getInstance() {
      return instance != null ? instance : (SitakoGenPawnersPlugin)getPlugin(SitakoGenPawnersPlugin.class);
   }

   public void onEnable() {
      instance = this;
      this.saveDefaultConfig();
      this.pdcUtil = new PDCUtil(this);
      this.itemFactory = new ItemFactory(this.pdcUtil);
      this.hologramManager = new HologramManager();
      this.generatorManager = new GeneratorManager(this, this.hologramManager, this.pdcUtil);
      this.chestManager = new ChestManager(this, this.hologramManager, this.pdcUtil);
      this.presetManager = new PresetManager(this, this.itemFactory, this.pdcUtil);
      this.vaultHook = new VaultHook(this);
      this.priceManager = new PriceManager(this);
      this.forgeSessionManager = new ForgeSessionManager();
      this.spawnerForgeSessionManager = new SpawnerForgeSessionManager();
      this.spawnerPresetManager = new SpawnerPresetManager(this, this.itemFactory, this.pdcUtil);
      this.spawnerManager = new SpawnerManager(this, this.pdcUtil, this.itemFactory);
      this.generatorManager.setChestManager(this.chestManager);
      this.chestManager.setGeneratorManager(this.generatorManager);
      this.generatorManager.setVaultHook(this.vaultHook);
      this.generatorManager.setPriceManager(this.priceManager);
      int var1 = this.getConfig().getInt("rendering.chunk-radius", 3);
      this.hologramManager.setChunkRenderDistance(var1);
      this.generatorsCommand = new GeneratorsCommand(this);
      PluginCommand var2 = this.getCommand("generators");
      if (var2 != null) {
         var2.setPermission(null);
         var2.setExecutor(this.generatorsCommand);
         var2.setTabCompleter(this.generatorsCommand);
      } else {
         this.getServer().getCommandMap().register("zenithgenerators", this.generatorsCommand);
         this.getServer().getCommandMap().register("beacongenerators", this.generatorsCommand);
      }

      this.beaconForgeCommand = new BeaconForgeCommand(this.forgeSessionManager);
      PluginCommand var3 = this.getCommand("genforge");
      if (var3 == null) {
         var3 = this.getCommand("zenithforge");
      }

      if (var3 == null) {
         var3 = this.getCommand("beaconforge");
      }

      if (var3 != null) {
         var3.setPermission(null);
         var3.setExecutor(this.beaconForgeCommand);
         var3.setTabCompleter(this.beaconForgeCommand);
      } else {
         this.getServer().getCommandMap().register("zenithgenerators", this.beaconForgeCommand);
      }

      this.beaconSettingCommand = new BeaconSettingCommand(this, this.priceManager, this.generatorManager, this.hologramManager);
      PluginCommand var4 = this.getCommand("gensetting");
      if (var4 == null) {
         var4 = this.getCommand("zenithsetting");
      }

      if (var4 == null) {
         var4 = this.getCommand("beaconsetting");
      }

      if (var4 != null) {
         var4.setPermission(null);
         var4.setExecutor(this.beaconSettingCommand);
         var4.setTabCompleter(this.beaconSettingCommand);
      } else {
         this.getServer().getCommandMap().register("zenithgenerators", this.beaconSettingCommand);
      }

      this.beaconEconomyCommand = new BeaconEconomyCommand(this, this.priceManager, this.vaultHook, this.forgeSessionManager);
      PluginCommand var5 = this.getCommand("geneconomy");
      if (var5 == null) {
         var5 = this.getCommand("zenitheconomy");
      }

      if (var5 == null) {
         var5 = this.getCommand("beaconeconomy");
      }

      if (var5 != null) {
         var5.setPermission(null);
         var5.setExecutor(this.beaconEconomyCommand);
         var5.setTabCompleter(this.beaconEconomyCommand);
      } else {
         this.getServer().getCommandMap().register("zenithgenerators", this.beaconEconomyCommand);
      }

      this.beaconHelpCommand = new BeaconHelpCommand(this, this.forgeSessionManager, this.priceManager, this.generatorManager, this.vaultHook);
      PluginCommand var6 = this.getCommand("genhelp");
      if (var6 == null) {
         var6 = this.getCommand("zenithhelp");
      }

      if (var6 == null) {
         var6 = this.getCommand("beaconhelp");
      }

      if (var6 != null) {
         var6.setPermission(null);
         var6.setExecutor(this.beaconHelpCommand);
         var6.setTabCompleter(this.beaconHelpCommand);
      } else {
         this.getServer().getCommandMap().register("zenithgenerators", this.beaconHelpCommand);
      }

      this.giveBeaconCommand = new GiveBeaconCommand(this.presetManager);
      PluginCommand var7 = this.getCommand("givegenerator");
      if (var7 == null) {
         var7 = this.getCommand("givezenith");
      }

      if (var7 == null) {
         var7 = this.getCommand("givebeacon");
      }

      if (var7 != null) {
         var7.setPermission(null);
         var7.setExecutor(this.giveBeaconCommand);
         var7.setTabCompleter(this.giveBeaconCommand);
      } else {
         this.getServer().getCommandMap().register("zenithgenerators", this.giveBeaconCommand);
      }

      this.beaconTrustCommand = new BeaconTrustCommand(this.generatorManager, this.chestManager);
      PluginCommand var8 = this.getCommand("gentrust");
      if (var8 == null) {
         var8 = this.getCommand("zenithtrust");
      }

      if (var8 == null) {
         var8 = this.getCommand("beacontrust");
      }

      if (var8 != null) {
         var8.setPermission(null);
         var8.setExecutor(this.beaconTrustCommand);
         var8.setTabCompleter(this.beaconTrustCommand);
      } else {
         this.getServer().getCommandMap().register("zenithgenerators", this.beaconTrustCommand);
      }

      this.beaconLimitCommand = new BeaconLimitCommand(this.generatorManager);
      PluginCommand var9 = this.getCommand("genlimit");
      if (var9 == null) {
         var9 = this.getCommand("zenithlimit");
      }

      if (var9 == null) {
         var9 = this.getCommand("beaconlimit");
      }

      if (var9 != null) {
         var9.setPermission(null);
         var9.setExecutor(this.beaconLimitCommand);
         var9.setTabCompleter(this.beaconLimitCommand);
      } else {
         this.getServer().getCommandMap().register("zenithgenerators", this.beaconLimitCommand);
      }

      GenFuelCommand var10 = new GenFuelCommand(this);
      PluginCommand var11 = this.getCommand("genfuel");
      if (var11 == null) {
         var11 = this.getCommand("zenithfuel");
      }

      if (var11 == null) {
         var11 = this.getCommand("fuel");
      }

      if (var11 != null) {
         var11.setPermission(null);
         var11.setExecutor(var10);
         var11.setTabCompleter(var10);
      } else {
         this.getServer().getCommandMap().register("zenithgenerators", var10);
      }

      this.spawnerForgeCommand = new SpawnerForgeCommand(this);
      PluginCommand var12 = this.getCommand("spawnerforge");
      if (var12 != null) {
         var12.setPermission(null);
         var12.setExecutor(this.spawnerForgeCommand);
         var12.setTabCompleter(this.spawnerForgeCommand);
      } else {
         this.getServer().getCommandMap().register("zenithgenerators", this.spawnerForgeCommand);
      }

      this.giveSpawnerCommand = new GiveSpawnerCommand(this);
      PluginCommand var13 = this.getCommand("givespawner");
      if (var13 != null) {
         var13.setPermission(null);
         var13.setExecutor(this.giveSpawnerCommand);
         var13.setTabCompleter(this.giveSpawnerCommand);
      } else {
         this.getServer().getCommandMap().register("zenithgenerators", this.giveSpawnerCommand);
      }

      GeneratorListener var14 = new GeneratorListener(
         this.generatorManager, this.hologramManager, this.pdcUtil, this.itemFactory, this.vaultHook, this.priceManager, this
      );
      var14.setChestManager(this.chestManager);
      this.getServer().getPluginManager().registerEvents(var14, this);
      this.getServer().getPluginManager().registerEvents(new ForgeListener(this, this.forgeSessionManager, this.itemFactory, this.priceManager), this);
      this.getServer().getPluginManager().registerEvents(new SpawnerMobListener(this, this.spawnerManager, this.pdcUtil, this.itemFactory), this);
      this.chestManager.start();
      this.generatorManager.start();
      this.spawnerManager.start();
      this.getLogger().info("SitakoGenPawners v" + this.getPluginMeta().getVersion() + " successfully enabled!");
   }

   public boolean onCommand(@NotNull CommandSender var1, @NotNull Command var2, @NotNull String var3, @NotNull String[] var4) {
      String var5 = var2.getName().toLowerCase();
      if ((var5.equals("beaconforge") || var5.equals("bf") || var5.equals("zenithforge") || var5.equals("zf")) && this.beaconForgeCommand != null) {
         return this.beaconForgeCommand.execute(var1, var3, var4);
      } else if ((var5.equals("beaconsetting") || var5.equals("bs") || var5.equals("zenithsetting") || var5.equals("zs")) && this.beaconSettingCommand != null) {
         return this.beaconSettingCommand.execute(var1, var3, var4);
      } else if ((var5.equals("beaconeconomy") || var5.equals("be") || var5.equals("zenitheconomy") || var5.equals("ze")) && this.beaconEconomyCommand != null) {
         return this.beaconEconomyCommand.execute(var1, var3, var4);
      } else if ((var5.equals("beaconhelp") || var5.equals("bh") || var5.equals("bhelp") || var5.equals("zenithhelp") || var5.equals("zh"))
         && this.beaconHelpCommand != null) {
         return this.beaconHelpCommand.execute(var1, var3, var4);
      } else if ((var5.equals("givebeacon") || var5.equals("gb") || var5.equals("givezenith") || var5.equals("gz")) && this.giveBeaconCommand != null) {
         return this.giveBeaconCommand.execute(var1, var3, var4);
      } else if ((var5.equals("beacontrust") || var5.equals("btrust") || var5.equals("zenithtrust") || var5.equals("ztrust"))
         && this.beaconTrustCommand != null) {
         return this.beaconTrustCommand.execute(var1, var3, var4);
      } else if ((var5.equals("beaconlimit") || var5.equals("blimit") || var5.equals("zenithlimit") || var5.equals("zlimit"))
         && this.beaconLimitCommand != null) {
         return this.beaconLimitCommand.execute(var1, var3, var4);
      } else if ((var5.equals("spawnerforge") || var5.equals("sf") || var5.equals("sforge") || var5.equals("zenithspawnerforge") || var5.equals("zsf"))
         && this.spawnerForgeCommand != null) {
         return this.spawnerForgeCommand.execute(var1, var3, var4);
      } else {
         return (var5.equals("givespawner") || var5.equals("gspawner") || var5.equals("givezenithspawner")) && this.giveSpawnerCommand != null
            ? this.giveSpawnerCommand.execute(var1, var3, var4)
            : false;
      }
   }

   @Nullable
   public List<String> onTabComplete(@NotNull CommandSender var1, @NotNull Command var2, @NotNull String var3, @NotNull String[] var4) {
      String var5 = var2.getName().toLowerCase();
      if ((var5.equals("beaconforge") || var5.equals("bf") || var5.equals("zenithforge") || var5.equals("zf")) && this.beaconForgeCommand != null) {
         return this.beaconForgeCommand.tabComplete(var1, var3, var4);
      } else if ((var5.equals("beaconsetting") || var5.equals("bs") || var5.equals("zenithsetting") || var5.equals("zs")) && this.beaconSettingCommand != null) {
         return this.beaconSettingCommand.tabComplete(var1, var3, var4);
      } else if ((var5.equals("beaconeconomy") || var5.equals("be") || var5.equals("zenitheconomy") || var5.equals("ze")) && this.beaconEconomyCommand != null) {
         return this.beaconEconomyCommand.tabComplete(var1, var3, var4);
      } else if ((var5.equals("beaconhelp") || var5.equals("bh") || var5.equals("bhelp") || var5.equals("zenithhelp") || var5.equals("zh"))
         && this.beaconHelpCommand != null) {
         return this.beaconHelpCommand.tabComplete(var1, var3, var4);
      } else if ((var5.equals("givebeacon") || var5.equals("gb") || var5.equals("givezenith") || var5.equals("gz")) && this.giveBeaconCommand != null) {
         return this.giveBeaconCommand.tabComplete(var1, var3, var4);
      } else if ((var5.equals("beacontrust") || var5.equals("btrust") || var5.equals("zenithtrust") || var5.equals("ztrust"))
         && this.beaconTrustCommand != null) {
         return this.beaconTrustCommand.tabComplete(var1, var3, var4);
      } else if ((var5.equals("beaconlimit") || var5.equals("blimit") || var5.equals("zenithlimit") || var5.equals("zlimit"))
         && this.beaconLimitCommand != null) {
         return this.beaconLimitCommand.tabComplete(var1, var3, var4);
      } else if ((var5.equals("spawnerforge") || var5.equals("sf") || var5.equals("sforge") || var5.equals("zenithspawnerforge") || var5.equals("zsf"))
         && this.spawnerForgeCommand != null) {
         return this.spawnerForgeCommand.tabComplete(var1, var3, var4);
      } else {
         return (var5.equals("givespawner") || var5.equals("gspawner") || var5.equals("givezenithspawner")) && this.giveSpawnerCommand != null
            ? this.giveSpawnerCommand.tabComplete(var1, var3, var4)
            : null;
      }
   }

   public void onDisable() {
      if (this.generatorManager != null) {
         this.generatorManager.stop();
      }

      if (this.spawnerManager != null) {
         this.spawnerManager.stop();
      }

      if (this.chestManager != null) {
         this.chestManager.stop();
      }

      if (this.presetManager != null) {
         this.presetManager.save();
      }

      if (this.spawnerPresetManager != null) {
         this.spawnerPresetManager.save();
      }

      if (this.priceManager != null) {
         this.priceManager.save();
      }

      this.getLogger().info("SitakoGenPawners successfully disabled!");
   }

   public PDCUtil getPdcUtil() {
      return this.pdcUtil;
   }

   public ItemFactory getItemFactory() {
      return this.itemFactory;
   }

   public HologramManager getHologramManager() {
      return this.hologramManager;
   }

   public PriceManager getPriceManager() {
      return this.priceManager;
   }

   public GeneratorManager getGeneratorManager() {
      return this.generatorManager;
   }

   public ChestManager getChestManager() {
      return this.chestManager;
   }

   public PresetManager getPresetManager() {
      return this.presetManager;
   }

   public VaultHook getVaultHook() {
      return this.vaultHook;
   }

   public ForgeSessionManager getForgeSessionManager() {
      return this.forgeSessionManager;
   }

   public GeneratorsCommand getGeneratorsCommand() {
      return this.generatorsCommand;
   }

   public SpawnerManager getSpawnerManager() {
      return this.spawnerManager;
   }

   public SpawnerPresetManager getSpawnerPresetManager() {
      return this.spawnerPresetManager;
   }

   public SpawnerForgeSessionManager getSpawnerForgeSessionManager() {
      return this.spawnerForgeSessionManager;
   }
}
