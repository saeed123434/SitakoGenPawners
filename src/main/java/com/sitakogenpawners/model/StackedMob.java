package com.sitakogenpawners.model;

import com.sitakogenpawners.util.TextUtil;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.UUID;
import net.kyori.adventure.text.Component;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.TextDisplay;
import org.bukkit.entity.Display.Billboard;
import org.bukkit.entity.TextDisplay.TextAlignment;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Transformation;
import org.joml.AxisAngle4f;
import org.joml.Vector3f;

public class StackedMob {
   public static final int MAX_STACK_SIZE = 100;
   public static final int DEFAULT_DESPAWN_SECONDS = 120;
   private final UUID entityUuid;
   private final EntityType mobType;
   private int stackSize;
   private double maxHealth;
   private int remainingDespawnSeconds;
   private UUID passengerDisplayUuid;
   private final List<SpawnerDrop> customDrops;
   private final Location spawnerOrigin;

   public StackedMob(UUID var1, EntityType var2, int var3, List<?> var4, Location var5) {
      this(var1, var2, var3, 20.0, var4, var5);
   }

   public StackedMob(UUID var1, EntityType var2, int var3, double var4, List<?> var6, Location var7) {
      this.entityUuid = Objects.requireNonNull(var1, "entityUuid cannot be null");
      this.mobType = Objects.requireNonNull(var2, "mobType cannot be null");
      this.stackSize = Math.min(100, Math.max(1, var3));
      this.maxHealth = Math.max(1.0, var4);
      this.remainingDespawnSeconds = 120;
      this.customDrops = new ArrayList<>();
      if (var6 != null) {
         for (Object var8 : var6) {
            if (var8 instanceof SpawnerDrop var10) {
               this.customDrops.add(var10.clone());
            } else if (var8 instanceof ItemStack) {
               ItemStack var11 = (ItemStack)var8;
               if (!var11.getType().isAir()) {
                  this.customDrops.add(new SpawnerDrop(var11, 100.0));
               }
            }
         }
      }

      this.spawnerOrigin = var7 != null ? var7.clone() : null;
   }

   public UUID getEntityUuid() {
      return this.entityUuid;
   }

   public EntityType getMobType() {
      return this.mobType;
   }

   public int getStackSize() {
      return this.stackSize;
   }

   public void setStackSize(int var1) {
      this.stackSize = Math.min(100, Math.max(1, var1));
   }

   public int addStack(int var1) {
      return this.addStack(var1, this.remainingDespawnSeconds);
   }

   public int addStack(int var1, int var2) {
      int var3 = 100 - this.stackSize;
      int var4 = Math.min(var3, var1);
      this.stackSize += var4;
      this.remainingDespawnSeconds = Math.min(this.remainingDespawnSeconds, var2);
      return var4;
   }

   public int getRemainingDespawnSeconds() {
      return this.remainingDespawnSeconds;
   }

   public double getMaxHealth() {
      return this.maxHealth;
   }

   public void setMaxHealth(double var1) {
      this.maxHealth = Math.max(1.0, var1);
   }

   public void setRemainingDespawnSeconds(int var1) {
      this.remainingDespawnSeconds = var1;
   }

   public UUID getPassengerDisplayUuid() {
      return this.passengerDisplayUuid;
   }

   public void setPassengerDisplayUuid(UUID var1) {
      this.passengerDisplayUuid = var1;
   }

   public List<SpawnerDrop> getDrops() {
      ArrayList var1 = new ArrayList();

      for (SpawnerDrop var2 : this.customDrops) {
         if (var2 != null) {
            var1.add(var2.clone());
         }
      }

      return var1;
   }

   public List<ItemStack> getCustomLoot() {
      ArrayList var1 = new ArrayList();

      for (SpawnerDrop var2 : this.customDrops) {
         if (var2 != null && var2.getItem() != null) {
            var1.add(var2.getItem());
         }
      }

      return var1;
   }

   public Location getSpawnerOrigin() {
      return this.spawnerOrigin != null ? this.spawnerOrigin.clone() : null;
   }

   public boolean tick() {
      this.remainingDespawnSeconds--;
      return this.remainingDespawnSeconds <= 0;
   }

   public Component buildDisplayText() {
      return this.buildDisplayText(null);
   }

   public Component buildDisplayText(LivingEntity var1) {
      String var2 = TextUtil.getFriendlyMobName(this.mobType);
      double var3 = var1 != null && var1.isValid() && !var1.isDead() ? var1.getHealth() : this.maxHealth;
      String var5 = var3 == (double)((long)var3) ? String.format(Locale.US, "%.0f", var3) : String.format(Locale.US, "%.1f", var3);
      String var6 = this.maxHealth == (double)((long)this.maxHealth)
         ? String.format(Locale.US, "%.0f", this.maxHealth)
         : String.format(Locale.US, "%.1f", this.maxHealth);
      String var7 = "<gradient:#ff416c:#ff4b2b><bold>"
         + var2
         + "</bold></gradient> <yellow><bold>x"
         + this.stackSize
         + "</bold></yellow> <dark_gray>•</dark_gray> <red>❤</red> <white>"
         + var5
         + "</white><gray>/"
         + var6
         + " HP</gray>";
      String var8;
      if (this.remainingDespawnSeconds > 60) {
         var8 = "<green><bold>";
      } else if (this.remainingDespawnSeconds > 20) {
         var8 = "<gold><bold>";
      } else {
         var8 = "<red><bold>";
      }

      String var9 = "<gray>Despawns in: " + var8 + this.remainingDespawnSeconds + "s</bold></gray>";
      return TextUtil.text(var7 + "\n" + var9);
   }

   public void applyDisplayProperties(TextDisplay var1) {
      this.applyDisplayProperties(var1, null);
   }

   public void applyDisplayProperties(TextDisplay var1, LivingEntity var2) {
      if (var1 != null) {
         var1.setBillboard(Billboard.VERTICAL);
         var1.setAlignment(TextAlignment.CENTER);
         var1.setShadowed(true);
         var1.setBackgroundColor(Color.fromARGB(50, 0, 0, 0));
         var1.setViewRange(48.0F);
         var1.setPersistent(false);
         var1.setTextOpacity((byte)-1);
         var1.setSeeThrough(false);
         var1.setTransformation(new Transformation(new Vector3f(0.0F, 0.45F, 0.0F), new AxisAngle4f(), new Vector3f(0.85F, 0.85F, 0.85F), new AxisAngle4f()));
         var1.text(this.buildDisplayText(var2));
      }
   }
}
