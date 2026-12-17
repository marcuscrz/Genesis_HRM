package com.genesis.hrm.client.common;

import atlantafx.base.controls.PasswordTextField;
import javafx.beans.binding.Bindings;
import javafx.scene.Cursor;
import javafx.scene.control.ToggleButton;

/** Password field with an eye button that shows or hides what was typed. Read the value with {@code getPassword()}. */
public class RevealablePasswordField extends PasswordTextField {

    public RevealablePasswordField() {
        super("", '•');
        ToggleButton reveal = new ToggleButton(null, new Icon(Icon.Glyph.EYE));
        reveal.getStyleClass().setAll("reveal-button");
        reveal.setCursor(Cursor.HAND);
        reveal.accessibleTextProperty().bind(
                Bindings.when(reveal.selectedProperty()).then("Hide password").otherwise("Show password"));
        revealPasswordProperty().bind(reveal.selectedProperty());
        setRight(reveal);
    }
}
