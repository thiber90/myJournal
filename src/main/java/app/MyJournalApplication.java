package app;

import config.GoogleDriveService;
import config.JPAUtil;
import controllers.MainController;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.control.Alert;
import javafx.stage.Stage;
import javafx.stage.WindowEvent;

import java.nio.file.Path;

public class MyJournalApplication extends Application {

    private GoogleDriveService driveService;
    private boolean savedAndClosed = false;

    @Override
    public void start(Stage primaryStage) {
        try {
            driveService = GoogleDriveService.fromExternalProperties();
            Path localDbPath = driveService.downloadDatabase();
            JPAUtil.setDatabasePath(localDbPath);
        } catch (Exception e) {
            e.printStackTrace();
            showErrorAlert(
                    "Erreur de chargement Google Drive",
                    "Impossible d'ouvrir la base SQLite depuis Google Drive.\n\n" + e.getMessage());
            Platform.exit();
            return;
        }

        primaryStage.setOnCloseRequest(this::handleCloseRequest);

        MainController mainController = new MainController();
        mainController.initializeScene(primaryStage);
    }

    private void handleCloseRequest(WindowEvent event) {
        if (savedAndClosed || driveService == null) {
            JPAUtil.closeEntityManagerFactory();
            savedAndClosed = true;
            return;
        }

        try {
            JPAUtil.closeEntityManagerFactory();
            driveService.uploadDatabase();
            driveService.deleteLocalFile();
            savedAndClosed = true;
        } catch (Exception e) {
            e.printStackTrace();
            Path localDb = driveService.getLocalDbFile();
            String localPathInfo = localDb != null ? "\n\nCopie locale conservée : " + localDb.toAbsolutePath() : "";
            showErrorAlert(
                    "Erreur de sauvegarde Google Drive",
                    "Impossible d'envoyer la base SQLite vers Google Drive.\n\n" + e.getMessage() + localPathInfo);
            savedAndClosed = true;
        }
    }

    @Override
    public void stop() {
        if (!savedAndClosed) {
            JPAUtil.closeEntityManagerFactory();
            if (driveService != null && driveService.getLocalDbFile() != null) {
                try {
                    driveService.uploadDatabase();
                    driveService.deleteLocalFile();
                } catch (Exception e) {
                    System.err.println("Erreur lors de la sauvegarde sur Google Drive : " + e.getMessage());
                    System.err.println("Copie locale conservée : " + driveService.getLocalDbFile().toAbsolutePath());
                }
            }
            savedAndClosed = true;
        }
    }

    private void showErrorAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
