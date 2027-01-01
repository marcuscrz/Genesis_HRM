package com.genesis.hrm.client.employee.data;

/** Whether payroll has received the employee's latest bank details. */
public enum PayrollSync {
    SYNCED("Synced"),
    PENDING("Pending");

    private final String label;

    PayrollSync(String label) {
        this.label = label;
    }

    @Override
    public String toString() {
        return label;
    }
}
