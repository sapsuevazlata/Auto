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
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import util.Dialog;

import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.ResourceBundle;

public class DeleteBuyController implements Initializable {

    @FXML
    private Button BackToMain;


    @FXML
    private Button DeleteBuy;

    @FXML
    private TableView<Auto> autoBuyTable;

    @FXML
    private TableColumn<Auto, String> colorColumn;

    @FXML
    private TableColumn<Auto, String> costColumn;

    @FXML
    private TableColumn<Auto, String> markaColumn;

    @FXML
    private TextField model;

    @FXML
    private TableColumn<Auto, String> modelColumn;

    @FXML
    private TableColumn<Auto, String> statusColumn;

    @FXML
    private TableColumn<Auto, String> typeColumn;

    @FXML
    private TableColumn<Auto, String> yearColumn;

    ObservableList<Auto> AutoList = FXCollections.observableArrayList();
    ObservableList<Auto> boughtAutoList = FXCollections.observableArrayList();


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
    void deleteBuy(ActionEvent event) throws IOException {
        if (checkInput()) {
            Dialog.showAlertWithNullInput();
            return;
        }

        Auto auto = new Auto();
        auto.setModel(model.getText());
        Connect.client.sendMessage("deleteBuy");
        Connect.client.sendObject(auto);
        System.out.println("Запись отправлена");

        try {
            String mes = Connect.client.readMessage();
            System.out.println(mes);
            if (mes.equals("OK")) {
                Dialog.correctOperation();
                updateAutoTable();
            } else {
                Dialog.showAlertWithData("Авто с указанной моделью не найдено");
            }
        } catch (IOException ex) {
            System.out.println("Error in reading");
            Dialog.showAlertWithData("Ошибка связи с сервером");
        }
    }

    private void updateAutoTable() {
        try {
            String currentLogin = CurrentUser.getLogin();
            if (currentLogin == null) {
                Dialog.showAlert("Ошибка", "Требуется авторизация!");
                return;
            }
            Connect.client.sendMessage("showBoughtAutos");
            Connect.client.sendObject(currentLogin);
            ArrayList<Auto> updatedList = (ArrayList<Auto>) Connect.client.readObject();


            autoBuyTable.getItems().setAll(updatedList);
            autoBuyTable.refresh();
        } catch (Exception ex) {
            System.out.println("Ошибка при обновлении таблицы: " + ex.getMessage());
        }
    }

    private boolean checkInput() {
        try {
            return model.getText().equals("");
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
        autoBuyTable.setItems(getAuto());

    }

    private ObservableList<Auto> getAuto() {
        ObservableList<Auto> boughtAutoList = FXCollections.observableArrayList();
        ArrayList<Auto> AutoBuyList = (ArrayList<Auto>) Connect.client.readObject();
        System.out.println(AutoBuyList);
        boughtAutoList.addAll(AutoBuyList);
        return boughtAutoList;
    }
}