package Controller;

import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.ResourceBundle;

import Autosalon.User;
import ClientWork.Connect;
import javafx.beans.property.SimpleObjectProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import util.Dialog;

public class DeleteUserController implements Initializable {

    @FXML
    private ResourceBundle resources;

    @FXML
    private URL location;

    @FXML
    private Button deleteButton;

    @FXML
    private Button BackToMain;

    @FXML
    private TableColumn<User, String> firstnameColumn;

    @FXML
    private TableColumn<User, String> lastnameColumn;

    @FXML
    private TableColumn<User, String> loginColumn;

    @FXML
    private TableView<User> userTable;

    @FXML
    private TextField iduser;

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
    void deleteUser(ActionEvent event) {
        if (checkInput())
            Dialog.showAlertWithNullInput();
        else {
            User user = new User();
            user.setLogin(iduser.getText());
            Connect.client.sendMessage("deleteUser");
            Connect.client.sendObject(user);
            System.out.println("Запись отправлена");

            String mes = "";
            try {
                mes = Connect.client.readMessage();
            } catch (IOException ex) {
                System.out.println("Error in reading");
            }
            System.out.println(mes);
            if (mes.equals("Ошибка при удалении пользователя"))
                Dialog.showAlertWithData("Нет данных для отчета");
            else {
                Dialog.correctOperation();
            }
        }

        try {
            Connect.client.sendMessage("showUser");
            ArrayList<User> updatedList = (ArrayList<User>) Connect.client.readObject();

            userTable.getItems().clear();
            userTable.getItems().addAll(updatedList);
            userTable.refresh();
        } catch (Exception ex) {
            System.out.println("Error updating table: " + ex.getMessage());
        }
    }

    private boolean checkInput() {
        try {
            return iduser.getText().equals("");
        }
        catch (Exception e) {
            System.out.println("Error");
            return true;
        }
    }

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        loginColumn.setCellValueFactory(field -> new SimpleObjectProperty<>(field.getValue().getLogin()));
        firstnameColumn.setCellValueFactory(field -> new SimpleObjectProperty<>(field.getValue().getFirstname()));
        lastnameColumn.setCellValueFactory(field -> new SimpleObjectProperty<>(field.getValue().getLastname()));
        userTable.setItems(getUser());
    }

    private ObservableList<User> getUser() {
        ObservableList<User> userList = FXCollections.observableArrayList();
        ArrayList<User> UserList = (ArrayList<User>) Connect.client.readObject();
        System.out.println(UserList);
        userList.addAll(UserList);
        return userList;
    }
}
