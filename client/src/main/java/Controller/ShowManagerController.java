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
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import util.WindowChanger;

public class ShowManagerController implements Initializable {

    @FXML
    private ResourceBundle resources;

    @FXML
    private URL location;


    @FXML
    private Button BackToMain;


    @FXML
    private TableView<Manager> managerTable;

    @FXML
    private TableColumn<Manager, String> firstnameColumn;

    @FXML
    private TableColumn<Manager, String> lastnameColumn;

    @FXML
    private TableColumn<Manager, String> loginColumn;


    ObservableList<Manager> managerList = FXCollections.observableArrayList();

    @FXML
    void backToMain(ActionEvent event) throws IOException {
        if (Connect.role.equals("admin")) {
            WindowChanger.changeWindow(getClass(), BackToMain, "menuAdmin.fxml", "", false);
        }
        else if(Connect.role.equals("manager"))
            WindowChanger.changeWindow(getClass(), BackToMain, "menuManager.fxml", "", false);
        else WindowChanger.changeWindow(getClass(), BackToMain, "menuClient.fxml", "", false);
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
