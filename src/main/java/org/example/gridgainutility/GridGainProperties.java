package org.example.gridgainutility;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@ConfigurationProperties(prefix = "gridgain")
public class GridGainProperties {

    private boolean enabled = true;

    private Map<String, ClusterProperties> clusters = new LinkedHashMap<>();

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public Map<String, ClusterProperties> getClusters() {
        return clusters;
    }

    public void setClusters(Map<String, ClusterProperties> clusters) {
        this.clusters = clusters;
    }

    public static class ClusterProperties {

        private boolean enabled = true;

        private String environment;

        private String instanceName;

        private List<String> discoveryAddresses = List.of("127.0.0.1:47500");

        public boolean isEnabled() {
            return enabled;
        }

        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }

        public String getEnvironment() {
            return environment;
        }

        public void setEnvironment(String environment) {
            this.environment = environment;
        }

        public String getInstanceName() {
            return instanceName;
        }

        public void setInstanceName(String instanceName) {
            this.instanceName = instanceName;
        }

        public List<String> getDiscoveryAddresses() {
            return discoveryAddresses;
        }

        public void setDiscoveryAddresses(List<String> discoveryAddresses) {
            this.discoveryAddresses = discoveryAddresses;
        }
    }
}
