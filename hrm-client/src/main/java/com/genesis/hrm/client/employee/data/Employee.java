package com.genesis.hrm.client.employee.data;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * An employee's record. Names, ID and join date are set by HR; the contact, emergency contact and bank
 * details are filled in by the employee. Missing text values are empty strings, never null.
 *
 * @param preferredName what the employee is called in greetings, e.g. "Hafiz" for Muhammad Hafiz
 */
public record Employee(
        String employeeId,
        String firstName,
        String lastName,
        String preferredName,
        IdType idType,
        String idNumber,
        LocalDate joined,
        String role,
        ContactDetails contact,
        EmergencyContact emergencyContact,
        BankDetails bank) {

    /** Words in Malay and Indian names that are not used for initials. */
    private static final Set<String> NAME_PARTICLES = Set.of("bin", "binti", "a/l", "a/p", "bt", "bte");

    public String fullName() {
        return firstName + " " + lastName;
    }

    /** Up to two initials for the avatar, e.g. "AR" for Aisyah binti Rahman. */
    public String initials() {
        return Arrays.stream(fullName().split("\\s+"))
                .filter(word -> !word.isEmpty() && !NAME_PARTICLES.contains(word.toLowerCase()))
                .limit(2)
                .map(word -> word.substring(0, 1).toUpperCase())
                .collect(Collectors.joining());
    }

    /** Whether the employee has filled in everything payroll and HR need from them. */
    public boolean isProfileComplete() {
        return contact.isComplete() && emergencyContact.isComplete() && bank.isComplete();
    }

    public Employee withProfile(ContactDetails contact, EmergencyContact emergencyContact, BankDetails bank) {
        return new Employee(employeeId, firstName, lastName, preferredName, idType, idNumber, joined, role,
                contact, emergencyContact, bank);
    }
}
