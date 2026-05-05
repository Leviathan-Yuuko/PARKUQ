package parkuq.view;

import javafx.application.Application;
import javafx.stage.Stage;
import parkuq.view.LoginView;

public class MainApp extends Application {

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("PARKUQ – Sistema de Gestión de Parqueadero");
        primaryStage.setResizable(false);

        LoginView loginView = new LoginView(primaryStage);
        loginView.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}