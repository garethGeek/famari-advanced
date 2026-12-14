package com.famari.hr.service.zkteco;

/** Counters and capacities read with CMD_GET_FREE_SIZES. */
public record ZkDeviceSizes(int users, int fingers, int records, int cards, int fingersCapacity,
                            int usersCapacity, int recordsCapacity, int fingersAvailable,
                            int usersAvailable, int recordsAvailable, int faces, int facesCapacity) {
}
