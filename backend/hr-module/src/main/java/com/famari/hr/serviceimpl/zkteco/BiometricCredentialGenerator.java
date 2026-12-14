package com.famari.hr.serviceimpl.zkteco;

import com.famari.common.exception.InvalidStateException;
import com.famari.hr.entity.employee.Employee;
import org.springframework.stereotype.Component;

import java.security.SecureRandom;
import java.util.Set;

/**
 * Fills missing device credentials of an employee (PHP ZktecoController::generateBiometricCredentials
 * and ZktecoService::syncUserToDevice). Existing values are never changed.
 */
@Component
public class BiometricCredentialGenerator {

    private static final int BIOMETRIC_ID_STEP = 1000;
    private static final int CARD_NUMBER_LENGTH = 10;

    private final SecureRandom random = new SecureRandom();

    /**
     * @param usedBiometricIds biometric IDs already taken by other employees; the new ID is added to it
     * @return true when something was generated
     */
    public boolean fillMissing(Employee employee, Set<Integer> usedBiometricIds) {
        boolean changed = false;
        if (employee.getBiometricId() == null) {
            employee.setBiometricId(nextBiometricId(employee, usedBiometricIds));
            changed = true;
        }
        if (employee.getBiometricId() != null) {
            usedBiometricIds.add(employee.getBiometricId());
        }
        if (employee.getCardNumber() == null || employee.getCardNumber().isBlank()) {
            employee.setCardNumber(cardNumber(employee));
            changed = true;
        }
        if (employee.getDevicePassword() == null || employee.getDevicePassword().isBlank()) {
            employee.setDevicePassword(String.valueOf(1000 + random.nextInt(9000)));
            changed = true;
        }
        return changed;
    }

    /** Employee id, plus 1000 while another employee already uses it (PHP generateBiometricId). */
    private static int nextBiometricId(Employee employee, Set<Integer> used) {
        long candidate = employee.getId();
        while (used.contains((int) candidate)) {
            candidate += BIOMETRIC_ID_STEP;
        }
        if (candidate > Integer.MAX_VALUE) {
            throw new InvalidStateException("No free biometric ID for employee " + employee.getId());
        }
        return (int) candidate;
    }

    /**
     * Digits of the employee number, left-padded with zeros to 10 (PHP generateCardNumber).
     * Falls back to the biometric ID when the employee number has no digits (PHP produced "0000000000").
     */
    static String cardNumber(Employee employee) {
        String digits = employee.getEmployeeNumber() == null ? "" : employee.getEmployeeNumber().replaceAll("[^0-9]", "");
        if (digits.isEmpty()) {
            digits = String.valueOf(employee.getBiometricId());
        }
        return padCard(digits);
    }

    static String padCard(String digits) {
        if (digits.length() >= CARD_NUMBER_LENGTH) {
            return digits;
        }
        return "0".repeat(CARD_NUMBER_LENGTH - digits.length()) + digits;
    }
}
