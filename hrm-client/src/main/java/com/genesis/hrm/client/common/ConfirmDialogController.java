package com.genesis.hrm.client.common;

import com.genesis.hrm.client.shell.WorkspaceController;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;

/** A dialog that asks before something that can't be undone, such as removing a record. */
public class ConfirmDialogController {

    private final WorkspaceController workspace;
    private Runnable onConfirm;

    @FXML
    private Label title;
    @FXML
    private Label summaryTitle;
    @FXML
    private Label summaryText;
    @FXML
    private Label message;
    @FXML
    private Button cancelButton;
    @FXML
    private Button confirmButton;

    public ConfirmDialogController(WorkspaceController workspace) {
        this.workspace = workspace;
    }

    /**
     * Fills the dialog before it opens.
     *
     * @param summaryTitle what is affected, e.g. a person's name
     * @param summaryText details that tell it apart
     * @param onConfirm runs after the dialog closes, if the user confirms
     */
    public void open(String title, String summaryTitle, String summaryText, String message, String cancelLabel,
            String confirmLabel, Runnable onConfirm) {
        this.title.setText(title);
        this.summaryTitle.setText(summaryTitle);
        this.summaryText.setText(summaryText);
        this.message.setText(message);
        cancelButton.setText(cancelLabel);
        confirmButton.setText(confirmLabel);
        this.onConfirm = onConfirm;
    }

    /** Focuses the safe choice, so pressing Enter by accident changes nothing. */
    public void focus() {
        cancelButton.requestFocus();
    }

    @FXML
    private void cancel() {
        workspace.closeDialog();
    }

    @FXML
    private void confirm() {
        workspace.closeDialog();
        onConfirm.run();
    }
}
