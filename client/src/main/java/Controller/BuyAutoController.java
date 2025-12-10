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
import util.WindowChanger;

import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.ResourceBundle;
import java.util.logging.Level;
import java.util.logging.Logger;

public class BuyAutoController implements Initializable {

    @FXML
    private Button BackToMain;


    @FXML
    private Button ShowAuto;


    @FXML
    private Button Buy;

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
    void showAuto(ActionEvent event) throws IOException {
        Connect.client.sendMessage("showAuto");
        WindowChanger.changeWindow(getClass(), ShowAuto, "autoInformation.fxml", "", false);
    }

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
    void buy(ActionEvent event) throws IOException {
        if (model.getText().isEmpty()) {
            Dialog.showAlertWithNullInput();
        } else {
            Connect.client.sendMessage("findBuyAuto");
            Auto au = new Auto();
            au.setModel(model.getText());

            String currentUserLogin = CurrentUser.getLogin();

            Connect.client.sendObject(au);
            Connect.client.sendObject(currentUserLogin);

            try {
                ArrayList<Auto> foundAutos = (ArrayList<Auto>) Connect.client.readObject();
                System.out.println(foundAutos);
                updateAutoTable();

                if (!foundAutos.isEmpty()) {
                    // Проверяем, не купил ли уже пользователь этот автомобиль ДО добавления
                    Connect.client.sendMessage("checkAlreadyBought");
                    Connect.client.sendObject(au.getModel());
                    Connect.client.sendObject(currentUserLogin);

                    boolean alreadyBought = (boolean) Connect.client.readObject();

                    if (!alreadyBought) {
                        // Если не куплен - добавляем и открываем бонусы
                        Connect.client.sendMessage("addBuyAuto");
                        Connect.client.sendObject(foundAutos.get(0));
                        Connect.client.sendObject(currentUserLogin);

                        boolean addedSuccessfully = (boolean) Connect.client.readObject();
                        if (addedSuccessfully) {
                            System.out.println("Автомобиль добавлен в таблицу buy: " + foundAutos.get(0));
                            updateAutoTable();
                            WindowChanger.changeWindow(getClass(), Buy, "bonus.fxml", "", true);
                        } else {
                            System.out.println("Ошибка при добавлении автомобиля");

                        }
                    } else {
                        System.out.println("Этот автомобиль уже был куплен.");
                        Dialog.showAlertWithExist();
                    }
                } else {
                    System.out.println("Автомобили не найдены.");
                    Dialog.showAlertWithNoAuto();
                }
            } catch (Exception ex) {
                Logger.getLogger(AutoInformationController.class.getName()).log(Level.SEVERE, null, ex);
            }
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

            // Очищаем и обновляем таблицу
            autoBuyTable.getItems().setAll(updatedList); // Используем setAll вместо clear+addAll
            autoBuyTable.refresh();
        } catch (Exception ex) {
            System.out.println("Ошибка при обновлении таблицы: " + ex.getMessage());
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