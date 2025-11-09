package org.example.authoritydemo;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class AbacAuthFilter extends OncePerRequestFilter {

    private final PermissionCache permissionCache;
    private final AbacDecisionService abacDecisionService;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain) throws IOException, ServletException {


        if (request.getRequestURI().equals("/api/permissions")) {
            chain.doFilter(request, response);
            return;
        }

        String token = extractToken(request);
        if (token == null) {
            chain.doFilter(request, response);
            return;
        }

        Entity.UserAttributes user = permissionCache.get(token);
        if (user == null) {
            response.setStatus(401);
            return;
        }

        // 解析资源和操作（简化：从 URL 和 method 推断）
        String resourceType = getResourceType(request.getRequestURI());
        String resourceId = getResourceId(request.getRequestURI());
        String action = getAction(request.getMethod());

        if (!abacDecisionService.isAllowed(user, resourceType, resourceId, action)) {
            response.setStatus(403);
            return;
        }

        chain.doFilter(request, response);
    }

    private String extractToken(HttpServletRequest req) {
        String auth = req.getHeader("Authorization");
        return (auth != null && auth.startsWith("Bearer ")) ? auth.substring(7) : null;
    }

    private String getResourceType(String uri) {
        if (uri.startsWith("/api/projects/")) return "project";
        return "unknown";
    }

    private String getResourceId(String uri) {
        String[] parts = uri.split("/");
        return parts.length > 3 ? parts[3] : "unknown";
    }

    private String getAction(String method) {
        return switch (method) {
            case "GET" -> "read";
            case "POST" -> "create";
            case "PUT", "PATCH" -> "update";
            case "DELETE" -> "delete";
            default -> "unknown";
        };
    }
}
