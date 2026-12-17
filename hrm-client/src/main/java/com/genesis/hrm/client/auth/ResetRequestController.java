package com.genesis.hrm.client.auth;

import com.genesis.hrm.client.shell.Navigator;
import com.genesis.hrm.client.shell.View;
import javafx.fxml.FXML;
import javafx.scene.control.TextField;

public class ResetRequestController {

    private final Navigator navigator;

    @FXML
    private TextField usernameField;

    public ResetRequestController(Navigator navigator) {
        this.navigator = navigator;
    }

    @FXML
    private void sendRequest() {
        // TODO: submit the request to hrm-server. Nothing is sent or checked for now.
        ResetRequestedController next = navigator.show(View.RESET_REQUESTED);
        next.setUsername(usernameField.getText().strip());
    }

    @FXML
    private void backToSignIn() {
        navigator.show(View.LOGIN);
    }
}
