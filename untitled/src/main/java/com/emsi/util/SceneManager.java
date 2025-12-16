package com.emsi.util;

import com.emsi.App;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.io.IOException;

public class SceneManager {

    private static Stage primaryStage;

    public static void setPrimaryStage(Stage stage) {
        primaryStage = stage;
    }

    /**
     * Charge une nouvelle scène et l'affiche sur la fenêtre principale.
     * @param fxmlFileName Le nom du fichier FXML (ex: "CourseCatalogueView.fxml")
     * @param title Le titre de la fenêtre
     * @return Le contrôleur de la scène chargée.
     */
    public static <T> T loadScene(String fxmlFileName, String title) {
        if (primaryStage == null) {
            throw new IllegalStateException("Primary Stage n'est pas initialisé. Appelez setPrimaryStage() dans App.start().");
        }

        try {
            FXMLLoader loader = new FXMLLoader(App.class.getResource("/com/emsi/view/" + fxmlFileName));
            Parent root = loader.load();

            // Si la scène existe déjà, on la réutilise, sinon on crée une nouvelle
            Scene scene = primaryStage.getScene();
            if (scene == null) {
                scene = new Scene(root);
            } else {
                scene.setRoot(root);
            }

            primaryStage.setTitle(title);
            primaryStage.setScene(scene);
            primaryStage.show();

            return loader.getController();

        } catch (IOException e) {
            System.err.println("Erreur lors du chargement de la scène: " + fxmlFileName);
            e.printStackTrace();
            throw new RuntimeException("Impossible de charger la vue " + fxmlFileName, e);
        }
    }
}