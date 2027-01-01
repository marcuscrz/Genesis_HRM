package com.genesis.hrm.client.employee;

import com.genesis.hrm.client.common.FieldErrors;
import com.genesis.hrm.client.common.Formats;
import com.genesis.hrm.client.employee.data.FamilyMember;
import com.genesis.hrm.client.employee.data.IdType;
import com.genesis.hrm.client.employee.data.Relationship;
import com.genesis.hrm.client.shell.WorkspaceController;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.function.Consumer;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.util.StringConverter;

/** The dialog that adds a family member, or edits one. */
public class FamilyMemberDialogController {

    private final WorkspaceController workspace;
    private final FieldErrors errors = new FieldErrors();
    private FamilyMember editing;
    private Consumer<FamilyMember> onSave;

    @FXML
    private Label title;
    @FXML
    private TextField fullName;
    @FXML
    private ComboBox<Relationship> relationship;
    @FXML
    private DatePicker dateOfBirth;
    @FXML
    private ToggleGroup idTypeGroup;
    @FXML
    private RadioButton icOption;
    @FXML
    private RadioButton passportOption;
    @FXML
    private Label idNumberLabel;
    @FXML
    private TextField idNumber;
    @FXML
    private Label idNumberHint;
    @FXML
    private TextField phone;
    @FXML
    private Button saveButton;

    public FamilyMemberDialogController(WorkspaceController workspace) {
        this.workspace = workspace;
    }

    @FXML
    private void initialize() {
        relationship.getItems().setAll(Relationship.values());
        dateOfBirth.setConverter(new StringConverter<>() {
            @Override
            public String toString(LocalDate date) {
                return date == null ? "" : Formats.date(date);
            }

            @Override
            public LocalDate fromString(String text) {
                return parseDate(text);
            }
        });
        idTypeGroup.selectedToggleProperty().addListener((observable, oldToggle, newToggle) -> showIdType());
        showIdType();
    }

    /**
     * Fills the dialog before it opens.
     *
     * @param member the family member to edit, or null to add one
     * @param onSave receives the entered details once they are valid; the dialog is closed by then
     */
    void open(FamilyMember member, Consumer<FamilyMember> onSave) {
        this.editing = member;
        this.onSave = onSave;
        title.setText(member == null ? "Add family member" : "Edit family member");
        saveButton.setText(member == null ? "Add family member" : "Save changes");
        if (member != null) {
            fullName.setText(member.fullName());
            relationship.setValue(member.relationship());
            dateOfBirth.setValue(member.dateOfBirth());
            (member.idType() == IdType.IC ? icOption : passportOption).setSelected(true);
            idNumber.setText(member.idNumber());
            phone.setText(member.phone());
        }
    }

    void focus() {
        fullName.requestFocus();
    }

    private IdType selectedIdType() {
        return passportOption.isSelected() ? IdType.PASSPORT : IdType.IC;
    }

    private void showIdType() {
        IdType type = selectedIdType();
        idNumberLabel.setText(type.numberLabel().toUpperCase());
        idNumber.setAccessibleText(type.numberLabel());
        idNumberHint.setText(type == IdType.IC ? "Format 000000-00-0000" : "As printed in the passport");
        idNumber.setPromptText(type == IdType.IC ? "e.g. 010505-14-0217" : "e.g. A12345678");
    }

    /** Reads a date typed as dd/mm/yyyy; null if it is not one. */
    private static LocalDate parseDate(String text) {
        if (text == null || text.isBlank()) {
            return null;
        }
        try {
            return LocalDate.parse(text.strip(), Formats.DATE);
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    @FXML
    private void save() {
        errors.clear();
        IdType idType = selectedIdType();
        String dateText = dateOfBirth.getEditor().getText();
        LocalDate birthDate = parseDate(dateText);

        if (fullName.getText().isBlank()) {
            errors.add(fullName, "Enter their full name.");
        }
        if (relationship.getValue() == null) {
            errors.add(relationship, "Choose how they are related to you.");
        }
        if (dateText.isBlank()) {
            errors.add(dateOfBirth, "Enter their date of birth.");
        } else if (birthDate == null) {
            errors.add(dateOfBirth, "Enter a date as dd/mm/yyyy.");
        } else if (birthDate.isAfter(LocalDate.now())) {
            errors.add(dateOfBirth, "The date of birth can’t be in the future.");
        }
        if (idNumber.getText().isBlank()) {
            errors.add(idNumber, "Enter their " + idType.numberLabel().toLowerCase() + ".");
        } else if (!ProfileRules.isIdNumber(idType, idNumber.getText())) {
            errors.add(idNumber, idType == IdType.IC
                    ? "Enter the IC number as 000000-00-0000."
                    : "Enter 6 to 12 letters and digits.");
        }
        if (!ProfileRules.isPhone(phone.getText())) {
            errors.add(phone, "Enter a phone number, e.g. 012-345 6789.");
        }
        if (!errors.isEmpty()) {
            errors.focusFirst();
            return;
        }

        FamilyMember member = new FamilyMember(editing == null ? "" : editing.id(), fullName.getText().strip(),
                relationship.getValue(), birthDate, idType, idNumber.getText().strip().toUpperCase(),
                phone.getText().strip());
        workspace.closeDialog();
        onSave.accept(member);
    }

    @FXML
    private void cancel() {
        workspace.closeDialog();
    }
}
