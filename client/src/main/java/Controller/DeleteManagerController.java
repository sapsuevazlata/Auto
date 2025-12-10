package Controller;

import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.ResourceBundle;

import Autosalon.Manager;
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

public class DeleteManagerController implements Initializable {

    @FXML
    private ResourceBundle resources;

    @FXML
    private URL location;

    @FXML
    private Button deleteButton;

    @FXML
    private TableColumn<Manager, String> firstnameColumn;

    @FXML
    private TableColumn<Manager, String> lastnameColumn;

    @FXML
    private TableColumn<Manager, String> loginColumn;

    @FXML
    private TableView<Manager> managerTable;

    ObservableList<Manager> managerList = FXCollections.observableArrayList();

    @FXML
    private Button BackToMain;

    @FXML
    private TextField idmanager;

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
    void deleteManager(ActionEvent event) {
        if (checkInput())
            Dialog.showAlertWithNullInput();
        else {
            Manager manager = new Manager();
            manager.setLogin(idmanager.getText());
            Connect.client.sendMessage("deleteManager");
            Connect.client.sendObject(manager);
            System.out.println("Запись отправлена");

            String mes = "";
            try {
                mes = Connect.client.readMessage();
            } catch (IOException ex) {
                System.out.println("Error in reading");
            }
            System.out.println(mes);
            if (mes.equals("Error delete manager")) {
                Dialog.showAlertWithData("Нет данных для отчета");
            }
            else {
                Dialog.correctOperation();
            }
        }


        try {
            Connect.client.sendMessage("showManager");
            ArrayList<Manager> updatedList = (ArrayList<Manager>) Connect.client.readObject();

            managerTable.getItems().clear();
            managerTable.getItems().addAll(updatedList);
            managerTable.refresh();
        } catch (Exception ex) {
            System.out.println("Error updating table: " + ex.getMessage());
        }

    }

    private boolean checkInput() {
        try {
            return idmanager.getText().equals("");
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
        managerTable.setItems(getManager());
    }

    private ObservableList<Manager> getManager() {
        ObservableList<Manager> managerList = FXCollections.observableArrayList();
        ArrayList<Manager> ManagerList = (ArrayList<Manager>) Connect.client.readObject();
        System.out.println(ManagerList);
        managerList.addAll(ManagerList);
        return managerList;
    }

}
