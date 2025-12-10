package Controller;

import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.ResourceBundle;

import Autosalon.Admin;
import Autosalon.PasswordHasher;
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
import util.WindowChanger;

public class ShowAdminController implements Initializable {

    @FXML
    private ResourceBundle resources;

    @FXML
    private URL location;

    @FXML
    private Button backButton;

    @FXML
    private Button changeButton;

    @FXML
    private TableView<Admin> adminTable;

    @FXML
    private TableColumn<Admin, String> loginColumn;

    @FXML
    private TableColumn<Admin, String> passwordColumn;

    @FXML
    private TextField login;

    @FXML
    private TextField password;

    @FXML
    private Button BackToMain;

    ObservableList<Admin> adminList = FXCollections.observableArrayList();

    @FXML
    void backToMain(ActionEvent event) throws IOException {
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
            return
                    login.getText().equals("") || password.getText().equals("") ;
        }
        catch (Exception e) {
            System.out.println("Error");
            return true;
        }
    }

    @FXML
    void changeAdmin(ActionEvent event) {
        if (checkInput())
            Dialog.showAlertWithNullInput();
        else {
            Admin admin = new Admin();
            admin.setLogin(login.getText());
            admin.setPassword(PasswordHasher.hashPassword(password.getText()));
            Connect.client.sendMessage("changeAdmin");
            Connect.client.sendObject(admin);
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

        try {
            Connect.client.sendMessage("showAdmin");
            ArrayList<Admin> updatedList = (ArrayList<Admin>) Connect.client.readObject();

            adminTable.getItems().clear();
            adminTable.getItems().addAll(updatedList);
            adminTable.refresh();
        } catch (Exception ex) {
            System.out.println("Error updating table: " + ex.getMessage());
        }
    }

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        loginColumn.setCellValueFactory(field -> new SimpleObjectProperty<>(field.getValue().getLogin()));
        passwordColumn.setCellValueFactory(field -> new SimpleObjectProperty<>(field.getValue().getPassword()));
        adminTable.setItems(getInf());
    }

    private ObservableList<Admin> getInf() {
        ObservableList<Admin> adminList = FXCollections.observableArrayList();
        ArrayList<Admin> AdminList = (ArrayList<Admin>) Connect.client.readObject();
        System.out.println(AdminList);
        adminList.addAll(AdminList);
        return adminList;
    }
}
