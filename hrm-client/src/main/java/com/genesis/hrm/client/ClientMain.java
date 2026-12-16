package com.genesis.hrm.client;

import atlantafx.base.theme.PrimerLight;
import com.genesis.hrm.client.shell.Navigator;
import com.genesis.hrm.client.shell.View;
import javafx.application.Application;
import javafx.geometry.Rectangle2D;
import javafx.scene.Scene;
import javafx.scene.layout.Pane;
import javafx.scene.text.Font;
import javafx.stage.Screen;
import javafx.stage.Stage;

public class ClientMain extends Application {

    private static final double PREFERRED_WIDTH = 1440;
    private static final double PREFERRED_HEIGHT = 900;

    @Override
    public void start(Stage stage) {
        Application.setUserAgentStylesheet(new PrimerLight().getUserAgentStylesheet());

        loadFont("/fonts/Inter-Regular.otf");
        loadFont("/fonts/Inter-SemiBold.otf");

        Scene scene = new Scene(new Pane());
        scene.getStylesheets().add(ClientMain.class.getResource("/css/genesis.css").toExternalForm());
        new Navigator(scene).show(View.LOGIN);

        Rectangle2D screen = Screen.getPrimary().getVisualBounds();
        stage.setTitle("Genesis HRM");
        stage.setScene(scene);
        stage.setWidth(Math.min(PREFERRED_WIDTH, screen.getWidth()));
        stage.setHeight(Math.min(PREFERRED_HEIGHT, screen.getHeight()));
        stage.setMinWidth(560);
        stage.setMinHeight(480);
        stage.show();
    }

    private static void loadFont(String resource) {
        Font.loadFont(ClientMain.class.getResource(resource).toExternalForm(), 14);
    }
}
