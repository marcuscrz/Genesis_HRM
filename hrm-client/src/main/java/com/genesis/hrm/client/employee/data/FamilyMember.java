package com.genesis.hrm.client.employee.data;

import java.time.LocalDate;

/** @param phone empty when not given; a contact phone is optional */
public record FamilyMember(
        String id,
        String fullName,
        Relationship relationship,
        LocalDate dateOfBirth,
        IdType idType,
        String idNumber,
        String phone) {

    public FamilyMember withId(String newId) {
        return new FamilyMember(newId, fullName, relationship, dateOfBirth, idType, idNumber, phone);
    }
}
