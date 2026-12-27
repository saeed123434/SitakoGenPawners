package com.sitakogenpawners.manager;

import com.sitakogenpawners.model.ForgeSession;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.bukkit.entity.Player;

public class ForgeSessionManager {
   private final Map<UUID, ForgeSession> sessions = new ConcurrentHashMap<>();

   public ForgeSession getOrCreateSession(Player var1) {
      return this.sessions.computeIfAbsent(var1.getUniqueId(), ForgeSession::new);
   }

   public ForgeSession getOrCreateSession(UUID var1) {
      return this.sessions.computeIfAbsent(var1, ForgeSession::new);
   }

   public ForgeSession getSession(UUID var1) {
      return this.sessions.get(var1);
   }

   public void removeSession(UUID var1) {
      this.sessions.remove(var1);
   }
}
