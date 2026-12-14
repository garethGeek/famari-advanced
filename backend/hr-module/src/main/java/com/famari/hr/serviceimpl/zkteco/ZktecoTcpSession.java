package com.famari.hr.serviceimpl.zkteco;

import com.famari.common.exception.ExternalServiceException;
import com.famari.hr.service.zkteco.ZkAttendanceLog;
import com.famari.hr.service.zkteco.ZkConnectionException;
import com.famari.hr.service.zkteco.ZkDeviceSizes;
import com.famari.hr.service.zkteco.ZkUser;
import com.famari.hr.service.zkteco.ZktecoSession;
import lombok.extern.slf4j.Slf4j;

import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;

import static com.famari.hr.serviceimpl.zkteco.ZkProtocol.*;

/**
 * One TCP session with a ZKTeco device (ZK binary protocol). Not thread-safe; created by
 * {@link ZktecoTcpClient}, which guarantees a single session per device.
 */
@Slf4j
final class ZktecoTcpSession implements ZktecoSession {

    private static final int USER_PACKET_TFT = 72;
    private static final int USER_PACKET_BW = 28;

    private final Socket socket;
    private final DataInputStream in;
    private final OutputStream out;
    private final String address;
    private final Runnable release;
    private final AtomicBoolean closed = new AtomicBoolean(false);

    private int sessionId = 0;
    private int replyId = USHRT_MAX - 1;
    private boolean connected = false;
    /** Set after a timeout or I/O error: reply ids are out of step, so the socket must not be reused. */
    private volatile String brokenReason;
    /** 72 bytes per user on TFT firmware (default over TCP), 28 on old black & white firmware. */
    private int userPacketSize = USER_PACKET_TFT;

    /** A received frame. */
    private record Packet(int command, int sessionId, int replyId, byte[] data) {
    }

    ZktecoTcpSession(Socket socket, String address, Runnable release) throws IOException {
        this.socket = socket;
        this.in = new DataInputStream(socket.getInputStream());
        this.out = socket.getOutputStream();
        this.address = address;
        this.release = release;
    }

    /** CMD_CONNECT, then CMD_AUTH with the comm key when the device asks for it. */
    void handshake(long commKey) {
        Packet reply = command(CMD_CONNECT, EMPTY);
        sessionId = reply.sessionId();
        if (reply.command() == CMD_ACK_UNAUTH) {
            reply = command(CMD_AUTH, commKey(commKey, sessionId, 50));
            if (reply.command() == CMD_ACK_UNAUTH) {
                throw new ExternalServiceException("Device " + address
                        + " rejected the communication key. Set app.zkteco.comm-key to the COMM password of the device.");
            }
        }
        if (!isOk(reply.command())) {
            throw new ExternalServiceException("Device " + address + " refused the connection (reply "
                    + replyName(reply.command()) + ")");
        }
        connected = true;
    }

    @Override
    public void disableDevice() {
        expectOk(CMD_DISABLEDEVICE, EMPTY, "disable device");
    }

    @Override
    public void enableDevice() {
        expectOk(CMD_ENABLEDEVICE, EMPTY, "enable device");
    }

    @Override
    public String getFirmwareVersion() {
        Packet reply = expectOk(CMD_GET_VERSION, EMPTY, "read firmware version");
        return cString(reply.data(), 0, reply.data().length);
    }

    @Override
    public String getSerialNumber() {
        return readOption("~SerialNumber");
    }

    @Override
    public String getPlatform() {
        return readOption("~Platform");
    }

    @Override
    public String getDeviceName() {
        return readOption("~DeviceName");
    }

    @Override
    public String getMacAddress() {
        return readOption("MAC");
    }

    @Override
    public LocalDateTime getDeviceTime() {
        Packet reply = expectOk(CMD_GET_TIME, EMPTY, "read device time");
        if (reply.data().length < 4) {
            throw protocolError("device time reply is too short");
        }
        return decodeTime(u32(reply.data(), 0));
    }

    @Override
    public ZkDeviceSizes readSizes() {
        byte[] d = expectOk(CMD_GET_FREE_SIZES, EMPTY, "read device counters").data();
        if (d.length < 80) {
            throw protocolError("device counters reply is too short (" + d.length + " bytes)");
        }
        int faces = 0;
        int facesCapacity = 0;
        if (d.length >= 92) {
            faces = s32(d, 80);
            facesCapacity = s32(d, 88);
        }
        return new ZkDeviceSizes(s32(d, 16), s32(d, 24), s32(d, 32), s32(d, 48), s32(d, 56), s32(d, 60),
                s32(d, 64), s32(d, 68), s32(d, 72), s32(d, 76), faces, facesCapacity);
    }

    @Override
    public List<ZkUser> getUsers() {
        ZkDeviceSizes sizes = readSizes();
        if (sizes.users() <= 0) {
            return List.of();
        }
        byte[] data = readWithBuffer(CMD_USERTEMP_RRQ, FCT_USER);
        if (data.length <= 4) {
            return List.of();
        }
        long totalSize = u32(data, 0);
        userPacketSize = totalSize == (long) USER_PACKET_BW * sizes.users() ? USER_PACKET_BW : USER_PACKET_TFT;
        List<ZkUser> users = new ArrayList<>();
        for (int off = 4; off + userPacketSize <= data.length; off += userPacketSize) {
            ZkUser user = userPacketSize == USER_PACKET_BW ? parseUserBw(data, off) : parseUserTft(data, off);
            users.add(user);
        }
        return users;
    }

    @Override
    public void setUser(ZkUser user) {
        if (user.uid() <= 0 || user.uid() > USHRT_MAX) {
            throw new ExternalServiceException("Device user slot " + user.uid() + " is out of range (1-65535)");
        }
        int privilege = user.privilege() == 14 ? 14 : 0;
        long card = user.card() < 0 || user.card() > 0xFFFFFFFFL ? 0 : user.card();
        byte[] packet;
        if (userPacketSize == USER_PACKET_BW) {
            long numericUserId;
            try {
                numericUserId = Long.parseLong(user.userId());
            } catch (NumberFormatException ex) {
                throw new ExternalServiceException("Device " + address + " only accepts numeric user IDs (got " + user.userId() + ")");
            }
            int group = 0;
            try {
                group = user.groupId() == null || user.groupId().isBlank() ? 0 : Integer.parseInt(user.groupId());
            } catch (NumberFormatException ignored) {
                // keep the default group
            }
            ByteBuffer b = le(USER_PACKET_BW);
            b.putShort((short) user.uid());
            b.put((byte) privilege);
            b.put(fixed(user.password(), 5));
            b.put(fixed(user.name(), 8));
            b.putInt((int) card);
            b.put((byte) 0);
            b.put((byte) group);
            b.putShort((short) 0);
            b.putInt((int) numericUserId);
            packet = b.array();
        } else {
            ByteBuffer b = le(USER_PACKET_TFT);
            b.putShort((short) user.uid());
            b.put((byte) privilege);
            b.put(fixed(user.password(), 8));
            b.put(fixed(user.name(), 24));
            b.putInt((int) card);
            b.put((byte) 0);
            b.put(fixed(user.groupId(), 7));
            b.put((byte) 0);
            b.put(fixed(user.userId(), 24));
            packet = b.array();
        }
        expectOk(CMD_USER_WRQ, packet, "save user " + user.userId());
    }

    @Override
    public void refreshData() {
        expectOk(CMD_REFRESHDATA, EMPTY, "refresh data");
    }

    @Override
    public List<ZkAttendanceLog> getAttendance() {
        ZkDeviceSizes sizes = readSizes();
        if (sizes.records() <= 0) {
            return List.of();
        }
        List<ZkUser> users = getUsers();
        byte[] data = readWithBuffer(CMD_ATTLOG_RRQ, 0);
        if (data.length < 4) {
            return List.of();
        }
        long totalSize = u32(data, 0);
        int recordSize;
        if (totalSize == 8L * sizes.records()) {
            recordSize = 8;
        } else if (totalSize == 16L * sizes.records()) {
            recordSize = 16;
        } else {
            recordSize = 40;
        }
        Map<Integer, String> userIdByUid = new HashMap<>();
        Map<String, Integer> uidByUserId = new HashMap<>();
        for (ZkUser u : users) {
            userIdByUid.put(u.uid(), u.userId());
            uidByUserId.put(u.userId(), u.uid());
        }
        List<ZkAttendanceLog> logs = new ArrayList<>();
        for (int off = 4; off + recordSize <= data.length; off += recordSize) {
            ZkAttendanceLog entry = switch (recordSize) {
                case 8 -> {
                    int uid = u16(data, off);
                    yield toLog(userIdByUid.getOrDefault(uid, String.valueOf(uid)), uid, u32(data, off + 3),
                            u8(data, off + 2), u8(data, off + 7));
                }
                case 16 -> {
                    String userId = String.valueOf(u32(data, off));
                    yield toLog(userId, uidByUserId.getOrDefault(userId, (int) u32(data, off)), u32(data, off + 4),
                            u8(data, off + 8), u8(data, off + 9));
                }
                default -> toLog(cString(data, off + 2, 24), u16(data, off), u32(data, off + 27),
                        u8(data, off + 26), u8(data, off + 31));
            };
            if (entry != null) {
                logs.add(entry);
            }
        }
        return logs;
    }

    @Override
    public void clearAttendance() {
        expectOk(CMD_CLEAR_ATTLOG, EMPTY, "clear attendance log");
    }

    @Override
    public void close() {
        if (!closed.compareAndSet(false, true)) {
            return;
        }
        try {
            if (connected) {
                command(CMD_EXIT, EMPTY);
            }
        } catch (RuntimeException ex) {
            log.debug("ZKTeco {}: exit command failed: {}", address, ex.getMessage());
        } finally {
            try {
                socket.close();
            } catch (IOException ex) {
                log.debug("ZKTeco {}: socket close failed: {}", address, ex.getMessage());
            }
            release.run();
        }
    }

    // ------------------------------------------------------------------ protocol plumbing

    private String readOption(String key) {
        byte[] request = (key + "\0").getBytes(StandardCharsets.US_ASCII);
        Packet reply = expectOk(CMD_OPTIONS_RRQ, request, "read option " + key);
        String text = cString(reply.data(), 0, reply.data().length);
        int eq = text.indexOf('=');
        return (eq >= 0 ? text.substring(eq + 1) : text).replace("=", "").trim();
    }

    /** Buffered read of a whole data table (pyzk read_with_buffer, TCP). */
    private byte[] readWithBuffer(int command, int fct) {
        ByteBuffer request = le(11);
        request.put((byte) 1);
        request.putShort((short) command);
        request.putInt(fct);
        request.putInt(0);
        Packet reply = command(CMD_PREPARE_BUFFER, request.array());
        if (!isOk(reply.command())) {
            throw new ExternalServiceException("Device " + address + " does not support buffered reads (reply "
                    + replyName(reply.command()) + ")");
        }
        if (reply.command() == CMD_DATA) {
            return reply.data();
        }
        if (reply.data().length < 5) {
            throw protocolError("buffer size reply is too short");
        }
        long size = u32(reply.data(), 1);
        if (size > MAX_FRAME * 8L) {
            throw protocolError("device announced " + size + " bytes of data");
        }
        ByteArrayOutputStream all = new ByteArrayOutputStream((int) size);
        int start = 0;
        while (start < size) {
            int chunk = (int) Math.min(MAX_CHUNK, size - start);
            all.writeBytes(readChunk(start, chunk));
            start += chunk;
        }
        expectOk(CMD_FREE_DATA, EMPTY, "free data buffer");
        return all.toByteArray();
    }

    private byte[] readChunk(int start, int size) {
        for (int attempt = 1; attempt <= 3; attempt++) {
            ByteBuffer request = le(8);
            request.putInt(start);
            request.putInt(size);
            byte[] data = receiveChunk(command(CMD_READ_BUFFER, request.array()));
            if (data != null) {
                return data;
            }
            log.warn("ZKTeco {}: chunk {}+{} not received, retry {}", address, start, size, attempt);
        }
        throw broken("Device " + address + " did not send the data block at offset " + start);
    }

    /** Data of a chunk: inline (CMD_DATA) or announced (PREPARE_DATA, n x DATA, ACK_OK). */
    private byte[] receiveChunk(Packet first) {
        if (first.command() == CMD_DATA) {
            return first.data();
        }
        if (first.command() != CMD_PREPARE_DATA || first.data().length < 4) {
            return null;
        }
        long size = u32(first.data(), 0);
        ByteArrayOutputStream buffer = new ByteArrayOutputStream((int) Math.min(size, MAX_CHUNK));
        while (buffer.size() < size) {
            Packet part = readPacket();
            if (part.command() != CMD_DATA) {
                return null;
            }
            buffer.writeBytes(part.data());
        }
        Packet ack = readPacket();
        if (ack.command() != CMD_ACK_OK) {
            return null;
        }
        byte[] bytes = buffer.toByteArray();
        if (bytes.length > size) {
            byte[] exact = new byte[(int) size];
            System.arraycopy(bytes, 0, exact, 0, (int) size);
            return exact;
        }
        return bytes;
    }

    private Packet expectOk(int command, byte[] data, String what) {
        Packet reply = command(command, data);
        if (!isOk(reply.command())) {
            throw new ExternalServiceException("Device " + address + " could not " + what + " (reply "
                    + replyName(reply.command()) + ")");
        }
        return reply;
    }

    private Packet command(int command, byte[] data) {
        if (brokenReason != null) {
            throw new ZkConnectionException("Connection to device " + address + " is no longer usable: " + brokenReason);
        }
        try {
            out.write(frame(command, sessionId, replyId, data));
            out.flush();
        } catch (IOException ex) {
            throw broken("Lost connection to device " + address + ": " + ex.getMessage(), ex);
        }
        Packet reply = readPacket();
        replyId = reply.replyId();
        return reply;
    }

    private Packet readPacket() {
        try {
            byte[] top = new byte[8];
            in.readFully(top);
            if (!isTcpMagic(top)) {
                throw protocolError("unexpected data (not a ZK TCP frame)");
            }
            long length = u32(top, 4);
            if (length < 8 || length > MAX_FRAME) {
                throw protocolError("invalid frame length " + length);
            }
            byte[] body = new byte[(int) length];
            in.readFully(body);
            byte[] data = new byte[body.length - 8];
            System.arraycopy(body, 8, data, 0, data.length);
            return new Packet(u16(body, 0), u16(body, 4), u16(body, 6), data);
        } catch (SocketTimeoutException ex) {
            throw broken("Device " + address + " did not answer in time", ex);
        } catch (IOException ex) {
            throw broken("Lost connection to device " + address + ": " + ex.getMessage(), ex);
        }
    }

    private ZkConnectionException protocolError(String detail) {
        return broken("Device " + address + " sent an invalid reply: " + detail);
    }

    private ZkConnectionException broken(String message) {
        brokenReason = message;
        return new ZkConnectionException(message);
    }

    private ZkConnectionException broken(String message, Throwable cause) {
        brokenReason = message;
        return new ZkConnectionException(message, cause);
    }

    // ------------------------------------------------------------------ record decoding

    /** 72-byte user record: uid H, privilege B, password 8s, name 24s, card I, pad, group 7s, pad, user id 24s. */
    private static ZkUser parseUserTft(byte[] d, int off) {
        int uid = u16(d, off);
        int privilege = u8(d, off + 2);
        String password = cString(d, off + 3, 8);
        String name = cString(d, off + 11, 24).trim();
        long card = u32(d, off + 35);
        String group = cString(d, off + 40, 7).trim();
        String userId = cString(d, off + 48, 24);
        return new ZkUser(uid, userId, name.isEmpty() ? "NN-" + userId : name, password, privilege, group, card);
    }

    /** 28-byte user record: uid H, privilege B, password 5s, name 8s, card I, pad, group B, timezone h, user id I. */
    private static ZkUser parseUserBw(byte[] d, int off) {
        int uid = u16(d, off);
        int privilege = u8(d, off + 2);
        String password = cString(d, off + 3, 5);
        String name = cString(d, off + 8, 8).trim();
        long card = u32(d, off + 16);
        int group = u8(d, off + 21);
        String userId = String.valueOf(u32(d, off + 24));
        return new ZkUser(uid, userId, name.isEmpty() ? "NN-" + userId : name, password, privilege,
                String.valueOf(group), card);
    }

    private ZkAttendanceLog toLog(String userId, int uid, long encodedTime, int verifyType, int punch) {
        LocalDateTime time = decodeTime(encodedTime);
        if (time == null) {
            log.warn("ZKTeco {}: skipped a punch of user {} with an invalid time value {}", address, userId, encodedTime);
            return null;
        }
        return new ZkAttendanceLog(userId, uid, time, verifyType, punch);
    }
}
