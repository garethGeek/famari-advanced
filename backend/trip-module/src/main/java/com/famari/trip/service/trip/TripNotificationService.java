package com.famari.trip.service.trip;

import com.famari.trip.entity.trip.Trip;
import com.famari.trip.enums.trip.TripStatus;

/**
 * Trip SMS to the driver and the customer (the SMS part of PHP TripController::store / ::update).
 * Never throws: SMS failures are logged and reported in the returned text.
 */
public interface TripNotificationService {

    /**
     * Sends the trip assignment SMS. Returns the PHP-style suffix for the success message,
     * e.g. " SMS sent to driver. SMS failed for: customer" (empty when nobody has a phone).
     */
    String notifyAssignment(Trip trip);

    /**
     * Sends the status SMS after a status change: IN_PROGRESS and CANCELLED send an update SMS,
     * COMPLETED sends the completion SMS, SCHEDULED sends nothing.
     */
    void notifyStatusChange(Trip trip, TripStatus oldStatus);
}
