package Controller;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

import Autosalon.Manager;
import ClientWork.Connect;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import util.Dialog;
import util.WindowChanger;

public class ChangeManagerController {

    @FXML
    private ResourceBundle resources;

    @FXML
    private URL location;

    @FXML
    private Button BackToMain;

    @FXML
    private TextField idMn;

    @FXML
    private TextField firstName;

    @FXML
    private TextField lastName;

    @FXML
    private Button ShowManager;

    @FXML
    private Button backButton;

    @FXML
    private Button changeButton;


    @FXML
    private TextField login;

    @FXML
    private TextField password;

    @FXML
    void changeManager(ActionEvent event) {
        if (checkInput())
            Dialog.showAlertWithNullInput();
        else {
            Manager manager = new Manager();
            manager.setLastlogin(idMn.getText());
            manager.setFirstname(firstName.getText());
            manager.setLastname(lastName.getText());
            manager.setLogin(login.getText());
            manager.setPassword(password.getText());
            Connect.client.sendMessage("changeManager");
            Connect.client.sendObject(manager);
            System.out.println("Запись отправлена");

            String mes = "";
            try {
                mes = Connect.client.readMessage();
            } catch(IOException ex){
                System.out.println("Error in reading");
            }
            if (mes.equals("Incorrect Data"))
                Dialog.showAlertWithExistLogin();
            else {
                Dialog.correctOperation();
            }
        }
    }

    @FXML
    void showManager(ActionEvent event) throws IOException {
        Connect.client.sendMessage("showManager");
        WindowChanger.changeWindow(getClass(), ShowManager, "showManager.fxml", "", false);
    }

    @FXML
    void backToMain(ActionEvent event) {
        BackToMain.getScene().getWindow().hide();

        FXMLLoader loader = new FXMLLoader();
        loader.setLocation(getClass().getResource("/menuAdmin.fxml"));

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
    private boolean checkInput() {
        try {
            return  idMn.getText().equals("") || firstName.getText().equals("") || lastName.getText().equals("") ||
                    login.getText().equals("") || password.getText().equals("") ;
        }
        catch (Exception e) {
            System.out.println("Error");
            return true;
        }
    }

}
