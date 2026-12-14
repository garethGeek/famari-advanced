package com.famari.workshop.serviceimpl.request;

import com.famari.common.security.AuthenticatedUser;
import com.famari.common.security.LoggedUser;
import com.famari.common.util.StringUtil;
import com.famari.hr.entity.employee.Employee;
import com.famari.hr.repository.employee.EmployeeRepository;
import jakarta.persistence.criteria.Expression;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * Finds the employees the maintenance workflow works with (PHP queried the employees table inline).
 * Department/position matching is case-insensitive, as it was with the MySQL collation.
 */
@Component
@RequiredArgsConstructor
public class WorkshopStaffDirectory {

    private static final Sort BY_NAME = Sort.by("firstName", "lastName");

    private final EmployeeRepository employeeRepository;
    private final LoggedUser loggedUser;

    /** Employee record of the signed-in user (same email), if there is one. */
    public Optional<Employee> currentEmployee() {
        Optional<String> email = loggedUser.getInfo().map(AuthenticatedUser::email).filter(StringUtil::hasText);
        if (email.isEmpty()) {
            return Optional.empty();
        }
        String value = email.get().trim().toLowerCase(Locale.ROOT);
        Specification<Employee> spec = (root, query, cb) -> cb.equal(cb.lower(root.get("email")), value);
        return employeeRepository.findAll(spec).stream().findFirst();
    }

    /** Active employees of the maintenance department, technicians and mechanics (assignment dropdown). */
    public List<Employee> technicians() {
        Specification<Employee> spec = (root, query, cb) -> {
            Expression<String> department = cb.lower(root.get("department"));
            Expression<String> position = cb.lower(root.get("position"));
            return cb.and(
                    cb.isTrue(root.get("isActive")),
                    cb.or(cb.equal(department, "maintenance"),
                            cb.like(position, "%technician%"),
                            cb.like(position, "%mechanic%")));
        };
        return employeeRepository.findAll(spec, BY_NAME);
    }

    /**
     * Active fleet department staff, managers and supervisors with a phone number: they receive completion
     * and parts shortage SMS (PHP completeWork; PHP's query lost the phone filter through OR precedence).
     */
    public List<Employee> supervisorsWithPhone() {
        Specification<Employee> spec = (root, query, cb) -> {
            Expression<String> department = cb.lower(root.get("department"));
            Expression<String> position = cb.lower(root.get("position"));
            return cb.and(
                    cb.isTrue(root.get("isActive")),
                    cb.isNotNull(root.get("phone")),
                    cb.notEqual(cb.trim(root.get("phone")), ""),
                    cb.or(cb.equal(department, "fleet"),
                            cb.like(position, "%manager%"),
                            cb.like(position, "%supervisor%")));
        };
        return employeeRepository.findAll(spec, BY_NAME);
    }
}
