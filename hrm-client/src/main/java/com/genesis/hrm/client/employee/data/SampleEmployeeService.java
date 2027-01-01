package com.genesis.hrm.client.employee.data;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Hardcoded sample data from the HTML prototype, kept in memory: changes last until the app closes.
 *
 * <p>TODO: replace with an implementation that calls hrm-server.
 */
public final class SampleEmployeeService implements EmployeeService {

    /** Signing in with this username shows a newly registered employee, with an incomplete profile. */
    public static final String NEW_EMPLOYEE_USERNAME = "emp0015";

    private static final int LEAVE_YEAR = 2026;
    private static final List<String> BANKS = List.of("Maybank", "CIMB Bank", "Public Bank", "RHB Bank", "Bank Islam");

    private Employee employee;
    private final List<LeaveBalance> leaveBalances;
    private final List<LeaveApplication> leaveApplications;
    private final List<FamilyMember> familyMembers;
    private LeaveApplication unreadLeaveDecision;
    private int nextFamilyMemberId;

    private SampleEmployeeService(Employee employee, List<LeaveBalance> leaveBalances,
            List<LeaveApplication> leaveApplications, List<FamilyMember> familyMembers,
            LeaveApplication unreadLeaveDecision) {
        this.employee = employee;
        this.leaveBalances = List.copyOf(leaveBalances);
        this.leaveApplications = List.copyOf(leaveApplications);
        this.familyMembers = new ArrayList<>(familyMembers);
        this.unreadLeaveDecision = unreadLeaveDecision;
        this.nextFamilyMemberId = familyMembers.size() + 1;
    }

    /** The sample employee for a username: the new employee for {@value #NEW_EMPLOYEE_USERNAME}, otherwise Aisyah. */
    public static SampleEmployeeService forUsername(String username) {
        return NEW_EMPLOYEE_USERNAME.equalsIgnoreCase(username.strip()) ? newEmployee() : aisyah();
    }

    private static SampleEmployeeService aisyah() {
        Employee employee = new Employee("EMP0012", "Aisyah", "binti Rahman", "Aisyah", IdType.IC, "950312-14-5678",
                LocalDate.of(2025, 11, 3), "Employee",
                new ContactDetails("012-384 5521", "aisyah.r@genesistech.my",
                        "No. 18, Jalan SS 2/24, 47300 Petaling Jaya, Selangor"),
                new EmergencyContact("Rahman bin Yusof", Relationship.FATHER, "013-772 4410"),
                new BankDetails("Maybank", "Aisyah binti Rahman", "514112394417", PayrollSync.SYNCED));
        List<LeaveApplication> applications = List.of(
                new LeaveApplication("LV-2026-0148", "Annual", date(22, 12), date(24, 12), 3, date(14, 12),
                        LeaveStatus.APPROVED, "Priya a/p Ramasamy"),
                new LeaveApplication("LV-2026-0131", "Medical", date(3, 11), date(4, 11), 2, date(5, 11),
                        LeaveStatus.APPROVED, "Priya a/p Ramasamy"),
                new LeaveApplication("LV-2026-0117", "Annual", date(13, 10), date(16, 10), 4, date(22, 9),
                        LeaveStatus.APPROVED, "Priya a/p Ramasamy"),
                new LeaveApplication("LV-2026-0098", "Emergency", date(18, 8), date(18, 8), 1, date(18, 8),
                        LeaveStatus.APPROVED, "Priya a/p Ramasamy"),
                new LeaveApplication("LV-2026-0084", "Annual", date(28, 7), date(29, 7), 2, date(10, 7),
                        LeaveStatus.REJECTED, "Priya a/p Ramasamy"));
        return new SampleEmployeeService(employee,
                List.of(new LeaveBalance("Annual leave", 14, 9), new LeaveBalance("Medical leave", 14, 3),
                        new LeaveBalance("Emergency leave", 3, 1), new LeaveBalance("Unpaid leave", null, 0)),
                applications,
                List.of(
                        new FamilyMember("1", "Hakim bin Zulkifli", Relationship.SPOUSE, LocalDate.of(1993, 3, 6),
                                IdType.IC, "930306-10-5219", "012-660 7314"),
                        new FamilyMember("2", "Nur Hana binti Hakim", Relationship.CHILD, LocalDate.of(2022, 4, 15),
                                IdType.IC, "220415-14-0628", ""),
                        new FamilyMember("3", "Rahman bin Yusof", Relationship.FATHER, LocalDate.of(1968, 2, 14),
                                IdType.IC, "680214-14-5531", "013-772 4410"),
                        new FamilyMember("4", "Noraini binti Ismail", Relationship.MOTHER, LocalDate.of(1970, 9, 21),
                                IdType.IC, "700921-10-6648", "019-228 1093")),
                applications.get(0));
    }

    private static SampleEmployeeService newEmployee() {
        // The IC number and join date are made up: the prototype does not show them.
        Employee employee = new Employee("EMP0015", "Muhammad Hafiz", "bin Azmi", "Hafiz", IdType.IC,
                "980722-10-5583", LocalDate.of(2026, 12, 14), "Employee",
                ContactDetails.EMPTY, EmergencyContact.EMPTY, BankDetails.EMPTY);
        return new SampleEmployeeService(employee,
                List.of(new LeaveBalance("Annual leave", 14, 0), new LeaveBalance("Medical leave", 14, 0),
                        new LeaveBalance("Emergency leave", 3, 0), new LeaveBalance("Unpaid leave", null, 0)),
                List.of(), List.of(), null);
    }

    private static LocalDate date(int day, int month) {
        return LocalDate.of(LEAVE_YEAR, month, day);
    }

    @Override
    public Employee employee() {
        return employee;
    }

    @Override
    public int leaveYear() {
        return LEAVE_YEAR;
    }

    @Override
    public List<LeaveBalance> leaveBalances() {
        return leaveBalances;
    }

    @Override
    public List<LeaveApplication> recentLeaveApplications() {
        return leaveApplications;
    }

    @Override
    public Optional<LeaveApplication> unreadLeaveDecision() {
        return Optional.ofNullable(unreadLeaveDecision);
    }

    @Override
    public void dismissLeaveDecision() {
        unreadLeaveDecision = null;
    }

    @Override
    public List<String> banks() {
        return BANKS;
    }

    @Override
    public Employee updateProfile(ContactDetails contact, EmergencyContact emergencyContact, BankDetails bank) {
        // Changed bank details wait for the next payroll sync.
        BankDetails saved = bank.sameAccount(employee.bank())
                ? new BankDetails(bank.bank(), bank.accountHolder(), bank.accountNumber(), employee.bank().payrollSync())
                : new BankDetails(bank.bank(), bank.accountHolder(), bank.accountNumber(), PayrollSync.PENDING);
        employee = employee.withProfile(contact, emergencyContact, saved);
        return employee;
    }

    @Override
    public List<FamilyMember> familyMembers() {
        return List.copyOf(familyMembers);
    }

    @Override
    public FamilyMember addFamilyMember(FamilyMember member) {
        FamilyMember added = member.withId(String.valueOf(nextFamilyMemberId++));
        familyMembers.add(added);
        return added;
    }

    @Override
    public void updateFamilyMember(FamilyMember member) {
        familyMembers.replaceAll(existing -> existing.id().equals(member.id()) ? member : existing);
    }

    @Override
    public void removeFamilyMember(String id) {
        familyMembers.removeIf(member -> member.id().equals(id));
    }
}
