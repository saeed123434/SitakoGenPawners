package com.sitakogenpawners.manager;

import com.sitakogenpawners.model.ActiveSpawner;
import com.sitakogenpawners.model.StackedMob;
import com.sitakogenpawners.util.ItemFactory;
import com.sitakogenpawners.util.PDCUtil;
import com.sitakogenpawners.util.TextUtil;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.block.Block;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Guardian;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Mob;
import org.bukkit.entity.Player;
import org.bukkit.entity.TextDisplay;
import org.bukkit.entity.Display.Billboard;
import org.bukkit.entity.TextDisplay.TextAlignment;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.Transformation;
import org.bukkit.util.Vector;
import org.joml.AxisAngle4f;
import org.joml.Vector3f;

public class SpawnerManager {
   private final Plugin plugin;
   private final PDCUtil pdcUtil;
   private final ItemFactory itemFactory;
   private final File dataFile;
   private final Map<Location, ActiveSpawner> spawners = new ConcurrentHashMap<>();
   private final Map<UUID, StackedMob> stackedMobs = new ConcurrentHashMap<>();
   private BukkitTask tickTask;
   private BukkitTask autoSaveTask;
   private BukkitTask physicsTask;
   private volatile boolean saveScheduled = false;

   public void scheduleSave() {
      if (this.saveScheduled || !this.plugin.isEnabled()) return;
      this.saveScheduled = true;
      Bukkit.getScheduler().runTaskLater(this.plugin, () -> {
         this.saveScheduled = false;
         this.saveData();
      }, 20L);
   }

   public SpawnerManager(Plugin var1, PDCUtil var2, ItemFactory var3) {
      this.plugin = var1;
      this.pdcUtil = var2;
      this.itemFactory = var3;
      this.dataFile = new File(var1.getDataFolder(), "spawners.yml");
   }

   public void start() {
      this.loadData();
      this.tickTask = Bukkit.getScheduler().runTaskTimer(this.plugin, this::tick, 20L, 20L);
      this.physicsTask = Bukkit.getScheduler().runTaskTimer(this.plugin, this::tickPhysics, 1L, 1L);
      this.autoSaveTask = Bukkit.getScheduler().runTaskTimer(this.plugin, this::saveData, 1200L, 1200L);
   }

   public void stop() {
      if (this.tickTask != null) {
         this.tickTask.cancel();
      }

      if (this.physicsTask != null) {
         this.physicsTask.cancel();
      }

      if (this.autoSaveTask != null) {
         this.autoSaveTask.cancel();
      }

      this.saveData();

      for (ActiveSpawner var1 : this.spawners.values()) {
         this.removeHologram(var1);
      }

      for (StackedMob var4 : this.stackedMobs.values()) {
         if (var4.getPassengerDisplayUuid() != null) {
            Entity var3 = Bukkit.getEntity(var4.getPassengerDisplayUuid());
            if (var3 != null) {
               var3.remove();
            }
         }
      }
   }

   public void addSpawner(ActiveSpawner var1) {
      if (var1 != null) {
         this.spawners.put(var1.getLocation(), var1);
         this.updateHologram(var1);
         this.scheduleSave();
      }
   }

   public ActiveSpawner getSpawner(Location var1) {
      if (var1 == null) {
         return null;
      } else {
         Location var2 = new Location(var1.getWorld(), (double)var1.getBlockX(), (double)var1.getBlockY(), (double)var1.getBlockZ());
         return this.spawners.get(var2);
      }
   }

   public ActiveSpawner removeSpawner(Location var1) {
      if (var1 == null) {
         return null;
      } else {
         Location var2 = new Location(var1.getWorld(), (double)var1.getBlockX(), (double)var1.getBlockY(), (double)var1.getBlockZ());
         ActiveSpawner var3 = this.spawners.remove(var2);
         if (var3 != null) {
            this.removeHologram(var3);
         }

         return var3;
      }
   }

   public Collection<ActiveSpawner> getAllSpawners() {
      return Collections.unmodifiableCollection(this.spawners.values());
   }

   public StackedMob getStackedMob(UUID var1) {
      return var1 != null ? this.stackedMobs.get(var1) : null;
   }

   public void registerStackedMob(StackedMob var1) {
      if (var1 != null) {
         this.stackedMobs.put(var1.getEntityUuid(), var1);
      }
   }

   public StackedMob removeStackedMob(UUID var1) {
      return var1 != null ? this.stackedMobs.remove(var1) : null;
   }

   private void tick() {
      this.tickSpawners();
      this.tickStackedMobs();
   }

   private void tickSpawners() {
      for (ActiveSpawner var1 : this.spawners.values()) {
         Location var3 = var1.getLocation();
         World var4 = var3.getWorld();
         if (var4 != null) {
            int var5 = var3.getBlockX() >> 4;
            int var6 = var3.getBlockZ() >> 4;
            if (var4.isChunkLoaded(var5, var6)) {
               Block var7 = var3.getBlock();
               if (var7.getType() != Material.SPAWNER) {
                  this.removeHologram(var1);
                  this.spawners.remove(var3);
               } else {
                  this.updateHologram(var1);
                  if (var1.tick()) {
                     this.triggerSpawn(var1);
                  }
               }
            }
         }
      }
   }

   private void triggerSpawn(ActiveSpawner var1) {
      Location var2 = var1.getLocation();
      World var3 = var2.getWorld();
      if (var3 != null) {
         int var4 = var1.getMobsPerCycle() * var1.getStackCount();
         if (var4 > 0) {
            Location var5 = var2.clone().add(0.5, 1.0, 0.5);
            StackedMob var6 = null;

            for (StackedMob var7 : this.stackedMobs.values()) {
               if (var7.getMobType() == var1.getMobType()
                  && var7.getStackSize() < 100
                  && Bukkit.getEntity(var7.getEntityUuid()) instanceof LivingEntity var10
                  && var10.isValid()
                  && !var10.isDead()
                  && var10.getWorld().equals(var3)
                  && var10.getLocation().distanceSquared(var5) <= 25.0) {
                  var6 = var7;
                  break;
               }
            }

            if (var6 != null) {
               int var17 = var6.addStack(var4);
               var4 -= var17;
               Entity var19 = Bukkit.getEntity(var6.getEntityUuid());
               if (var19 != null) {
                  this.updateMobDisplay(var6, var19);
                  var3.spawnParticle(Particle.FLAME, var19.getLocation().add(0.0, 0.8, 0.0), 12, 0.3, 0.4, 0.3, 0.03);
                  var3.playSound(var19.getLocation(), Sound.ENTITY_ITEM_PICKUP, 0.7F, 1.3F);
               }
            }

            if (var4 > 0 && var3.spawnEntity(var5, var1.getMobType()) instanceof LivingEntity var20) {
               if (var20 instanceof Mob var21) {
                  var21.setAware(false);
               }

               AttributeInstance var22 = var20.getAttribute(Attribute.GENERIC_MOVEMENT_SPEED);
               if (var22 != null) {
                  var22.setBaseValue(0.0);
               }

               AttributeInstance var11 = var20.getAttribute(Attribute.GENERIC_ATTACK_DAMAGE);
               if (var11 != null) {
                  var11.setBaseValue(0.0);
               }

               double var12 = var1.getMobHealth();
               AttributeInstance var14 = var20.getAttribute(Attribute.GENERIC_MAX_HEALTH);
               if (var14 != null) {
                  var14.setBaseValue(var12);
                  var20.setHealth(var12);
               }

               var20.setRemoveWhenFarAway(false);
               int var15 = Math.min(100, var4);
               StackedMob var16 = new StackedMob(var20.getUniqueId(), var1.getMobType(), var15, var12, var1.getDrops(), var2);
               this.createMobDisplayPassenger(var16, var20);
               this.stackedMobs.put(var20.getUniqueId(), var16);
               var3.spawnParticle(Particle.FLAME, var5, 15, 0.3, 0.3, 0.3, 0.05);
               var3.playSound(var5, Sound.ENTITY_BLAZE_SHOOT, 0.6F, 0.7F);
            }
         }
      }
   }

   private void tickPhysics() {
      for (StackedMob var1 : this.stackedMobs.values()) {
         Entity var3 = Bukkit.getEntity(var1.getEntityUuid());
         if (var3 instanceof Guardian) {
            Guardian var4 = (Guardian)var3;
            if (var4.isValid() && !var4.isDead()) {
               if (!var4.isInWater()) {
                  Vector var5 = var4.getVelocity();
                  if (var5.getY() > 0.0) {
                     var4.setVelocity(new Vector(var5.getX(), -0.05, var5.getZ()));
                  }
               }

               if (var4.hasLaser()) {
                  var4.setLaser(false);
               }
            }
         }
      }
   }

   private void tickStackedMobs() {
      Iterator var1 = this.stackedMobs.entrySet().iterator();

      while (var1.hasNext()) {
         Entry var2 = (Entry)var1.next();
         StackedMob var3 = (StackedMob)var2.getValue();
         Entity var4 = Bukkit.getEntity(var3.getEntityUuid());
         if (var4 == null || !var4.isValid() || var4.isDead()) {
            this.removeMobPassenger(var3);
            var1.remove();
         } else if (var3.tick()) {
            var4.getWorld().spawnParticle(Particle.EXPLOSION_NORMAL, var4.getLocation().add(0.0, 0.5, 0.0), 12, 0.25, 0.3, 0.25, 0.05);
            var4.getWorld().playSound(var4.getLocation(), Sound.ENTITY_ENDERMAN_TELEPORT, 0.5F, 1.6F);
            this.removeMobPassenger(var3);
            var4.remove();
            var1.remove();
         } else {
            this.updateMobDisplay(var3, var4);
         }
      }

      this.mergeNearbyGroundStacks();
   }

   private void mergeNearbyGroundStacks() {
      if (this.stackedMobs.size() >= 2) {
         ArrayList var1 = new ArrayList<>(this.stackedMobs.values());

         for (int var2 = 0; var2 < var1.size(); var2++) {
            StackedMob var3 = (StackedMob)var1.get(var2);
            if (var3.getStackSize() < 100) {
               Entity var4 = Bukkit.getEntity(var3.getEntityUuid());
               if (var4 instanceof LivingEntity) {
                  LivingEntity var5 = (LivingEntity)var4;
                  if (var5.isValid() && !var5.isDead()) {
                     for (int var6 = var2 + 1; var6 < var1.size(); var6++) {
                        StackedMob var7 = (StackedMob)var1.get(var6);
                        if (var7.getStackSize() > 0 && var3.getMobType() == var7.getMobType()) {
                           Entity var8 = Bukkit.getEntity(var7.getEntityUuid());
                           if (var8 instanceof LivingEntity) {
                              LivingEntity var9 = (LivingEntity)var8;
                              if (var9.isValid()
                                 && !var9.isDead()
                                 && var5.getWorld().equals(var9.getWorld())
                                 && var5.getLocation().distanceSquared(var9.getLocation()) <= 2.25) {
                                 int var10 = var3.addStack(var7.getStackSize(), var7.getRemainingDespawnSeconds());
                                 if (var10 > 0) {
                                    if (var5.getHealth() > var9.getHealth()) {
                                       var5.setHealth(Math.min(var5.getHealth(), var9.getHealth()));
                                    }

                                    if (var10 >= var7.getStackSize()) {
                                       this.removeMobPassenger(var7);
                                       this.stackedMobs.remove(var7.getEntityUuid());
                                       var9.remove();
                                       var7.setStackSize(0);
                                    } else {
                                       var7.setStackSize(var7.getStackSize() - var10);
                                       this.updateMobDisplay(var7, var9);
                                    }

                                    this.updateMobDisplay(var3, var5);
                                    var5.getWorld().spawnParticle(Particle.FLAME, var5.getLocation().add(0.0, 0.8, 0.0), 10, 0.25, 0.3, 0.25, 0.03);
                                    var5.getWorld().playSound(var5.getLocation(), Sound.ENTITY_ITEM_PICKUP, 0.6F, 1.4F);
                                    if (var3.getStackSize() >= 100) {
                                       break;
                                    }
                                 }
                              }
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private void createMobDisplayPassenger(StackedMob var1, LivingEntity var2) {
      Location var3 = var2.getLocation();
      TextDisplay var4 = (TextDisplay)var2.getWorld().spawn(var3, TextDisplay.class, var2x -> var1.applyDisplayProperties(var2x, var2));
      var2.addPassenger(var4);
      var1.setPassengerDisplayUuid(var4.getUniqueId());
   }

   public void updateMobDisplay(StackedMob var1, Entity var2) {
      if (var1 != null && var2 != null) {
         TextDisplay var4;
         label34: {
            UUID var3 = var1.getPassengerDisplayUuid();
            var4 = null;
            Entity var6;
            if (var3 != null && (var6 = Bukkit.getEntity(var3)) instanceof TextDisplay) {
               TextDisplay var5 = (TextDisplay)var6;
               if (var5.isValid()) {
                  var4 = var5;
                  break label34;
               }
            }

            if (var2 instanceof LivingEntity var7 && var7.isValid()) {
               this.createMobDisplayPassenger(var1, var7);
               return;
            }
         }

         if (var4 != null) {
            LivingEntity var10000;
            label26: {
               if (var2 instanceof LivingEntity var8 && var8.isValid()) {
                  var10000 = var8;
                  break label26;
               }

               var10000 = null;
            }

            LivingEntity var9 = var10000;
            var4.text(var1.buildDisplayText(var9));
         }
      }
   }

   private void removeMobPassenger(StackedMob var1) {
      if (var1 != null && var1.getPassengerDisplayUuid() != null) {
         Entity var2 = Bukkit.getEntity(var1.getPassengerDisplayUuid());
         if (var2 != null) {
            var2.remove();
         }
      }
   }

   private void updateHologram(ActiveSpawner var1) {
      Location var2 = var1.getLocation();
      World var3 = var2.getWorld();
      if (var3 != null) {
         Location var4 = var2.clone().add(0.5, 1.25, 0.5);
         Component var5 = TextUtil.text(
            "<gradient:#ff416c:#ff4b2b><bold>☠ "
               + var1.getMobFriendlyName()
               + " Spawner ☠</bold></gradient> <yellow><bold>[x"
               + var1.getStackCount()
               + "]</bold></yellow>"
         );
         int var6 = var1.getMobsPerCycle() * var1.getStackCount();
         Component var7 = TextUtil.text(
            "<gray>Spawns <gold><bold>" + var6 + "x</bold></gold> in: <yellow><bold>" + var1.getCurrentTimer() + "s</bold></yellow></gray>"
         );
         Component var8 = var5.append(Component.newline()).append(var7);
         Entity var10;
         if (var1.getHologramId() != null && (var10 = Bukkit.getEntity(var1.getHologramId())) instanceof TextDisplay) {
            TextDisplay var9 = (TextDisplay)var10;
            if (var9.isValid()) {
               var9.text(var8);
               return;
            }
         }

         TextDisplay var11 = (TextDisplay)var3.spawn(
            var4,
            TextDisplay.class,
            var1x -> {
               var1x.setBillboard(Billboard.VERTICAL);
               var1x.setAlignment(TextAlignment.CENTER);
               var1x.setShadowed(true);
               var1x.setBackgroundColor(Color.fromARGB(40, 0, 0, 0));
               var1x.setViewRange(48.0F);
               var1x.setPersistent(false);
               var1x.setTextOpacity((byte)-1);
               var1x.setSeeThrough(false);
               var1x.setTransformation(
                  new Transformation(new Vector3f(0.0F, 0.0F, 0.0F), new AxisAngle4f(), new Vector3f(0.85F, 0.85F, 0.85F), new AxisAngle4f())
               );
               var1x.text(var8);
            }
         );
         var1.setHologramId(var11.getUniqueId());
      }
   }

   public void removeHologram(ActiveSpawner var1) {
      if (var1 != null && var1.getHologramId() != null) {
         Entity var2 = Bukkit.getEntity(var1.getHologramId());
         if (var2 != null) {
            var2.remove();
         }

         var1.setHologramId(null);
      }
   }

   public boolean tryStackSpawner(Location var1, ItemStack var2, Player var3) {
      ActiveSpawner var4 = this.getSpawner(var1);
      if (var4 == null) {
         return false;
      } else {
         EntityType var5 = this.pdcUtil.getSpawnerMobType(var2);
         int var6 = this.pdcUtil.getSpawnerInterval(var2);
         int var7 = this.pdcUtil.getSpawnerMobsPerCycle(var2);
         int var8 = this.pdcUtil.getSpawnerStack(var2);
         double var9 = this.pdcUtil.getSpawnerMobHealth(var2);
         if (var4.getMobType() == var5 && var4.getIntervalSeconds() == var6 && var4.getMobsPerCycle() == var7 && Math.abs(var4.getMobHealth() - var9) < 0.001) {
            var4.addStack(var8);
            this.updateHologram(var4);
            // Keep TileState PDC synced with new stack count so crash recovery never loses stacks
            if (var1.getBlock().getState() instanceof org.bukkit.block.TileState tile) {
               this.pdcUtil.applySpawnerToTile(tile, var4.getMobType(), var4.getIntervalSeconds(), var4.getMobsPerCycle(), var4.getStackCount(), var4.getMobHealth(), var4.getDrops());
            }
            this.scheduleSave();
            var2.setAmount(var2.getAmount() - 1);
            World var11 = var1.getWorld();
            if (var11 != null) {
               var11.playSound(var1, Sound.BLOCK_ANVIL_USE, 0.7F, 1.4F);
               var11.spawnParticle(Particle.FLAME, var1.clone().add(0.5, 0.5, 0.5), 20, 0.3, 0.3, 0.3, 0.05);
            }

            var3.sendMessage(
               TextUtil.text(
                  "<gradient:#ff416c:#ff4b2b><bold>Spawner Stacked!</bold></gradient> <gray>Now at </gray><yellow><bold>x"
                     + var4.getStackCount()
                     + "</bold></yellow><gray> spawner stack.</gray>"
               )
            );
            return true;
         } else {
            return false;
         }
      }
   }

   /**
    * Strict inventory capacity check BEFORE breaking/removing a spawner so items never drop on ground
    * (prevents lava loss, ClearLag loss, and hopper/AuraHopper/pickup dupe races).
    */
   public static boolean hasInventorySpace(Player player, ItemStack toAdd) {
      if (player == null || toAdd == null || toAdd.getType().isAir()) return true;
      int remaining = toAdd.getAmount();
      int maxStack = Math.max(1, toAdd.getMaxStackSize());
      for (ItemStack slot : player.getInventory().getStorageContents()) {
         if (slot == null || slot.getType().isAir()) {
            remaining -= maxStack;
         } else if (slot.isSimilar(toAdd) && slot.getAmount() < maxStack) {
            remaining -= (maxStack - slot.getAmount());
         }
         if (remaining <= 0) return true;
      }
      return false;
   }

   /**
    * Recovers a SitakoGenPawners custom spawner from TileState PDC if spawners.yml / RAM missed it.
    */
   public ActiveSpawner recoverFromTile(Block block, Player fallbackOwner) {
      if (block == null || block.getType() != Material.SPAWNER) return null;
      if (!(block.getState() instanceof org.bukkit.block.TileState tile)) return null;
      if (!this.pdcUtil.isSpawnerTile(tile)) return null;
      EntityType mobType = this.pdcUtil.getSpawnerTileMobType(tile);
      int interval = this.pdcUtil.getSpawnerTileInterval(tile);
      int perCycle = this.pdcUtil.getSpawnerTileMobsPerCycle(tile);
      int stack = this.pdcUtil.getSpawnerTileStack(tile);
      double hp = this.pdcUtil.getSpawnerTileMobHealth(tile);
      java.util.List<com.sitakogenpawners.model.SpawnerDrop> drops = this.pdcUtil.getSpawnerTileDrops(tile);
      UUID ownerId = fallbackOwner != null ? fallbackOwner.getUniqueId() : null;
      String ownerName = fallbackOwner != null ? fallbackOwner.getName() : "Unknown";
      return new ActiveSpawner(block.getLocation(), ownerId, ownerName, mobType, interval, perCycle, stack, hp, drops);
   }

   public enum BreakResult {
      NOT_CUSTOM,
      INVENTORY_FULL,
      UNSTACKED_KEEP_BLOCK,
      REMOVED_FULLY
   }

   /**
    * Atomic, dupe-proof direct-to-inventory spawner mine handler (works with OR without Silk Touch!).
    */
   public BreakResult handleBreakDirect(Block block, Player player) {
      Location loc = block.getLocation();
      ActiveSpawner active = this.getSpawner(loc);
      if (active == null) {
         active = this.recoverFromTile(block, player);
         if (active == null) {
            return BreakResult.NOT_CUSTOM;
         }
      }

      boolean unstackSingle = active.getStackCount() > 1 && !player.isSneaking();
      int giveStackCount = unstackSingle ? 1 : active.getStackCount();
      ItemStack spawnerItem = this.itemFactory.createSpawner(
            active.getMobType(),
            active.getIntervalSeconds(),
            active.getMobsPerCycle(),
            giveStackCount,
            active.getMobHealth(),
            active.getDrops()
      );

      boolean isCreative = player.getGameMode() == org.bukkit.GameMode.CREATIVE;
      if (!isCreative && !hasInventorySpace(player, spawnerItem)) {
         player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 1.0F, 1.0F);
         player.sendActionBar(TextUtil.text("<red><bold>✖ Inventory Full!</bold> Free 1 slot before mining this spawner.</red>"));
         player.sendMessage(TextUtil.text("<red>✖ Your inventory is full! Make space before mining this spawner.</red>"));
         return BreakResult.INVENTORY_FULL;
      }

      World world = loc.getWorld();
      if (unstackSingle) {
         // Atomic state mutation FIRST
         active.removeStack(1);
         this.updateHologram(active);
         if (block.getState() instanceof org.bukkit.block.TileState tile) {
            this.pdcUtil.applySpawnerToTile(tile, active.getMobType(), active.getIntervalSeconds(), active.getMobsPerCycle(), active.getStackCount(), active.getMobHealth(), active.getDrops());
         }
         this.scheduleSave();

         if (!isCreative) {
            Map<Integer, ItemStack> overflow = player.getInventory().addItem(spawnerItem);
            if (world != null && !overflow.isEmpty()) {
               overflow.values().forEach(left -> world.dropItemNaturally(player.getLocation(), left));
            }
         }
         if (world != null) {
            world.playSound(loc, Sound.BLOCK_STONE_BREAK, 1.0F, 1.1F);
            player.playSound(player.getLocation(), Sound.ENTITY_ITEM_PICKUP, 0.8F, 1.3F);
         }
         player.sendActionBar(TextUtil.text(
               "<gradient:#ff416c:#ff4b2b><bold>☠ Spawner Unstacked!</bold></gradient> <gray>Added 1x to inventory • Remaining: </gray><yellow><bold>x"
                     + active.getStackCount()
                     + "</bold></yellow>"
         ));
         return BreakResult.UNSTACKED_KEEP_BLOCK;
      } else {
         // Full break: remove registry + hologram + block BEFORE adding item -> 100% dupe-proof!
         this.removeSpawner(loc);
         block.setType(Material.AIR, false);
         this.scheduleSave();

         if (!isCreative) {
            Map<Integer, ItemStack> overflow = player.getInventory().addItem(spawnerItem);
            if (world != null && !overflow.isEmpty()) {
               overflow.values().forEach(left -> world.dropItemNaturally(player.getLocation(), left));
            }
            player.playSound(player.getLocation(), Sound.ENTITY_ITEM_PICKUP, 0.9F, 1.25F);
            player.sendActionBar(TextUtil.text(
                  "<gradient:#ff416c:#ff4b2b><bold>☠ Spawner Collected!</bold></gradient> <gray>Added <yellow><bold>x"
                        + giveStackCount
                        + " "
                        + active.getMobFriendlyName()
                        + " Spawner</bold></yellow> directly to your inventory.</gray>"
            ));
         }
         if (world != null) {
            world.playSound(loc, Sound.BLOCK_STONE_BREAK, 1.0F, 1.0F);
         }
         return BreakResult.REMOVED_FULLY;
      }
   }

   public boolean handleBreak(Location var1, Player var2) {
      if (var1 == null || var1.getWorld() == null) return true;
      BreakResult r = handleBreakDirect(var1.getBlock(), var2);
      return r == BreakResult.REMOVED_FULLY || r == BreakResult.NOT_CUSTOM;
   }

   public void loadData() {
      this.spawners.clear();
      if (this.dataFile.exists()) {
         YamlConfiguration var1 = YamlConfiguration.loadConfiguration(this.dataFile);
         ConfigurationSection var2 = var1.getConfigurationSection("spawners");
         if (var2 != null) {
            for (String var3 : var2.getKeys(false)) {
               ConfigurationSection var5 = var2.getConfigurationSection(var3);
               if (var5 != null) {
                  ActiveSpawner var6 = ActiveSpawner.loadFromConfig(var5);
                  if (var6 != null) {
                     this.spawners.put(var6.getLocation(), var6);
                  }
               }
            }
         }

         this.plugin.getLogger().info("Loaded " + this.spawners.size() + " active spawners.");
      }
   }

   public void saveData() {
      YamlConfiguration var1 = new YamlConfiguration();
      ConfigurationSection var2 = var1.createSection("spawners");
      int var3 = 0;

      for (ActiveSpawner var4 : this.spawners.values()) {
         ConfigurationSection var6 = var2.createSection("spawner_" + var3++);
         var4.saveToConfig(var6);
      }

      try {
         var1.save(this.dataFile);
      } catch (IOException var7) {
         this.plugin.getLogger().severe("Could not save spawners.yml: " + var7.getMessage());
      }
   }
}
