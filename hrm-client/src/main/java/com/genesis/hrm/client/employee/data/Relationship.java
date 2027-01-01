package com.genesis.hrm.client.employee.data;

public enum Relationship {
    SPOUSE("Spouse"),
    CHILD("Child"),
    FATHER("Father"),
    MOTHER("Mother"),
    SIBLING("Sibling"),
    OTHER("Other");

    private final String label;

    Relationship(String label) {
        this.label = label;
    }

    @Override
    public String toString() {
        return label;
    }
}
