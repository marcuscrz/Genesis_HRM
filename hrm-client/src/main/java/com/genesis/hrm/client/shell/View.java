package com.genesis.hrm.client.shell;

/** Every full-window screen of the client, with the FXML that defines it. */
public enum View {

    LOGIN("/fxml/auth/login.fxml"),
    RESET_REQUEST("/fxml/auth/reset-request.fxml"),
    RESET_REQUESTED("/fxml/auth/reset-requested.fxml"),
    SET_NEW_PASSWORD("/fxml/auth/set-new-password.fxml"),
    /** The signed-in window: header, side navigation and the current {@link Page}. */
    WORKSPACE("/fxml/shell/workspace.fxml");

    private final String fxml;

    View(String fxml) {
        this.fxml = fxml;
    }

    String fxml() {
        return fxml;
    }
}
