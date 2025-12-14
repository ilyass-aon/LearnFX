package com.emsi;

import com.emsi.util.HibernateUtil;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class App extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        // 1. Chargement de l'écran principal (Catalogue des cours)
        FXMLLoader fxmlLoader = new FXMLLoader(App.class.getResource("/com/emsi/view/CourseCatalogueView.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 1000, 650); // Taille initiale

        // 2. Configuration de la fenêtre principale
        stage.setTitle("LearnFX - Gestion des Cours et Inscriptions");
        stage.setScene(scene);
        stage.show();
    }

    @Override
    public void init() throws Exception {
        super.init();
        // Optionnel : Initialisation de la SessionFactory au démarrage
        HibernateUtil.getSessionFactory();
        System.out.println("Hibernate SessionFactory initialisée pour l'application JavaFX.");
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