package Controller;

import Autosalon.Auto;
import ClientWork.Connect;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import util.Dialog;
import util.WindowChanger;


import java.io.IOException;

public class ChangeAutoController {

    @FXML
    private Button BackToMain;

    @FXML
    private Button ShowManager;

    @FXML
    private TextField color;

    @FXML
    private ComboBox<String> year = new ComboBox();

    @FXML
    private ComboBox<String> status = new ComboBox();

    @FXML
    private ComboBox<String> cost = new ComboBox();

    @FXML
    private TextField marka;

    @FXML
    private TextField model;

    @FXML
    private Button changeButton;

    @FXML
    private TextField type;

    @FXML
    private TextField idAuto;

    @FXML
    void changeAuto(ActionEvent event) {
        if (checkInput())
            Dialog.showAlertWithNullInput();
        else {
            Auto auto = new Auto();
            auto.setLastModel(idAuto.getText());
            auto.setMarka(marka.getText());
            auto.setModel(model.getText());
            auto.setGod_vypuska(year.getValue());
            auto.setTip_topliva(type.getText());
            auto.setCvet(color.getText());
            auto.setCena(cost.getValue());
            auto.setStatus(status.getValue());
            Connect.client.sendMessage("changeAuto");
            Connect.client.sendObject(auto);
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
    }

    @FXML
    void initialize() {
        year.getItems().addAll(
                "2014",
                "2015",
                "2016",
                "2017",
                "2018",
                "2019",
                "2020",
                "2021",
                "2022",
                "2023",
                "2024",
                "2025"
        );

        cost.getItems().addAll(
                "10000",
                "15000",
                "20000",
                "22000",
                "25000",
                "30000"
        );

        status.getItems().addAll(
                "Доступна",
                "Скоро появится"
        );
    }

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
    void showAuto(ActionEvent event) throws IOException {
        Connect.client.sendMessage("showAuto");
        WindowChanger.changeWindow(getClass(), ShowManager, "autoInformation.fxml", "", false);
    }

    private boolean checkInput() {
        try {
            return idAuto.getText().equals("") ||marka.getText().equals("") || model.getText().equals("") ||
                    year.getValue().equals("") || type.getText().equals("")|| color.getText().equals("")|| cost.getValue().equals("");
        }
        catch (Exception e) {
            System.out.println("Error");
            return true;
        }
    }

}
