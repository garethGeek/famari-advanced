package com.famari.hr.service.zkteco;

/**
 * Talks to ZKTeco attendance terminals with the standard ZK binary protocol over TCP (default port 4370).
 * <p>
 * The PHP system opened a TCP socket to port 4370 and sent hand-made packets without the ZK TCP
 * framing (most commands were only simulated). This client implements the real protocol, as used by
 * the reference libraries (pyzk, node-zklib, php_zklib): CMD_CONNECT / CMD_AUTH, enable/disable,
 * read users and attendance logs through the buffered read (1503/1504), CMD_USER_WRQ,
 * CMD_CLEAR_ATTLOG, options/firmware/time/free sizes, CMD_EXIT.
 */
public interface ZktecoClient {

    /**
     * Quick check used by status / health screens. Never throws: reports whether the TCP port is
     * reachable, whether the handshake worked, the firmware version and the device counters.
     */
    ZkProbeResult probe(String host, int port);

    /**
     * Opens a protocol session. Only one session per device runs at a time (devices accept a single
     * client); a second caller waits for the first to close. Always close the session (try-with-resources).
     *
     * @throws com.famari.common.exception.ExternalServiceException when the device cannot be reached,
     *         refuses the connection or does not answer in time
     */
    ZktecoSession open(String host, int port);
}
