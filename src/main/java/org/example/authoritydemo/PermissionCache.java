package org.example.authoritydemo;

import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class PermissionCache {
    private final Map<String, Entity.UserAttributes> cache = new ConcurrentHashMap<>();

    public void save(String accessToken, Entity.UserAttributes attrs) {
        cache.put(accessToken, attrs);
    }

    public Entity.UserAttributes get(String accessToken) {
        return cache.get(accessToken);
    }
}
