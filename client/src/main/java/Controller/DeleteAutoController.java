package Controller;

import Autosalon.Auto;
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

import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.ResourceBundle;

public class DeleteAutoController implements Initializable {

    @FXML
    private Button BackToMain;

    @FXML
    private TableView<Auto> autoTable;

    @FXML
    private TableColumn<Auto, String> colorColumn;

    @FXML
    private TableColumn<Auto, String> costColumn;

    @FXML
    private Button deleteButton;

    @FXML
    private TextField idauto;

    @FXML
    private TableColumn<Auto, String> markaColumn;

    @FXML
    private TableColumn<Auto, String> modelColumn;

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
        loader.setLocation(getClass().getResource("/autoWork.fxml"));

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
    void deleteAuto(ActionEvent event) {
        if (checkInput())
            Dialog.showAlertWithNullInput();
        else {
            Auto auto = new Auto();
            auto.setModel(idauto.getText());
            Connect.client.sendMessage("deleteAuto");
            Connect.client.sendObject(auto);
            System.out.println("Запись отправлена");

            String mes = "";
            try {
                mes = Connect.client.readMessage();
            } catch (IOException ex) {
                System.out.println("Error in reading");
            }
            System.out.println(mes);
            if (mes.equals("Ошибка при удалении авто"))
                Dialog.showAlertWithData("Нет данных для отчета");
            else {
                Dialog.correctOperation();
            }
        }

        try {
            Connect.client.sendMessage("showAuto");
            ArrayList<Auto> updatedList = (ArrayList<Auto>) Connect.client.readObject();

            autoTable.getItems().clear();
            autoTable.getItems().addAll(updatedList);
            autoTable.refresh();
        } catch (Exception ex) {
            System.out.println("Error updating table: " + ex.getMessage());
        }
    }

    private boolean checkInput() {
        try {
            return idauto.getText().equals("");
        }
        catch (Exception e) {
            System.out.println("Error");
            return true;
        }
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
    }

    private ObservableList<Auto> getAuto() {
        ObservableList<Auto> autoList = FXCollections.observableArrayList();
        ArrayList<Auto> AutoList = (ArrayList<Auto>) Connect.client.readObject();
        System.out.println(AutoList);
        autoList.addAll(AutoList);
        return autoList;
    }

}
