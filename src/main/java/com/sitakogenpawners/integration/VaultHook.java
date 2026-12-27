package com.sitakogenpawners.integration;

import net.milkbowl.vault.economy.Economy;
import net.milkbowl.vault.economy.EconomyResponse;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.RegisteredServiceProvider;

public class VaultHook {
   private final Plugin plugin;
   private Economy economy;

   public VaultHook(Plugin var1) {
      this.plugin = var1;
      this.setupEconomy();
   }

   private void setupEconomy() {
      if (this.plugin.getServer().getPluginManager().getPlugin("Vault") == null) {
         this.plugin.getLogger().info("Vault not found. Beacon capacity upgrades via economy will be disabled.");
      } else {
         RegisteredServiceProvider var1 = this.plugin.getServer().getServicesManager().getRegistration(Economy.class);
         if (var1 == null) {
            this.plugin.getLogger().warning("Vault found, but no Economy provider was registered (e.g. EssentialsX).");
         } else {
            this.economy = (Economy)var1.getProvider();
            this.plugin.getLogger().info("Successfully hooked into Vault Economy (" + this.economy.getName() + ")!");
         }
      }
   }

   public boolean hasEconomy() {
      return this.economy != null;
   }

   public double getBalance(Player var1) {
      return this.hasEconomy() && var1 != null ? this.economy.getBalance(var1) : 0.0;
   }

   public boolean has(Player var1, double var2) {
      return this.hasEconomy() && var1 != null ? this.economy.has(var1, var2) : false;
   }

   public boolean withdraw(Player var1, double var2) {
      if (this.hasEconomy() && var1 != null) {
         EconomyResponse var4 = this.economy.withdrawPlayer(var1, var2);
         return var4.transactionSuccess();
      } else {
         return false;
      }
   }

   public boolean deposit(Player var1, double var2) {
      if (this.hasEconomy() && var1 != null) {
         EconomyResponse var4 = this.economy.depositPlayer(var1, var2);
         return var4.transactionSuccess();
      } else {
         return false;
      }
   }

   public String format(double var1) {
      return !this.hasEconomy() ? String.format("$%.2f", var1) : this.economy.format(var1);
   }

   public Economy getEconomy() {
      return this.economy;
   }
}
