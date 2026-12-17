package com.genesis.hrm.client.auth;

import com.genesis.hrm.client.common.Icon;
import com.genesis.hrm.client.common.RevealablePasswordField;
import com.genesis.hrm.client.shell.Navigator;
import com.genesis.hrm.client.shell.View;
import javafx.css.PseudoClass;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

public class SetNewPasswordController {

    private static final PseudoClass MET = PseudoClass.getPseudoClass("met");

    private final Navigator navigator;

    @FXML
    private TextField usernameField;
    @FXML
    private RevealablePasswordField newPasswordField;
    @FXML
    private RevealablePasswordField confirmPasswordField;
    @FXML
    private Label lengthRule;
    @FXML
    private Label caseRule;
    @FXML
    private Label numberRule;
    @FXML
    private Label symbolRule;
    @FXML
    private Label matchRule;

    public SetNewPasswordController(Navigator navigator) {
        this.navigator = navigator;
    }

    @FXML
    private void initialize() {
        newPasswordField.passwordProperty().addListener(observable -> updateRules());
        confirmPasswordField.passwordProperty().addListener(observable -> updateRules());
        updateRules();
    }

    void setUsername(String username) {
        usernameField.setText(username);
        newPasswordField.requestFocus();
    }

    /** Ticks off the rules while typing. "Not a recent password" never changes: only the server can check it. */
    private void updateRules() {
        String password = newPasswordField.getPassword();
        setMet(lengthRule, password.length() >= 12);
        setMet(caseRule, password.chars().anyMatch(Character::isUpperCase)
                && password.chars().anyMatch(Character::isLowerCase));
        setMet(numberRule, password.chars().anyMatch(Character::isDigit));
        setMet(symbolRule, password.chars().anyMatch(c -> !Character.isLetterOrDigit(c) && !Character.isWhitespace(c)));
        setMet(matchRule, !password.isEmpty() && password.equals(confirmPasswordField.getPassword()));
    }

    private static void setMet(Label rule, boolean met) {
        rule.pseudoClassStateChanged(MET, met);
        rule.setAccessibleText(rule.getText() + (met ? ": met" : ": not met"));
        ((Icon) rule.getGraphic()).setGlyph(met ? Icon.Glyph.CHECK_CIRCLE : Icon.Glyph.CIRCLE);
    }

    @FXML
    private void savePassword() {
        // TODO: save through hrm-server and enforce the rules. Any input is accepted for now.
        LoginController next = navigator.show(View.LOGIN);
        next.showPasswordUpdated(usernameField.getText());
    }
}
