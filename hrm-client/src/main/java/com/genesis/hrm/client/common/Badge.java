package com.genesis.hrm.client.common;

import javafx.scene.control.Label;
import javafx.scene.layout.Region;

/** A small rounded status label, such as "Approved" or "Pending". */
public class Badge extends Label {

    public enum Tone {
        SUCCESS, WARNING, DANGER, NEUTRAL
    }

    private Tone tone;

    public Badge() {
        getStyleClass().add("badge");
        setMinWidth(Region.USE_PREF_SIZE);
    }

    public Badge(String text, Tone tone) {
        this();
        setText(text);
        setTone(tone);
    }

    public Tone getTone() {
        return tone;
    }

    /** Sets the colour. A danger badge shows a cross; the others show a dot. */
    public final void setTone(Tone tone) {
        this.tone = tone;
        getStyleClass().removeIf(styleClass -> styleClass.startsWith("badge-"));
        getStyleClass().add("badge-" + tone.name().toLowerCase());
        if (tone == Tone.DANGER) {
            Icon cross = new Icon(Icon.Glyph.CLOSE);
            cross.setSize(12);
            setGraphic(cross);
        } else {
            Region dot = new Region();
            dot.getStyleClass().add("badge-dot");
            setGraphic(dot);
        }
    }
}
