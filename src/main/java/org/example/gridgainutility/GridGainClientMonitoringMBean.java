package org.example.gridgainutility;

public interface GridGainClientMonitoringMBean {

    int getConnected();

    long getTopologyVersion();

    int getServerNodes();

    int getClientNodes();

    int getTotalNodes();

    double getCurrentCpuLoad();

    long getHeapMemoryUsed();

    long getHeapMemoryTotal();

    int getCurrentActiveJobs();

    int getCurrentThreadCount();

    long getSentBytesCount();

    long getReceivedBytesCount();
}
