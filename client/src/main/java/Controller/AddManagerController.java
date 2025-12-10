package Controller;

import Autosalon.Manager;
import Autosalon.PasswordHasher;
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

import java.io.IOException;



public class AddManagerController {

    @FXML
    private Button ShowManager;

    @FXML
    private Button BackToMain;

    @FXML
    private TextField firstName;

    @FXML
    private TextField lastName;

    @FXML
    private TextField login;

    @FXML
    private TextField password;

    @FXML
    private Button registrationButton;;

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

    @FXML
    void showManager(ActionEvent event) throws IOException {
        Connect.client.sendMessage("showManager");
        WindowChanger.changeWindow(getClass(), ShowManager, "showManager.fxml", "", false);
    }

    @FXML
    void addManager(ActionEvent event) {
        if (checkInput())
            Dialog.showAlertWithNullInput();
        else {
            Manager manager = new Manager();
            manager.setFirstname(firstName.getText());
            manager.setLastname(lastName.getText());
            manager.setLogin(login.getText());
            manager.setPassword(PasswordHasher.hashPassword(password.getText()));
            Connect.client.sendMessage("addManager");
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


    private boolean checkInput() {
        try {
            return firstName.getText().equals("") || lastName.getText().equals("") ||
                    login.getText().equals("") || password.getText().equals("");
        }
        catch (Exception e) {
            System.out.println("Error");
            return true;
        }
    }
}
