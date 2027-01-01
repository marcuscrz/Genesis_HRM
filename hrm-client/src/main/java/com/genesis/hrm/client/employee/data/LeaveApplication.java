package com.genesis.hrm.client.employee.data;

import java.time.LocalDate;

/** @param decidedBy who approved or rejected it; empty while pending */
public record LeaveApplication(
        String reference,
        String leaveType,
        LocalDate start,
        LocalDate end,
        int days,
        LocalDate submitted,
        LeaveStatus status,
        String decidedBy) {
}
