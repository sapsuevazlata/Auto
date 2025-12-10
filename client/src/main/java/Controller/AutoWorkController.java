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

public class AutoWorkController {

    @FXML
    private Button AddAutoButton;

    @FXML
    private Button BackToMain;

    @FXML
    private Button ChangeAutoButton;

    @FXML
    private Button delAutoButton;

    @FXML
    private Button infAutoButton;

    @FXML
    void addAutoButton(ActionEvent event) throws IOException {
        WindowChanger.changeWindow(getClass(), AddAutoButton, "addAuto.fxml", "", false);
    }

    @FXML
    void backToMain(ActionEvent event) {
        BackToMain.getScene().getWindow().hide();

        FXMLLoader loader = new FXMLLoader();
        loader.setLocation(getClass().getResource("/menuManager.fxml"));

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

    @FXML
    void changeAutoButton(ActionEvent event) throws IOException {
        WindowChanger.changeWindow(getClass(), ChangeAutoButton, "changeAuto.fxml", "", false);
    }

    @FXML
    void deleteAuto(ActionEvent event) throws IOException {
        Connect.client.sendMessage("showAuto");
        WindowChanger.changeWindow(getClass(), delAutoButton, "deleteAuto.fxml", "", false);
    }

    @FXML
    void infAuto(ActionEvent event) throws IOException {
        Connect.client.sendMessage("showAuto");
        WindowChanger.changeWindow(getClass(), infAutoButton, "autoInformation.fxml", "", false);
    }

}
