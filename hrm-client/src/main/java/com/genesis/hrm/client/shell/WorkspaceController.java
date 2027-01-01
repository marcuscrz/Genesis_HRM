package com.genesis.hrm.client.shell;

import com.genesis.hrm.client.employee.data.Employee;
import com.genesis.hrm.client.employee.data.EmployeeService;
import java.util.Map;
import javafx.css.PseudoClass;
import javafx.fxml.FXML;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;

/**
 * The signed-in window. Pages get it through their constructor, to move to another page or open a dialog.
 */
public class WorkspaceController {

    private static final PseudoClass SELECTED = PseudoClass.getPseudoClass("selected");

    private final Navigator navigator;
    private final EmployeeService employees;

    @FXML
    private BorderPane app;
    @FXML
    private ScrollPane content;
    @FXML
    private StackPane dialogLayer;
    @FXML
    private Label avatar;
    @FXML
    private Label userName;
    @FXML
    private Label role;
    @FXML
    private Label navFooter;
    @FXML
    private Button navHome;
    @FXML
    private Button navProfile;
    @FXML
    private Button navFamily;

    public WorkspaceController(Navigator navigator, EmployeeService employees) {
        this.navigator = navigator;
        this.employees = employees;
        navigator.register(WorkspaceController.class, this);
    }

    @FXML
    private void initialize() {
        Employee employee = employees.employee();
        avatar.setText(employee.initials());
        userName.setText(employee.fullName());
        role.setText(employee.role().toUpperCase());
        navFooter.setText("Leave year " + employees.leaveYear() + " · Genesis HRM 1.0");
        dialogLayer.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ESCAPE) {
                closeDialog();
                event.consume();
            }
        });
        show(Page.HOME);
    }

    /**
     * Shows a page in place of the current one.
     *
     * @return the page's controller, so the caller can pass data to it
     */
    public <C> C show(Page page) {
        closeDialog();
        Navigator.Loaded<C> loaded = navigator.load(page.fxml());
        content.setContent(loaded.root());
        content.setVvalue(0);
        Map.of(Page.NavEntry.HOME, navHome, Page.NavEntry.PROFILE, navProfile, Page.NavEntry.FAMILY, navFamily)
                .forEach((entry, button) -> button.pseudoClassStateChanged(SELECTED, entry == page.navEntry()));
        return loaded.controller();
    }

    /** Loads a dialog's FXML, without opening it yet. */
    public <C> Navigator.Loaded<C> loadDialog(String fxml) {
        return navigator.load(fxml);
    }

    /** Opens a dialog above the current page. Everything behind it stops responding until it closes. */
    public void openDialog(Parent dialog) {
        dialogLayer.getChildren().setAll(dialog);
        dialogLayer.setVisible(true);
        app.setDisable(true);
        dialog.applyCss();
    }

    public void closeDialog() {
        dialogLayer.getChildren().clear();
        dialogLayer.setVisible(false);
        app.setDisable(false);
    }

    @FXML
    private void showHome() {
        show(Page.HOME);
    }

    @FXML
    private void showProfile() {
        show(Page.PROFILE);
    }

    @FXML
    private void showFamily() {
        show(Page.FAMILY);
    }

    @FXML
    private void logOut() {
        navigator.unregister(WorkspaceController.class);
        navigator.unregister(EmployeeService.class);
        navigator.show(View.LOGIN);
    }
}
