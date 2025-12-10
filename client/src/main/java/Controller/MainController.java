package Controller;

import Autosalon.CurrentUser;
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
import Autosalon.Authorization;
import Autosalon.Role;

import java.io.IOException;
import java.util.Objects;

public class MainController {

    @FXML
    private Button authSignInButton;

    @FXML
    private Button loginSignUpButton;

    @FXML
    private TextField login_field;

    @FXML
    private TextField password_field;

    @FXML
    void authorization(ActionEvent event) throws IOException {
        if (checkInput())
            Dialog.showAlertWithNullInput();
        else {
            Connect.client.sendMessage("authorization");
            Authorization auth = new Authorization();
            auth.setLogin(login_field.getText());
            auth.setPassword(password_field.getText());
            CurrentUser.setUser(auth);
            Connect.client.sendObject(auth);

            String mes = "";
            try {
                mes = Connect.client.readMessage();
            } catch (IOException ex) {
                System.out.println("Error in reading");
            }
            if (mes.equals("There is no data!"))
                Dialog.showAlertWithNoLogin();
            else {
                Role r = (Role) Connect.client.readObject();
                Connect.id = r.getId();
                Connect.role = r.getRole();

                authSignInButton.getScene().getWindow().hide();
                System.out.println(Connect.role);
                FXMLLoader loader = new FXMLLoader();

                if (Objects.equals(Connect.role, "user")) {
                    System.out.println("Окно клиента");
                    loader.setLocation(getClass().getResource("/menuClient.fxml"));
                }
                else if(Objects.equals(Connect.role, "manager"))
                    loader.setLocation(getClass().getResource("/menuManager.fxml"));
                else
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
        }
    }



    @FXML
    void initialize()
    {
       loginSignUpButton.setOnAction(event ->
       {
            loginSignUpButton.getScene().getWindow().hide();

            FXMLLoader loader = new FXMLLoader();
            loader.setLocation(getClass().getResource("/registration.fxml"));

            try {
                Parent root = loader.load();
                Stage stage = new Stage();
                stage.setScene(new Scene(root));
                stage.showAndWait();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        });
    }

    private boolean checkInput() {
        try {
            return login_field.getText().equals("") || password_field.getText().equals("");
        }
        catch (Exception e) {
            System.out.println("Error");
            return true;
        }

    }
}