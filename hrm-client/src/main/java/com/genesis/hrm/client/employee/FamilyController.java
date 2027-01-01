package com.genesis.hrm.client.employee;

import com.genesis.hrm.client.common.ConfirmDialogController;
import com.genesis.hrm.client.common.Formats;
import com.genesis.hrm.client.common.Icon;
import com.genesis.hrm.client.common.Tables;
import com.genesis.hrm.client.employee.data.EmployeeService;
import com.genesis.hrm.client.employee.data.FamilyMember;
import com.genesis.hrm.client.employee.data.Relationship;
import com.genesis.hrm.client.shell.Navigator;
import com.genesis.hrm.client.shell.WorkspaceController;
import java.time.LocalDate;
import java.util.List;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.HBox;

public class FamilyController {

    private final WorkspaceController workspace;
    private final EmployeeService employees;

    @FXML
    private Node changeBanner;
    @FXML
    private Label changeTitle;
    @FXML
    private Label changeText;
    @FXML
    private Label memberCount;
    @FXML
    private TableView<FamilyMember> members;
    @FXML
    private TableColumn<FamilyMember, String> nameColumn;
    @FXML
    private TableColumn<FamilyMember, Relationship> relationshipColumn;
    @FXML
    private TableColumn<FamilyMember, String> idColumn;
    @FXML
    private TableColumn<FamilyMember, LocalDate> birthColumn;
    @FXML
    private TableColumn<FamilyMember, String> phoneColumn;
    @FXML
    private TableColumn<FamilyMember, FamilyMember> actionsColumn;
    @FXML
    private Node noMembers;

    public FamilyController(WorkspaceController workspace, EmployeeService employees) {
        this.workspace = workspace;
        this.employees = employees;
    }

    @FXML
    private void initialize() {
        Tables.setUp(members, 49, 0.24, 0.13, 0.17, 0.13, 0.14, 0.19);
        Tables.values(nameColumn, FamilyMember::fullName);
        Tables.values(relationshipColumn, FamilyMember::relationship);
        Tables.values(idColumn, FamilyMember::idNumber);
        Tables.values(birthColumn, FamilyMember::dateOfBirth);
        Tables.textCells(birthColumn, Formats::date);
        Tables.values(phoneColumn, FamilyMember::phone);
        Tables.textCells(phoneColumn, Formats::orMissing);
        Tables.showRow(actionsColumn);
        Tables.graphicCells(actionsColumn, this::actions);
        members.getSortOrder().add(nameColumn);
        refresh();
    }

    private void refresh() {
        List<FamilyMember> all = employees.familyMembers();
        members.getItems().setAll(all);
        members.sort();
        memberCount.setText(all.size() == 1 ? "1 person" : all.size() + " people");
        show(members, !all.isEmpty());
        show(memberCount, !all.isEmpty());
        show(noMembers, all.isEmpty());
    }

    private Node actions(FamilyMember member) {
        Button edit = new Button("Edit", new Icon(Icon.Glyph.PENCIL));
        edit.setAccessibleText("Edit " + member.fullName());
        edit.setOnAction(event -> openMemberDialog(member));
        Button remove = new Button("Remove", new Icon(Icon.Glyph.TRASH));
        remove.setAccessibleText("Remove " + member.fullName());
        remove.setOnAction(event -> confirmRemove(member));
        for (Button button : List.of(edit, remove)) {
            button.getStyleClass().addAll("button-outline", "button-small", "button-table");
            ((Icon) button.getGraphic()).setSize(14);
        }
        HBox box = new HBox(edit, remove);
        box.getStyleClass().add("table-actions");
        return box;
    }

    @FXML
    private void addMember() {
        openMemberDialog(null);
    }

    /** Opens the add dialog when {@code member} is null, otherwise the edit dialog for it. */
    private void openMemberDialog(FamilyMember member) {
        Navigator.Loaded<FamilyMemberDialogController> dialog =
                workspace.loadDialog("/fxml/employee/family-member-dialog.fxml");
        dialog.controller().open(member, saved -> {
            if (member == null) {
                FamilyMember added = employees.addFamilyMember(saved);
                refresh();
                showChange("Family member added", added.fullName() + " is now in your family details.");
            } else {
                employees.updateFamilyMember(saved);
                refresh();
                showChange("Family member updated", "Your changes to " + saved.fullName() + " are saved.");
            }
        });
        workspace.openDialog(dialog.root());
        dialog.controller().focus();
    }

    private void confirmRemove(FamilyMember member) {
        Navigator.Loaded<ConfirmDialogController> dialog = workspace.loadDialog("/fxml/common/confirm-dialog.fxml");
        dialog.controller().open(
                "Remove this family member?",
                member.fullName(),
                member.relationship() + " · " + member.idType() + " " + member.idNumber(),
                "They will no longer be in your family details or your yearly leave report. You can add them again later.",
                "Keep", "Remove family member",
                () -> {
                    employees.removeFamilyMember(member.id());
                    refresh();
                    showChange("Family member removed", member.fullName() + " is no longer in your family details.");
                });
        workspace.openDialog(dialog.root());
        dialog.controller().focus();
    }

    private void showChange(String title, String text) {
        changeTitle.setText(title);
        changeText.setText(text);
        show(changeBanner, true);
    }

    @FXML
    private void dismissChange() {
        show(changeBanner, false);
    }

    private static void show(Node node, boolean visible) {
        node.setVisible(visible);
        node.setManaged(visible);
    }
}
