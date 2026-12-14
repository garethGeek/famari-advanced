package com.famari.hr.service.zkteco;

/**
 * Outcome of {@link ZktecoClient#probe(String, int)}.
 *
 * @param reachable       the TCP port accepted a connection
 * @param tcpConnectMs    time to open the TCP connection (null when not reachable)
 * @param connected       the ZK handshake succeeded
 * @param handshakeMs     time of the handshake (null when it failed)
 * @param firmwareVersion firmware version (null when the command failed)
 * @param sizes           device counters (null when the command failed)
 * @param error           the first problem met, or null
 */
public record ZkProbeResult(boolean reachable, Long tcpConnectMs, boolean connected, Long handshakeMs,
                            String firmwareVersion, ZkDeviceSizes sizes, String error) {
}
