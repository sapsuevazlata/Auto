package Main;

import ClientWork.Client;
import ClientWork.Connect;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class Main extends Application {
    @Override
    public void start(Stage primaryStage) throws IOException {
        Parent root = FXMLLoader.load(getClass().getResource("/main.fxml"));
        primaryStage.setTitle("Автосалон");
        primaryStage.setScene(new Scene(root, 600,400));
        primaryStage.show();
    }
    public static void main(String[] args) {
        Connect.client = new Client("127.0.0.1", "8080");
        launch();
    }
}
