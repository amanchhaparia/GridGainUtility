package org.example.gridgainutility;

import org.apache.ignite.Ignite;
import org.apache.ignite.cluster.ClusterMetrics;

import javax.management.InstanceAlreadyExistsException;
import javax.management.JMException;
import javax.management.MBeanServer;
import javax.management.ObjectName;
import java.lang.management.ManagementFactory;

import java.util.function.Supplier;

public class GridGainClientMonitoring implements GridGainClientMonitoringMBean {

    private static final String OBJECT_NAME_TEMPLATE =
            "org.example.gridgainutility:type=GridGainClientMetrics,name=GridGainClientMetrics,environment=%s";

    private final String environment;
    private final Ignite ignite;
    private final MBeanServer mBeanServer = ManagementFactory.getPlatformMBeanServer();
    private final ObjectName objectName;

    public GridGainClientMonitoring(String environment, Ignite ignite) throws JMException {
        this.environment = environment;
        this.ignite = ignite;
        this.objectName = new ObjectName(OBJECT_NAME_TEMPLATE.formatted(environment));
    }

    public void registerMBean() throws JMException {
        try {
            mBeanServer.registerMBean(this, objectName);
        }
        catch (InstanceAlreadyExistsException ex) {
            mBeanServer.unregisterMBean(objectName);
            mBeanServer.registerMBean(this, objectName);
        }
    }

    public void unregisterMBean() throws JMException {
        if (mBeanServer.isRegistered(objectName)) {
            mBeanServer.unregisterMBean(objectName);
        }
    }

    public String objectName() {
        return objectName.toString();
    }

    public String environment() {
        return environment;
    }

    @Override
    public int getConnected() {
        return readOrDefault(() -> ignite.cluster().localNode() != null ? 1 : 0, 0);
    }

    @Override
    public long getTopologyVersion() {
        return readOrDefault(() -> (long) ignite.cluster().topologyVersion(), 0L);
    }

    @Override
    public int getServerNodes() {
        return readOrDefault(() -> ignite.cluster().forServers().nodes().size(), 0);
    }

    @Override
    public int getClientNodes() {
        return readOrDefault(() -> ignite.cluster().forClients().nodes().size(), 0);
    }

    @Override
    public int getTotalNodes() {
        return readOrDefault(() -> localMetrics().getTotalNodes(), 0);
    }

    @Override
    public double getCurrentCpuLoad() {
        return readOrDefault(() -> localMetrics().getCurrentCpuLoad(), 0D);
    }

    @Override
    public long getHeapMemoryUsed() {
        return readOrDefault(() -> localMetrics().getHeapMemoryUsed(), 0L);
    }

    @Override
    public long getHeapMemoryTotal() {
        return readOrDefault(() -> localMetrics().getHeapMemoryTotal(), 0L);
    }

    @Override
    public int getCurrentActiveJobs() {
        return readOrDefault(() -> localMetrics().getCurrentActiveJobs(), 0);
    }

    @Override
    public int getCurrentThreadCount() {
        return readOrDefault(() -> localMetrics().getCurrentThreadCount(), 0);
    }

    @Override
    public long getSentBytesCount() {
        return readOrDefault(() -> localMetrics().getSentBytesCount(), 0L);
    }

    @Override
    public long getReceivedBytesCount() {
        return readOrDefault(() -> localMetrics().getReceivedBytesCount(), 0L);
    }

    private ClusterMetrics localMetrics() {
        return ignite.cluster().localNode().metrics();
    }

    private <T> T readOrDefault(Supplier<T> supplier, T defaultValue) {
        try {
            return supplier.get();
        }
        catch (RuntimeException ex) {
            return defaultValue;
        }
    }
}
