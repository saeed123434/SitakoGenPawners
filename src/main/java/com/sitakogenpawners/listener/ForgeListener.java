package com.sitakogenpawners.listener;

import com.sitakogenpawners.SitakoGenPawnersPlugin;
import com.sitakogenpawners.gui.AutoSellSettingsGUI;
import com.sitakogenpawners.gui.BeaconEconomyGUI;
import com.sitakogenpawners.gui.BeaconHelpGUI;
import com.sitakogenpawners.gui.BeaconSettingsGUI;
import com.sitakogenpawners.gui.ChestCreatorGUI;
import com.sitakogenpawners.gui.DropConfigGUI;
import com.sitakogenpawners.gui.ForgeGUI;
import com.sitakogenpawners.gui.FuelCreatorGUI;
import com.sitakogenpawners.gui.FuelSettingsGUI;
import com.sitakogenpawners.gui.GeneratorHubGUI;
import com.sitakogenpawners.gui.MobSelectorGUI;
import com.sitakogenpawners.gui.PresetManagerGUI;
import com.sitakogenpawners.gui.SpawnerForgeGUI;
import com.sitakogenpawners.gui.SpawnerLootGUI;
import com.sitakogenpawners.gui.SpawnerManageGUI;
import com.sitakogenpawners.gui.VoucherCreatorGUI;
import com.sitakogenpawners.manager.ForgeSessionManager;
import com.sitakogenpawners.manager.PriceManager;
import com.sitakogenpawners.model.ForgeSession;
import com.sitakogenpawners.model.GeneratorRecipe;
import com.sitakogenpawners.model.SpawnerDrop;
import com.sitakogenpawners.model.SpawnerForgeSession;
import com.sitakogenpawners.model.SpawnerPreset;
import com.sitakogenpawners.util.ItemFactory;
import com.sitakogenpawners.util.TextUtil;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;

public class ForgeListener implements Listener {
   private final Plugin plugin;
   private final ForgeSessionManager sessionManager;
   private final ItemFactory itemFactory;
   private final PriceManager priceManager;
   private final Map<UUID, SpawnerForgeSession> awaitingSpawnerMobHealth = new ConcurrentHashMap<>();

   public ForgeListener(Plugin var1, ForgeSessionManager var2, ItemFactory var3, PriceManager var4) {
      this.plugin = var1;
      this.sessionManager = var2;
      this.itemFactory = var3;
      this.priceManager = var4;
   }

   @EventHandler(
      priority = EventPriority.HIGHEST
   )
   public void onInventoryClick(InventoryClickEvent var1) {
      InventoryHolder var3;
      if ((var3 = var1.getInventory().getHolder()) instanceof DropConfigGUI) {
         DropConfigGUI var2 = (DropConfigGUI)var3;
         var1.setCancelled(true);
         HumanEntity var5;
         if ((var5 = var1.getWhoClicked()) instanceof Player) {
            Player var4 = (Player)var5;
            if (var1.getClickedInventory() == var1.getView().getBottomInventory()) {
               var2.handleBottomInventoryClick(var4, var1.getCurrentItem());
            } else if (var1.getClickedInventory() == var1.getInventory()) {
               var2.handleClick(var4, var1.getSlot(), var1.getClick());
            }
         }
      } else {
         InventoryHolder var40;
         if ((var40 = var1.getInventory().getHolder()) instanceof BeaconSettingsGUI) {
            BeaconSettingsGUI var39 = (BeaconSettingsGUI)var40;
            var1.setCancelled(true);
            HumanEntity var7;
            if ((var7 = var1.getWhoClicked()) instanceof Player) {
               Player var6 = (Player)var7;
               if (var1.getClickedInventory() == var1.getView().getBottomInventory()) {
                  var39.handleBottomInventoryClick(var6, var1.getCurrentItem());
               } else if (var1.getClickedInventory() == var1.getInventory()) {
                  var39.handleClick(var6, var1.getSlot(), var1.getClick());
               }
            }
         } else {
            InventoryHolder var42;
            if ((var42 = var1.getInventory().getHolder()) instanceof BeaconEconomyGUI) {
               BeaconEconomyGUI var41 = (BeaconEconomyGUI)var42;
               var1.setCancelled(true);
               HumanEntity var9;
               if ((var9 = var1.getWhoClicked()) instanceof Player) {
                  Player var8 = (Player)var9;
                  if (var1.getClickedInventory() == var1.getView().getBottomInventory()) {
                     var41.handleBottomInventoryClick(var8, var1.getCurrentItem());
                  } else if (var1.getClickedInventory() == var1.getInventory()) {
                     var41.handleClick(var8, var1.getSlot(), var1.getClick());
                  }
               }
            } else {
               InventoryHolder var44;
               if ((var44 = var1.getInventory().getHolder()) instanceof BeaconHelpGUI) {
                  BeaconHelpGUI var43 = (BeaconHelpGUI)var44;
                  var1.setCancelled(true);
                  HumanEntity var11;
                  if ((var11 = var1.getWhoClicked()) instanceof Player) {
                     Player var10 = (Player)var11;
                     if (var1.getClickedInventory() == var1.getInventory()) {
                        var43.handleClick(var10, var1.getSlot(), var1.getClick());
                     }
                  }
               } else {
                  InventoryHolder var46;
                  if ((var46 = var1.getInventory().getHolder()) instanceof AutoSellSettingsGUI) {
                     AutoSellSettingsGUI var45 = (AutoSellSettingsGUI)var46;
                     var1.setCancelled(true);
                     HumanEntity var13;
                     if ((var13 = var1.getWhoClicked()) instanceof Player) {
                        Player var12 = (Player)var13;
                        if (var1.getClickedInventory() == var1.getInventory()) {
                           var45.handleClick(var12, var1.getSlot(), var1.getClick());
                        }
                     }
                  } else {
                     InventoryHolder var48;
                     if ((var48 = var1.getInventory().getHolder()) instanceof ChestCreatorGUI) {
                        ChestCreatorGUI var47 = (ChestCreatorGUI)var48;
                        var1.setCancelled(true);
                        HumanEntity var15;
                        if ((var15 = var1.getWhoClicked()) instanceof Player) {
                           Player var14 = (Player)var15;
                           if (var1.getClickedInventory() == var1.getInventory()) {
                              var47.handleClick(var14, var1.getSlot(), var1.getClick());
                           }
                        }
                     } else {
                        InventoryHolder var50;
                        if ((var50 = var1.getInventory().getHolder()) instanceof PresetManagerGUI) {
                           PresetManagerGUI var49 = (PresetManagerGUI)var50;
                           var1.setCancelled(true);
                           HumanEntity var17;
                           if ((var17 = var1.getWhoClicked()) instanceof Player) {
                              Player var16 = (Player)var17;
                              if (var1.getClickedInventory() == var1.getInventory()) {
                                 var49.handleClick(var16, var1.getSlot(), var1.getClick());
                              }
                           }
                        } else {
                           InventoryHolder var52;
                           if ((var52 = var1.getInventory().getHolder()) instanceof GeneratorHubGUI) {
                              GeneratorHubGUI var51 = (GeneratorHubGUI)var52;
                              var1.setCancelled(true);
                              HumanEntity var19;
                              if ((var19 = var1.getWhoClicked()) instanceof Player) {
                                 Player var18 = (Player)var19;
                                 if (var1.getClickedInventory() == var1.getInventory()) {
                                    var51.handleClick(var18, var1.getSlot());
                                 }
                              }
                           } else {
                              InventoryHolder var54;
                              if ((var54 = var1.getInventory().getHolder()) instanceof VoucherCreatorGUI) {
                                 VoucherCreatorGUI var53 = (VoucherCreatorGUI)var54;
                                 var1.setCancelled(true);
                                 HumanEntity var21;
                                 if ((var21 = var1.getWhoClicked()) instanceof Player) {
                                    Player var20 = (Player)var21;
                                    if (var1.getClickedInventory() == var1.getInventory()) {
                                       var53.handleClick(var20, var1.getSlot(), var1.getClick());
                                    }
                                 }
                              } else {
                                 InventoryHolder var56;
                                 if ((var56 = var1.getInventory().getHolder()) instanceof FuelSettingsGUI) {
                                    FuelSettingsGUI var55 = (FuelSettingsGUI)var56;
                                    var1.setCancelled(true);
                                    HumanEntity var23;
                                    if ((var23 = var1.getWhoClicked()) instanceof Player) {
                                       Player var22 = (Player)var23;
                                       if (var1.getClickedInventory() == var1.getInventory()) {
                                          var55.handleClick(var22, var1.getSlot(), var1.getClick());
                                       }
                                    }
                                 } else {
                                    InventoryHolder var58;
                                    if ((var58 = var1.getInventory().getHolder()) instanceof FuelCreatorGUI) {
                                       FuelCreatorGUI var57 = (FuelCreatorGUI)var58;
                                       var1.setCancelled(true);
                                       HumanEntity var25;
                                       if ((var25 = var1.getWhoClicked()) instanceof Player) {
                                          Player var24 = (Player)var25;
                                          if (var1.getClickedInventory() == var1.getInventory()) {
                                             var57.handleClick(var24, var1.getSlot(), var1.getClick());
                                          }
                                       }
                                    } else {
                                       InventoryHolder var60;
                                       if ((var60 = var1.getInventory().getHolder()) instanceof SpawnerForgeGUI) {
                                          SpawnerForgeGUI var59 = (SpawnerForgeGUI)var60;
                                          var1.setCancelled(true);
                                          HumanEntity var27;
                                          if ((var27 = var1.getWhoClicked()) instanceof Player) {
                                             Player var26 = (Player)var27;
                                             if (var1.getClickedInventory() == var1.getInventory()) {
                                                this.handleSpawnerForgeClick(var26, var59, var1.getSlot(), var1.getClick());
                                             }
                                          }
                                       } else {
                                          InventoryHolder var62;
                                          if ((var62 = var1.getInventory().getHolder()) instanceof MobSelectorGUI) {
                                             MobSelectorGUI var61 = (MobSelectorGUI)var62;
                                             var1.setCancelled(true);
                                             HumanEntity var29;
                                             if ((var29 = var1.getWhoClicked()) instanceof Player) {
                                                Player var28 = (Player)var29;
                                                if (var1.getClickedInventory() == var1.getInventory()) {
                                                   this.handleMobSelectorClick(var28, var61, var1.getSlot());
                                                }
                                             }
                                          } else {
                                             InventoryHolder var64;
                                             if ((var64 = var1.getInventory().getHolder()) instanceof SpawnerLootGUI) {
                                                SpawnerLootGUI var63 = (SpawnerLootGUI)var64;
                                                var1.setCancelled(true);
                                                HumanEntity var31;
                                                if ((var31 = var1.getWhoClicked()) instanceof Player) {
                                                   Player var30 = (Player)var31;
                                                   this.handleSpawnerLootClick(var30, var63, var1);
                                                }
                                             } else if (var1.getInventory().getHolder() instanceof SpawnerManageGUI) {
                                                var1.setCancelled(true);
                                                HumanEntity var67;
                                                if (var1.getSlot() == 22 && (var67 = var1.getWhoClicked()) instanceof Player) {
                                                   Player var65 = (Player)var67;
                                                   var65.closeInventory();
                                                }
                                             } else {
                                                InventoryHolder var68;
                                                if ((var68 = var1.getInventory().getHolder()) instanceof ForgeGUI) {
                                                   ForgeGUI var66 = (ForgeGUI)var68;
                                                   var1.setCancelled(true);
                                                   HumanEntity var33;
                                                   if (var1.getClickedInventory() == var1.getInventory() && (var33 = var1.getWhoClicked()) instanceof Player) {
                                                      Player var32 = (Player)var33;
                                                      ForgeSession var34 = var66.getSession();
                                                      int var35 = var1.getSlot();
                                                      ClickType var36 = var1.getClick();
                                                      if (var34.getPage() == 1) {
                                                         if (var35 == 4) {
                                                            if (var36.isShiftClick()) {
                                                               var34.setPromptState(ForgeSession.PromptState.CAPACITY_INPUT);
                                                               var32.closeInventory();
                                                               var32.sendMessage(
                                                                  TextUtil.text(
                                                                     "<yellow>Enter the exact max storage capacity in chat (e.g. <white><bold>1000</bold></white>) or type <red><bold>cancel</bold></red>:</yellow>"
                                                                  )
                                                               );
                                                            } else if (var36.isLeftClick()) {
                                                               var34.adjustCapacity(100);
                                                               var32.playSound(var32.getLocation(), Sound.UI_BUTTON_CLICK, 0.7F, 1.2F);
                                                               var66.refresh();
                                                            } else if (var36.isRightClick()) {
                                                               var34.adjustCapacity(-100);
                                                               var32.playSound(var32.getLocation(), Sound.UI_BUTTON_CLICK, 0.7F, 0.8F);
                                                               var66.refresh();
                                                            }

                                                            return;
                                                         }

                                                         if (var35 == 52) {
                                                            var34.setPage(2);
                                                            var32.playSound(var32.getLocation(), Sound.ITEM_BOOK_PAGE_TURN, 0.8F, 1.2F);
                                                            var32.openInventory(new ForgeGUI(var34).getInventory());
                                                            return;
                                                         }

                                                         if (var35 == 53) {
                                                            var32.openInventory(new DropConfigGUI(var34, this.priceManager).getInventory());
                                                            var32.playSound(var32.getLocation(), Sound.BLOCK_DISPENSER_DISPENSE, 0.8F, 1.2F);
                                                            return;
                                                         }

                                                         if (var35 >= 18 && var35 <= 35) {
                                                            int var37 = var35 - 18;
                                                            if (var37 < var34.getDropRoster().size()) {
                                                               GeneratorRecipe var38 = var34.getDropRoster().get(var37);
                                                               var34.removeDrop(var37);
                                                               var32.playSound(var32.getLocation(), Sound.UI_BUTTON_CLICK, 0.8F, 0.5F);
                                                               var32.sendMessage(
                                                                  TextUtil.text(
                                                                     "<yellow>Removed <white>"
                                                                        + var38.getFriendlyName()
                                                                        + "</white> from drop roster.</yellow>"
                                                                  )
                                                               );
                                                               var66.refresh();
                                                            }

                                                            return;
                                                         }
                                                      } else {
                                                         if (var35 == 20) {
                                                            if (var36.isShiftClick()) {
                                                               var34.setPromptState(ForgeSession.PromptState.MAX_FUEL_INPUT);
                                                               var32.closeInventory();
                                                               var32.sendMessage(
                                                                  TextUtil.text(
                                                                     "<yellow>Enter the exact max fuel capacity in chat (e.g. <white><bold>2500</bold></white>) or type <red><bold>cancel</bold></red>:</yellow>"
                                                                  )
                                                               );
                                                            } else if (var36.isLeftClick()) {
                                                               var34.adjustMaxFuel(500);
                                                               var32.playSound(var32.getLocation(), Sound.UI_BUTTON_CLICK, 0.7F, 1.2F);
                                                               var66.refresh();
                                                            } else if (var36.isRightClick()) {
                                                               var34.adjustMaxFuel(-500);
                                                               var32.playSound(var32.getLocation(), Sound.UI_BUTTON_CLICK, 0.7F, 0.8F);
                                                               var66.refresh();
                                                            }

                                                            return;
                                                         }

                                                         if (var35 == 22) {
                                                            int var70 = var34.getMaxFuel();
                                                            if (var70 < 5000) {
                                                               var34.setMaxFuel(5000);
                                                               var34.setBurnRate(2);
                                                            } else if (var70 < 25000) {
                                                               var34.setMaxFuel(25000);
                                                               var34.setBurnRate(5);
                                                            } else if (var70 < 50000) {
                                                               var34.setMaxFuel(50000);
                                                               var34.setBurnRate(10);
                                                            } else {
                                                               var34.setMaxFuel(1000);
                                                               var34.setBurnRate(1);
                                                            }

                                                            var32.playSound(var32.getLocation(), Sound.BLOCK_NOTE_BLOCK_CHIME, 0.8F, 1.3F);
                                                            var66.refresh();
                                                            return;
                                                         }

                                                         if (var35 == 24) {
                                                            if (var36.isShiftClick()) {
                                                               var34.setPromptState(ForgeSession.PromptState.BURN_RATE_INPUT);
                                                               var32.closeInventory();
                                                               var32.sendMessage(
                                                                  TextUtil.text(
                                                                     "<yellow>Enter the fuel burn rate per drop in chat (e.g. <white><bold>2</bold></white>) or type <red><bold>cancel</bold></red>:</yellow>"
                                                                  )
                                                               );
                                                            } else if (var36.isLeftClick()) {
                                                               var34.adjustBurnRate(1);
                                                               var32.playSound(var32.getLocation(), Sound.UI_BUTTON_CLICK, 0.7F, 1.2F);
                                                               var66.refresh();
                                                            } else if (var36.isRightClick()) {
                                                               var34.adjustBurnRate(-1);
                                                               var32.playSound(var32.getLocation(), Sound.UI_BUTTON_CLICK, 0.7F, 0.8F);
                                                               var66.refresh();
                                                            }

                                                            return;
                                                         }

                                                         if (var35 == 45) {
                                                            var34.setPage(1);
                                                            var32.playSound(var32.getLocation(), Sound.ITEM_BOOK_PAGE_TURN, 0.8F, 1.0F);
                                                            var32.openInventory(new ForgeGUI(var34).getInventory());
                                                            return;
                                                         }
                                                      }

                                                      if (var35 == 49) {
                                                         if (var34.getDropRoster().isEmpty()) {
                                                            var32.playSound(var32.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 1.0F, 0.8F);
                                                            var32.sendMessage(
                                                               TextUtil.text("<red>You must add at least one drop to the roster before forging!</red>")
                                                            );
                                                         } else {
                                                            ItemStack var69 = this.itemFactory
                                                               .createBeacon(
                                                                  var34.getMaxCapacity(),
                                                                  var34.getDropRoster(),
                                                                  false,
                                                                  0L,
                                                                  0,
                                                                  var34.getMaxFuel(),
                                                                  var34.getBurnRate()
                                                               );
                                                            HashMap<Integer, ItemStack> var71 = var32.getInventory().addItem(new ItemStack[]{var69});
                                                            if (!var71.isEmpty()) {
                                                               var32.getWorld().dropItemNaturally(var32.getLocation(), var69);
                                                            }

                                                            var32.playSound(var32.getLocation(), Sound.BLOCK_ANVIL_USE, 1.0F, 1.0F);
                                                            var32.sendMessage(
                                                               TextUtil.text(
                                                                  "<green>⚡ <bold>Beacon Generator</bold> forged! Capacity: <gold>"
                                                                     + var34.getMaxCapacity()
                                                                     + "</gold>, Fuel: <gold>"
                                                                     + var34.getMaxFuel()
                                                                     + "u ("
                                                                     + var34.getBurnRate()
                                                                     + " burn)</gold>, Drops: <gold>"
                                                                     + var34.getDropRoster().size()
                                                                     + "</gold> types.</green>"
                                                               )
                                                            );
                                                            var34.setPromptState(ForgeSession.PromptState.NONE);
                                                            var32.closeInventory();
                                                         }
                                                      } else if (var35 == 51) {
                                                         if (var34.getDropRoster().isEmpty()) {
                                                            var32.playSound(var32.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 1.0F, 0.8F);
                                                            var32.sendMessage(
                                                               TextUtil.text(
                                                                  "<red>You must add at least one drop to the roster before saving as a preset!</red>"
                                                               )
                                                            );
                                                         } else {
                                                            var34.setPromptState(ForgeSession.PromptState.PRESET_NAME_INPUT);
                                                            var32.closeInventory();
                                                            var32.playSound(var32.getLocation(), Sound.BLOCK_NOTE_BLOCK_BELL, 0.8F, 1.2F);
                                                            var32.sendMessage(
                                                               TextUtil.text("<gradient:#ffd200:#f7971e><bold>✦ SAVE BEACON PRESET ✦</bold></gradient>")
                                                            );
                                                            var32.sendMessage(
                                                               TextUtil.text(
                                                                  "<yellow>Enter a unique preset name in chat (e.g. <white><bold>Tier1_Miner</bold></white>) or type '<red>cancel</red>':</yellow>"
                                                               )
                                                            );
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
                     }
                  }
               }
            }
         }
      }
   }

   @EventHandler(
      priority = EventPriority.HIGHEST
   )
   public void onInventoryDrag(InventoryDragEvent var1) {
      InventoryHolder var3;
      if ((var3 = var1.getInventory().getHolder()) instanceof SpawnerLootGUI) {
         SpawnerLootGUI var2 = (SpawnerLootGUI)var3;

         for (int var4 : var1.getRawSlots()) {
            if (var4 < 54 && var2.isProtectedSlot(var4)) {
               var1.setCancelled(true);
               break;
            }
         }
      } else {
         if (var1.getInventory().getHolder() instanceof SpawnerForgeGUI
            || var1.getInventory().getHolder() instanceof MobSelectorGUI
            || var1.getInventory().getHolder() instanceof SpawnerManageGUI
            || var1.getInventory().getHolder() instanceof ForgeGUI
            || var1.getInventory().getHolder() instanceof DropConfigGUI
            || var1.getInventory().getHolder() instanceof BeaconSettingsGUI
            || var1.getInventory().getHolder() instanceof BeaconEconomyGUI
            || var1.getInventory().getHolder() instanceof BeaconHelpGUI
            || var1.getInventory().getHolder() instanceof AutoSellSettingsGUI
            || var1.getInventory().getHolder() instanceof ChestCreatorGUI
            || var1.getInventory().getHolder() instanceof PresetManagerGUI
            || var1.getInventory().getHolder() instanceof GeneratorHubGUI
            || var1.getInventory().getHolder() instanceof VoucherCreatorGUI
            || var1.getInventory().getHolder() instanceof FuelSettingsGUI
            || var1.getInventory().getHolder() instanceof FuelCreatorGUI) {
            var1.setCancelled(true);
         }
      }
   }

   @EventHandler(
      priority = EventPriority.LOWEST
   )
   public void onChat(AsyncPlayerChatEvent var1) {
      Player var2 = var1.getPlayer();
      SpawnerForgeSession var3 = this.awaitingSpawnerMobHealth.get(var2.getUniqueId());
      if (var3 != null) {
         var1.setCancelled(true);
         String var24 = var1.getMessage().trim();
         if (var24.equalsIgnoreCase("cancel")) {
            this.awaitingSpawnerMobHealth.remove(var2.getUniqueId());
            var2.sendMessage(TextUtil.text("<yellow>Mob health input cancelled.</yellow>"));
            Bukkit.getScheduler().runTask(this.plugin, () -> {
               if (var2.isOnline()) {
                  var2.openInventory(new SpawnerForgeGUI(var3).getInventory());
               }
            });
         } else {
            try {
               double var25 = Double.parseDouble(var24);
               if (var25 <= 0.0) {
                  var2.sendMessage(TextUtil.text("<red>Health must be greater than 0! Try again or type '<yellow>cancel</yellow>':</red>"));
                  return;
               }

               final double clampedHp = Math.min(2048.0, Math.max(1.0, var25));
               this.awaitingSpawnerMobHealth.remove(var2.getUniqueId());
               var3.setMobHealth(clampedHp);
               Bukkit.getScheduler().runTask(this.plugin, () -> {
                  if (var2.isOnline()) {
                     var2.openInventory(new SpawnerForgeGUI(var3).getInventory());
                     String var4x = clampedHp == (double)((long)clampedHp) ? String.format(Locale.US, "%.0f", clampedHp) : String.format(Locale.US, "%.1f", clampedHp);
                     var2.sendMessage(TextUtil.text("<green>✔ Set mob health to <red><bold>❤ " + var4x + " HP</bold></red>!</green>"));
                     var2.playSound(var2.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 0.7F, 1.4F);
                  }
               });
            } catch (NumberFormatException var13) {
               var2.sendMessage(TextUtil.text("<red>Invalid number! Please enter a valid number (e.g. 100) or type '<yellow>cancel</yellow>'.</red>"));
            }
         }
      } else {
         ForgeSession var4 = this.sessionManager.getSession(var2.getUniqueId());
         if (var4 != null && var4.getPromptState() != ForgeSession.PromptState.NONE) {
            var1.setCancelled(true);
            String var5 = var1.getMessage().trim();
            if (var5.equalsIgnoreCase("cancel")) {
               ForgeSession.PromptState var37 = var4.getPromptState();
               var4.setPromptState(ForgeSession.PromptState.NONE);
               var2.sendMessage(TextUtil.text("<yellow>Input cancelled.</yellow>"));
               if (var37 == ForgeSession.PromptState.PLACEMENT_LIMIT_INPUT || var37 == ForgeSession.PromptState.CHUNK_LIMIT_INPUT) {
                  Bukkit.getScheduler()
                     .runTask(
                        this.plugin,
                        () -> {
                           if (var2.isOnline()) {
                              Plugin var3x = this.plugin;
                              if (this.plugin instanceof SitakoGenPawnersPlugin) {
                                 SitakoGenPawnersPlugin var2x = (SitakoGenPawnersPlugin)var3x;
                                 var2.openInventory(
                                    new BeaconSettingsGUI(var2x, var2x.getPriceManager(), var2x.getGeneratorManager(), var2x.getHologramManager(), 1)
                                       .getInventory()
                                 );
                              }
                           }
                        }
                     );
               } else if (var37 == ForgeSession.PromptState.CUSTOM_VOUCHER_DURATION) {
                  Bukkit.getScheduler().runTask(this.plugin, () -> {
                     if (var2.isOnline()) {
                        Plugin var3x = this.plugin;
                        if (this.plugin instanceof SitakoGenPawnersPlugin) {
                           SitakoGenPawnersPlugin var2x = (SitakoGenPawnersPlugin)var3x;
                           var2.openInventory(new VoucherCreatorGUI(var2x, var2x.getItemFactory()).getInventory());
                        }
                     }
                  });
               } else if (var37 == ForgeSession.PromptState.CUSTOM_FUEL_UNITS) {
                  Bukkit.getScheduler().runTask(this.plugin, () -> {
                     if (var2.isOnline()) {
                        Plugin var3x = this.plugin;
                        if (this.plugin instanceof SitakoGenPawnersPlugin) {
                           SitakoGenPawnersPlugin var2x = (SitakoGenPawnersPlugin)var3x;
                           var2.openInventory(new FuelCreatorGUI(var2x, var2x.getItemFactory()).getInventory());
                        }
                     }
                  });
               } else if (var37 != ForgeSession.PromptState.CHEST_BUY_PRICE_INPUT && var37 != ForgeSession.PromptState.CHEST_VOUCHER_DURATION_INPUT) {
                  this.reopenGui(var2, var4);
               } else {
                  Bukkit.getScheduler().runTask(this.plugin, () -> {
                     if (var2.isOnline()) {
                        Plugin var4x = this.plugin;
                        if (this.plugin instanceof SitakoGenPawnersPlugin) {
                           SitakoGenPawnersPlugin var3x = (SitakoGenPawnersPlugin)var4x;
                           var2.openInventory(new ChestCreatorGUI(var3x, var3x.getItemFactory(), var4).getInventory());
                        }
                     }
                  });
               }
            } else if (var4.getPromptState() == ForgeSession.PromptState.CUSTOM_FUEL_UNITS) {
               try {
                  int var36 = Integer.parseInt(var5);
                  if (var36 <= 0) {
                     var2.sendMessage(TextUtil.text("<red>Energy units must be greater than 0! Try again or type '<yellow>cancel</yellow>':</red>"));
                     return;
                  }

                  var4.setPromptState(ForgeSession.PromptState.NONE);
                  var4.setFuelCreatorUnits(var36);
                  Plugin var44 = this.plugin;
                  if (this.plugin instanceof SitakoGenPawnersPlugin) {
                     SitakoGenPawnersPlugin var41 = (SitakoGenPawnersPlugin)var44;
                     Bukkit.getScheduler().runTask(this.plugin, () -> {
                        if (var2.isOnline()) {
                           FuelCreatorGUI var3x = new FuelCreatorGUI(var41, var41.getItemFactory());
                           var3x.setCustomCapacity(var36);
                           var2.openInventory(var3x.getInventory());
                           var2.sendMessage(TextUtil.text("<green>✔ Custom battery capacity set to <gold><bold>+" + var36 + " Units</bold></gold>!</green>"));
                        }
                     });
                  }
               } catch (NumberFormatException var21) {
                  var2.sendMessage(TextUtil.text("<red>Invalid number! Please enter a valid integer or type '<yellow>cancel</yellow>'.</red>"));
               }
            } else if (var4.getPromptState() == ForgeSession.PromptState.CHUNK_LIMIT_INPUT) {
               try {
                  int var35 = Integer.parseInt(var5);
                  if (var35 < 0) {
                     var2.sendMessage(TextUtil.text("<red>Limit must be 0 (unlimited) or greater. Try again or type 'cancel':</red>"));
                     return;
                  }

                  this.plugin.getConfig().set("limits.max-generators-per-chunk", var35);
                  this.plugin.saveConfig();
                  var4.setPromptState(ForgeSession.PromptState.NONE);
                  String var40 = var35 == 0 ? "UNLIMITED" : var35 + " per chunk";
                  var2.sendMessage(TextUtil.text("<green>✔ Chunk placement limit set to: <yellow><bold>" + var40 + "</bold></yellow>!</green>"));
                  Bukkit.getScheduler()
                     .runTask(
                        this.plugin,
                        () -> {
                           if (var2.isOnline()) {
                              Plugin var3x = this.plugin;
                              if (this.plugin instanceof SitakoGenPawnersPlugin) {
                                 SitakoGenPawnersPlugin var2x = (SitakoGenPawnersPlugin)var3x;
                                 var2.openInventory(
                                    new BeaconSettingsGUI(var2x, var2x.getPriceManager(), var2x.getGeneratorManager(), var2x.getHologramManager(), 1)
                                       .getInventory()
                                 );
                              }
                           }
                        }
                     );
               } catch (NumberFormatException var20) {
                  var2.sendMessage(TextUtil.text("<red>Invalid integer. Please enter a valid number or type 'cancel':</red>"));
               }
            } else if (var4.getPromptState() == ForgeSession.PromptState.CUSTOM_VOUCHER_DURATION) {
               long var34;
               if (!var5.equalsIgnoreCase("permanent") && !var5.equalsIgnoreCase("perm") && !var5.equals("0")) {
                  var34 = this.parseDurationMillis(var5);
                  if (var34 <= 0L) {
                     var2.sendMessage(
                        TextUtil.text(
                           "<red>Invalid duration format! Use e.g. <white>3d</white>, <white>12h</white>, <white>30m</white>, <white>permanent</white>, or type '<yellow>cancel</yellow>'.</red>"
                        )
                     );
                     return;
                  }
               } else {
                  var34 = 0L;
               }

               var4.setPromptState(ForgeSession.PromptState.NONE);
               Plugin var46 = this.plugin;
               if (this.plugin instanceof SitakoGenPawnersPlugin) {
                  SitakoGenPawnersPlugin var43 = (SitakoGenPawnersPlugin)var46;
                  ItemStack var48 = var43.getItemFactory().createCustomVoucher("SINGLE", var34);
                  var2.getInventory().addItem(new ItemStack[]{var48});
                  var2.playSound(var2.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1.0F, 1.5F);
                  String var11 = var34 <= 0L ? "Permanent" : ItemFactory.formatDuration(var34);
                  var2.sendMessage(TextUtil.text("<green>✔ Successfully forged custom <gold><bold>" + var11 + " Auto-Sell Voucher</bold></gold>!</green>"));
                  Bukkit.getScheduler().runTask(this.plugin, () -> {
                     if (var2.isOnline()) {
                        var2.openInventory(new VoucherCreatorGUI(var43, var43.getItemFactory()).getInventory());
                     }
                  });
               }
            } else if (var4.getPromptState() == ForgeSession.PromptState.PLACEMENT_LIMIT_INPUT) {
               try {
                  int var33 = Integer.parseInt(var5);
                  if (var33 < 0) {
                     var2.sendMessage(TextUtil.text("<red>Limit must be 0 (unlimited) or greater. Try again or type 'cancel':</red>"));
                     return;
                  }

                  this.plugin.getConfig().set("limits.max-beacons-per-player", var33);
                  this.plugin.saveConfig();
                  var4.setPromptState(ForgeSession.PromptState.NONE);
                  String var39 = var33 == 0 ? "UNLIMITED" : var33 + " per player";
                  var2.sendMessage(TextUtil.text("<green>✔ Default placement limit set to: <yellow><bold>" + var39 + "</bold></yellow>!</green>"));
                  Bukkit.getScheduler()
                     .runTask(
                        this.plugin,
                        () -> {
                           if (var2.isOnline()) {
                              Plugin var3x = this.plugin;
                              if (this.plugin instanceof SitakoGenPawnersPlugin) {
                                 SitakoGenPawnersPlugin var2x = (SitakoGenPawnersPlugin)var3x;
                                 var2.openInventory(
                                    new BeaconSettingsGUI(var2x, var2x.getPriceManager(), var2x.getGeneratorManager(), var2x.getHologramManager(), 1)
                                       .getInventory()
                                 );
                              }
                           }
                        }
                     );
               } catch (NumberFormatException var19) {
                  var2.sendMessage(TextUtil.text("<red>Invalid integer. Please enter a valid number or type 'cancel':</red>"));
               }
            } else if (var4.getPromptState() == ForgeSession.PromptState.PRESET_NAME_INPUT) {
               String var32 = var5.trim().replace(" ", "_").toLowerCase(Locale.ROOT);
               if (var32.isEmpty()) {
                  var2.sendMessage(TextUtil.text("<red>Preset name cannot be empty. Try again or type 'cancel':</red>"));
               } else {
                  Plugin var42 = this.plugin;
                  if (this.plugin instanceof SitakoGenPawnersPlugin) {
                     SitakoGenPawnersPlugin var38 = (SitakoGenPawnersPlugin)var42;
                     if (var38.getPresetManager() != null) {
                        ItemStack var45 = this.itemFactory
                           .createBeacon(var4.getMaxCapacity(), var4.getDropRoster(), false, 0L, 0, var4.getMaxFuel(), var4.getBurnRate());
                        boolean var47 = var38.getPresetManager().savePresetFromItem(var32, var45, false);
                        if (var47) {
                           var2.sendMessage(
                              TextUtil.text(
                                 "<green>✔ Successfully saved preset '<gold><bold>"
                                    + var32
                                    + "</bold></gold>'! Use <yellow>/givebeacon <player> "
                                    + var32
                                    + "</yellow> to spawn it.</green>"
                              )
                           );
                        } else {
                           var2.sendMessage(TextUtil.text("<red>Failed to save preset. Check console for details.</red>"));
                        }
                     }
                  }

                  var4.setPromptState(ForgeSession.PromptState.NONE);
                  this.reopenGui(var2, var4);
               }
            } else if (var4.getPromptState() == ForgeSession.PromptState.CAPACITY_INPUT) {
               try {
                  int var31 = Integer.parseInt(var5);
                  if (var31 <= 0) {
                     var2.sendMessage(TextUtil.text("<red>Capacity must be greater than 0. Try again or type 'cancel':</red>"));
                     return;
                  }

                  var4.setMaxCapacity(var31);
                  var4.setPromptState(ForgeSession.PromptState.NONE);
                  var2.sendMessage(TextUtil.text("<green>Capacity updated to <gold>" + var31 + "</gold>!</green>"));
                  this.reopenGui(var2, var4);
               } catch (NumberFormatException var18) {
                  var2.sendMessage(TextUtil.text("<red>Invalid integer. Please enter a valid number or type 'cancel':</red>"));
               }
            } else if (var4.getPromptState() == ForgeSession.PromptState.MAX_FUEL_INPUT) {
               try {
                  int var30 = Integer.parseInt(var5);
                  if (var30 <= 0) {
                     var2.sendMessage(TextUtil.text("<red>Max fuel units must be greater than 0. Try again or type 'cancel':</red>"));
                     return;
                  }

                  var4.setMaxFuel(var30);
                  var4.setPromptState(ForgeSession.PromptState.NONE);
                  var2.sendMessage(TextUtil.text("<green>Max fuel capacity updated to <gold>" + var30 + " units</gold>!</green>"));
                  this.reopenGui(var2, var4);
               } catch (NumberFormatException var17) {
                  var2.sendMessage(TextUtil.text("<red>Invalid integer. Please enter a valid number or type 'cancel':</red>"));
               }
            } else if (var4.getPromptState() == ForgeSession.PromptState.BURN_RATE_INPUT) {
               try {
                  int var29 = Integer.parseInt(var5);
                  if (var29 <= 0) {
                     var2.sendMessage(TextUtil.text("<red>Burn rate must be 1 or greater. Try again or type 'cancel':</red>"));
                     return;
                  }

                  var4.setBurnRate(var29);
                  var4.setPromptState(ForgeSession.PromptState.NONE);
                  var2.sendMessage(TextUtil.text("<green>Fuel burn rate updated to <gold>" + var29 + " unit(s) per drop</gold>!</green>"));
                  this.reopenGui(var2, var4);
               } catch (NumberFormatException var16) {
                  var2.sendMessage(TextUtil.text("<red>Invalid integer. Please enter a valid number or type 'cancel':</red>"));
               }
            } else if (var4.getPromptState() == ForgeSession.PromptState.CHEST_BUY_PRICE_INPUT) {
               try {
                  double var28 = Double.parseDouble(var5.replace("$", "").replace(",", "").trim());
                  if (var28 < 0.0) {
                     var2.sendMessage(TextUtil.text("<red>Auto-Sell price cannot be negative. Try again or type 'cancel':</red>"));
                     return;
                  }

                  var4.setChestBuyCost(var28);
                  var4.setPromptState(ForgeSession.PromptState.NONE);
                  var2.sendMessage(
                     TextUtil.text("<green>✔ Chest Auto-Sell price updated to <gold>$" + String.format(Locale.ROOT, "%,.2f", var28) + "</gold>!</green>")
                  );
                  Bukkit.getScheduler().runTask(this.plugin, () -> {
                     if (var2.isOnline()) {
                        var2.openInventory(new ChestCreatorGUI(this.plugin, this.itemFactory, var4).getInventory());
                     }
                  });
               } catch (NumberFormatException var15) {
                  var2.sendMessage(TextUtil.text("<red>Invalid price number. Please enter a valid number (e.g. 5000, 25000) or 'cancel':</red>"));
               }
            } else if (var4.getPromptState() == ForgeSession.PromptState.CHEST_VOUCHER_DURATION_INPUT) {
               long var27 = this.parseDurationMillis(var5);
               if (var27 <= 0L) {
                  var2.sendMessage(
                     TextUtil.text(
                        "<red>Invalid duration format! Use examples like <yellow>3d</yellow>, <yellow>12h</yellow>, <yellow>45m</yellow>, or 'cancel':</red>"
                     )
                  );
               } else {
                  var4.setChestVoucherCustomDurationMillis(var27);
                  var4.setPromptState(ForgeSession.PromptState.NONE);
                  var2.sendMessage(TextUtil.text("<green>✔ Chest voucher duration set to <gold>" + ItemFactory.formatDuration(var27) + "</gold>!</green>"));
                  Bukkit.getScheduler().runTask(this.plugin, () -> {
                     if (var2.isOnline()) {
                        var2.openInventory(new ChestCreatorGUI(this.plugin, this.itemFactory, var4).getInventory());
                     }
                  });
               }
            } else if (var4.getPromptState() == ForgeSession.PromptState.DROP_INPUT) {
               String[] var6 = var5.split("\\s+");
               if (var6.length != 4) {
                  var2.sendMessage(
                     TextUtil.text("<red>Invalid syntax! Expected: <white>MATERIAL AMOUNT INTERVAL CHANCE</white> (e.g. DIAMOND 1 5 50) or 'cancel':</red>")
                  );
                  return;
               }

               Material var7 = Material.matchMaterial(var6[0].toUpperCase(Locale.ROOT));
               if (var7 == null || !var7.isItem() || var7.isAir()) {
                  var2.sendMessage(TextUtil.text("<red>Unknown or invalid item material '<yellow>" + var6[0] + "</yellow>'. Try again or type 'cancel':</red>"));
                  return;
               }

               int var8;
               try {
                  var8 = Integer.parseInt(var6[1]);
                  if (var8 <= 0) {
                     var2.sendMessage(TextUtil.text("<red>Amount must be > 0. Try again or type 'cancel':</red>"));
                     return;
                  }
               } catch (NumberFormatException var23) {
                  var2.sendMessage(TextUtil.text("<red>Invalid amount number. Try again or type 'cancel':</red>"));
                  return;
               }

               int var9;
               try {
                  var9 = Integer.parseInt(var6[2]);
                  if (var9 <= 0) {
                     var2.sendMessage(TextUtil.text("<red>Interval must be > 0 seconds. Try again or type 'cancel':</red>"));
                     return;
                  }
               } catch (NumberFormatException var14) {
                  var2.sendMessage(TextUtil.text("<red>Invalid interval number. Try again or type 'cancel':</red>"));
                  return;
               }

               double var10;
               try {
                  var10 = Double.parseDouble(var6[3]);
                  if (var10 <= 0.0 || var10 > 100.0) {
                     var2.sendMessage(TextUtil.text("<red>Chance percentage must be between 1 and 100. Try again or type 'cancel':</red>"));
                     return;
                  }
               } catch (NumberFormatException var22) {
                  var2.sendMessage(TextUtil.text("<red>Invalid chance percentage. Try again or type 'cancel':</red>"));
                  return;
               }

               GeneratorRecipe var12 = new GeneratorRecipe(var7, var8, var9, var10);
               var4.addDrop(var12);
               var4.setPromptState(ForgeSession.PromptState.NONE);
               var2.sendMessage(
                  TextUtil.text(
                     "<green>Added <gold>"
                        + var8
                        + "x "
                        + var12.getFriendlyName()
                        + "</gold> every <yellow>"
                        + var9
                        + "s</yellow> (<aqua>"
                        + var10
                        + "%</aqua>) to the roster!</green>"
                  )
               );
               this.reopenGui(var2, var4);
            }
         }
      }
   }

   private void reopenGui(Player var1, ForgeSession var2) {
      Bukkit.getScheduler().runTask(this.plugin, () -> {
         if (var1.isOnline()) {
            var1.openInventory(new ForgeGUI(var2).getInventory());
            var1.playSound(var1.getLocation(), Sound.BLOCK_CHEST_OPEN, 0.8F, 1.2F);
         }
      });
   }

   private long parseDurationMillis(String var1) {
      if (var1 != null && !var1.isBlank()) {
         String var2 = var1.trim().toLowerCase(Locale.ROOT);

         try {
            if (var2.endsWith("d")) {
               long var9 = Long.parseLong(var2.substring(0, var2.length() - 1).trim());
               return var9 * 24L * 3600L * 1000L;
            } else if (var2.endsWith("h")) {
               long var8 = Long.parseLong(var2.substring(0, var2.length() - 1).trim());
               return var8 * 3600L * 1000L;
            } else if (var2.endsWith("m")) {
               long var7 = Long.parseLong(var2.substring(0, var2.length() - 1).trim());
               return var7 * 60L * 1000L;
            } else if (var2.endsWith("s")) {
               long var6 = Long.parseLong(var2.substring(0, var2.length() - 1).trim());
               return var6 * 1000L;
            } else {
               long var3 = Long.parseLong(var2);
               return var3 * 3600L * 1000L;
            }
         } catch (NumberFormatException var5) {
            return -1L;
         }
      } else {
         return -1L;
      }
   }

   private void handleSpawnerForgeClick(Player var1, SpawnerForgeGUI var2, int var3, ClickType var4) {
      SpawnerForgeSession var5 = var2.getSession();
      if (var3 == 11) {
         var1.openInventory(new MobSelectorGUI(var5, 0).getInventory());
         var1.playSound(var1.getLocation(), Sound.UI_BUTTON_CLICK, 0.8F, 1.2F);
      } else if (var3 == 13) {
         int var6 = var4.isShiftClick() ? 5 : 1;
         if (var4.isRightClick()) {
            var5.setIntervalSeconds(var5.getIntervalSeconds() + var6);
         } else {
            var5.setIntervalSeconds(Math.max(1, var5.getIntervalSeconds() - var6));
         }

         var1.playSound(var1.getLocation(), Sound.UI_BUTTON_CLICK, 0.8F, var4.isRightClick() ? 1.3F : 0.9F);
         var2.refresh();
      } else if (var3 == 15) {
         int var10 = var4.isShiftClick() ? 5 : 1;
         if (var4.isRightClick()) {
            var5.setMobsPerCycle(var5.getMobsPerCycle() + var10);
         } else {
            var5.setMobsPerCycle(Math.max(1, var5.getMobsPerCycle() - var10));
         }

         var1.playSound(var1.getLocation(), Sound.UI_BUTTON_CLICK, 0.8F, var4.isRightClick() ? 1.3F : 0.9F);
         var2.refresh();
      } else if (var3 == 22) {
         if (var4 == ClickType.MIDDLE || var4 == ClickType.DROP || var4 == ClickType.CONTROL_DROP) {
            var1.closeInventory();
            this.awaitingSpawnerMobHealth.put(var1.getUniqueId(), var5);
            var1.sendMessage(
               TextUtil.text(
                  "<gradient:#ff416c:#ff4b2b><bold>❤ Set Mob Health</bold></gradient> <gray>Type the desired mob health (1 - 2048) in chat (or type '<yellow>cancel</yellow>'):</gray>"
               )
            );
            var1.playSound(var1.getLocation(), Sound.BLOCK_NOTE_BLOCK_PLING, 0.8F, 1.4F);
            return;
         }

         double var11 = var4.isShiftClick() ? 20.0 : 5.0;
         if (var4.isRightClick()) {
            var5.setMobHealth(var5.getMobHealth() + var11);
         } else {
            var5.setMobHealth(Math.max(1.0, var5.getMobHealth() - var11));
         }

         var1.playSound(var1.getLocation(), Sound.UI_BUTTON_CLICK, 0.8F, var4.isRightClick() ? 1.3F : 0.9F);
         var2.refresh();
      } else if (var3 == 29) {
         int var12 = var4.isShiftClick() ? 5 : 1;
         if (var4.isRightClick()) {
            var5.setStackCount(var5.getStackCount() + var12);
         } else {
            var5.setStackCount(Math.max(1, var5.getStackCount() - var12));
         }

         var1.playSound(var1.getLocation(), Sound.UI_BUTTON_CLICK, 0.8F, var4.isRightClick() ? 1.3F : 0.9F);
         var2.refresh();
      } else if (var3 == 31) {
         var1.openInventory(new SpawnerLootGUI(var5).getInventory());
         var1.playSound(var1.getLocation(), Sound.BLOCK_CHEST_OPEN, 0.8F, 1.2F);
      } else if (var3 == 33) {
         Plugin var7 = this.plugin;
         if (this.plugin instanceof SitakoGenPawnersPlugin) {
            SitakoGenPawnersPlugin var13 = (SitakoGenPawnersPlugin)var7;
            if (var13.getSpawnerPresetManager() != null) {
               String var8 = (var5.getMobType().name() + "_" + var5.getIntervalSeconds() + "s").toLowerCase(Locale.ROOT);
               SpawnerPreset var9 = new SpawnerPreset(
                  var8,
                  TextUtil.getFriendlyMobName(var5.getMobType()) + " Spawner (" + var5.getIntervalSeconds() + "s)",
                  var5.getMobType(),
                  var5.getIntervalSeconds(),
                  var5.getMobsPerCycle(),
                  var5.getStackCount(),
                  var5.getMobHealth(),
                  var5.getDrops()
               );
               var13.getSpawnerPresetManager().setPreset(var9);
               var1.sendMessage(TextUtil.text("<green>✔ Saved spawner preset <gold>" + var8 + "</gold>!</green>"));
               var1.playSound(var1.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 0.7F, 1.5F);
            }
         }
      } else if (var3 == 45) {
         var1.closeInventory();
      } else if (var3 == 49) {
         ItemStack var14 = this.itemFactory
            .createSpawner(var5.getMobType(), var5.getIntervalSeconds(), var5.getMobsPerCycle(), var5.getStackCount(), var5.getMobHealth(), var5.getDrops());
         HashMap<Integer, ItemStack> var15 = var1.getInventory().addItem(new ItemStack[]{var14});
         if (!var15.isEmpty()) {
            for (ItemStack var16 : var15.values()) {
               var1.getWorld().dropItemNaturally(var1.getLocation(), var16);
            }
         }

         var1.playSound(var1.getLocation(), Sound.BLOCK_ANVIL_USE, 0.8F, 1.2F);
         var1.playSound(var1.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 0.8F, 1.4F);
         var1.sendMessage(
            TextUtil.text(
               "<gradient:#ff416c:#ff4b2b><bold>☠ Spawner Forged Successfully! ☠</bold></gradient> <gray>Placed spawners spawn zero-AI mobs that auto-merge up to 100x!</gray>"
            )
         );
         var1.closeInventory();
      }
   }

   private void handleMobSelectorClick(Player var1, MobSelectorGUI var2, int var3) {
      if (var3 == 45) {
         var1.openInventory(new SpawnerForgeGUI(var2.getSession()).getInventory());
         var1.playSound(var1.getLocation(), Sound.UI_BUTTON_CLICK, 0.8F, 1.0F);
      } else if (var3 == 53) {
         var2.setPage(var2.getPage() == 0 ? 1 : 0);
         var1.playSound(var1.getLocation(), Sound.ITEM_BOOK_PAGE_TURN, 0.8F, 1.0F);
      } else {
         EntityType var4 = var2.getMobAtSlot(var3);
         if (var4 != null) {
            var2.getSession().setMobType(var4);
            var1.playSound(var1.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 0.8F, 1.4F);
            var1.openInventory(new SpawnerForgeGUI(var2.getSession()).getInventory());
         }
      }
   }

   private void handleSpawnerLootClick(Player var1, SpawnerLootGUI var2, InventoryClickEvent var3) {
      if (var3.getClickedInventory() == var3.getView().getBottomInventory()) {
         ItemStack var10 = var3.getCurrentItem();
         if (var10 != null && !var10.getType().isAir()) {
            if (var2.getDrops().size() >= 36) {
               var1.sendMessage(TextUtil.text("<red>Loot grid is full! Max 36 drops.</red>"));
               var1.playSound(var1.getLocation(), Sound.ENTITY_VILLAGER_NO, 0.8F, 1.0F);
               return;
            }

            var2.addDrop(var10.clone());
            var2.refreshGrid();
            var1.playSound(var1.getLocation(), Sound.ENTITY_ITEM_PICKUP, 0.8F, 1.4F);
         }
      } else {
         if (var3.getClickedInventory() == var2.getInventory()) {
            int var4 = var3.getSlot();
            if (var4 == 45) {
               var1.openInventory(new SpawnerForgeGUI(var2.getSession()).getInventory());
               var1.playSound(var1.getLocation(), Sound.UI_BUTTON_CLICK, 0.8F, 0.9F);
            } else if (var4 == 49) {
               var2.getSession().setDrops(var2.getDrops());
               var1.sendMessage(TextUtil.text("<green>✔ Saved <gold>" + var2.getDrops().size() + "</gold> custom drop items with configured chances!</green>"));
               var1.playSound(var1.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 0.7F, 1.4F);
               var1.openInventory(new SpawnerForgeGUI(var2.getSession()).getInventory());
            } else if (var4 == 53) {
               var2.getDrops().clear();
               var2.refreshGrid();
               var1.playSound(var1.getLocation(), Sound.ITEM_BUCKET_EMPTY_LAVA, 0.8F, 1.2F);
            } else if (var4 >= 9 && var4 <= 44) {
               int var5 = var4 - 9;
               if (var5 < var2.getDrops().size()) {
                  SpawnerDrop var6 = var2.getDrops().get(var5);
                  ClickType var7 = var3.getClick();
                  if (var7 == ClickType.DROP || var7 == ClickType.CONTROL_DROP) {
                     var2.getDrops().remove(var5);
                     var2.refreshGrid();
                     var1.playSound(var1.getLocation(), Sound.UI_BUTTON_CLICK, 0.8F, 0.6F);
                  } else if (var7 == ClickType.MIDDLE) {
                     int var8 = var6.getAmount();
                     int var9 = var8 >= 64 ? 1 : var8 + 1;
                     var6.setAmount(var9);
                     var2.refreshGrid();
                     var1.playSound(var1.getLocation(), Sound.UI_BUTTON_CLICK, 0.8F, 1.3F);
                  } else if (var7.isShiftClick() && var7.isLeftClick()) {
                     var6.setChancePercent(var6.getChancePercent() + 1.0);
                     var2.refreshGrid();
                     var1.playSound(var1.getLocation(), Sound.UI_BUTTON_CLICK, 0.7F, 1.5F);
                  } else if (var7.isShiftClick() && var7.isRightClick()) {
                     var6.setChancePercent(var6.getChancePercent() - 1.0);
                     var2.refreshGrid();
                     var1.playSound(var1.getLocation(), Sound.UI_BUTTON_CLICK, 0.7F, 1.1F);
                  } else if (var7.isLeftClick()) {
                     var6.setChancePercent(var6.getChancePercent() + 10.0);
                     var2.refreshGrid();
                     var1.playSound(var1.getLocation(), Sound.UI_BUTTON_CLICK, 0.8F, 1.4F);
                  } else if (var7.isRightClick()) {
                     var6.setChancePercent(var6.getChancePercent() - 10.0);
                     var2.refreshGrid();
                     var1.playSound(var1.getLocation(), Sound.UI_BUTTON_CLICK, 0.8F, 1.0F);
                  }
               }
            }
         }
      }
   }
}
