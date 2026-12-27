package com.sitakogenpawners.listener;

import com.sitakogenpawners.gui.SpawnerManageGUI;
import com.sitakogenpawners.manager.SpawnerManager;
import com.sitakogenpawners.model.ActiveSpawner;
import com.sitakogenpawners.model.SpawnerDrop;
import com.sitakogenpawners.model.StackedMob;
import com.sitakogenpawners.util.ItemFactory;
import com.sitakogenpawners.util.PDCUtil;
import com.sitakogenpawners.util.TextUtil;
import com.destroystokyo.paper.event.entity.EndermanAttackPlayerEvent;
import com.destroystokyo.paper.event.entity.EndermanEscapeEvent;
import io.papermc.paper.event.entity.ElderGuardianAppearanceEvent;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.block.CreatureSpawner;
import org.bukkit.block.TileState;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockExplodeEvent;
import org.bukkit.event.block.BlockPistonExtendEvent;
import org.bukkit.event.block.BlockPistonRetractEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.entity.EntityRegainHealthEvent;
import org.bukkit.event.entity.EntityTargetLivingEntityEvent;
import org.bukkit.event.entity.EntityTeleportEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.BlockStateMeta;
import org.bukkit.plugin.Plugin;

public class SpawnerMobListener implements Listener {
   private final Plugin plugin;
   private final SpawnerManager spawnerManager;
   private final PDCUtil pdcUtil;
   private final ItemFactory itemFactory;
   // Atomic same-tick re-entrancy guard prevents double-break / fast-break dupes!
   private final Set<Location> breakingGuard = ConcurrentHashMap.newKeySet();

   public SpawnerMobListener(Plugin var1, SpawnerManager var2, PDCUtil var3, ItemFactory var4) {
      this.plugin = var1;
      this.spawnerManager = var2;
      this.pdcUtil = var3;
      this.itemFactory = var4;
   }

   @EventHandler(
      priority = EventPriority.HIGHEST,
      ignoreCancelled = true
   )
   public void onBlockPlace(BlockPlaceEvent var1) {
      ItemStack var2 = var1.getItemInHand();
      if (this.pdcUtil.isSpawner(var2)) {
         Player var3 = var1.getPlayer();
         Block var4 = var1.getBlockAgainst();
         if (var4 != null && var4.getType() == Material.SPAWNER && this.spawnerManager.tryStackSpawner(var4.getLocation(), var2, var3)) {
            var1.setCancelled(true);
         } else {
            Block var5 = var1.getBlockPlaced();
            EntityType var6 = this.pdcUtil.getSpawnerMobType(var2);
            int var7 = this.pdcUtil.getSpawnerInterval(var2);
            int var8 = this.pdcUtil.getSpawnerMobsPerCycle(var2);
            int var9 = this.pdcUtil.getSpawnerStack(var2);
            double var10 = this.pdcUtil.getSpawnerMobHealth(var2);
            List<SpawnerDrop> var12 = this.pdcUtil.getSpawnerDrops(var2);
            ActiveSpawner var13 = new ActiveSpawner(var5.getLocation(), var3.getUniqueId(), var3.getName(), var6, var7, var8, var9, var10, var12);
            this.spawnerManager.addSpawner(var13);
            BlockState var15 = var5.getState();
            if (var15 instanceof CreatureSpawner cs && var6 != null) {
               cs.setSpawnedType(var6);
               cs.update(true, false);
               var15 = var5.getState();
            }
            if (var15 instanceof TileState var14) {
               this.pdcUtil.applySpawnerToTile(var14, var6, var7, var8, var9, var10, var12);
            }

            var3.sendMessage(
               TextUtil.text(
                  "<gradient:#ff416c:#ff4b2b><bold>☠ Mob Spawner Placed! ☠</bold></gradient> <gray>Spawning "
                     + var8 * var9
                     + "x "
                     + TextUtil.getFriendlyMobName(var6)
                     + " every "
                     + var7
                     + "s</gray>"
               )
            );
         }
      } else if (var2.getType() == Material.SPAWNER && var2.getItemMeta() instanceof BlockStateMeta bsm) {
         // Non-OP players have BlockEntityTag stripped by vanilla MC on spawner placement!
         // Explicitly restore the mob type from BlockStateMeta so natural spawners NEVER turn into empty/pig spawners!
         if (bsm.getBlockState() instanceof CreatureSpawner itemCs && itemCs.getSpawnedType() != null) {
            Block placed = var1.getBlockPlaced();
            if (placed.getState() instanceof CreatureSpawner worldCs) {
               worldCs.setSpawnedType(itemCs.getSpawnedType());
               worldCs.update(true, false);
            }
         }
      }
   }

   @EventHandler(
      priority = EventPriority.HIGHEST,
      ignoreCancelled = true
   )
   public void onBlockBreak(BlockBreakEvent event) {
      Block block = event.getBlock();
      if (block.getType() != Material.SPAWNER) {
         return;
      }

      // Normalize to exact block coordinates for atomic per-tick double-break guard
      Location blockKey = new Location(block.getWorld(), block.getX(), block.getY(), block.getZ());
      if (!this.breakingGuard.add(blockKey)) {
         event.setCancelled(true);
         event.setDropItems(false);
         event.setExpToDrop(0);
         return;
      }
      Bukkit.getScheduler().runTask(this.plugin, () -> this.breakingGuard.remove(blockKey));

      Player player = event.getPlayer();
      event.setDropItems(false);
      event.setExpToDrop(0);

      // 1. Custom SitakoGenPawners spawner (from RAM or recovered from TileState PDC!)
      SpawnerManager.BreakResult result = this.spawnerManager.handleBreakDirect(block, player);
      if (result != SpawnerManager.BreakResult.NOT_CUSTOM) {
         // Cancel Bukkit break on BOTH unstack AND full removal (we already atomically set AIR on full removal)
         // so RoseStacker / SilkTouch / vanilla can NEVER race or drop an empty/duplicate spawner!
         event.setCancelled(true);
         return;
      }

      // 2. Natural / Vanilla CreatureSpawner (works with OR without Silk Touch, direct to inventory, dupe-proof!)
      if (block.getState() instanceof CreatureSpawner cs) {
         EntityType spawnedType = cs.getSpawnedType();
         if (spawnedType == null) {
            spawnedType = EntityType.PIG;
         }

         if (player.getGameMode() == GameMode.CREATIVE) {
            block.setType(Material.AIR, false);
            event.setCancelled(true);
            return;
         }

         ItemStack vanillaSpawner = new ItemStack(Material.SPAWNER, 1);
         if (vanillaSpawner.getItemMeta() instanceof BlockStateMeta bsm) {
            BlockState state = bsm.getBlockState();
            if (state instanceof CreatureSpawner itemCs) {
               itemCs.setSpawnedType(spawnedType);
               bsm.setBlockState(itemCs);
            }
            bsm.displayName(TextUtil.text("<yellow><bold>" + TextUtil.getFriendlyMobName(spawnedType) + " Spawner</bold></yellow>"));
            vanillaSpawner.setItemMeta(bsm);
         }

         if (!SpawnerManager.hasInventorySpace(player, vanillaSpawner)) {
            event.setCancelled(true);
            player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 1.0F, 1.0F);
            player.sendActionBar(TextUtil.text("<red><bold>✖ Inventory Full!</bold> Free 1 slot before mining this spawner.</red>"));
            return;
         }

         // Atomically clear block FIRST, cancel event so no other plugin drops a duplicate, then add to inventory!
         block.setType(Material.AIR, false);
         event.setCancelled(true);
         Map<Integer, ItemStack> overflow = player.getInventory().addItem(vanillaSpawner);
         if (!overflow.isEmpty()) {
            overflow.values().forEach(left -> block.getWorld().dropItemNaturally(player.getLocation(), left));
         }
         block.getWorld().playSound(block.getLocation(), Sound.BLOCK_STONE_BREAK, 1.0F, 1.0F);
         player.playSound(player.getLocation(), Sound.ENTITY_ITEM_PICKUP, 0.9F, 1.25F);
         player.sendActionBar(TextUtil.text("<green>✦ Added <yellow><bold>" + TextUtil.getFriendlyMobName(spawnedType) + " Spawner</bold></yellow> directly to your inventory!</green>"));
      }
   }

   @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
   public void onSpawnerEntityExplode(EntityExplodeEvent event) {
      event.blockList().removeIf(b -> b.getType() == Material.SPAWNER && this.spawnerManager.getSpawner(b.getLocation()) != null);
   }

   @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
   public void onSpawnerBlockExplode(BlockExplodeEvent event) {
      event.blockList().removeIf(b -> b.getType() == Material.SPAWNER && this.spawnerManager.getSpawner(b.getLocation()) != null);
   }

   @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
   public void onSpawnerPistonExtend(BlockPistonExtendEvent event) {
      for (Block b : event.getBlocks()) {
         if (b.getType() == Material.SPAWNER && this.spawnerManager.getSpawner(b.getLocation()) != null) {
            event.setCancelled(true);
            return;
         }
      }
   }

   @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
   public void onSpawnerPistonRetract(BlockPistonRetractEvent event) {
      for (Block b : event.getBlocks()) {
         if (b.getType() == Material.SPAWNER && this.spawnerManager.getSpawner(b.getLocation()) != null) {
            event.setCancelled(true);
            return;
         }
      }
   }

   @EventHandler(
      priority = EventPriority.NORMAL
   )
   public void onPlayerInteract(PlayerInteractEvent var1) {
      if (var1.getHand() == EquipmentSlot.HAND) {
         if (var1.getAction() == Action.RIGHT_CLICK_BLOCK) {
            Block var2 = var1.getClickedBlock();
            if (var2 != null && var2.getType() == Material.SPAWNER) {
               ActiveSpawner var3 = this.spawnerManager.getSpawner(var2.getLocation());
               if (var3 != null) {
                  Player var4 = var1.getPlayer();
                  ItemStack var5 = var1.getItem();
                  if (var5 != null && this.pdcUtil.isSpawner(var5) && this.spawnerManager.tryStackSpawner(var2.getLocation(), var5, var4)) {
                     var1.setCancelled(true);
                  } else if (!var4.isSneaking() || var5 == null || var5.getType().isAir()) {
                     var1.setCancelled(true);
                     SpawnerManageGUI.open(var4, var3);
                  }
               }
            }
         }
      }
   }

   @EventHandler(
      priority = EventPriority.HIGHEST,
      ignoreCancelled = true
   )
   public void onEntityTarget(EntityTargetLivingEntityEvent var1) {
      Entity var2 = var1.getEntity();
      if (this.spawnerManager.getStackedMob(var2.getUniqueId()) != null) {
         var1.setCancelled(true);
      }
   }

   @EventHandler(
      priority = EventPriority.HIGHEST,
      ignoreCancelled = true
   )
   public void onEntityDamage(EntityDamageByEntityEvent var1) {
      Entity var2 = var1.getDamager();
      if (this.spawnerManager.getStackedMob(var2.getUniqueId()) != null) {
         var1.setCancelled(true);
      }
   }

   @EventHandler(
      priority = EventPriority.MONITOR,
      ignoreCancelled = true
   )
   public void onStackedMobDamaged(EntityDamageEvent var1) {
      Entity var2 = var1.getEntity();
      StackedMob var3 = this.spawnerManager.getStackedMob(var2.getUniqueId());
      if (var3 != null && var2 instanceof LivingEntity var4 && var4.isValid()) {
         Bukkit.getScheduler().runTask(this.plugin, () -> {
            if (var4.isValid() && !var4.isDead()) {
               this.spawnerManager.updateMobDisplay(var3, var4);
            }
         });
      }
   }

   @EventHandler(
      priority = EventPriority.HIGHEST,
      ignoreCancelled = true
   )
   public void onEntityTeleport(EntityTeleportEvent var1) {
      if (this.spawnerManager.getStackedMob(var1.getEntity().getUniqueId()) != null) {
         var1.setCancelled(true);
      }
   }

   @EventHandler(
      priority = EventPriority.HIGHEST,
      ignoreCancelled = true
   )
   public void onEndermanEscape(EndermanEscapeEvent var1) {
      if (this.spawnerManager.getStackedMob(var1.getEntity().getUniqueId()) != null) {
         var1.setCancelled(true);
      }
   }

   @EventHandler(
      priority = EventPriority.HIGHEST,
      ignoreCancelled = true
   )
   public void onEndermanAttack(EndermanAttackPlayerEvent var1) {
      if (this.spawnerManager.getStackedMob(var1.getEntity().getUniqueId()) != null) {
         var1.setCancelled(true);
      }
   }

   @EventHandler(
      priority = EventPriority.HIGHEST,
      ignoreCancelled = true
   )
   public void onElderGuardianAppearance(ElderGuardianAppearanceEvent var1) {
      if (this.spawnerManager.getStackedMob(var1.getEntity().getUniqueId()) != null) {
         var1.setCancelled(true);
      }
   }

   @EventHandler(
      priority = EventPriority.HIGHEST,
      ignoreCancelled = true
   )
   public void onEntityRegainHealth(EntityRegainHealthEvent var1) {
      if (this.spawnerManager.getStackedMob(var1.getEntity().getUniqueId()) != null) {
         var1.setCancelled(true);
      }
   }

   @EventHandler(
      priority = EventPriority.HIGHEST
   )
   public void onEntityDeath(EntityDeathEvent var1) {
      LivingEntity var2 = var1.getEntity();
      StackedMob var3 = this.spawnerManager.getStackedMob(var2.getUniqueId());
      if (var3 != null) {
         if (var3.getPassengerDisplayUuid() != null) {
            Entity var4 = Bukkit.getEntity(var3.getPassengerDisplayUuid());
            if (var4 != null) {
               var4.remove();
            }
         }

         this.spawnerManager.removeStackedMob(var2.getUniqueId());
         var1.getDrops().clear();
         int var15 = var3.getStackSize();
         List<SpawnerDrop> var5 = var3.getDrops();
         if (var5 != null && !var5.isEmpty()) {
            for (SpawnerDrop var6 : var5) {
               if (var6 != null && var6.getItem() != null && !var6.getItem().getType().isAir()) {
                  ItemStack var8 = var6.getItem();
                  int var9 = 0;
                  double var10 = var6.getChancePercent();
                  if (var10 >= 100.0) {
                     var9 = var8.getAmount() * var15;
                  } else if (var10 > 0.0) {
                     for (int var12 = 0; var12 < var15; var12++) {
                        if (ThreadLocalRandom.current().nextDouble() * 100.0 < var10) {
                           var9 += var8.getAmount();
                        }
                     }
                  }

                  if (var9 > 0) {
                     int var16 = var8.getMaxStackSize();

                     while (var9 > 0) {
                        int var13 = Math.min(var9, var16);
                        ItemStack var14 = var8.clone();
                        var14.setAmount(var13);
                        var1.getDrops().add(var14);
                        var9 -= var13;
                     }
                  }
               }
            }
         }

         var1.setDroppedExp(var1.getDroppedExp() * var15);
      }
   }
}
