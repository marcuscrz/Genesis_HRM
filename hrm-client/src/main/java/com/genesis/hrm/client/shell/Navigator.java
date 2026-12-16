package com.genesis.hrm.client.shell;

import java.io.IOException;
import java.io.UncheckedIOException;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;

/**
 * Swaps the screen shown in the window. Controllers must have a public constructor taking a
 * {@code Navigator}, through which they receive this instance.
 */
public final class Navigator {

    private final Scene scene;

    public Navigator(Scene scene) {
        this.scene = scene;
    }

    /**
     * Loads and shows a screen.
     *
     * @return the screen's controller, so the caller can pass data to it; null if it has none
     */
    public <C> C show(View view) {
        FXMLLoader loader = new FXMLLoader(Navigator.class.getResource(view.fxml()));
        loader.setControllerFactory(this::createController);
        try {
            Parent root = loader.load();
            scene.setRoot(root);
            // Attaches ScrollPane content to the scene now, so callers can move the focus right away
            root.applyCss();
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot load " + view.fxml(), e);
        }
        return loader.getController();
    }

    private Object createController(Class<?> type) {
        try {
            return type.getConstructor(Navigator.class).newInstance(this);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot create controller " + type.getName(), e);
        }
    }
}
