package com.genesis.hrm.client.common;

import javafx.scene.layout.Region;
import javafx.scene.shape.SVGPath;
import javafx.scene.transform.Scale;

/** Outline icon drawn on a 24x24 grid. Set its colour in CSS with {@code -fx-stroke} on {@code .icon-shape}. */
public class Icon extends Region {

    public enum Glyph {
        ALERT("M3 12a9 9 0 1 0 18 0a9 9 0 1 0-18 0zM12 7.5v5.5M12 16.5v.01"),
        CALENDAR("M5 5h14a2 2 0 0 1 2 2v12a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V7a2 2 0 0 1 2-2zM3 10h18M8 3v4M16 3v4"),
        CALENDAR_PLUS("M5 5h14a2 2 0 0 1 2 2v12a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V7a2 2 0 0 1 2-2z"
                + "M3 10h18M8 3v4M16 3v4M12 13v5M9.5 15.5h5"),
        CHECK("m5 12 5 5 9-10"),
        CHECK_CIRCLE("M3 12a9 9 0 1 0 18 0a9 9 0 1 0-18 0zM8 12l3 3 5-6"),
        CHEVRON_LEFT("m15 6-6 6 6 6"),
        CHEVRON_RIGHT("m9 6 6 6-6 6"),
        CIRCLE("M4 12a8 8 0 1 0 16 0a8 8 0 1 0-16 0z"),
        CLOSE("M6 6l12 12M18 6 6 18"),
        EYE("M2 12s3.6-7 10-7 10 7 10 7-3.6 7-10 7S2 12 2 12zM9 12a3 3 0 1 0 6 0a3 3 0 1 0-6 0z"),
        HOME("M3 10.5 12 3l9 7.5M5 9.5V21h14V9.5M10 21v-6h4v6"),
        INBOX("M3 13h5l1.5 3h5L16 13h5M5 5h14l2 8v6a1 1 0 0 1-1 1H4a1 1 0 0 1-1-1v-6z"),
        INFO("M3 12a9 9 0 1 0 18 0a9 9 0 1 0-18 0zM12 11v5.5M12 7.5v.01"),
        KEY("M4 15a4 4 0 1 0 8 0a4 4 0 1 0-8 0zM11 12l9-9M17 6l3 3M15 8l2 2"),
        LIST("M9 6h12M9 12h12M9 18h12M3.5 6a1 1 0 1 0 2 0a1 1 0 1 0-2 0zM3.5 12a1 1 0 1 0 2 0a1 1 0 1 0-2 0z"
                + "M3.5 18a1 1 0 1 0 2 0a1 1 0 1 0-2 0z"),
        LOCK("M6.5 10.5h11a2 2 0 0 1 2 2v6a2 2 0 0 1-2 2h-11a2 2 0 0 1-2-2v-6a2 2 0 0 1 2-2z"
                + "M8 10.5V7a4 4 0 0 1 8 0v3.5"),
        LOG_OUT("M15 4h4a1 1 0 0 1 1 1v14a1 1 0 0 1-1 1h-4M10 17l-5-5 5-5M5 12h11"),
        PENCIL("M4 20h4L19 9l-4-4L4 16zM13.5 6.5l4 4"),
        PLUS("M12 5v14M5 12h14"),
        SEND("M21 3 10 14M21 3l-7 18-4-7-7-4z"),
        TRASH("M4 7h16M10 11v6M14 11v6M6 7l1 13h10l1-13M9 7V4h6v3"),
        USER("M8 8a4 4 0 1 0 8 0a4 4 0 1 0-8 0zM4 21c0-4 3.6-7 8-7s8 3 8 7"),
        USERS("M5.5 8a3.5 3.5 0 1 0 7 0a3.5 3.5 0 1 0-7 0zM2.5 20c0-3.6 2.9-6 6.5-6s6.5 2.4 6.5 6"
                + "M16 4.6a3.5 3.5 0 0 1 0 6.8M18 14.3c2.1.7 3.5 2.8 3.5 5.7"),
        WALLET("M6 6V4.5A1.5 1.5 0 0 1 7.5 3H18v3M5 6h14a2 2 0 0 1 2 2v10a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V8"
                + "a2 2 0 0 1 2-2zM16 13h2");

        private final String path;

        Glyph(String path) {
            this.path = path;
        }
    }

    private static final double GRID = 24;

    private final SVGPath shape = new SVGPath();
    private final Scale scale = new Scale();
    private Glyph glyph;

    public Icon() {
        getStyleClass().add("icon");
        shape.getStyleClass().add("icon-shape");
        shape.setManaged(false);
        shape.getTransforms().add(scale);
        getChildren().add(shape);
        setMouseTransparent(true);
        setSize(16);
    }

    public Icon(Glyph glyph) {
        this();
        setGlyph(glyph);
    }

    public Glyph getGlyph() {
        return glyph;
    }

    public final void setGlyph(Glyph glyph) {
        this.glyph = glyph;
        shape.setContent(glyph.path);
    }

    public double getSize() {
        return getPrefWidth();
    }

    public final void setSize(double size) {
        setMinSize(size, size);
        setPrefSize(size, size);
        setMaxSize(size, size);
        scale.setX(size / GRID);
        scale.setY(size / GRID);
    }
}
