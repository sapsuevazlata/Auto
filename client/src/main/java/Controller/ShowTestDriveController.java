package Controller;

import Autosalon.TestDrive;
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
import javafx.stage.Stage;
import util.WindowChanger;

import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.ResourceBundle;

public class ShowTestDriveController implements Initializable {

    @FXML
    private Button BackToMain;

    @FXML
    private Button PayTestDrive;

    @FXML
    private TableView<TestDrive> testDriveTable;

    @FXML
    private TableColumn<TestDrive, String> dayColumn;

    @FXML
    private TableColumn<TestDrive, String> markaColumn;

    @FXML
    private TableColumn<TestDrive, String> modelColumn;

    @FXML
    private TableColumn<TestDrive, String> nomerColumn;

    @FXML
    private TableColumn<TestDrive, String> payColumn;

    @FXML
    private TableColumn<TestDrive, String> statusColumn;

    @FXML
    private TableColumn<TestDrive, String> timeColumn;

    @FXML
    private TableColumn<TestDrive, String> yearColumn;

    @FXML
    void backToMain(ActionEvent event) {
        BackToMain.getScene().getWindow().hide();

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

    @FXML
    void payTestDrive(ActionEvent event) throws IOException {
        WindowChanger.changeWindow(getClass(), PayTestDrive, "pay.fxml", "", false);
    }


    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        markaColumn.setCellValueFactory(field -> new SimpleObjectProperty<>(field.getValue().getMarka()));
        modelColumn.setCellValueFactory(field -> new SimpleObjectProperty<>(field.getValue().getModel()));
        yearColumn.setCellValueFactory(field -> new SimpleObjectProperty<>(field.getValue().getGod_vypuska()));
        nomerColumn.setCellValueFactory(field -> new SimpleObjectProperty<>(field.getValue().getPhoneNumber()));
        dayColumn.setCellValueFactory(field -> new SimpleObjectProperty<>(field.getValue().getDay()));
        timeColumn.setCellValueFactory(field -> new SimpleObjectProperty<>(field.getValue().getTime()));
        statusColumn.setCellValueFactory(field -> new SimpleObjectProperty<>(field.getValue().getStatus()));
        payColumn.setCellValueFactory(field -> new SimpleObjectProperty<>(field.getValue().getPay()));
        testDriveTable.setItems(getTestDrive());

    }

    private ObservableList<TestDrive> getTestDrive() {
        ObservableList<TestDrive> testDriveList = FXCollections.observableArrayList();
        ArrayList<TestDrive> TestDriveList = (ArrayList<TestDrive>) Connect.client.readObject();
        System.out.println(TestDriveList);
        testDriveList.addAll(TestDriveList);
        return testDriveList;
    }
}
