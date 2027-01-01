package com.genesis.hrm.client.common;

import java.util.ArrayList;
import java.util.List;
import javafx.css.PseudoClass;
import javafx.scene.Node;
import javafx.scene.control.Control;
import javafx.scene.control.Label;
import javafx.scene.layout.Pane;

/**
 * Shows validation messages under form fields. A field is a control inside a {@code .field} container,
 * below its label; the message goes right under the control, in place of any hint.
 */
public final class FieldErrors {

    private static final PseudoClass INVALID = PseudoClass.getPseudoClass("invalid");
    private static final String ERROR_CLASS = "field-error";

    private final List<Control> invalid = new ArrayList<>();

    /** Marks {@code field} as invalid and shows {@code message} under it. */
    public void add(Control field, String message) {
        Pane container = (Pane) field.getParent();
        Icon icon = new Icon(Icon.Glyph.ALERT);
        icon.setSize(14);
        Label error = new Label(message, icon);
        error.getStyleClass().add(ERROR_CLASS);
        error.setWrapText(true);
        container.getChildren().removeIf(node -> node.getStyleClass().contains(ERROR_CLASS));
        container.getChildren().add(container.getChildren().indexOf(field) + 1, error);
        setHintsVisible(container, false);
        field.pseudoClassStateChanged(INVALID, true);
        field.setAccessibleHelp(message);
        invalid.add(field);
    }

    /** Removes every message shown so far. */
    public void clear() {
        for (Control field : invalid) {
            Pane container = (Pane) field.getParent();
            container.getChildren().removeIf(node -> node.getStyleClass().contains(ERROR_CLASS));
            setHintsVisible(container, true);
            field.pseudoClassStateChanged(INVALID, false);
            field.setAccessibleHelp(null);
        }
        invalid.clear();
    }

    public boolean isEmpty() {
        return invalid.isEmpty();
    }

    /** Moves the focus to the first invalid field. */
    public void focusFirst() {
        if (!invalid.isEmpty()) {
            invalid.getFirst().requestFocus();
        }
    }

    private static void setHintsVisible(Pane container, boolean visible) {
        for (Node node : container.getChildren()) {
            if (node.getStyleClass().contains("field-hint")) {
                node.setVisible(visible);
                node.setManaged(visible);
            }
        }
    }
}
