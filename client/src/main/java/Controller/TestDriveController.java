package Controller;

import Autosalon.Auto;
import Autosalon.CurrentUser;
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
import util.WindowChanger;

import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.ResourceBundle;
import java.util.logging.Level;
import java.util.logging.Logger;

public class TestDriveController implements Initializable {

    @FXML
    private Button BackToMain;

    @FXML
    private Button SignUpButton;

    @FXML
    private TableView<Auto> autoTable;

    @FXML
    private TableColumn<Auto, String> colorColumn;

    @FXML
    private TableColumn<Auto, String> costColumn;

    @FXML
    private ComboBox<String> day = new ComboBox();

    @FXML
    private TextField idauto;

    @FXML
    private TableColumn<Auto, String> markaColumn;

    @FXML
    private TableColumn<Auto, String> modelColumn;

    @FXML
    private TextField nomer;

    @FXML
    private TableColumn<Auto, String> statusColumn;

    @FXML
    private TableColumn<Auto, String> typeColumn;

    @FXML
    private TableColumn<Auto, String> yearColumn;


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
    void signUp(ActionEvent event) throws IOException {
        if (idauto.getText().isEmpty() || nomer.getText().isEmpty() || day.getValue() == null) {
            Dialog.showAlertWithNullInput();
            return;
        }

        try {
            Connect.client.sendMessage("findTestDriveAuto");
            Auto au = new Auto();
            au.setModel(idauto.getText());

            String currentUserLogin = CurrentUser.getLogin();
            String phone = nomer.getText();
            String selectedDay = day.getValue().toString();

            Connect.client.sendObject(au);

            ArrayList<Auto> foundAutos = (ArrayList<Auto>) Connect.client.readObject();

            if (!foundAutos.isEmpty()) {
                Connect.client.sendMessage("checkModelTimeTaken");
                Connect.client.sendObject(au.getModel());
                Connect.client.sendObject(selectedDay);

                boolean modelTimeTaken = (boolean) Connect.client.readObject();

                if (!modelTimeTaken) {
                    Connect.client.sendMessage("checkUserModelTime");
                    Connect.client.sendObject(au.getModel());
                    Connect.client.sendObject(selectedDay);
                    Connect.client.sendObject(currentUserLogin);

                    boolean userAlreadySigned = (boolean) Connect.client.readObject();

                    if (!userAlreadySigned) {
                        Connect.client.sendMessage("addTestDrive");
                        Connect.client.sendObject(foundAutos.get(0));
                        Connect.client.sendObject(currentUserLogin);
                        Connect.client.sendObject(phone);
                        Connect.client.sendObject(selectedDay);

                        boolean addedSuccessfully = (boolean) Connect.client.readObject();
                        if (addedSuccessfully) {
                            Dialog.correctOperation();
                            clearFields();
                            WindowChanger.changeWindow(getClass(), SignUpButton, "consent.fxml", "", false);
                        } else {
                            Dialog.showErrorDialog("Ошибка", "Не удалось записаться на тест-драйв");
                        }
                    } else {
                        Dialog.showAlertWithExist();
                    }
                } else {
                    Dialog.showAlertWithExist();
                }
            } else {
                Dialog.showAlertWithNoAuto();
            }
        } catch (Exception ex) {
            Logger.getLogger(AutoInformationController.class.getName()).log(Level.SEVERE, null, ex);
            Dialog.showErrorDialog("Ошибка", "Произошла ошибка при записи на тест-драйв");
        }
    }

    private void clearFields() {
        idauto.clear();
        nomer.clear();
        day.getSelectionModel().clearSelection();
    }


    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        markaColumn.setCellValueFactory(field -> new SimpleObjectProperty<>(field.getValue().getMarka()));
        modelColumn.setCellValueFactory(field -> new SimpleObjectProperty<>(field.getValue().getModel()));
        yearColumn.setCellValueFactory(field -> new SimpleObjectProperty<>(field.getValue().getGod_vypuska()));
        colorColumn.setCellValueFactory(field -> new SimpleObjectProperty<>(field.getValue().getCvet()));
        typeColumn.setCellValueFactory(field -> new SimpleObjectProperty<>(field.getValue().getTip_topliva()));
        costColumn.setCellValueFactory(field -> new SimpleObjectProperty<>(field.getValue().getCena()));
        statusColumn.setCellValueFactory(field -> new SimpleObjectProperty<>(field.getValue().getStatus()));
        autoTable.setItems(getAuto());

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

    private ObservableList<Auto> getAuto() {
        ObservableList<Auto> autoList = FXCollections.observableArrayList();
        ArrayList<Auto> AutoList = (ArrayList<Auto>) Connect.client.readObject();
        System.out.println(AutoList);
        autoList.addAll(AutoList);
        return autoList;
    }
}



