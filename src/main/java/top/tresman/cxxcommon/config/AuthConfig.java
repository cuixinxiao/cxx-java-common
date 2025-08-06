package top.tresman.cxxcommon.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.Set;

@ConfigurationProperties(prefix = "auth")
@Data
@Configuration
public class AuthConfig {
    private Long loginExpireSec;
    private Set<String> noLoginRoutes;
}
