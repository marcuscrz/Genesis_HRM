package com.genesis.hrm.client.employee.data;

/** @param relationship null until the employee chooses one */
public record EmergencyContact(String name, Relationship relationship, String phone) {

    public static final EmergencyContact EMPTY = new EmergencyContact("", null, "");

    public boolean isComplete() {
        return !name.isBlank() && relationship != null && !phone.isBlank();
    }
}
