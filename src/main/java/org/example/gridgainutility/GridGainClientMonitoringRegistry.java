package org.example.gridgainutility;

import org.apache.ignite.Ignite;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class GridGainClientMonitoringRegistry implements AutoCloseable {

    private static final Logger log = LoggerFactory.getLogger(GridGainClientMonitoringRegistry.class);

    private final List<GridGainClientMonitoring> monitors = new ArrayList<>();

    public GridGainClientMonitoringRegistry(Map<String, Ignite> clientsByEnvironment) {
        for (Map.Entry<String, Ignite> entry : clientsByEnvironment.entrySet()) {
            String environment = entry.getKey();
            Ignite ignite = entry.getValue();

            try {
                GridGainClientMonitoring monitor = new GridGainClientMonitoring(environment, ignite);
                monitor.registerMBean();
                monitors.add(monitor);
                log.info("Registered GridGain JMX monitor [environment={}, objectName={}]", environment, monitor.objectName());
            }
            catch (Exception ex) {
                throw new IllegalStateException("Failed to register GridGain JMX monitor for environment " + environment, ex);
            }
        }
    }

    @Override
    public void close() {
        for (GridGainClientMonitoring monitor : monitors) {
            try {
                monitor.unregisterMBean();
            }
            catch (Exception ex) {
                log.warn("Failed to unregister GridGain JMX monitor {}", monitor.objectName(), ex);
            }
        }
    }
}
