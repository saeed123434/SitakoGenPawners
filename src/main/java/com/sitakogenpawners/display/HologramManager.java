package com.sitakogenpawners.display;

import com.sitakogenpawners.SitakoGenPawnersPlugin;
import com.sitakogenpawners.model.ActiveChest;
import com.sitakogenpawners.model.ActiveGenerator;
import com.sitakogenpawners.util.ItemFactory;
import com.sitakogenpawners.util.TextUtil;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.TextDisplay;
import org.bukkit.entity.Display.Billboard;
import org.bukkit.entity.TextDisplay.TextAlignment;
import org.bukkit.util.Transformation;
import org.joml.AxisAngle4f;
import org.joml.Vector3f;

public class HologramManager {
   private float viewRangeBlocks = 48.0F;
   private boolean compactMode = true;
   private Billboard billboard = Billboard.VERTICAL;

   public void setChunkRenderDistance(int var1) {
      this.viewRangeBlocks = (float)Math.max(1, Math.min(16, var1)) * 16.0F;
   }

   public int getChunkRenderDistance() {
      return Math.max(1, Math.round(this.viewRangeBlocks / 16.0F));
   }

   public float getViewRangeBlocks() {
      return this.viewRangeBlocks;
   }

   public boolean isCompactMode() {
      return this.compactMode;
   }

   public void setCompactMode(boolean var1) {
      this.compactMode = var1;
   }

   public Billboard getBillboard() {
      return this.billboard;
   }

   public void setBillboard(Billboard var1) {
      this.billboard = var1;
   }

   public void spawnOrUpdate(ActiveGenerator var1) {
      Location var2 = var1.getLocation();
      if (var2.getWorld() != null && var2.getWorld().isChunkLoaded(var2.getBlockX() >> 4, var2.getBlockZ() >> 4)) {
         Location var3 = var2.clone().add(0.5, 1.5, 0.5);
         var3.setYaw(0.0F);
         var3.setPitch(0.0F);
         Entity var5;
         if (var1.getHologramId() != null && (var5 = Bukkit.getEntity(var1.getHologramId())) instanceof TextDisplay) {
            TextDisplay var4 = (TextDisplay)var5;
            if (var4.isValid()) {
               var4.setViewRange(this.viewRangeBlocks);
               var4.text(this.buildText(var1));
               return;
            }
         }

         this.cleanupOrphansAt(var3);
         TextDisplay var6 = (TextDisplay)var3.getWorld()
            .spawn(
               var3,
               TextDisplay.class,
               var2x -> {
                  var2x.setBillboard(this.billboard);
                  var2x.setAlignment(TextAlignment.CENTER);
                  var2x.setShadowed(true);
                  var2x.setBackgroundColor(Color.fromARGB(40, 0, 0, 0));
                  var2x.setViewRange(this.viewRangeBlocks);
                  var2x.setPersistent(true);
                  var2x.setTextOpacity((byte)-1);
                  var2x.setSeeThrough(false);
                  var2x.setTransformation(
                     new Transformation(new Vector3f(0.0F, 0.0F, 0.0F), new AxisAngle4f(), new Vector3f(0.85F, 0.85F, 0.85F), new AxisAngle4f())
                  );
                  var2x.text(this.buildText(var1));
               }
            );
         var1.setHologramId(var6.getUniqueId());
      }
   }

   public void remove(ActiveGenerator var1) {
      if (var1 != null) {
         if (var1.getHologramId() != null) {
            Entity var2 = Bukkit.getEntity(var1.getHologramId());
            if (var2 != null) {
               var2.remove();
            }
         }

         Location var3 = var1.getLocation().clone().add(0.5, 1.5, 0.5);
         this.cleanupOrphansAt(var3);
      }
   }

   private void cleanupOrphansAt(Location var1) {
      if (var1.getWorld() != null && var1.getWorld().isChunkLoaded(var1.getBlockX() >> 4, var1.getBlockZ() >> 4)) {
         for (Entity var2 : var1.getWorld().getNearbyEntities(var1, 0.8, 0.8, 0.8)) {
            if (var2 instanceof TextDisplay var4) {
               var4.remove();
            }
         }
      }
   }

   public Component buildText(ActiveGenerator var1) {
      int var2 = var1.getRecipes().size();
      int var3 = var1.getTotalStored();
      int var4 = var1.getMaxCapacity();
      int var5 = var1.getLowestTimeLeft();
      int var6 = var4 > 0 ? (int)Math.round((double)var3 * 100.0 / (double)var4) : 0;
      String var7 = "";
      if (var1.isAutoSellEnabled()) {
         if (var1.getAutoSellExpirationMillis() > 0L) {
            String var8 = ItemFactory.formatRemainingTime(var1.getAutoSellExpirationMillis());
            var7 = " <dark_gray>•</dark_gray> <gradient:#00ff87:#60efff><bold>AUTO-SELL (" + var8 + ")</bold></gradient>";
         } else {
            var7 = " <dark_gray>•</dark_gray> <gradient:#00ff87:#60efff><bold>AUTO-SELL</bold></gradient>";
         }
      }

      boolean var18 = false;

      try {
         var18 = SitakoGenPawnersPlugin.getInstance().getConfig().getBoolean("fuel.enabled", false);
      } catch (Exception var17) {
      }

      boolean var9 = var18 && var1.getCurrentFuel() <= 0;
      if (this.compactMode) {
         String var19 = var9
            ? "<gradient:#ff416c:#ff4b2b><bold>⚡ GENERATOR (OUT OF FUEL) ⚡</bold></gradient>"
            : "<gradient:#00f2fe:#4facfe><bold>⚡ GENERATOR ⚡</bold></gradient>";
         String var20;
         if (var9) {
            var20 = "<red><bold>● OUT OF FUEL</bold></red> <dark_gray>•</dark_gray> <gray>Energy: <yellow>0</yellow><gray>/</gray><gold>"
               + var1.getMaxFuel()
               + "</gold></gray>";
         } else {
            String var21 = var18 ? " <dark_gray>•</dark_gray> <yellow>⚡ " + var1.getCurrentFuel() + "</yellow>" : "";
            var20 = "<gray>Next: <gradient:#ffd200:#f7971e><bold>"
               + var5
               + "s</bold></gradient> <dark_gray>•</dark_gray> <aqua><bold>"
               + var3
               + "</bold></aqua><gray>/</gray><dark_aqua>"
               + var4
               + "</dark_aqua> <gray>(<white>"
               + var6
               + "%</white>)</gray>"
               + var21
               + "</gray>";
         }

         String var22 = "<gray>Drops: <yellow><bold>" + var2 + " Types</bold></yellow>" + var7 + "</gray>";
         return TextUtil.text(String.join("\n", var19, var20, var22));
      } else {
         String var10 = this.renderProgressBar(var3, var4, 10);
         String var11 = var9
            ? "<gradient:#ff416c:#ff4b2b><bold>✦ ⚡ GENERATOR (OUT OF FUEL) ⚡ ✦</bold></gradient>"
            : "<gradient:#00f2fe:#4facfe><bold>✦ ⚡ GENERATOR ⚡ ✦</bold></gradient>";
         String var12 = "<gradient:#00c6ff:#0072ff>─── ❖ ───</gradient>";
         String var13;
         if (var9) {
            var13 = "<gray>Status: <red><bold>● OUT OF FUEL</bold></red> <dark_gray>•</dark_gray> Energy: <yellow>0</yellow><gray>/</gray><gold>"
               + var1.getMaxFuel()
               + "</gold></gray>";
         } else {
            String var14 = var18
               ? " <dark_gray>•</dark_gray> Energy: <yellow>" + var1.getCurrentFuel() + "</yellow><gray>/</gray><gold>" + var1.getMaxFuel() + "</gold>"
               : "";
            var13 = "<gray>Status: <green><bold>● ONLINE</bold></green> <dark_gray>•</dark_gray> Next: <gradient:#ffd200:#f7971e><bold>"
               + var5
               + "s</bold></gradient>"
               + var14
               + "</gray>";
         }

         String var23 = "<gray>Storage: <aqua><bold>"
            + var3
            + "</bold></aqua><dark_gray>/</dark_gray><dark_aqua><bold>"
            + var4
            + "</bold></dark_aqua> ["
            + var10
            + "] <white><bold>"
            + var6
            + "%</bold></white></gray>";
         String var15 = "<gray>Generating: <gold><bold>" + var2 + "</bold></gold> <yellow>Drop Types</yellow>" + var7 + "</gray>";
         String var16 = String.join("\n", var11, var12, var13, var23, var15, var12);
         return TextUtil.text(var16);
      }
   }

   public void spawnOrUpdateChest(ActiveChest var1) {
      Location var2 = var1.getLocation();
      if (var2.getWorld() != null && var2.getWorld().isChunkLoaded(var2.getBlockX() >> 4, var2.getBlockZ() >> 4)) {
         Location var3 = var2.clone().add(0.5, 1.25, 0.5);
         var3.setYaw(0.0F);
         var3.setPitch(0.0F);
         Entity var5;
         if (var1.getHologramId() != null && (var5 = Bukkit.getEntity(var1.getHologramId())) instanceof TextDisplay) {
            TextDisplay var4 = (TextDisplay)var5;
            if (var4.isValid()) {
               var4.setViewRange(this.viewRangeBlocks);
               var4.text(this.buildChestText(var1));
               return;
            }
         }

         this.cleanupOrphansAt(var3);
         TextDisplay var6 = (TextDisplay)var3.getWorld()
            .spawn(
               var3,
               TextDisplay.class,
               var2x -> {
                  var2x.setBillboard(this.billboard);
                  var2x.setAlignment(TextAlignment.CENTER);
                  var2x.setShadowed(true);
                  var2x.setBackgroundColor(Color.fromARGB(40, 0, 0, 0));
                  var2x.setViewRange(this.viewRangeBlocks);
                  var2x.setPersistent(true);
                  var2x.setTextOpacity((byte)-1);
                  var2x.setSeeThrough(false);
                  var2x.setTransformation(
                     new Transformation(new Vector3f(0.0F, 0.0F, 0.0F), new AxisAngle4f(), new Vector3f(0.85F, 0.85F, 0.85F), new AxisAngle4f())
                  );
                  var2x.text(this.buildChestText(var1));
               }
            );
         var1.setHologramId(var6.getUniqueId());
      }
   }

   public void removeChest(ActiveChest var1) {
      if (var1 != null) {
         if (var1.getHologramId() != null) {
            Entity var2 = Bukkit.getEntity(var1.getHologramId());
            if (var2 != null) {
               var2.remove();
            }
         }

         Location var3 = var1.getLocation().clone().add(0.5, 1.25, 0.5);
         this.cleanupOrphansAt(var3);
      }
   }

   public Component buildChestText(ActiveChest var1) {
      int var2 = var1.getConnectedBeacons().size();
      int var3 = var1.getMaxConnectedBeacons();
      int var4 = var1.getTotalStored();
      int var5 = var1.getMaxCapacity();
      int var6 = var5 > 0 ? (int)Math.round((double)var4 * 100.0 / (double)var5) : 0;
      if (this.compactMode) {
         String var15 = "<gradient:#00f2fe:#4facfe><bold>⚡ VACUUM CHEST ⚡</bold></gradient>";
         String var16 = "<gray>Linked: <yellow><bold>"
            + var2
            + "</bold></yellow><gray>/</gray><gold>"
            + var3
            + "</gold> <dark_gray>•</dark_gray> <aqua><bold>"
            + var4
            + "</bold></aqua><gray>/</gray><dark_aqua>"
            + var5
            + "</dark_aqua> <gray>(<white>"
            + var6
            + "%</white>)</gray></gray>";
         String var17 = var1.isAutoSellEnabled() ? "<gradient:#00ff87:#60efff><bold>ACTIVE (Auto-Sells)</bold></gradient>" : "<red>OFF</red>";
         String var18 = "<gray>Auto-Sell: " + var17 + "</gray>";
         return TextUtil.text(String.join("\n", var15, var16, var18));
      } else {
         String var7 = this.renderProgressBar(var4, var5, 10);
         String var8 = "<gradient:#00f2fe:#4facfe><bold>✦ ⚡ VACUUM CHEST ⚡ ✦</bold></gradient>";
         String var9 = "<gradient:#00c6ff:#0072ff>─── ❖ ───</gradient>";
         String var10 = "<gray>Connected: <yellow><bold>" + var2 + "</bold></yellow><dark_gray>/</dark_gray><gold><bold>" + var3 + "</bold></gold></gray>";
         String var11 = "<gray>Storage: <aqua><bold>"
            + var4
            + "</bold></aqua><dark_gray>/</dark_gray><dark_aqua><bold>"
            + var5
            + "</bold></dark_aqua> ["
            + var7
            + "] <white><bold>"
            + var6
            + "%</bold></white></gray>";
         String var12 = var1.isAutoSellEnabled() ? "<green><bold>● ACTIVE</bold></green>" : "<red><bold>○ OFF</bold></red>";
         String var13 = "<gray>Auto-Sell: " + var12 + "</gray>";
         String var14 = String.join("\n", var8, var9, var10, var11, var13, var9);
         return TextUtil.text(var14);
      }
   }

   private String renderProgressBar(int var1, int var2, int var3) {
      if (var2 <= 0) {
         return "<dark_gray>" + "□".repeat(var3) + "</dark_gray>";
      } else {
         double var4 = Math.min(1.0, Math.max(0.0, (double)var1 / (double)var2));
         int var6 = (int)Math.round(var4 * (double)var3);
         int var7 = Math.max(0, var3 - var6);
         String var8;
         if (var4 >= 0.9) {
            var8 = "#ff4b4b";
         } else if (var4 >= 0.6) {
            var8 = "#f7b731";
         } else {
            var8 = "#2ed573";
         }

         StringBuilder var9 = new StringBuilder();
         var9.append("<").append(var8).append(">");

         for (int var10 = 0; var10 < var6; var10++) {
            var9.append("■");
         }

         var9.append("</").append(var8).append("><dark_gray>");

         for (int var11 = 0; var11 < var7; var11++) {
            var9.append("□");
         }

         var9.append("</dark_gray>");
         return var9.toString();
      }
   }
}
