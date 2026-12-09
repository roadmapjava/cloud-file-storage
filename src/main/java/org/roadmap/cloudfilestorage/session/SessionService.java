package org.roadmap.cloudfilestorage.session;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.Duration;
import java.util.Base64;
import java.util.Optional;

@Service
public class SessionService {
    private static final int SESSION_ID_BYTES = 32;
    private final SessionStore sessionStore;
    private final Duration ttl;
    private final SecureRandom secureRandom = new SecureRandom();

    public SessionService(SessionStore sessionStore, @Value("${app.session.ttl}") Duration ttl) {
        this.sessionStore = sessionStore;
        this.ttl = ttl;
    }

    public String create(SessionData sessionData) {
        String sessionId = generateSessionId();
        sessionStore.save(sessionId, sessionData, ttl);
        return sessionId;
    }

    public Optional<SessionData> findAndProlong(String sessionId) {
        Optional<SessionData> result = sessionStore.findById(sessionId);
        result.ifPresent(_ -> sessionStore.prolong(sessionId, ttl));
        return result;
    }

    public void delete(String sessionId) {
        sessionStore.delete(sessionId);
    }

    private String generateSessionId() {
        byte[] bytes = new byte[SESSION_ID_BYTES];
        secureRandom.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
}
