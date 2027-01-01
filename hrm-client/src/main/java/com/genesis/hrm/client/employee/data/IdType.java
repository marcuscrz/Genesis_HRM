package com.genesis.hrm.client.employee.data;

public enum IdType {
    IC("IC (MyKad)", "IC number"),
    PASSPORT("Passport", "Passport number");

    private final String label;
    private final String numberLabel;

    IdType(String label, String numberLabel) {
        this.label = label;
        this.numberLabel = numberLabel;
    }

    /** What the number is called, e.g. "IC number". */
    public String numberLabel() {
        return numberLabel;
    }

    @Override
    public String toString() {
        return label;
    }
}
