package com.sitakogenpawners.manager;

import com.sitakogenpawners.model.GeneratorRecipe;
import java.io.File;
import java.io.IOException;
import java.lang.reflect.Method;
import java.util.Base64;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;

public class PriceManager {
   private final Plugin plugin;
   private final File file;
   private final Map<Material, Double> prices = new ConcurrentHashMap<>();
   private final Map<String, PriceManager.CustomPriceEntry> customPrices = new ConcurrentHashMap<>();
   private static final Map<Material, Double> DEFAULT_PRICES = new LinkedHashMap<>();

   // Live SitakoShop reflection bridge (zero hard dependency, 100% live shop-synced sell prices!)
   private volatile boolean shopBridgeLogged = false;
   private volatile Method cachedGetShopManager;
   private volatile Method cachedFindBestSellLookup;
   private volatile Method cachedUnitPrice;

   static {
      DEFAULT_PRICES.put(Material.DIAMOND, 50.0);
      DEFAULT_PRICES.put(Material.NETHERITE_INGOT, 200.0);
      DEFAULT_PRICES.put(Material.EMERALD, 30.0);
      DEFAULT_PRICES.put(Material.GOLD_INGOT, 15.0);
      DEFAULT_PRICES.put(Material.IRON_INGOT, 5.0);
      DEFAULT_PRICES.put(Material.COAL, 1.0);
      DEFAULT_PRICES.put(Material.REDSTONE, 2.0);
      DEFAULT_PRICES.put(Material.LAPIS_LAZULI, 2.0);
      DEFAULT_PRICES.put(Material.AMETHYST_SHARD, 5.0);
      DEFAULT_PRICES.put(Material.COPPER_INGOT, 3.0);
      DEFAULT_PRICES.put(Material.NETHER_STAR, 1000.0);
   }

   public PriceManager(Plugin var1) {
      this.plugin = var1;
      this.file = new File(var1.getDataFolder(), "prices.yml");
      this.load();
   }

   public void load() {
      this.prices.clear();
      this.customPrices.clear();
      this.prices.putAll(DEFAULT_PRICES);
      if (!this.file.exists()) {
         this.save();
      } else {
         YamlConfiguration var1 = YamlConfiguration.loadConfiguration(this.file);
         if (var1.isConfigurationSection("prices")) {
            for (String var2 : var1.getConfigurationSection("prices").getKeys(false)) {
               Material var4 = Material.matchMaterial(var2);
               if (var4 != null) {
                  double var5 = var1.getDouble("prices." + var2, 10.0);
                  this.prices.put(var4, var5);
               }
            }
         }

         if (var1.isConfigurationSection("custom_items")) {
            ConfigurationSection var13 = var1.getConfigurationSection("custom_items");

            for (String var14 : var13.getKeys(false)) {
               String var16 = var13.getString(var14 + ".material", "DIAMOND");
               Material var6 = Material.matchMaterial(var16);
               if (var6 == null) {
                  var6 = Material.DIAMOND;
               }

               double var7 = var13.getDouble(var14 + ".price", 50.0);
               String var9 = var13.getString(var14 + ".template");
               ItemStack var10 = null;
               if (var9 != null && !var9.isBlank()) {
                  try {
                     byte[] var11 = Base64.getDecoder().decode(var9.trim());
                     var10 = ItemStack.deserializeBytes(var11);
                  } catch (Exception var12) {
                  }
               }

               this.customPrices.put(var14, new PriceManager.CustomPriceEntry(var14, var6, var7, var10));
            }
         }
      }
   }

   public void save() {
      if (!this.plugin.getDataFolder().exists()) {
         this.plugin.getDataFolder().mkdirs();
      }

      YamlConfiguration var1 = new YamlConfiguration();

      for (Entry var2 : this.prices.entrySet()) {
         var1.set("prices." + ((Material)var2.getKey()).name(), var2.getValue());
      }

      for (Entry var9 : this.customPrices.entrySet()) {
         String var4 = "custom_items." + (String)var9.getKey();
         PriceManager.CustomPriceEntry var5 = (PriceManager.CustomPriceEntry)var9.getValue();
         var1.set(var4 + ".material", var5.getMaterial().name());
         var1.set(var4 + ".price", var5.getPrice());
         if (var5.template != null) {
            try {
               byte[] var6 = var5.template.serializeAsBytes();
               var1.set(var4 + ".template", Base64.getEncoder().encodeToString(var6));
            } catch (Exception var8) {
            }
         }
      }

      try {
         var1.save(this.file);
      } catch (IOException var7) {
         this.plugin.getLogger().warning("Failed to save prices.yml: " + var7.getMessage());
      }
   }

   /**
    * Queries SitakoShop's live sell price for the exact drop ItemStack (including custom NBT/heads/Slimefun).
    * Returns:
    * - {@code Double >= 0.0} when SitakoShop is installed &amp; enabled (0.0 if item cannot be sold in /shop!)
    * - {@code null} ONLY when SitakoShop is not present or sync is disabled in config.
    */
   public Double querySitakoShopSellPrice(ItemStack dropStack) {
      if (dropStack == null || dropStack.getType().isAir()) {
         return 0.0;
      }
      if (this.plugin != null && !this.plugin.getConfig().getBoolean("balance.sync-sitakoshop-prices", true)) {
         return null;
      }
      try {
         if (Bukkit.getServer() == null) {
            return null;
         }
         Plugin shopPlugin = Bukkit.getPluginManager().getPlugin("SitakoShop");
         if (shopPlugin == null || !shopPlugin.isEnabled()) {
            return null;
         }
         Method getMgr = this.cachedGetShopManager;
         if (getMgr == null || !getMgr.getDeclaringClass().isInstance(shopPlugin)) {
            getMgr = shopPlugin.getClass().getMethod("getShopManager");
            this.cachedGetShopManager = getMgr;
         }
         Object shopManager = getMgr.invoke(shopPlugin);
         if (shopManager == null) {
            return null;
         }
         Method findLookup = this.cachedFindBestSellLookup;
         if (findLookup == null || !findLookup.getDeclaringClass().isInstance(shopManager)) {
            findLookup = shopManager.getClass().getMethod("findBestSellLookup", ItemStack.class, Set.class);
            this.cachedFindBestSellLookup = findLookup;
         }
         if (!this.shopBridgeLogged && this.plugin != null) {
            this.shopBridgeLogged = true;
            this.plugin.getLogger().info("Linked live generator sell prices directly to SitakoShop!");
         }
         Object lookup = findLookup.invoke(shopManager, dropStack, null);
         if (lookup == null) {
            return 0.0; // Strictly unsellable in SitakoShop -> NEVER fall back to $50/$10!
         }
         Method unitMethod = this.cachedUnitPrice;
         if (unitMethod == null || !unitMethod.getDeclaringClass().isInstance(lookup)) {
            unitMethod = lookup.getClass().getMethod("unitPrice");
            this.cachedUnitPrice = unitMethod;
         }
         Object val = unitMethod.invoke(lookup);
         if (val instanceof Number n) {
            double price = n.doubleValue();
            return Double.isFinite(price) && price > 0.0 ? price : 0.0;
         }
         return 0.0;
      } catch (Throwable ignored) {
         return null;
      }
   }

   public double getPrice(GeneratorRecipe var1) {
      if (var1 == null) {
         return 0.0;
      }
      // 1. Live SitakoShop single source of truth (matches custom NBT heads, Slimefun, and vanilla items!)
      try {
         Double shopPrice = this.querySitakoShopSellPrice(var1.createDropItemStack(1));
         if (shopPrice != null) {
            return Math.max(0.0, shopPrice);
         }
      } catch (Throwable ignored) {
      }
      return this.getFallbackPrice(var1);
   }

   public double getFallbackPrice(GeneratorRecipe var1) {
      if (var1 == null) {
         return 0.0;
      }
      if (var1.hasCustomTemplate() || var1.getCustomName() != null && !var1.getCustomName().isBlank()) {
         if (var1.getCustomName() != null) {
            PriceManager.CustomPriceEntry var2 = this.getCustomItem(var1.getCustomName());
            if (var2 != null) {
               return var2.getPrice();
            }
         }
         String var4 = var1.getFriendlyName();
         PriceManager.CustomPriceEntry var3 = this.getCustomItem(var4);
         if (var3 != null) {
            return var3.getPrice();
         }
         return 0.0;
      }
      return this.getFallbackMaterialPrice(var1.getMaterial());
   }

   public double getPrice(Material var1) {
      if (var1 == null) return 0.0;
      try {
         if (var1.isItem() && !var1.isAir()) {
            Double shopPrice = this.querySitakoShopSellPrice(new ItemStack(var1, 1));
            if (shopPrice != null) {
               return Math.max(0.0, shopPrice);
            }
         }
      } catch (Throwable ignored) {
      }
      return this.getFallbackMaterialPrice(var1);
   }

   public double getFallbackMaterialPrice(Material var1) {
      return this.prices.getOrDefault(var1, 0.0);
   }

   public void setPrice(Material var1, double var2) {
      this.prices.put(var1, Math.max(0.0, var2));
      this.save();
   }

   public void adjustPrice(Material var1, double var2) {
      double var4 = this.getPrice(var1);
      this.setPrice(var1, Math.max(0.0, var4 + var2));
   }

   public void trackMaterial(Material var1) {
      if (!this.prices.containsKey(var1)) {
         this.prices.put(var1, 10.0);
         this.save();
      }
   }

   public Set<Material> getAllTrackedMaterials() {
      return Collections.unmodifiableSet(this.prices.keySet());
   }

   public Map<Material, Double> getPriceMap() {
      return Collections.unmodifiableMap(this.prices);
   }

   public PriceManager.CustomPriceEntry getCustomItem(String var1) {
      if (var1 != null && !var1.isBlank()) {
         for (Entry var2 : this.customPrices.entrySet()) {
            if (((String)var2.getKey()).equalsIgnoreCase(var1.trim())) {
               return (PriceManager.CustomPriceEntry)var2.getValue();
            }
         }

         return null;
      } else {
         return null;
      }
   }

   public Collection<PriceManager.CustomPriceEntry> getAllCustomItems() {
      return Collections.unmodifiableCollection(this.customPrices.values());
   }

   public void setCustomPrice(String var1, double var2) {
      PriceManager.CustomPriceEntry var4 = this.getCustomItem(var1);
      if (var4 != null) {
         var4.setPrice(var2);
         this.save();
      }
   }

   public void adjustCustomPrice(String var1, double var2) {
      PriceManager.CustomPriceEntry var4 = this.getCustomItem(var1);
      if (var4 != null) {
         var4.setPrice(var4.getPrice() + var2);
         this.save();
      }
   }

   public void trackCustomItem(String var1, Material var2, ItemStack var3, double var4) {
      if (var1 != null && !var1.isBlank()) {
         PriceManager.CustomPriceEntry var6 = this.getCustomItem(var1);
         if (var6 == null) {
            double var7 = var4 > 0.0 ? var4 : this.getPrice(var2);
            this.customPrices.put(var1.trim(), new PriceManager.CustomPriceEntry(var1.trim(), var2, var7, var3));
            this.save();
         }
      }
   }

   public static class CustomPriceEntry {
      private final String name;
      private final Material material;
      private double price;
      private final ItemStack template;

      public CustomPriceEntry(String var1, Material var2, double var3, ItemStack var5) {
         this.name = var1;
         this.material = var2;
         this.price = Math.max(0.0, var3);
         this.template = var5 != null ? var5.clone() : null;
      }

      public String getName() {
         return this.name;
      }

      public Material getMaterial() {
         return this.material;
      }

      public double getPrice() {
         return this.price;
      }

      public void setPrice(double var1) {
         this.price = Math.max(0.0, var1);
      }

      public ItemStack getTemplate() {
         return this.template != null ? this.template.clone() : new ItemStack(this.material);
      }
   }
}
