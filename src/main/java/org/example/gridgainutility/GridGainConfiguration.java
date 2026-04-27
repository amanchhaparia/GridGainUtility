package org.example.gridgainutility;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(GridGainProperties.class)
public class GridGainConfiguration {

    @Bean(destroyMethod = "close")
    @ConditionalOnProperty(prefix = "gridgain", name = "enabled", havingValue = "true", matchIfMissing = true)
    GridGainClusterManager gridGainClusterManager(GridGainProperties properties) {
        return new GridGainClusterManager(properties);
    }

    @Bean(destroyMethod = "close")
    @ConditionalOnProperty(prefix = "gridgain", name = "enabled", havingValue = "true", matchIfMissing = true)
    GridGainClientMonitoringRegistry gridGainClientMonitoringRegistry(GridGainClusterManager clusterManager) {
        return new GridGainClientMonitoringRegistry(clusterManager.clients());
    }
}
