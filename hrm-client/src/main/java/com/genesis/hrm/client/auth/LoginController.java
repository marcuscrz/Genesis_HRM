package com.genesis.hrm.client.auth;

import com.genesis.hrm.client.common.RevealablePasswordField;
import com.genesis.hrm.client.employee.data.EmployeeService;
import com.genesis.hrm.client.employee.data.SampleEmployeeService;
import com.genesis.hrm.client.shell.Navigator;
import com.genesis.hrm.client.shell.View;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.TextField;

public class LoginController {

    private final Navigator navigator;

    @FXML
    private Node passwordUpdatedBanner;
    @FXML
    private TextField usernameField;
    @FXML
    private RevealablePasswordField passwordField;

    public LoginController(Navigator navigator) {
        this.navigator = navigator;
    }

    /** Shows the screen as it appears right after a password reset.  */
    void showPasswordUpdated(String username) {
        passwordUpdatedBanner.setVisible(true);
        passwordUpdatedBanner.setManaged(true);
        usernameField.setText(username);
        (username.isEmpty() ? usernameField : passwordField).requestFocus();
    }

    @FXML
    private void signIn() {
        // TODO: authenticate against hrm-server. Any input is accepted, and picks a sample employee.
        navigator.register(EmployeeService.class, SampleEmployeeService.forUsername(usernameField.getText()));
        navigator.show(View.WORKSPACE);
    }

    @FXML
    private void resetPassword() {
        navigator.show(View.RESET_REQUEST);
    }
}
