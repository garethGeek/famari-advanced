package com.famari.hr.repository.attendance;

import com.famari.hr.entity.attendance.Attendance;
import com.famari.hr.enums.attendance.AttendanceStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface AttendanceRepository extends JpaRepository<Attendance, Long>, JpaSpecificationExecutor<Attendance> {

    @Override
    @EntityGraph(attributePaths = {"employee"})
    Page<Attendance> findAll(Specification<Attendance> spec, Pageable pageable);

    @Override
    @EntityGraph(attributePaths = {"employee"})
    List<Attendance> findAll(Specification<Attendance> spec, Sort sort);

    @EntityGraph(attributePaths = {"employee", "createdByUser"})
    Optional<Attendance> findWithEmployeeById(Long id);

    boolean existsByEmployeeIdAndAttendanceDate(Long employeeId, LocalDate attendanceDate);

    boolean existsByEmployeeIdAndAttendanceDateAndIdNot(Long employeeId, LocalDate attendanceDate, Long id);

    long countByAttendanceDate(LocalDate attendanceDate);

    long countByAttendanceDateAndStatus(LocalDate attendanceDate, AttendanceStatus status);

    long countByAttendanceDateAndStatusNot(LocalDate attendanceDate, AttendanceStatus status);

    // ---- per ZKTeco device (attendances.device_id holds zkteco_devices.device_id) ----

    long countByDeviceId(String deviceId);

    long countByDeviceIdAndAttendanceDate(String deviceId, LocalDate attendanceDate);

    long countByDeviceIdAndAttendanceDateAndCheckInTimeIsNotNull(String deviceId, LocalDate attendanceDate);

    long countByDeviceIdAndAttendanceDateAndCheckOutTimeIsNotNull(String deviceId, LocalDate attendanceDate);

    @EntityGraph(attributePaths = {"employee"})
    List<Attendance> findTop20ByDeviceIdOrderByAttendanceDateDescCheckInTimeDesc(String deviceId);

    @EntityGraph(attributePaths = {"employee"})
    Page<Attendance> findByDeviceId(String deviceId, Pageable pageable);

    @Modifying
    @Query("delete from Attendance a where a.deviceId = :deviceId")
    int deleteByDeviceId(@Param("deviceId") String deviceId);

    /** Keeps attendance rows linked when a device code (zkteco_devices.device_id) changes. */
    @Modifying
    @Query("update Attendance a set a.deviceId = :newDeviceId where a.deviceId = :oldDeviceId")
    int renameDeviceId(@Param("oldDeviceId") String oldDeviceId, @Param("newDeviceId") String newDeviceId);

    @Modifying
    @Query("delete from Attendance a where a.employee.id = :employeeId")
    int deleteByEmployeeId(@Param("employeeId") Long employeeId);

    // ---- device sync, employee summary and payroll ----

    List<Attendance> findByEmployeeIdInAndAttendanceDateBetween(Collection<Long> employeeIds, LocalDate from, LocalDate to);

    List<Attendance> findByEmployeeIdAndAttendanceDateBetween(Long employeeId, LocalDate from, LocalDate to);

    /** [employeeId, overtime minutes] for the employees in the period. */
    @Query("""
            select a.employee.id, coalesce(sum(a.overtimeHours), 0) from Attendance a
            where a.employee.id in :employeeIds and a.attendanceDate between :from and :to
            group by a.employee.id
            """)
    List<Object[]> sumOvertimeMinutes(@Param("employeeIds") Collection<Long> employeeIds,
                                      @Param("from") LocalDate from, @Param("to") LocalDate to);
}
