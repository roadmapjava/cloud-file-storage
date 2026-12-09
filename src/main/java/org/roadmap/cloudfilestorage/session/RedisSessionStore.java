package org.roadmap.cloudfilestorage.session;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

import java.time.Duration;
import java.util.Optional;

@Component
@RequiredArgsConstructor
@Slf4j
public class RedisSessionStore implements SessionStore {
    private static final String KEY_PREFIX = "session:";
    private final StringRedisTemplate stringRedisTemplate;
    private final JsonMapper jsonMapper;

    @Override
    public void save(String sessionId, SessionData data, Duration ttl) {
        String key = buildKey(sessionId);
        String value = jsonMapper.writeValueAsString(data);
        stringRedisTemplate.opsForValue().set(key, value, ttl);
    }

    @Override
    public Optional<SessionData> findById(String sessionId) {
        String key = buildKey(sessionId);
        String value = stringRedisTemplate.opsForValue().get(key);
        if (value == null) {
            return Optional.empty();
        }
        try {
            return Optional.of(jsonMapper.readValue(value, SessionData.class));
        } catch (JacksonException e) {
            log.warn("Cannot read session", e);
            delete(sessionId);
            return Optional.empty();
        }
    }

    @Override
    public void prolong(String sessionId, Duration ttl) {
        String key = buildKey(sessionId);
        stringRedisTemplate.expire(key, ttl);
    }

    @Override
    public void delete(String sessionId) {
        String key = buildKey(sessionId);
        stringRedisTemplate.delete(key);
    }

    private String buildKey(String sessionId) {
        return KEY_PREFIX + sessionId;
    }
}
