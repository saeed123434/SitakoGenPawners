package com.sitakogenpawners.manager;

import com.sitakogenpawners.model.BeaconPreset;
import com.sitakogenpawners.model.GeneratorRecipe;
import com.sitakogenpawners.util.ItemFactory;
import com.sitakogenpawners.util.PDCUtil;
import com.sitakogenpawners.util.TextUtil;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;

public class PresetManager {
   private final Plugin plugin;
   private final ItemFactory itemFactory;
   private final PDCUtil pdcUtil;
   private final File file;
   private final Map<String, BeaconPreset> presets = new ConcurrentHashMap<>();

   public PresetManager(Plugin var1, ItemFactory var2, PDCUtil var3) {
      this.plugin = var1;
      this.itemFactory = var2;
      this.pdcUtil = var3;
      this.file = new File(var1.getDataFolder(), "presets.yml");
      this.load();
   }

   public void load() {
      this.presets.clear();
      if (!this.file.exists()) {
         this.save();
      } else {
         YamlConfiguration var1 = YamlConfiguration.loadConfiguration(this.file);
         if (var1.isConfigurationSection("presets")) {
            ConfigurationSection var2 = var1.getConfigurationSection("presets");

            for (String var3 : var2.getKeys(false)) {
               int var5 = var2.getInt(var3 + ".max_capacity", 1000);
               boolean var6 = var2.getBoolean(var3 + ".autosell", false);
               int var7 = var2.getInt(var3 + ".max_fuel", 1000);
               int var8 = var2.getInt(var3 + ".burn_rate", 1);
               List<String> var9 = var2.getStringList(var3 + ".recipes");
               ArrayList var10 = new ArrayList();

               for (String var11 : var9) {
                  try {
                     var10.add(GeneratorRecipe.parse(var11));
                  } catch (Exception var13) {
                  }
               }

               this.presets.put(var3.toLowerCase(Locale.ROOT), new BeaconPreset(var3, var5, var10, var6, var7, var8));
            }
         }
      }
   }

   public void save() {
      if (!this.plugin.getDataFolder().exists()) {
         this.plugin.getDataFolder().mkdirs();
      }

      YamlConfiguration var1 = new YamlConfiguration();

      for (BeaconPreset var2 : this.presets.values()) {
         String var4 = "presets." + var2.getName();
         var1.set(var4 + ".max_capacity", var2.getMaxCapacity());
         var1.set(var4 + ".autosell", var2.isAutoSellUnlocked());
         var1.set(var4 + ".max_fuel", var2.getMaxFuel());
         var1.set(var4 + ".burn_rate", var2.getBurnRate());
         ArrayList var5 = new ArrayList();

         for (GeneratorRecipe var6 : var2.getRecipes()) {
            var5.add(var6.serialize());
         }

         var1.set(var4 + ".recipes", var5);
      }

      try {
         var1.save(this.file);
      } catch (IOException var8) {
         this.plugin.getLogger().warning("Failed to save presets.yml: " + var8.getMessage());
      }
   }

   public BeaconPreset getPreset(String var1) {
      return var1 == null ? null : this.presets.get(var1.toLowerCase(Locale.ROOT));
   }

   public Collection<BeaconPreset> getAllPresets() {
      return Collections.unmodifiableCollection(this.presets.values());
   }

   public void savePreset(String var1, int var2, List<GeneratorRecipe> var3, boolean var4) {
      this.savePreset(var1, var2, var3, var4, 1000, 1);
   }

   public void savePreset(String var1, int var2, List<GeneratorRecipe> var3, boolean var4, int var5, int var6) {
      if (var1 != null && !var1.isBlank() && var3 != null && !var3.isEmpty()) {
         this.presets.put(var1.toLowerCase(Locale.ROOT), new BeaconPreset(var1, var2, var3, var4, var5, var6));
         this.save();
      }
   }

   public boolean savePresetFromItem(String var1, ItemStack var2, boolean var3) {
      if (var2 != null && this.pdcUtil.isGenerator(var2)) {
         int var4 = this.pdcUtil.getMaxCapacity(var2);
         List var5 = this.pdcUtil.getRecipes(var2);
         if (var5.isEmpty()) {
            return false;
         } else {
            int var6 = this.pdcUtil.getMaxFuel(var2);
            int var7 = this.pdcUtil.getBurnRate(var2);
            this.savePreset(var1, var4, var5, var3, var6, var7);
            return true;
         }
      } else {
         return false;
      }
   }

   public boolean deletePreset(String var1) {
      if (var1 == null) {
         return false;
      } else {
         boolean var2 = this.presets.remove(var1.toLowerCase(Locale.ROOT)) != null;
         if (var2) {
            this.save();
         }

         return var2;
      }
   }

   public boolean givePreset(CommandSender var1, Player var2, String var3, int var4) {
      BeaconPreset var5 = this.getPreset(var3);
      if (var5 == null) {
         var1.sendMessage(TextUtil.text("<red>✖ Unknown beacon preset '<yellow>" + var3 + "</yellow>'.</red>"));
         return false;
      } else {
         int var6 = Math.max(1, var4);
         ItemStack var7 = this.itemFactory
            .createBeacon(var5.getMaxCapacity(), var5.getRecipes(), var5.isAutoSellUnlocked(), 0L, 0, var5.getMaxFuel(), var5.getBurnRate());
         var7.setAmount(var6);
         HashMap<Integer, ItemStack> var8 = var2.getInventory().addItem(new ItemStack[]{var7});
         if (!var8.isEmpty()) {
            for (ItemStack var9 : var8.values()) {
               var2.getWorld().dropItemNaturally(var2.getLocation(), var9);
            }

            var2.sendMessage(TextUtil.text("<yellow>Your inventory was full! " + var6 + "x " + var5.getName() + " Beacon dropped at your feet.</yellow>"));
         } else {
            var2.sendMessage(TextUtil.text("<green>✔ Received <gold><bold>" + var6 + "x " + var5.getName() + " Beacon Generator</bold></gold>!</green>"));
         }

         var1.sendMessage(
            TextUtil.text(
               "<green>✔ Gave <white>"
                  + var6
                  + "x</white> <gold><bold>"
                  + var5.getName()
                  + "</bold></gold> beacon to <yellow>"
                  + var2.getName()
                  + "</yellow>!</green>"
            )
         );
         return true;
      }
   }

   public PDCUtil getPdcUtil() {
      return this.pdcUtil;
   }
}
