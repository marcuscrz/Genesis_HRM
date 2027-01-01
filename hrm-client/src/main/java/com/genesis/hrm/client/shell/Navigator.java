package com.genesis.hrm.client.shell;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.lang.reflect.Constructor;
import java.util.HashMap;
import java.util.Map;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;

/**
 * Swaps the screen shown in the window, and creates FXML controllers.
 *
 * <p>A controller declares what it needs as parameters of its one public constructor, and receives the
 * objects registered for those types, this {@code Navigator} included.
 */
public final class Navigator {

    private final Scene scene;
    private final Map<Class<?>, Object> services = new HashMap<>();

    public Navigator(Scene scene) {
        this.scene = scene;
        register(Navigator.class, this);
    }

    /** Makes {@code service} available to controllers created from now on, replacing any earlier one of that type. */
    public <T> void register(Class<T> type, T service) {
        services.put(type, service);
    }

    public void unregister(Class<?> type) {
        services.remove(type);
    }

    /**
     * Loads and shows a screen.
     *
     * @return the screen's controller, so the caller can pass data to it; null if it has none
     */
    public <C> C show(View view) {
        Loaded<C> loaded = load(view.fxml());
        scene.setRoot(loaded.root());
        // Attaches ScrollPane content to the scene now, so callers can move the focus right away
        loaded.root().applyCss();
        return loaded.controller();
    }

    /** Loads an FXML file without showing it, for content placed inside another screen. */
    public <C> Loaded<C> load(String fxml) {
        FXMLLoader loader = new FXMLLoader(Navigator.class.getResource(fxml));
        loader.setControllerFactory(this::createController);
        try {
            Parent root = loader.load();
            return new Loaded<>(root, loader.getController());
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot load " + fxml, e);
        }
    }

    private Object createController(Class<?> type) {
        Constructor<?>[] constructors = type.getConstructors();
        if (constructors.length != 1) {
            throw new IllegalStateException(type.getName() + " must have exactly one public constructor");
        }
        Constructor<?> constructor = constructors[0];
        Class<?>[] parameterTypes = constructor.getParameterTypes();
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            arguments[i] = services.get(parameterTypes[i]);
            if (arguments[i] == null) {
                throw new IllegalStateException(
                        type.getName() + " needs a " + parameterTypes[i].getName() + ", but none is registered");
            }
        }
        try {
            return constructor.newInstance(arguments);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot create controller " + type.getName(), e);
        }
    }

    /** A loaded FXML file: its root node and its controller, if it has one. */
    public record Loaded<C>(Parent root, C controller) {
    }
}
