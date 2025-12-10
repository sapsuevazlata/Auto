package Controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import util.Dialog;
import util.WindowChanger;

import java.io.IOException;

public class BonusController {

    @FXML
    private Button ChooseButton;

    @FXML
    private ComboBox<String> bonus = new ComboBox();

    @FXML
    void chooseButton(ActionEvent event) throws IOException {
        if (checkInput())
            Dialog.showAlertWithNullInput();
        else {
            WindowChanger.changeWindow(getClass(), ChooseButton, "bonusQR.fxml", "", false);
        }
    }

    @FXML
    void initialize() {
        bonus.getItems().addAll(
                "Авточехлы",
                "Автоковрик",
                "Рамка для номеров",
                "Моторное масло" );
    }

    private boolean checkInput() {
        try {
            return bonus.getValue().equals("") ;
        }
        catch (Exception e) {
            System.out.println("Error");
            return true;
        }
    }
}
