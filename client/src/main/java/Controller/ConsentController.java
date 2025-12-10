package Controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.stage.Stage;

import java.io.IOException;

public class ConsentController {

    @FXML
    private Button Send;


    @FXML
    private CheckBox agreeCheckBox;

    @FXML
    public void initialize() {
        Send.setDisable(true);

        agreeCheckBox.selectedProperty().addListener((observable, oldValue, newValue) -> {
            Send.setDisable(!newValue);
        });
    }

    @FXML
    void send(ActionEvent event) {
        Send.getScene().getWindow().hide();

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


}
