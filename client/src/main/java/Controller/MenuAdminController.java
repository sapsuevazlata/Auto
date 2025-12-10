package Controller;

import ClientWork.Connect;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.stage.Stage;
import util.WindowChanger;

import java.io.IOException;

public class MenuAdminController {


    @FXML
    private Button infAdminButton;

    @FXML
    private Button ChangeManagerButton;

    @FXML
    private Button delUserButton;

    @FXML
    private Button BackToMain;

    @FXML
    private Button InfManager;

    @FXML
    private Button delManagerButton;

    @FXML
    void infAdmin(ActionEvent event) throws IOException {
        Connect.client.sendMessage("showAdmin");
        WindowChanger.changeWindow(getClass(), infAdminButton, "showAdmin.fxml", "", false);
    }

    @FXML
    void deleteManager(ActionEvent event) throws IOException {
        Connect.client.sendMessage("showManager");
        WindowChanger.changeWindow(getClass(), delManagerButton, "deleteManager.fxml", "", false);
    }

    @FXML
    void deleteUser(ActionEvent event) throws IOException {
        Connect.client.sendMessage("showUser");
        WindowChanger.changeWindow(getClass(), delUserButton, "deleteUser.fxml", "", false);
    }
    @FXML
    void infManager(ActionEvent event) throws IOException {
        WindowChanger.changeWindow(getClass(), InfManager, "addManager.fxml", "", false);
    }

    @FXML
    void changeManagerButton(ActionEvent event) throws IOException {
        WindowChanger.changeWindow(getClass(), ChangeManagerButton, "changeManager.fxml", "", false);
    }



    @FXML
    void backToMain(ActionEvent event) {
        BackToMain.getScene().getWindow().hide();

        FXMLLoader loader = new FXMLLoader();
        loader.setLocation(getClass().getResource("/main.fxml"));

        try {
            loader.load();
        } catch (IOException e) {
            e.printStackTrace();
        }

        Parent root = loader.getRoot();
        Stage stage = new Stage();
        stage.setScene(new Scene((root)));
        stage.show();
    }
}