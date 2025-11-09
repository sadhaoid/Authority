package org.example.authoritydemo;

import lombok.Data;

import java.util.Set;

@Data
public class Entity {
    public record UserAttributes(
            Long userId,
            String tenantId,
            Set<String> departments
    ) {
    }
}
