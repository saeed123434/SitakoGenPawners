package com.sitakogenpawners.manager;

import com.sitakogenpawners.model.SpawnerForgeSession;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class SpawnerForgeSessionManager {
   private final Map<UUID, SpawnerForgeSession> sessions = new ConcurrentHashMap<>();

   public SpawnerForgeSession getOrCreateSession(UUID var1) {
      return var1 == null ? new SpawnerForgeSession() : this.sessions.computeIfAbsent(var1, var0 -> new SpawnerForgeSession());
   }

   public void removeSession(UUID var1) {
      if (var1 != null) {
         this.sessions.remove(var1);
      }
   }
}
