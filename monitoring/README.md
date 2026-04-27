# GridGain Dashboard

This project exposes GridGain client-node metrics from the Spring Boot JVM over JMX and converts them to Prometheus metrics with the Prometheus JMX exporter Java agent.

The monitoring stack includes:

- Prometheus scraping the app on `http://host.docker.internal:9404/metrics`
- Grafana with a provisioned Prometheus datasource
- A starter dashboard for GridGain client, JVM, and network metrics with environment selection

## 1. Configure multiple independent clusters

`application.properties` supports multiple clusters under `gridgain.clusters.<key>`.

Example:

```properties
gridgain.enabled=true
gridgain.clusters.nft1.environment=NFT1
gridgain.clusters.nft1.enabled=true
gridgain.clusters.nft1.instance-name=gridgain-client-nft1
gridgain.clusters.nft1.discovery-addresses=127.0.0.1:47500

gridgain.clusters.nft2.environment=NFT2
gridgain.clusters.nft2.enabled=true
gridgain.clusters.nft2.instance-name=gridgain-client-nft2
gridgain.clusters.nft2.discovery-addresses=127.0.0.1:48500
```

Notes:

- `environment` must be unique across configured clusters (used as Prometheus/Grafana label).
- If `instance-name` is omitted, the app auto-generates `gridgain-client-<cluster-key>`.

## 2. Download the Prometheus JMX exporter

```bash
chmod +x monitoring/download-jmx-exporter.sh monitoring/run-app-with-jmx-exporter.sh
./monitoring/download-jmx-exporter.sh
```

## 3. Start the Spring Boot app with the JMX exporter agent

```bash
./monitoring/run-app-with-jmx-exporter.sh
```

The script injects the Java agent into the Spring Boot app JVM only, and reuses the GridGain Java 21 module flags from `.mvn/jvm.config`.

Verify:

```bash
curl http://localhost:9404/metrics | grep '^gridgain_'
```

If `9404` is in use:

```bash
JMX_EXPORTER_PORT=9500 ./monitoring/run-app-with-jmx-exporter.sh
```

If you change the port, update `monitoring/prometheus/prometheus.yml`.

## 4. Start Prometheus and Grafana

```bash
docker compose -f monitoring/docker-compose.yml up -d
```

## 5. Open Grafana

- URL: `http://localhost:3000`
- Username: `admin`
- Password: `admin`

Dashboard name: `GridGain Utility Dashboard`.
Use the `Environment` variable to switch between `NFT1`, `NFT2`, and any other configured cluster.

## How Environment Switching Works

Grafana switches between environments using **Dashboard Variables** combined with **Prometheus Labels**:

1.  **Dashboard Variables**: The dashboard defines a variable named `environment` which dynamically retrieves all unique environment names from Prometheus using the query: `label_values(gridgain_client_connected, environment)`.
2.  **Templated Queries**: All charts in the dashboard use this variable in their PromQL expressions (e.g., `gridgain_client_current_cpu_load{environment=~"$environment"}`). Selecting a value from the dropdown automatically filters all panels to show data only for that environment.
3.  **Data Labeling**: The environment name is injected as a label from the `application.properties` configuration (e.g., `gridgain.clusters.nft1.environment=NFT1`). This label is then exposed via JMX and captured by the Prometheus JMX Exporter.

## Exported GridGain metrics

- `gridgain_client_connected{environment="NFT1"}`
- `gridgain_client_topology_version{environment="NFT1"}`
- `gridgain_client_server_nodes{environment="NFT1"}`
- `gridgain_client_client_nodes{environment="NFT1"}`
- `gridgain_client_total_nodes{environment="NFT1"}`
- `gridgain_client_current_cpu_load{environment="NFT1"}`
- `gridgain_client_heap_memory_used_bytes{environment="NFT1"}`
- `gridgain_client_heap_memory_total_bytes{environment="NFT1"}`
- `gridgain_client_current_active_jobs{environment="NFT1"}`
- `gridgain_client_current_thread_count{environment="NFT1"}`
- `gridgain_client_sent_bytes_count_total{environment="NFT1"}`
- `gridgain_client_received_bytes_count_total{environment="NFT1"}`

## Notes

- This setup assumes the Spring Boot app runs on the host machine and Prometheus/Grafana run in Docker.
- `host.docker.internal` is mapped inside Prometheus with Docker's `host-gateway` feature.
- If you containerize the Spring Boot app later, change the Prometheus target to the app container name and port.
