package com.genesis.hrm.client.employee;

import com.genesis.hrm.client.common.FieldErrors;
import com.genesis.hrm.client.employee.data.BankDetails;
import com.genesis.hrm.client.employee.data.ContactDetails;
import com.genesis.hrm.client.employee.data.EmergencyContact;
import com.genesis.hrm.client.employee.data.Employee;
import com.genesis.hrm.client.employee.data.EmployeeService;
import com.genesis.hrm.client.employee.data.Relationship;
import com.genesis.hrm.client.shell.Page;
import com.genesis.hrm.client.shell.WorkspaceController;
import java.util.Objects;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

public class ProfileEditController {

    /** Order of the relationship list for an emergency contact. */
    private static final Relationship[] EMERGENCY_RELATIONSHIPS = {
            Relationship.SPOUSE, Relationship.FATHER, Relationship.MOTHER, Relationship.SIBLING, Relationship.CHILD,
            Relationship.OTHER};

    private final WorkspaceController workspace;
    private final EmployeeService employees;
    private final FieldErrors errors = new FieldErrors();

    @FXML
    private TextField firstName;
    @FXML
    private TextField lastName;
    @FXML
    private TextField idType;
    @FXML
    private Label idNumberLabel;
    @FXML
    private TextField idNumber;
    @FXML
    private TextField phone;
    @FXML
    private TextField email;
    @FXML
    private TextField address;
    @FXML
    private TextField emergencyName;
    @FXML
    private ComboBox<Relationship> emergencyRelationship;
    @FXML
    private TextField emergencyPhone;
    @FXML
    private ComboBox<String> bank;
    @FXML
    private TextField accountHolder;
    @FXML
    private TextField accountNumber;

    public ProfileEditController(WorkspaceController workspace, EmployeeService employees) {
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
        idNumber.setAccessibleText(employee.idType().numberLabel());

        phone.setText(employee.contact().phone());
        email.setText(employee.contact().email());
        address.setText(employee.contact().address());

        emergencyName.setText(employee.emergencyContact().name());
        emergencyRelationship.getItems().setAll(EMERGENCY_RELATIONSHIPS);
        emergencyRelationship.setValue(employee.emergencyContact().relationship());
        emergencyPhone.setText(employee.emergencyContact().phone());

        bank.getItems().setAll(employees.banks());
        bank.setValue(employee.bank().bank().isEmpty() ? null : employee.bank().bank());
        accountHolder.setText(employee.bank().accountHolder());
        accountNumber.setText(employee.bank().accountNumber());
    }

    @FXML
    private void save() {
        errors.clear();
        if (!ProfileRules.isPhone(phone.getText())) {
            errors.add(phone, "Enter a phone number, e.g. 012-345 6789.");
        }
        if (!ProfileRules.isEmail(email.getText())) {
            errors.add(email, "Enter an email address, e.g. name@genesistech.my.");
        }
        if (!ProfileRules.isPhone(emergencyPhone.getText())) {
            errors.add(emergencyPhone, "Enter a phone number, e.g. 012-345 6789.");
        }
        if (!ProfileRules.isAccountNumber(accountNumber.getText())) {
            errors.add(accountNumber, "Enter 8 to 17 digits.");
        }
        if (!errors.isEmpty()) {
            errors.focusFirst();
            return;
        }

        Employee before = employees.employee();
        Employee after = employees.updateProfile(
                new ContactDetails(phone.getText().strip(), email.getText().strip(), address.getText().strip()),
                new EmergencyContact(emergencyName.getText().strip(), emergencyRelationship.getValue(),
                        emergencyPhone.getText().strip()),
                new BankDetails(Objects.toString(bank.getValue(), ""), accountHolder.getText().strip(),
                        accountNumber.getText().replaceAll("\\s", ""), before.bank().payrollSync()));
        ProfileController profile = workspace.show(Page.PROFILE);
        profile.showSaved(!after.bank().sameAccount(before.bank()));
    }

    @FXML
    private void cancel() {
        workspace.show(Page.PROFILE);
    }
}
