package com.genesis.hrm.client.employee.data;

/** @param entitledDays null when the leave type has no cap, like unpaid leave */
public record LeaveBalance(String leaveType, Integer entitledDays, int usedDays) {

    public boolean hasCap() {
        return entitledDays != null;
    }

    public int remainingDays() {
        return hasCap() ? Math.max(0, entitledDays - usedDays) : 0;
    }

    /** Share of the entitlement used, from 0 to 1. */
    public double usedShare() {
        return hasCap() && entitledDays > 0 ? Math.min(1, (double) usedDays / entitledDays) : 0;
    }
}
