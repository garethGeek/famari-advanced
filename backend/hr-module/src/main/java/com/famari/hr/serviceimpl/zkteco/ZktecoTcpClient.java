package com.famari.hr.serviceimpl.zkteco;

import com.famari.common.exception.ExternalServiceException;
import com.famari.hr.config.ZktecoProperties;
import com.famari.hr.service.zkteco.ZkConnectionException;
import com.famari.hr.service.zkteco.ZkDeviceSizes;
import com.famari.hr.service.zkteco.ZkProbeResult;
import com.famari.hr.service.zkteco.ZktecoClient;
import com.famari.hr.service.zkteco.ZktecoSession;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;

/**
 * {@link ZktecoClient} over TCP. A device serves one client at a time, so sessions to the same
 * address are serialised with a per-address permit (other callers wait up to
 * app.zkteco.device-lock-wait-ms).
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ZktecoTcpClient implements ZktecoClient {

    /** Status probes wait less for a busy device than real operations do. */
    private static final int PROBE_LOCK_WAIT_MS = 10_000;

    private final ZktecoProperties properties;
    private final Map<String, Semaphore> permits = new ConcurrentHashMap<>();

    @Override
    public ZktecoSession open(String host, int port) {
        String address = host + ":" + port;
        Semaphore permit = acquire(address, properties.getDeviceLockWaitMs());
        Socket socket = new Socket();
        try {
            connect(socket, host, port);
            ZktecoTcpSession session = new ZktecoTcpSession(socket, address, permit::release);
            try {
                session.handshake(properties.getCommKey());
            } catch (RuntimeException ex) {
                session.close();
                throw ex;
            }
            log.debug("ZKTeco {}: session opened", address);
            return session;
        } catch (IOException ex) {
            closeQuietly(socket);
            permit.release();
            throw new ZkConnectionException(unreachableMessage(address, ex), ex);
        }
    }

    @Override
    public ZkProbeResult probe(String host, int port) {
        String address = host + ":" + port;
        Semaphore permit;
        try {
            permit = acquire(address, Math.min(PROBE_LOCK_WAIT_MS, properties.getDeviceLockWaitMs()));
        } catch (ExternalServiceException ex) {
            return new ZkProbeResult(false, null, false, null, null, null, ex.getMessage());
        }
        Socket socket = new Socket();
        long start = System.nanoTime();
        try {
            connect(socket, host, port);
        } catch (IOException ex) {
            closeQuietly(socket);
            permit.release();
            return new ZkProbeResult(false, null, false, null, null, null, unreachableMessage(address, ex));
        }
        long tcpMs = elapsedMs(start);

        ZktecoTcpSession session;
        try {
            session = new ZktecoTcpSession(socket, address, permit::release);
        } catch (IOException ex) {
            closeQuietly(socket);
            permit.release();
            return new ZkProbeResult(true, tcpMs, false, null, null, null, ex.getMessage());
        }
        try (session) {
            long handshakeStart = System.nanoTime();
            try {
                session.handshake(properties.getCommKey());
            } catch (ExternalServiceException ex) {
                return new ZkProbeResult(true, tcpMs, false, null, null, null, ex.getMessage());
            }
            long handshakeMs = elapsedMs(handshakeStart);
            String firmware = null;
            ZkDeviceSizes sizes = null;
            String error = null;
            try {
                firmware = session.getFirmwareVersion();
                sizes = session.readSizes();
            } catch (ExternalServiceException ex) {
                error = ex.getMessage();
            }
            return new ZkProbeResult(true, tcpMs, true, handshakeMs, firmware, sizes, error);
        }
    }

    private Semaphore acquire(String address, long waitMs) {
        Semaphore permit = permits.computeIfAbsent(address, a -> new Semaphore(1, true));
        try {
            if (!permit.tryAcquire(waitMs, TimeUnit.MILLISECONDS)) {
                throw new ExternalServiceException("Device " + address
                        + " is busy with another operation. Please try again in a moment.");
            }
            return permit;
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new ExternalServiceException("Interrupted while waiting for device " + address, ex);
        }
    }

    private void connect(Socket socket, String host, int port) throws IOException {
        socket.setTcpNoDelay(true);
        socket.setSoTimeout(properties.getReadTimeoutMs());
        socket.connect(new InetSocketAddress(host, port), properties.getConnectTimeoutMs());
    }

    private String unreachableMessage(String address, IOException ex) {
        if (ex instanceof SocketTimeoutException) {
            return "Device " + address + " is not reachable (no answer within "
                    + properties.getConnectTimeoutMs() + " ms). Check the IP address, the port and that the device is powered on.";
        }
        return "Could not connect to device " + address + ": " + ex.getMessage()
                + ". Check the IP address, the port and that the device is powered on.";
    }

    private static long elapsedMs(long startNanos) {
        return TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - startNanos);
    }

    private static void closeQuietly(Socket socket) {
        try {
            socket.close();
        } catch (IOException ignored) {
            // nothing to do
        }
    }
}
