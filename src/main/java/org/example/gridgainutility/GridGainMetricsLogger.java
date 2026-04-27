package org.example.gridgainutility;

import org.apache.ignite.Ignite;
import org.apache.ignite.cluster.ClusterMetrics;
import org.apache.ignite.cluster.ClusterNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
@ConditionalOnBean(GridGainClusterManager.class)
public class GridGainMetricsLogger implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(GridGainMetricsLogger.class);

    private final GridGainClusterManager clusterManager;

    public GridGainMetricsLogger(GridGainClusterManager clusterManager) {
        this.clusterManager = clusterManager;
    }

    @Override
    public void run(ApplicationArguments args) {
        for (Map.Entry<String, Ignite> entry : clusterManager.clients().entrySet()) {
            String environment = entry.getKey();
            Ignite ignite = entry.getValue();
            ClusterNode localNode = ignite.cluster().localNode();
            ClusterMetrics metrics = localNode.metrics();

            log.info(
                    "Connected to GridGain cluster [environment={}, instanceName={}, localNodeId={}, topologyVersion={}, serverNodes={}, clientNodes={}, totalNodes={}, cpuLoad={}, heapUsedMb={}, heapTotalMb={}, activeJobs={}]",
                    environment,
                    ignite.name(),
                    localNode.id(),
                    ignite.cluster().topologyVersion(),
                    ignite.cluster().forServers().nodes().size(),
                    ignite.cluster().forClients().nodes().size(),
                    metrics.getTotalNodes(),
                    metrics.getCurrentCpuLoad(),
                    toMegabytes(metrics.getHeapMemoryUsed()),
                    toMegabytes(metrics.getHeapMemoryTotal()),
                    metrics.getCurrentActiveJobs()
            );
        }
    }

    private long toMegabytes(long bytes) {
        return bytes / (1024 * 1024);
    }
}
