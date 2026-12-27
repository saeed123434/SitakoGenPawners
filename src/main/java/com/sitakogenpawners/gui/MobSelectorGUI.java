package com.sitakogenpawners.gui;

import com.sitakogenpawners.model.SpawnerForgeSession;
import com.sitakogenpawners.util.TextUtil;
import java.util.ArrayList;
import java.util.List;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.EntityType;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public class MobSelectorGUI implements InventoryHolder {
   private final SpawnerForgeSession session;
   private final Inventory inventory;
   private int page;
   private static final List<EntityType[]> PAGES = new ArrayList<>();

   static {
      EntityType[] var0 = new EntityType[]{
         EntityType.PIGLIN,
         EntityType.PIGLIN_BRUTE,
         EntityType.ZOMBIFIED_PIGLIN,
         EntityType.ZOMBIE,
         EntityType.SKELETON,
         EntityType.CREEPER,
         EntityType.SPIDER,
         EntityType.CAVE_SPIDER,
         EntityType.BLAZE,
         EntityType.ENDERMAN,
         EntityType.WITHER_SKELETON,
         EntityType.WITCH,
         EntityType.SLIME,
         EntityType.MAGMA_CUBE,
         EntityType.GHAST,
         EntityType.DROWNED,
         EntityType.HUSK,
         EntityType.STRAY,
         EntityType.PHANTOM,
         EntityType.VINDICATOR,
         EntityType.EVOKER,
         EntityType.PILLAGER,
         EntityType.RAVAGER,
         EntityType.SHULKER,
         EntityType.WARDEN,
         EntityType.GUARDIAN,
         EntityType.ELDER_GUARDIAN,
         EntityType.SILVERFISH,
         EntityType.ENDERMITE,
         EntityType.HOGLIN,
         EntityType.ZOGLIN
      };
      PAGES.add(var0);
      EntityType[] var1 = new EntityType[]{
         EntityType.COW,
         EntityType.PIG,
         EntityType.SHEEP,
         EntityType.CHICKEN,
         EntityType.HORSE,
         EntityType.DONKEY,
         EntityType.MULE,
         EntityType.WOLF,
         EntityType.OCELOT,
         EntityType.CAT,
         EntityType.RABBIT,
         EntityType.FOX,
         EntityType.BEE,
         EntityType.TURTLE,
         EntityType.MUSHROOM_COW,
         EntityType.IRON_GOLEM,
         EntityType.SNOWMAN,
         EntityType.VILLAGER,
         EntityType.PANDA,
         EntityType.POLAR_BEAR,
         EntityType.GOAT,
         EntityType.FROG,
         EntityType.CAMEL,
         EntityType.SNIFFER,
         EntityType.PARROT,
         EntityType.BAT,
         EntityType.DOLPHIN,
         EntityType.SQUID,
         EntityType.GLOW_SQUID,
         EntityType.AXOLOTL,
         EntityType.LLAMA,
         EntityType.TRADER_LLAMA
      };
      PAGES.add(var1);
   }

   public MobSelectorGUI(SpawnerForgeSession var1, int var2) {
      this.session = var1;
      this.page = Math.max(0, Math.min(PAGES.size() - 1, var2));
      this.inventory = Bukkit.createInventory(
         this, 54, TextUtil.text("<gradient:#ff416c:#ff4b2b><bold>☠ SELECT MOB TYPE (Page " + (this.page + 1) + "/" + PAGES.size() + ") ☠</bold></gradient>")
      );
      this.refresh();
   }

   public Inventory getInventory() {
      return this.inventory;
   }

   public SpawnerForgeSession getSession() {
      return this.session;
   }

   public int getPage() {
      return this.page;
   }

   public void setPage(int var1) {
      this.page = Math.max(0, Math.min(PAGES.size() - 1, var1));
      this.refresh();
   }

   public void refresh() {
      this.inventory.clear();
      ItemStack var1 = this.createPane(Material.RED_STAINED_GLASS_PANE, "<red> </red>");
      this.createPane(Material.BLACK_STAINED_GLASS_PANE, "<dark_gray> </dark_gray>");

      for (int var2 = 0; var2 < 9; var2++) {
         this.inventory.setItem(var2, var1);
      }

      for (int var12 = 45; var12 < 54; var12++) {
         this.inventory.setItem(var12, var1);
      }

      ItemStack var13 = new ItemStack(this.page == 0 ? Material.NETHERRACK : Material.GRASS_BLOCK);
      ItemMeta var3 = var13.getItemMeta();
      if (var3 != null) {
         String var4 = this.page == 0 ? "Monsters & Nether Mobs" : "Animals & Peaceful Creatures";
         var3.displayName(TextUtil.text("<gradient:#ffd200:#f7971e><bold>" + var4 + "</bold></gradient>"));
         var3.lore(List.of(TextUtil.text("<gray>Click any mob below to select it for your spawner.</gray>")));
         var13.setItemMeta(var3);
      }

      this.inventory.setItem(4, var13);
      ItemStack var14 = new ItemStack(Material.ARROW);
      ItemMeta var5 = var14.getItemMeta();
      if (var5 != null) {
         var5.displayName(TextUtil.text("<red><bold>← Return to Spawner Forge</bold></red>"));
         var14.setItemMeta(var5);
      }

      this.inventory.setItem(45, var14);
      ItemStack var6 = new ItemStack(Material.FEATHER);
      ItemMeta var7 = var6.getItemMeta();
      if (var7 != null) {
         String var8 = this.page == 0 ? "View Animals & Passives →" : "← View Monsters & Nether";
         var7.displayName(TextUtil.text("<yellow><bold>" + var8 + "</bold></yellow>"));
         var6.setItemMeta(var7);
      }

      this.inventory.setItem(53, var6);
      EntityType[] var15 = PAGES.get(this.page);

      for (int var9 = 0; var9 < 36 && var9 < var15.length; var9++) {
         EntityType var10 = var15[var9];
         int var11 = 9 + var9;
         this.inventory.setItem(var11, this.createMobItem(var10));
      }
   }

   private ItemStack createMobItem(EntityType var1) {
      Material var2 = SpawnerForgeGUI.getSpawnEggMaterial(var1);
      ItemStack var3 = new ItemStack(var2);
      ItemMeta var4 = var3.getItemMeta();
      if (var4 != null) {
         String var5 = TextUtil.getFriendlyMobName(var1);
         boolean var6 = this.session.getMobType() == var1;
         if (var6) {
            var4.displayName(TextUtil.text("<gradient:#00ff87:#60efff><bold>✔ " + var5 + " (SELECTED)</bold></gradient>"));
         } else {
            var4.displayName(TextUtil.text("<gradient:#ff416c:#ff4b2b><bold>" + var5 + "</bold></gradient>"));
         }

         ArrayList var7 = new ArrayList();
         var7.add(TextUtil.text("<gray>Category: <yellow>" + (this.page == 0 ? "Monster / Nether" : "Animal / Passive") + "</yellow></gray>"));
         var7.add(TextUtil.text("<dark_gray>------------------------</dark_gray>"));
         var7.add(TextUtil.text("<yellow>▶ Click to select this mob</yellow>"));
         var4.lore(var7);
         var3.setItemMeta(var4);
      }

      return var3;
   }

   public EntityType getMobAtSlot(int var1) {
      int var2 = var1 - 9;
      EntityType[] var3 = PAGES.get(this.page);
      return var2 >= 0 && var2 < var3.length ? var3[var2] : null;
   }

   private ItemStack createPane(Material var1, String var2) {
      ItemStack var3 = new ItemStack(var1);
      ItemMeta var4 = var3.getItemMeta();
      if (var4 != null) {
         var4.displayName(TextUtil.text(var2));
         var3.setItemMeta(var4);
      }

      return var3;
   }
}
