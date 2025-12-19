package com.emsi;

import com.emsi.util.DataInitializer;
import com.emsi.util.HibernateUtil;
import com.emsi.util.SceneManager;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class App extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        SceneManager.setPrimaryStage(stage);
        SceneManager.loadScene("CourseCatalogueView.fxml", "LearnFX - Catalogue des Cours");
    }

    @Override
    public void init() throws Exception {
        super.init();
        // Optionnel : Initialisation de la SessionFactory au démarrage
        HibernateUtil.getSessionFactory();
        System.out.println("Hibernate SessionFactory initialisée pour l'application JavaFX.");
       // new DataInitializer().initializeData();
    }

    @Override
    public void stop() throws Exception {
        super.stop();
        // Fermeture propre d'Hibernate à l'arrêt de l'application
        HibernateUtil.shutdown();
    }

    public static void main(String[] args) {
        launch();
    }
}