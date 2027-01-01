package com.genesis.hrm.client.employee;

import com.genesis.hrm.client.common.Badge;
import com.genesis.hrm.client.common.Formats;
import com.genesis.hrm.client.employee.data.BankDetails;
import com.genesis.hrm.client.employee.data.Employee;
import com.genesis.hrm.client.employee.data.EmployeeService;
import com.genesis.hrm.client.employee.data.PayrollSync;
import com.genesis.hrm.client.shell.Page;
import com.genesis.hrm.client.shell.WorkspaceController;
import java.util.Objects;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Label;

public class ProfileController {

    private final WorkspaceController workspace;
    private final EmployeeService employees;

    @FXML
    private Node savedBanner;
    @FXML
    private Label savedText;
    @FXML
    private Label firstName;
    @FXML
    private Label lastName;
    @FXML
    private Label idType;
    @FXML
    private Label idNumberLabel;
    @FXML
    private Label idNumber;
    @FXML
    private Label phone;
    @FXML
    private Label email;
    @FXML
    private Label address;
    @FXML
    private Label emergencyName;
    @FXML
    private Label emergencyRelationship;
    @FXML
    private Label emergencyPhone;
    @FXML
    private Label bank;
    @FXML
    private Label accountHolder;
    @FXML
    private Label accountNumber;
    @FXML
    private Badge payrollSync;

    public ProfileController(WorkspaceController workspace, EmployeeService employees) {
        this.workspace = workspace;
        this.employees = employees;
    }

    @FXML
    private void initialize() {
        Employee employee = employees.employee();
        firstName.setText(employee.firstName());
        lastName.setText(employee.lastName());
        idType.setText(employee.idType().toString());
        idNumberLabel.setText(employee.idType().numberLabel().toUpperCase());
        idNumber.setText(employee.idNumber());

        setValue(phone, employee.contact().phone());
        setValue(email, employee.contact().email());
        setValue(address, employee.contact().address());

        setValue(emergencyName, employee.emergencyContact().name());
        setValue(emergencyRelationship, Objects.toString(employee.emergencyContact().relationship(), ""));
        setValue(emergencyPhone, employee.emergencyContact().phone());

        BankDetails bankDetails = employee.bank();
        setValue(bank, bankDetails.bank());
        setValue(accountHolder, bankDetails.accountHolder());
        setValue(accountNumber, bankDetails.maskedAccountNumber());
        payrollSync.setText(bankDetails.payrollSync().toString());
        payrollSync.setTone(bankDetails.payrollSync() == PayrollSync.SYNCED ? Badge.Tone.SUCCESS : Badge.Tone.WARNING);
    }

    /** Shows a value, or a muted dash when the employee has not filled it in. */
    private static void setValue(Label label, String value) {
        label.setText(Formats.orMissing(value));
        label.getStyleClass().remove("detail-missing");
        if (value.isBlank()) {
            label.getStyleClass().add("detail-missing");
        }
    }

    /** Shows the screen as it appears right after saving changes. */
    void showSaved(boolean bankChanged) {
        savedText.setText(bankChanged
                ? "Your changes are saved. Your new bank details go to payroll at the next sync."
                : "Your changes are saved.");
        savedBanner.setVisible(true);
        savedBanner.setManaged(true);
    }

    @FXML
    private void dismissSaved() {
        savedBanner.setVisible(false);
        savedBanner.setManaged(false);
    }

    @FXML
    private void editProfile() {
        workspace.show(Page.PROFILE_EDIT);
    }
}
