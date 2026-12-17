package com.genesis.hrm.client;

import javafx.application.Application;

/** Entry point of the fat jar. Must not extend {@link Application}, or JavaFX refuses to start from the classpath. */
public final class ClientLauncher {

    private ClientLauncher() {
    }

    public static void main(String[] args) {
        Application.launch(ClientMain.class, args);
    }
}
