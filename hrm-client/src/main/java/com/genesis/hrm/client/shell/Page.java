package com.genesis.hrm.client.shell;

/** A page shown inside the workspace, with the FXML that defines it and the side navigation entry it belongs to. */
public enum Page {

    HOME("/fxml/employee/home.fxml", NavEntry.HOME),
    PROFILE("/fxml/employee/profile.fxml", NavEntry.PROFILE),
    PROFILE_EDIT("/fxml/employee/profile-edit.fxml", NavEntry.PROFILE),
    FAMILY("/fxml/employee/family.fxml", NavEntry.FAMILY);

    /** Entries of the side navigation that lead to a page. */
    enum NavEntry {
        HOME, PROFILE, FAMILY
    }

    private final String fxml;
    private final NavEntry navEntry;

    Page(String fxml, NavEntry navEntry) {
        this.fxml = fxml;
        this.navEntry = navEntry;
    }

    String fxml() {
        return fxml;
    }

    NavEntry navEntry() {
        return navEntry;
    }
}
