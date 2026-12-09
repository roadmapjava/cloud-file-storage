package org.roadmap.cloudfilestorage.session;

import java.time.Duration;
import java.util.Optional;

public interface SessionStore {
    void save(String sessionId, SessionData data, Duration ttl);
    Optional<SessionData> findById(String sessionId);
    void prolong(String sessionId, Duration ttl);
    void delete(String sessionId);
}
