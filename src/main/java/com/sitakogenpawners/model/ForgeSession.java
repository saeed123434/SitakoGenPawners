package com.sitakogenpawners.model;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.bukkit.Material;

public class ForgeSession {
   private final UUID playerUuid;
   private int page = 1;
   private int maxCapacity = 500;
   private final List<GeneratorRecipe> dropRoster = new ArrayList<>();
   private ForgeSession.PromptState promptState = ForgeSession.PromptState.NONE;
   private int maxFuel = 1000;
   private int burnRate = 1;
   private int fuelCreatorUnits = 500;
   private Material fuelCreatorMaterial = Material.BLAZE_ROD;
   private int chestCapacity = 25000;
   private int chestMaxBeacons = 10;
   private ActiveChest.ChestAutoSellMode chestAutoSellMode = ActiveChest.ChestAutoSellMode.NONE;
   private double chestBuyCost = 5000.0;
   private boolean chestVoucherPermanent = true;
   private int chestVoucherDurationIndex = 3;
   private long chestVoucherCustomDurationMillis = 0L;

   public ForgeSession(UUID var1) {
      this.playerUuid = var1;
   }

   public UUID getPlayerUuid() {
      return this.playerUuid;
   }

   public int getMaxCapacity() {
      return this.maxCapacity;
   }

   public void setMaxCapacity(int var1) {
      this.maxCapacity = Math.max(1, var1);
   }

   public void adjustCapacity(int var1) {
      this.maxCapacity = Math.max(100, this.maxCapacity + var1);
   }

   public List<GeneratorRecipe> getDropRoster() {
      return this.dropRoster;
   }

   public void addDrop(GeneratorRecipe var1) {
      this.dropRoster.add(var1);
   }

   public void removeDrop(int var1) {
      if (var1 >= 0 && var1 < this.dropRoster.size()) {
         this.dropRoster.remove(var1);
      }
   }

   public ForgeSession.PromptState getPromptState() {
      return this.promptState;
   }

   public void setPromptState(ForgeSession.PromptState var1) {
      this.promptState = var1;
   }

   public int getPage() {
      return this.page;
   }

   public void setPage(int var1) {
      this.page = Math.max(1, Math.min(2, var1));
   }

   public int getMaxFuel() {
      return this.maxFuel;
   }

   public void setMaxFuel(int var1) {
      this.maxFuel = Math.max(10, var1);
   }

   public void adjustMaxFuel(int var1) {
      this.maxFuel = Math.max(100, Math.min(1000000, this.maxFuel + var1));
   }

   public int getBurnRate() {
      return this.burnRate;
   }

   public void setBurnRate(int var1) {
      this.burnRate = Math.max(1, var1);
   }

   public void adjustBurnRate(int var1) {
      this.burnRate = Math.max(1, Math.min(100, this.burnRate + var1));
   }

   public int getFuelCreatorUnits() {
      return this.fuelCreatorUnits;
   }

   public void setFuelCreatorUnits(int var1) {
      this.fuelCreatorUnits = Math.max(1, var1);
   }

   public Material getFuelCreatorMaterial() {
      return this.fuelCreatorMaterial;
   }

   public void setFuelCreatorMaterial(Material var1) {
      this.fuelCreatorMaterial = var1 != null ? var1 : Material.BLAZE_ROD;
   }

   public int getChestCapacity() {
      return this.chestCapacity;
   }

   public void setChestCapacity(int var1) {
      this.chestCapacity = Math.max(1000, var1);
   }

   public void adjustChestCapacity(int var1) {
      this.chestCapacity = Math.max(1000, Math.min(1000000, this.chestCapacity + var1));
   }

   public int getChestMaxBeacons() {
      return this.chestMaxBeacons;
   }

   public void setChestMaxBeacons(int var1) {
      this.chestMaxBeacons = Math.max(1, Math.min(100, var1));
   }

   public void adjustChestMaxBeacons(int var1) {
      this.chestMaxBeacons = Math.max(1, Math.min(100, this.chestMaxBeacons + var1));
   }

   public ActiveChest.ChestAutoSellMode getChestAutoSellMode() {
      return this.chestAutoSellMode;
   }

   public void setChestAutoSellMode(ActiveChest.ChestAutoSellMode var1) {
      this.chestAutoSellMode = var1 != null ? var1 : ActiveChest.ChestAutoSellMode.NONE;
   }

   public double getChestBuyCost() {
      return this.chestBuyCost;
   }

   public void setChestBuyCost(double var1) {
      this.chestBuyCost = Math.max(0.0, var1);
   }

   public void adjustChestBuyCost(double var1) {
      this.chestBuyCost = Math.max(0.0, Math.min(1.0E7, this.chestBuyCost + var1));
   }

   public boolean isChestVoucherPermanent() {
      return this.chestVoucherPermanent;
   }

   public void setChestVoucherPermanent(boolean var1) {
      this.chestVoucherPermanent = var1;
   }

   public int getChestVoucherDurationIndex() {
      return this.chestVoucherDurationIndex;
   }

   public void setChestVoucherDurationIndex(int var1) {
      this.chestVoucherDurationIndex = var1;
   }

   public long getChestVoucherCustomDurationMillis() {
      return this.chestVoucherCustomDurationMillis;
   }

   public void setChestVoucherCustomDurationMillis(long var1) {
      this.chestVoucherCustomDurationMillis = var1;
      this.chestVoucherPermanent = false;
   }

   public void clear() {
      this.page = 1;
      this.maxCapacity = 500;
      this.dropRoster.clear();
      this.promptState = ForgeSession.PromptState.NONE;
      this.maxFuel = 1000;
      this.burnRate = 1;
      this.fuelCreatorUnits = 500;
      this.fuelCreatorMaterial = Material.BLAZE_ROD;
      this.chestCapacity = 25000;
      this.chestMaxBeacons = 10;
      this.chestAutoSellMode = ActiveChest.ChestAutoSellMode.NONE;
      this.chestBuyCost = 5000.0;
      this.chestVoucherPermanent = true;
      this.chestVoucherDurationIndex = 3;
      this.chestVoucherCustomDurationMillis = 0L;
   }

   public static enum PromptState {
      NONE,
      CAPACITY_INPUT,
      DROP_INPUT,
      PLACEMENT_LIMIT_INPUT,
      CHUNK_LIMIT_INPUT,
      PRESET_NAME_INPUT,
      CUSTOM_VOUCHER_DURATION,
      CUSTOM_FUEL_UNITS,
      MAX_FUEL_INPUT,
      BURN_RATE_INPUT,
      CHEST_BUY_PRICE_INPUT,
      CHEST_VOUCHER_DURATION_INPUT;
   }
}
