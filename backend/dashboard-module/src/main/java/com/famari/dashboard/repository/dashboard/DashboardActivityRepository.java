package com.famari.dashboard.repository.dashboard;

import com.famari.customer.entity.customer.Customer;
import com.famari.fleet.entity.vehicle.Vehicle;
import com.famari.hr.entity.employee.Employee;
import com.famari.trip.entity.trip.Trip;
import com.famari.trip.enums.trip.TripStatus;
import com.famari.workshop.entity.maintenance.MaintenanceRecord;
import com.famari.workshop.entity.request.MaintenanceRequest;
import com.famari.workshop.entity.schedule.MaintenanceSchedule;
import com.famari.workshop.enums.schedule.MaintenanceScheduleStatus;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Short lists for the dashboard tables and feed. Related rows needed by the DTOs are fetched in the same query.
 */
@Repository
public class DashboardActivityRepository extends AggregateQuerySupport {

    // ---- Fleet activity ------------------------------------------------------------------------------------------

    /** First vehicles by id (PHP: Vehicle::expiryLimit(10)). */
    public List<Vehicle> findFirstVehicles(int limit) {
        return list("select v from Vehicle v order by v.id", Vehicle.class, Map.of(), limit);
    }

    /** Number of trips with one of the statuses per vehicle id. Vehicles without such trips are absent. */
    public Map<Long, Long> countTripsByVehicle(Collection<Long> vehicleIds, Collection<TripStatus> statuses) {
        Map<Long, Long> counts = new HashMap<>();
        if (vehicleIds.isEmpty()) {
            return counts;
        }
        for (Object[] r : rows("""
                select t.vehicle.id, count(t) from Trip t
                where t.vehicle.id in :ids and t.status in :statuses
                group by t.vehicle.id
                """, Map.of("ids", vehicleIds, "statuses", statuses))) {
            counts.put(toLong(r[0]), toLong(r[1]));
        }
        return counts;
    }

    /** Latest trip (by creation time, then id) of each vehicle, with its driver. */
    public Map<Long, Trip> findLatestTripByVehicle(Collection<Long> vehicleIds) {
        Map<Long, Trip> latest = new LinkedHashMap<>();
        if (vehicleIds.isEmpty()) {
            return latest;
        }
        List<Trip> trips = list("""
                select t from Trip t
                left join fetch t.driver
                where t.vehicle.id in :ids
                  and t.createdAt = (select max(t2.createdAt) from Trip t2 where t2.vehicle.id = t.vehicle.id)
                order by t.id desc
                """, Trip.class, Map.of("ids", vehicleIds), 0);
        for (Trip trip : trips) {
            latest.putIfAbsent(trip.getVehicle().getId(), trip);
        }
        return latest;
    }

    // ---- Recent activities ---------------------------------------------------------------------------------------

    public List<Trip> findTripsCreatedSince(LocalDateTime since, int limit) {
        return list("""
                select t from Trip t
                left join fetch t.vehicle
                where t.createdAt >= :since
                order by t.createdAt desc, t.id desc
                """, Trip.class, Map.of("since", since), limit);
    }

    public List<Employee> findEmployeesCreatedSince(LocalDateTime since, int limit) {
        return list("""
                select e from Employee e
                where e.createdAt >= :since
                order by e.createdAt desc, e.id desc
                """, Employee.class, Map.of("since", since), limit);
    }

    public List<Vehicle> findVehiclesCreatedSince(LocalDateTime since, int limit) {
        return list("""
                select v from Vehicle v
                where v.createdAt >= :since
                order by v.createdAt desc, v.id desc
                """, Vehicle.class, Map.of("since", since), limit);
    }

    public List<Customer> findCustomersCreatedSince(LocalDateTime since, int limit) {
        return list("""
                select c from Customer c
                where c.createdAt >= :since
                order by c.createdAt desc, c.id desc
                """, Customer.class, Map.of("since", since), limit);
    }

    public List<MaintenanceRequest> findMaintenanceRequestsCreatedSince(LocalDateTime since, int limit) {
        return list("""
                select r from MaintenanceRequest r
                left join fetch r.vehicle
                where r.createdAt >= :since
                order by r.createdAt desc, r.id desc
                """, MaintenanceRequest.class, Map.of("since", since), limit);
    }

    // ---- Upcoming maintenance ------------------------------------------------------------------------------------

    /** Schedules due between the two times (inclusive) that are not in the excluded status, soonest first. */
    public List<MaintenanceSchedule> findSchedulesDueBetween(LocalDateTime from, LocalDateTime to,
                                                             MaintenanceScheduleStatus excluded, int limit) {
        return list("""
                select s from MaintenanceSchedule s
                left join fetch s.vehicle
                where s.scheduledDate >= :periodStart and s.scheduledDate <= :periodEnd
                  and s.status <> :excluded
                order by s.scheduledDate asc, s.id asc
                """, MaintenanceSchedule.class, Map.of("periodStart", from, "periodEnd", to, "excluded", excluded), limit);
    }

    /** Maintenance records whose next service date is between the two dates (inclusive), soonest first. */
    public List<MaintenanceRecord> findRecordsWithNextServiceBetween(LocalDate from, LocalDate to, int limit) {
        return list("""
                select r from MaintenanceRecord r
                left join fetch r.vehicle
                where r.nextServiceDate between :periodStart and :periodEnd
                order by r.nextServiceDate asc, r.id asc
                """, MaintenanceRecord.class, Map.of("periodStart", from, "periodEnd", to), limit);
    }
}
