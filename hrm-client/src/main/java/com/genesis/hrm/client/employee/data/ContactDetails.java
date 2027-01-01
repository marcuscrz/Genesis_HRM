package com.genesis.hrm.client.employee.data;

public record ContactDetails(String phone, String email, String address) {

    public static final ContactDetails EMPTY = new ContactDetails("", "", "");

    public boolean isComplete() {
        return !phone.isBlank() && !email.isBlank() && !address.isBlank();
    }
}
