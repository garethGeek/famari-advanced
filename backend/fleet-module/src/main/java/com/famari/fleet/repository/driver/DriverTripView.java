package com.famari.fleet.repository.driver;

/**
 * One row of a driver's trip history (native query on the trips table, which belongs to the trip module).
 * Date-time columns are typed Object because native queries may return java.sql or java.time values;
 * DriverMapper converts them.
 */
public interface DriverTripView {

    Long getId();

    String getOrigin();

    String getDestination();

    String getStatus();

    Object getDepartureTime();

    Object getCreatedAt();
}
