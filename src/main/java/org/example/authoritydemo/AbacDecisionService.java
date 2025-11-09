package org.example.authoritydemo;

import org.springframework.stereotype.Component;

@Component
public class AbacDecisionService {

    public boolean isAllowed(Entity.UserAttributes user, String resourceType, String resourceId, String action) {
        // 简化策略：只有 tenant_A 的“研发部”可以 update 或 read 自己的 project
        if ("project".equals(resourceType)) {
            String resourceOwnerTenant = "tenant_A"; // 假设 project/123 属于 tenant_A
            boolean isCorrectTenant = user.tenantId().equals(resourceOwnerTenant);
            boolean isInRD = user.departments().contains("研发部");

            // 支持 read 和 update 操作
            if (("read".equals(action) || "update".equals(action)) && isCorrectTenant && isInRD) {
                return true;
            }
        }

        // 其他操作或资源类型默认拒绝
        return false;
    }
}