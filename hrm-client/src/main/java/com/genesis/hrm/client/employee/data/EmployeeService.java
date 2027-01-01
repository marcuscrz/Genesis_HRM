package com.genesis.hrm.client.employee.data;

import java.util.List;
import java.util.Optional;

/**
 * Everything the employee workspace reads and changes for the signed-in employee.
 *
 * <p>{@link SampleEmployeeService} implements it with hardcoded data until hrm-server provides it.
 */
public interface EmployeeService {

    Employee employee();

    /** The leave year that balances and applications are counted in. */
    int leaveYear();

    List<LeaveBalance> leaveBalances();

    /** The latest leave applications, newest first. */
    List<LeaveApplication> recentLeaveApplications();

    /** An approval or rejection the employee has not dismissed yet. */
    Optional<LeaveApplication> unreadLeaveDecision();

    void dismissLeaveDecision();

    /** Banks that payroll can pay into. */
    List<String> banks();

    /** Saves the details an employee may change themselves, and returns the updated employee. */
    Employee updateProfile(ContactDetails contact, EmergencyContact emergencyContact, BankDetails bank);

    List<FamilyMember> familyMembers();

    /** Adds a family member and returns it with its new id. The id of {@code member} is ignored. */
    FamilyMember addFamilyMember(FamilyMember member);

    void updateFamilyMember(FamilyMember member);

    void removeFamilyMember(String id);
}
