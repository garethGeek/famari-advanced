package com.famari.hr.enums.zkteco;

/**
 * Live state of a ZKTeco device (PHP ZktecoDevice::getRealTimeStatus): ONLINE = the device answered
 * the ZK protocol handshake, PARTIAL = TCP port open but no valid handshake, OFFLINE = not reachable,
 * ERROR = unexpected failure while checking.
 */
public enum DeviceConnectionStatus {
    ONLINE,
    PARTIAL,
    OFFLINE,
    ERROR
}
