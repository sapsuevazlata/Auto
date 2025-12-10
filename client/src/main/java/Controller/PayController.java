package Controller;

import Autosalon.TestDrive;
import ClientWork.Connect;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import util.Dialog;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

import static util.Dialog.*;

public class PayController  implements Initializable {

    @FXML
    private Button BackToMain;

    @FXML
    private Button CheckPay;

    @FXML
    private TextField idauto;

    @FXML
    private ComboBox<String> day = new ComboBox();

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
    void checkPay(ActionEvent event) {
        String model = idauto.getText().trim();
        String selectedDay = day.getValue();

        if (checkInput()) {
            Dialog.showAlertWithNullInput();
            return;
        }

        TestDrive testDrive = new TestDrive();
        testDrive.setModel(model);
        testDrive.setDay(selectedDay);
        testDrive.setPay("оплачено");

        Connect.client.sendMessage("payTestDrive");
        Connect.client.sendObject(testDrive);

        String response = (String) Connect.client.readObject();

        if ("OK".equals(response)) {
            correctOperation();
        } else {
            showAlertWithData("Нет данных для отчета");
        }
    }



    private boolean checkInput() {
        try {
            return idauto.getText().equals("")||  day.getValue().equals("");
        }
        catch (Exception e) {
            System.out.println("Error");
            return true;
        }
    }

     @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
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

}
