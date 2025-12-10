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


public class MenuClientController {


    @FXML
    private Button ShowAuto;

    @FXML
    private Button Information;

    @FXML
    private Button ShowTestDrive;

    @FXML
    private Button BackButton;

    @FXML
    private Button BuyAuto;

    @FXML
    private Button DeleteBuy;

    @FXML
    private Button SignUp;


    @FXML
    void backToMain(ActionEvent event) {
        BackButton.getScene().getWindow().hide();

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
    void showAuto(ActionEvent event) throws IOException {
        Connect.client.sendMessage("showAuto");
        WindowChanger.changeWindow(getClass(), ShowAuto, "autoInformation.fxml", "", false);
    }

    @FXML
    void deleteBuy(ActionEvent event) throws IOException {
        String currentLogin = CurrentUser.getLogin();
        if (currentLogin == null) {
            Dialog.showAlert("Ошибка", "Требуется авторизация!");
            return;
        }
        Connect.client.sendMessage("showBoughtAutos");
        Connect.client.sendObject(currentLogin);
        WindowChanger.changeWindow(getClass(), BuyAuto, "deleteBuy.fxml", "", false);
    }

        @FXML
        void buyAuto(ActionEvent event) throws IOException {
            String currentLogin = CurrentUser.getLogin();
            if (currentLogin == null) {
                Dialog.showAlert("Ошибка", "Требуется авторизация!");
                return;
            }
            Connect.client.sendMessage("showBoughtAutos");
            Connect.client.sendObject(currentLogin);
            WindowChanger.changeWindow(getClass(), BuyAuto, "buyAuto.fxml", "", false);
        }

    @FXML
    void signUp(ActionEvent event) throws IOException {
        Connect.client.sendMessage("showAuto");
        WindowChanger.changeWindow(getClass(), SignUp, "testDrive.fxml", "", false);
    }
    @FXML
    void showTestDrive(ActionEvent event) throws IOException {
        String currentLogin = CurrentUser.getLogin();
        if (currentLogin == null) {
            Dialog.showAlert("Ошибка", "Требуется авторизация!");
            return;
        }
        Connect.client.sendMessage("showTestDrive");
        Connect.client.sendObject(currentLogin);
        WindowChanger.changeWindow(getClass(), SignUp, "showTestDrive.fxml", "", false);
    }

    @FXML
    void information(ActionEvent event) throws IOException {
        WindowChanger.changeWindow(getClass(), Information, "information.fxml", "", false);
    }
}
