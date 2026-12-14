package com.famari.hr.serviceimpl.zkteco;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.time.DateTimeException;
import java.time.LocalDateTime;

/**
 * Constants and byte helpers of the ZK binary protocol (TCP mode), as implemented by the reference
 * libraries pyzk / node-zklib / php_zklib. All numbers are little-endian.
 * <pre>
 * TCP frame : 50 50 82 7D | payload length (uint32) | payload
 * payload   : command (uint16) | checksum (uint16) | session id (uint16) | reply id (uint16) | data
 * </pre>
 */
final class ZkProtocol {

    private ZkProtocol() {
    }

    static final int USHRT_MAX = 65535;

    // commands
    static final int CMD_USER_WRQ = 8;
    static final int CMD_USERTEMP_RRQ = 9;
    static final int CMD_OPTIONS_RRQ = 11;
    static final int CMD_ATTLOG_RRQ = 13;
    static final int CMD_CLEAR_ATTLOG = 15;
    static final int CMD_GET_FREE_SIZES = 50;
    static final int CMD_GET_TIME = 201;
    static final int CMD_CONNECT = 1000;
    static final int CMD_EXIT = 1001;
    static final int CMD_ENABLEDEVICE = 1002;
    static final int CMD_DISABLEDEVICE = 1003;
    static final int CMD_REFRESHDATA = 1013;
    static final int CMD_GET_VERSION = 1100;
    static final int CMD_AUTH = 1102;
    static final int CMD_PREPARE_DATA = 1500;
    static final int CMD_DATA = 1501;
    static final int CMD_FREE_DATA = 1502;
    static final int CMD_PREPARE_BUFFER = 1503;
    static final int CMD_READ_BUFFER = 1504;

    // replies
    static final int CMD_ACK_OK = 2000;
    static final int CMD_ACK_ERROR = 2001;
    static final int CMD_ACK_UNAUTH = 2005;

    // data tables for the buffered read
    static final int FCT_USER = 5;

    /** Largest chunk requested with CMD_READ_BUFFER over TCP. */
    static final int MAX_CHUNK = 0xFFC0;

    /** Upper bound for one frame; anything bigger means the stream is not a ZK device. */
    static final int MAX_FRAME = 8 * 1024 * 1024;

    private static final byte[] TCP_MAGIC = {0x50, 0x50, (byte) 0x82, 0x7D};

    static final byte[] EMPTY = new byte[0];

    /** A command reply that counts as success (pyzk: ACK_OK, PREPARE_DATA, DATA). */
    static boolean isOk(int replyCode) {
        return replyCode == CMD_ACK_OK || replyCode == CMD_PREPARE_DATA || replyCode == CMD_DATA;
    }

    /** Readable name of a reply code for error messages. */
    static String replyName(int code) {
        return switch (code) {
            case CMD_ACK_OK -> "ACK_OK";
            case CMD_ACK_ERROR -> "ACK_ERROR";
            case 2002 -> "ACK_DATA";
            case 2003 -> "ACK_RETRY";
            case 2004 -> "ACK_REPEAT";
            case CMD_ACK_UNAUTH -> "ACK_UNAUTH";
            case 0xFFFF -> "ACK_UNKNOWN";
            case 0xFFFD -> "ACK_ERROR_CMD";
            case 0xFFFC -> "ACK_ERROR_INIT";
            case 0xFFFB -> "ACK_ERROR_DATA";
            default -> String.valueOf(code);
        };
    }

    /**
     * Full TCP frame for a command. Same as the reference libraries: the checksum is computed with
     * the current reply id, then the reply id written to the packet is incremented by one.
     */
    static byte[] frame(int command, int sessionId, int replyId, byte[] data) {
        byte[] body = new byte[8 + data.length];
        ByteBuffer header = ByteBuffer.wrap(body).order(ByteOrder.LITTLE_ENDIAN);
        header.putShort(0, (short) command);
        header.putShort(2, (short) 0);
        header.putShort(4, (short) sessionId);
        header.putShort(6, (short) replyId);
        System.arraycopy(data, 0, body, 8, data.length);
        int checksum = checksum(body);
        int nextReply = replyId + 1;
        if (nextReply >= USHRT_MAX) {
            nextReply -= USHRT_MAX;
        }
        header.putShort(2, (short) checksum);
        header.putShort(6, (short) nextReply);

        ByteBuffer frame = ByteBuffer.allocate(8 + body.length).order(ByteOrder.LITTLE_ENDIAN);
        frame.put(TCP_MAGIC);
        frame.putInt(body.length);
        frame.put(body);
        return frame.array();
    }

    /** pyzk __create_checksum: 16-bit word sum, folded at USHRT_MAX, then inverted. */
    static int checksum(byte[] p) {
        long sum = 0;
        int i = 0;
        int len = p.length;
        while (len > 1) {
            sum += (p[i] & 0xFF) | ((p[i + 1] & 0xFF) << 8);
            if (sum > USHRT_MAX) {
                sum -= USHRT_MAX;
            }
            i += 2;
            len -= 2;
        }
        if (len > 0) {
            sum += p[p.length - 1] & 0xFF;
        }
        while (sum > USHRT_MAX) {
            sum -= USHRT_MAX;
        }
        long inverted = ~sum;
        while (inverted < 0) {
            inverted += USHRT_MAX;
        }
        return (int) (inverted & 0xFFFF);
    }

    static boolean isTcpMagic(byte[] top) {
        return top.length >= 4 && top[0] == TCP_MAGIC[0] && top[1] == TCP_MAGIC[1]
                && top[2] == TCP_MAGIC[2] && top[3] == TCP_MAGIC[3];
    }

    /** Key sent with CMD_AUTH when the device has a communication password (pyzk make_commkey). */
    static byte[] commKey(long key, int sessionId, int ticks) {
        long k = 0;
        for (int i = 0; i < 32; i++) {
            if ((key & (1L << i)) != 0) {
                k = (k << 1) | 1;
            } else {
                k = k << 1;
            }
        }
        k = (k + sessionId) & 0xFFFFFFFFL;
        byte[] b = ByteBuffer.allocate(4).order(ByteOrder.LITTLE_ENDIAN).putInt((int) k).array();
        b[0] ^= 'Z';
        b[1] ^= 'K';
        b[2] ^= 'S';
        b[3] ^= 'O';
        // swap the two 16-bit halves
        byte[] s = {b[2], b[3], b[0], b[1]};
        byte t = (byte) (ticks & 0xFF);
        return new byte[]{(byte) (s[0] ^ t), (byte) (s[1] ^ t), t, (byte) (s[3] ^ t)};
    }

    /** Device timestamp (seconds packed as in pyzk __decode_time). Null when the value is not a real date. */
    static LocalDateTime decodeTime(long t) {
        long second = t % 60;
        t /= 60;
        long minute = t % 60;
        t /= 60;
        long hour = t % 24;
        t /= 24;
        long day = t % 31 + 1;
        t /= 31;
        long month = t % 12 + 1;
        t /= 12;
        long year = t + 2000;
        try {
            return LocalDateTime.of((int) year, (int) month, (int) day, (int) hour, (int) minute, (int) second);
        } catch (DateTimeException ex) {
            return null;
        }
    }

    static int u8(byte[] d, int off) {
        return d[off] & 0xFF;
    }

    static int u16(byte[] d, int off) {
        return (d[off] & 0xFF) | ((d[off + 1] & 0xFF) << 8);
    }

    static int s16(byte[] d, int off) {
        return (short) u16(d, off);
    }

    static long u32(byte[] d, int off) {
        return ((long) (d[off] & 0xFF)) | ((long) (d[off + 1] & 0xFF) << 8)
                | ((long) (d[off + 2] & 0xFF) << 16) | ((long) (d[off + 3] & 0xFF) << 24);
    }

    static int s32(byte[] d, int off) {
        return (int) u32(d, off);
    }

    /** Text up to the first NUL inside d[off, off+len). */
    static String cString(byte[] d, int off, int len) {
        int end = off;
        int max = Math.min(d.length, off + len);
        while (end < max && d[end] != 0) {
            end++;
        }
        return new String(d, off, end - off, StandardCharsets.UTF_8);
    }

    /** Text to exactly len bytes: UTF-8, cut on a character boundary, NUL-padded. */
    static byte[] fixed(String value, int len) {
        byte[] out = new byte[len];
        if (value == null || value.isEmpty()) {
            return out;
        }
        int used = 0;
        for (int i = 0; i < value.length(); ) {
            int cp = value.codePointAt(i);
            byte[] enc = new String(Character.toChars(cp)).getBytes(StandardCharsets.UTF_8);
            if (used + enc.length > len) {
                break;
            }
            System.arraycopy(enc, 0, out, used, enc.length);
            used += enc.length;
            i += Character.charCount(cp);
        }
        return out;
    }

    static ByteBuffer le(int size) {
        return ByteBuffer.allocate(size).order(ByteOrder.LITTLE_ENDIAN);
    }
}
