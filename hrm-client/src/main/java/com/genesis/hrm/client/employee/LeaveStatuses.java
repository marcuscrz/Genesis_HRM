package com.genesis.hrm.client.employee;

import com.genesis.hrm.client.common.Badge;
import com.genesis.hrm.client.employee.data.LeaveStatus;

/** How leave statuses look. */
final class LeaveStatuses {

    private LeaveStatuses() {
    }

    static Badge.Tone tone(LeaveStatus status) {
        return switch (status) {
            case APPROVED -> Badge.Tone.SUCCESS;
            case PENDING -> Badge.Tone.WARNING;
            case REJECTED -> Badge.Tone.DANGER;
            case CANCELLED -> Badge.Tone.NEUTRAL;
        };
    }
}
