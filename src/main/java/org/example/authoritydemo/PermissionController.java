package org.example.authoritydemo;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@RestController
@RequiredArgsConstructor
public class PermissionController {

    private final PermissionCache permissionCache;
    private final AbacDecisionService abacDecisionService;

    @GetMapping("/api/permissions")
    public Map<String, Set<String>> getPermissions(
            @RequestHeader("Authorization") String authHeader,
            @RequestParam String resourceType,
            @RequestParam String resourceId) {

        String token = authHeader.substring(7);
        Entity.UserAttributes user = permissionCache.get(token);
        if (user == null) {
            throw new RuntimeException("Invalid token");
        }

        Set<String> allowed = new HashSet<>();
        for (String action : List.of("read", "update", "delete")) {
            if (abacDecisionService.isAllowed(user, resourceType, resourceId, action)) {
                allowed.add(action);
            }
        }

        return Map.of("allowedActions", allowed);
    }
}