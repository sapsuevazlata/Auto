package Controller;

import Autosalon.CurrentUser;
import ClientWork.Connect;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.stage.Stage;
import util.Dialog;
import util.WindowChanger;

import java.io.IOException;

public class MenuManagerController {

    @FXML
    private Button TestDrive;

    @FXML
    private Button BackToMain;

    @FXML
    private Button Profit;

    @FXML
    private Button autoWorkButton;

    @FXML
    void autoWork(ActionEvent event) throws IOException {
        WindowChanger.changeWindow(getClass(), autoWorkButton, "autoWork.fxml", "", false);
    }

    @FXML
    void profit(ActionEvent event) throws IOException {
        Connect.client.sendMessage("getTestDriveStats");
        WindowChanger.changeWindow(getClass(), Profit, "profit.fxml", "", false);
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

    @FXML
    void testDrive(ActionEvent event) throws IOException {
        Connect.client.sendMessage("showTestDriveManager");
        WindowChanger.changeWindow(getClass(), TestDrive, "approval.fxml", "", false);
    }

}
