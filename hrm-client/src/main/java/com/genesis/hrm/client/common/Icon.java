package com.genesis.hrm.client.common;

import javafx.scene.layout.Region;
import javafx.scene.shape.SVGPath;
import javafx.scene.transform.Scale;

/** Outline icon drawn on a 24x24 grid. Set its colour in CSS with {@code -fx-stroke} on {@code .icon-shape}. */
public class Icon extends Region {

    public enum Glyph {
        CHECK("m5 12 5 5 9-10"),
        CHECK_CIRCLE("M3 12a9 9 0 1 0 18 0a9 9 0 1 0-18 0zM8 12l3 3 5-6"),
        CHEVRON_LEFT("m15 6-6 6 6 6"),
        CIRCLE("M4 12a8 8 0 1 0 16 0a8 8 0 1 0-16 0z"),
        EYE("M2 12s3.6-7 10-7 10 7 10 7-3.6 7-10 7S2 12 2 12zM9 12a3 3 0 1 0 6 0a3 3 0 1 0-6 0z"),
        KEY("M4 15a4 4 0 1 0 8 0a4 4 0 1 0-8 0zM11 12l9-9M17 6l3 3M15 8l2 2"),
        LOCK("M6.5 10.5h11a2 2 0 0 1 2 2v6a2 2 0 0 1-2 2h-11a2 2 0 0 1-2-2v-6a2 2 0 0 1 2-2z"
                + "M8 10.5V7a4 4 0 0 1 8 0v3.5"),
        SEND("M21 3 10 14M21 3l-7 18-4-7-7-4z");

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
