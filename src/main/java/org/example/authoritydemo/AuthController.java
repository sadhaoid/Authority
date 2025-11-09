package org.example.authoritydemo;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.Set;

@RestController
public class AuthController {

    @Autowired
    private PermissionCache permissionCache;

    @PostMapping("/login")
    public Map<String, String> login(@RequestBody Map<String, String> credentials) {
        // 模拟认证成功
        String accessToken = "token_" + System.currentTimeMillis();
        Entity.UserAttributes userAttrs = new Entity.UserAttributes(
                1001L,
                "tenant_A",
                Set.of("研发部")
        );
        permissionCache.save(accessToken, userAttrs);

        return Map.of("access_token", accessToken);
    }
}
