package com.sitakogenpawners.manager;

import com.sitakogenpawners.model.SpawnerPreset;
import com.sitakogenpawners.util.ItemFactory;
import com.sitakogenpawners.util.PDCUtil;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.EntityType;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;

public class SpawnerPresetManager {
   private final Plugin plugin;
   private final ItemFactory itemFactory;
   private final PDCUtil pdcUtil;
   private final File file;
   private final Map<String, SpawnerPreset> presets = new ConcurrentHashMap<>();

   public SpawnerPresetManager(Plugin var1, ItemFactory var2, PDCUtil var3) {
      this.plugin = var1;
      this.itemFactory = var2;
      this.pdcUtil = var3;
      this.file = new File(var1.getDataFolder(), "spawner_presets.yml");
      this.load();
   }

   public void load() {
      this.presets.clear();
      if (!this.file.exists()) {
         this.createDefaults();
      } else {
         YamlConfiguration var1 = YamlConfiguration.loadConfiguration(this.file);
         ConfigurationSection var2 = var1.getConfigurationSection("presets");
         if (var2 != null) {
            for (String var3 : var2.getKeys(false)) {
               ConfigurationSection var5 = var2.getConfigurationSection(var3);
               if (var5 != null) {
                  SpawnerPreset var6 = SpawnerPreset.loadFromConfig(var3, var5);
                  if (var6 != null) {
                     this.presets.put(var3.toLowerCase(), var6);
                  }
               }
            }
         }

         this.plugin.getLogger().info("Loaded " + this.presets.size() + " spawner presets.");
      }
   }

   public void save() {
      YamlConfiguration var1 = new YamlConfiguration();
      ConfigurationSection var2 = var1.createSection("presets");

      for (SpawnerPreset var3 : this.presets.values()) {
         ConfigurationSection var5 = var2.createSection(var3.getId());
         var3.saveToConfig(var5);
      }

      try {
         var1.save(this.file);
      } catch (IOException var6) {
         this.plugin.getLogger().severe("Could not save spawner_presets.yml: " + var6.getMessage());
      }
   }

   private void createDefaults() {
      ArrayList var1 = new ArrayList();
      var1.add(new ItemStack(Material.GOLD_NUGGET, 2));
      var1.add(new ItemStack(Material.GOLD_INGOT, 1));
      SpawnerPreset var2 = new SpawnerPreset("piglin_default", "Piglin Spawner", EntityType.PIGLIN, 5, 1, 1, var1);
      this.presets.put("piglin_default", var2);
      ArrayList var3 = new ArrayList();
      var3.add(new ItemStack(Material.BEEF, 2));
      var3.add(new ItemStack(Material.LEATHER, 1));
      SpawnerPreset var4 = new SpawnerPreset("cow_default", "Cow Spawner", EntityType.COW, 5, 1, 1, var3);
      this.presets.put("cow_default", var4);
      ArrayList var5 = new ArrayList();
      var5.add(new ItemStack(Material.BLAZE_ROD, 1));
      SpawnerPreset var6 = new SpawnerPreset("blaze_default", "Blaze Spawner", EntityType.BLAZE, 5, 1, 1, var5);
      this.presets.put("blaze_default", var6);
      this.save();
   }

   public SpawnerPreset getPreset(String var1) {
      return var1 != null ? this.presets.get(var1.toLowerCase()) : null;
   }

   public Collection<SpawnerPreset> getAllPresets() {
      return Collections.unmodifiableCollection(this.presets.values());
   }

   public void setPreset(SpawnerPreset var1) {
      if (var1 != null) {
         this.presets.put(var1.getId().toLowerCase(), var1);
         this.save();
      }
   }

   public boolean removePreset(String var1) {
      if (var1 != null && this.presets.remove(var1.toLowerCase()) != null) {
         this.save();
         return true;
      } else {
         return false;
      }
   }

   public ItemStack createPresetSpawnerItem(String var1) {
      SpawnerPreset var2 = this.getPreset(var1);
      return var2 == null
         ? null
         : this.itemFactory
            .createSpawner(var2.getMobType(), var2.getIntervalSeconds(), var2.getMobsPerCycle(), var2.getStackCount(), var2.getMobHealth(), var2.getDrops());
   }
}
