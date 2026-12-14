package com.famari.hr.service.zkteco;

import java.time.LocalDateTime;
import java.util.List;

/**
 * An open connection to one device. Every method throws
 * {@link com.famari.common.exception.ExternalServiceException} when the device fails or times out.
 */
public interface ZktecoSession extends AutoCloseable {

    /** Locks the keypad/sensor while data is read or written (CMD_DISABLEDEVICE). */
    void disableDevice();

    /** Unlocks the device again (CMD_ENABLEDEVICE). */
    void enableDevice();

    String getFirmwareVersion();

    String getSerialNumber();

    String getPlatform();

    String getDeviceName();

    String getMacAddress();

    LocalDateTime getDeviceTime();

    /** Counters and capacities (CMD_GET_FREE_SIZES). */
    ZkDeviceSizes readSizes();

    /** All user records (CMD_USERTEMP_RRQ / FCT_USER). */
    List<ZkUser> getUsers();

    /** Creates or overwrites the user at user.uid (CMD_USER_WRQ). Call {@link #refreshData()} after a batch. */
    void setUser(ZkUser user);

    /** Applies written data on the device (CMD_REFRESHDATA). */
    void refreshData();

    /** All attendance punches stored on the device (CMD_ATTLOG_RRQ). */
    List<ZkAttendanceLog> getAttendance();

    /** Deletes every attendance punch stored on the device (CMD_CLEAR_ATTLOG). */
    void clearAttendance();

    /** Sends CMD_EXIT and closes the socket. Never throws. */
    @Override
    void close();
}
