package org.example.gridgainutility;

import org.apache.ignite.Ignite;
import org.apache.ignite.Ignition;
import org.apache.ignite.configuration.IgniteConfiguration;
import org.apache.ignite.spi.discovery.tcp.TcpDiscoverySpi;
import org.apache.ignite.spi.discovery.tcp.ipfinder.vm.TcpDiscoveryVmIpFinder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

public class GridGainClusterManager implements AutoCloseable {

    private static final Logger log = LoggerFactory.getLogger(GridGainClusterManager.class);

    private final Map<String, Ignite> clients;

    public GridGainClusterManager(GridGainProperties properties) {
        this.clients = startClusters(properties);
    }

    public Map<String, Ignite> clients() {
        return clients;
    }

    @Override
    public void close() {
        for (Map.Entry<String, Ignite> entry : clients.entrySet()) {
            try {
                entry.getValue().close();
                log.info("Closed GridGain client for environment {}", entry.getKey());
            }
            catch (Exception ex) {
                log.warn("Failed to close GridGain client for environment {}", entry.getKey(), ex);
            }
        }
    }

    private Map<String, Ignite> startClusters(GridGainProperties properties) {
        Map<String, Ignite> startedClients = new LinkedHashMap<>();

        for (Map.Entry<String, GridGainProperties.ClusterProperties> entry : properties.getClusters().entrySet()) {
            String clusterKey = entry.getKey();
            GridGainProperties.ClusterProperties clusterProperties = entry.getValue();

            if (!clusterProperties.isEnabled()) {
                log.info("Skipping disabled GridGain cluster config [{}]", clusterKey);
                continue;
            }

            String environment = resolveEnvironment(clusterKey, clusterProperties);
            ensureEnvironmentIsUnique(clusterKey, startedClients, environment);

            String instanceName = resolveInstanceName(clusterKey, clusterProperties);
            List<String> discoveryAddresses = resolveDiscoveryAddresses(clusterKey, clusterProperties);

            Ignite ignite = Ignition.start(toIgniteConfiguration(instanceName, discoveryAddresses));
            startedClients.put(environment, ignite);

            log.info(
                    "Started GridGain client [environment={}, instanceName={}, discoveryAddresses={}]",
                    environment,
                    instanceName,
                    discoveryAddresses
            );
        }

        if (startedClients.isEmpty()) {
            log.warn("No enabled GridGain clusters configured under 'gridgain.clusters'.");
        }

        return Map.copyOf(startedClients);
    }

    private IgniteConfiguration toIgniteConfiguration(String instanceName, List<String> discoveryAddresses) {
        TcpDiscoveryVmIpFinder ipFinder = new TcpDiscoveryVmIpFinder();
        ipFinder.setAddresses(discoveryAddresses);

        TcpDiscoverySpi discoverySpi = new TcpDiscoverySpi();
        discoverySpi.setIpFinder(ipFinder);

        IgniteConfiguration configuration = new IgniteConfiguration();
        configuration.setIgniteInstanceName(instanceName);
        configuration.setClientMode(true);
        configuration.setDiscoverySpi(discoverySpi);

        return configuration;
    }

    private String resolveEnvironment(String clusterKey, GridGainProperties.ClusterProperties clusterProperties) {
        String configuredEnvironment = clusterProperties.getEnvironment();

        if (configuredEnvironment != null && !configuredEnvironment.isBlank()) {
            return configuredEnvironment.trim();
        }

        return clusterKey.toUpperCase(Locale.ROOT);
    }

    private void ensureEnvironmentIsUnique(String clusterKey, Map<String, Ignite> startedClients, String environment) {
        if (startedClients.containsKey(environment)) {
            throw new IllegalArgumentException(
                    "Duplicate GridGain environment '%s' for cluster key '%s'. Configure a unique 'gridgain.clusters.<key>.environment' value."
                            .formatted(environment, clusterKey)
            );
        }
    }

    private String resolveInstanceName(String clusterKey, GridGainProperties.ClusterProperties clusterProperties) {
        String configuredInstanceName = clusterProperties.getInstanceName();

        if (configuredInstanceName != null && !configuredInstanceName.isBlank()) {
            return configuredInstanceName.trim();
        }

        return "gridgain-client-" + clusterKey.toLowerCase(Locale.ROOT);
    }

    private List<String> resolveDiscoveryAddresses(
            String clusterKey,
            GridGainProperties.ClusterProperties clusterProperties
    ) {
        List<String> configuredAddresses = clusterProperties.getDiscoveryAddresses();

        if (configuredAddresses == null) {
            throw new IllegalArgumentException(
                    "No discovery addresses configured for cluster key '%s'. Set 'gridgain.clusters.%s.discovery-addresses'."
                            .formatted(clusterKey, clusterKey)
            );
        }

        List<String> normalizedAddresses = configuredAddresses.stream()
                .map(String::trim)
                .filter(value -> !value.isBlank())
                .collect(Collectors.toList());

        if (normalizedAddresses.isEmpty()) {
            throw new IllegalArgumentException(
                    "No usable discovery addresses configured for cluster key '%s'. Set at least one host:port in 'gridgain.clusters.%s.discovery-addresses'."
                            .formatted(clusterKey, clusterKey)
            );
        }

        return List.copyOf(normalizedAddresses);
    }
}
