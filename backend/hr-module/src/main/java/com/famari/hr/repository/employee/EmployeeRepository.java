package com.famari.hr.repository.employee;

import com.famari.hr.entity.employee.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Long>, JpaSpecificationExecutor<Employee> {

    /** Highest employee number with the prefix (EMP-2026-), for the next auto number. */
    Optional<Employee> findTopByEmployeeNumberStartingWithOrderByEmployeeNumberDesc(String prefix);

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);

    boolean existsByEmployeeNumber(String employeeNumber);

    boolean existsByEmployeeNumberAndIdNot(String employeeNumber, Long id);

    long countByIsActive(Boolean isActive);

    /** [department, count] ordered by count desc (PHP departmentStats). */
    @Query("select e.department, count(e) from Employee e group by e.department order by count(e) desc")
    List<Object[]> countGroupedByDepartment();

    @Query("select distinct e.department from Employee e where e.department is not null order by e.department")
    List<String> findDistinctDepartments();

    List<Employee> findByIsActiveTrueOrderByFirstNameAscLastNameAsc();

    List<Employee> findByIsActiveTrueAndDepartmentOrderByFirstNameAscLastNameAsc(String department);

    List<Employee> findByIdIn(Collection<Long> ids);

    /** Active employees with a number and both names (PHP isReadyForBiometricSync). */
    @Query("""
            select e from Employee e
            where e.isActive = true and e.employeeNumber is not null and e.employeeNumber <> ''
              and e.firstName is not null and e.firstName <> '' and e.lastName is not null and e.lastName <> ''
            order by e.firstName, e.lastName
            """)
    List<Employee> findReadyForBiometricSync();

    boolean existsByBiometricIdAndIdNot(Integer biometricId, Long id);

    List<Employee> findByBiometricIdIn(Collection<Integer> biometricIds);

    List<Employee> findByEmployeeNumberIn(Collection<String> employeeNumbers);

    /** Active employees that have biometric credentials (PHP getComprehensiveSyncStatus users_in_system). */
    long countByIsActiveTrueAndBiometricIdIsNotNullAndCardNumberIsNotNull();

    /** Every biometric ID in use (credential generation keeps them unique). */
    @Query("select e.biometricId from Employee e where e.biometricId is not null")
    List<Integer> findAllBiometricIds();

    @Query("select coalesce(max(e.biometricId), 0) from Employee e")
    int findMaxBiometricId();

    @Query("select e.id from Employee e where e.biometricId = :biometricId and e.id <> :employeeId")
    List<Long> findIdsUsingBiometricId(@Param("biometricId") Integer biometricId, @Param("employeeId") Long employeeId);
}
