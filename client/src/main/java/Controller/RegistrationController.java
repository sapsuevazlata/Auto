package Controller;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

import Autosalon.PasswordHasher;
import ClientWork.Connect;

import Autosalon.User;
import Autosalon.Role;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import util.Dialog;

public class RegistrationController {

    @FXML
    private ResourceBundle resources;

    @FXML
    private URL location;

    @FXML
    private Button BackButton;

    @FXML
    private Button authSignInButton;

    @FXML
    private TextField login_field;

    @FXML
    private TextField name_field;

    @FXML
    private TextField password_field;

    @FXML
    private TextField surname_field;

    @FXML
    public void initialize() {

    }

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
    void registrationClient(ActionEvent event) {
        if (checkInput())
            Dialog.showAlertWithNullInput();
        else {
            User user = new User();
            user.setFirstname(name_field.getText());
            user.setLastname(surname_field.getText());
            user.setLogin(login_field.getText());
            user.setPassword(PasswordHasher.hashPassword(password_field.getText()));
            Connect.client.sendMessage("registrationClient");
            Connect.client.sendObject(user);
            System.out.println("Запись отправлена");

            String mes = "";
            try {
                mes = Connect.client.readMessage();
            } catch(IOException ex){
                System.out.println("Error in reading");
            }
            if (mes.equals("This user is already existed"))
                Dialog.showAlertWithExistLogin();
            else {
                Role r = (Role) Connect.client.readObject();
                Connect.id = r.getId();
                Connect.role = r.getRole();
                authSignInButton.getScene().getWindow().hide();

                FXMLLoader loader = new FXMLLoader();
                loader.setLocation(getClass().getResource("/menuClient.fxml"));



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
    }

    private boolean checkInput() {
        try {
            // Проверка на пустые поля
            boolean isEmpty = name_field.getText().equals("") ||
                    surname_field.getText().equals("") ||
                    login_field.getText().equals("") ||
                    password_field.getText().equals("");

            if (isEmpty) {
                return true;  // Есть пустые поля
            }

            // Проверка длины пароля (минимум 8 символов)
            if (password_field.getText().length() < 8) {
                Dialog.showAlertWithMessage("Пароль должен содержать минимум 8 символов!");
                return true;
            }

            return false;  // Все проверки пройдены
        }
        catch (Exception e) {
            System.out.println("Error");
            return true;
        }
    }
}
