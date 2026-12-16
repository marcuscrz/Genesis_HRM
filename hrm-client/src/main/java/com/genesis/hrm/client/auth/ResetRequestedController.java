package com.genesis.hrm.client.auth;

import com.genesis.hrm.client.shell.Navigator;
import com.genesis.hrm.client.shell.View;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

public class ResetRequestedController {

    private static final DateTimeFormatter TIMESTAMP = DateTimeFormatter.ofPattern("dd/MM/yyyy, HH:mm");

    private final Navigator navigator;
    private String username = "";

    @FXML
    private Label usernameLabel;
    @FXML
    private Label sentLabel;

    public ResetRequestedController(Navigator navigator) {
        this.navigator = navigator;
    }

    @FXML
    private void initialize() {
        sentLabel.setText(LocalDateTime.now().format(TIMESTAMP));
    }

    void setUsername(String username) {
        this.username = username;
        usernameLabel.setText(username.isEmpty() ? "—" : username);
    }

    @FXML
    private void checkStatus() {
        // TODO: ask hrm-server for the real status. Every request counts as approved for now.
        SetNewPasswordController next = navigator.show(View.SET_NEW_PASSWORD);
        next.setUsername(username);
    }

    @FXML
    private void backToSignIn() {
        navigator.show(View.LOGIN);
    }
}
