package Controller;

import Autosalon.Auto;
import Autosalon.CurrentUser;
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
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import util.Dialog;

import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.ResourceBundle;

import static util.Dialog.*;

public class ApprovalController implements Initializable {

    @FXML
    private Button BackToMain;

    @FXML
    private Button ApprovalTestDrive;

    @FXML
    private TableColumn<TestDrive, String> dayColumn;

    @FXML
    private TextField idauto;

    @FXML
    private TableColumn<TestDrive, String> markaColumn;

    @FXML
    private TableColumn<TestDrive, String> modelColumn;

    @FXML
    private TableColumn<TestDrive, String> nomerColumn;

    @FXML
    private TableColumn<TestDrive, String> payColumn;

    @FXML
    private ComboBox<String> status = new ComboBox();

    @FXML
    private TableColumn<TestDrive, String> statusColumn;

    @FXML
    private TableView<TestDrive> testDriveTable;

    @FXML
    private ComboBox<String> time = new ComboBox();

    @FXML
    private ComboBox<String> day = new ComboBox();

    @FXML
    private TableColumn<TestDrive, String> timeColumn;

    @FXML
    private TableColumn<TestDrive, String> yearColumn;

    @FXML
    void backToMain(ActionEvent event) {
        BackToMain.getScene().getWindow().hide();

        FXMLLoader loader = new FXMLLoader();
        loader.setLocation(getClass().getResource("/menuManager.fxml"));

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
        void approvalTestDrive(ActionEvent event) {
            if (checkInput())
                Dialog.showAlertWithNullInput();
            else {
                String model = idauto.getText().trim();
                String selectedTime = time.getValue();
                String selectedStatus = status.getValue();
                String selectedDay = day.getValue();


                TestDrive testDrive = new TestDrive();
                testDrive.setModel(model);
                testDrive.setTime(selectedTime);
                testDrive.setStatus(selectedStatus);
                testDrive.setDay(selectedDay);

                try {
                    Connect.client.sendMessage("approvalTestDrive");
                    Connect.client.sendObject(testDrive);

                    String response = (String) Connect.client.readObject();

                    if ("OK".equals(response)) {
                        correctOperation();
                        updateTestDriveTable();
                    } else {
                        showAlertWithData("Нет данных для отчета");
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                    showAlert("Ошибка", "Произошла ошибка при соединении с сервером");
                }
            }
        }


    private void updateTestDriveTable() {
        try {

            Connect.client.sendMessage("showTestDriveManager");
            ArrayList<TestDrive> updatedList = (ArrayList<TestDrive>) Connect.client.readObject();


            testDriveTable.getItems().setAll(updatedList);
            testDriveTable.refresh();
        } catch (Exception ex) {
            System.out.println("Ошибка при обновлении таблицы: " + ex.getMessage());
        }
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

        time.getItems().addAll(
                "12:50",
                "13:45",
                "14:05",
                "15:10",
                "15:45",
                "16:25",
                "16:40",
                "17:00"
        );

        status.getItems().addAll(
                "Подтверждено",
                "Отклонено"
        );


        day.getItems().addAll(
                "16.05.2025",
                "17.05.2025",
                "18.05.2025",
                "19.05.2025",
                "19.05.2025",
                "20.05.2025",
                "21.05.2025",
                "22.05.2025"
        );
    }

    private ObservableList<TestDrive> getTestDrive() {
        ObservableList<TestDrive> testDriveList = FXCollections.observableArrayList();
        ArrayList<TestDrive> TestDriveList = (ArrayList<TestDrive>) Connect.client.readObject();
        System.out.println(TestDriveList);
        testDriveList.addAll(TestDriveList);
        return testDriveList;
    }

    private boolean checkInput() {
        try {
            return idauto.getText().equals("")  ||
                    time.getValue().equals("") ||
                    day.getValue().equals("") ||  status.getValue().equals("");
        }
        catch (Exception e) {
            System.out.println("Error");
            return true;
        }
    }
}
