package Controller;

import java.io.IOException;
import java.net.URL;
import java.util.*;
import java.util.logging.Level;
import java.util.logging.Logger;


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
import javafx.scene.control.*;
import javafx.stage.Stage;
import util.Dialog;

public class AutoInformationController implements Initializable{

    @FXML
    private Button BackToMain;

    @FXML
    private Button searchButton;

    @FXML
    private Button AutoCalone512;

    @FXML
    private Button FilterAutosByLetterRange;

    @FXML
    private TableView<Auto> autoTable;

    @FXML
    private TableColumn<Auto, String> colorColumn;

    @FXML
    private TableColumn<Auto, String> costColumn;

    @FXML
    private TableColumn<Auto, Integer> idColumn;

    @FXML
    private ComboBox<String> sortBox;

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
    private TextField marka;

    @FXML
    private Button sortButton;

    @FXML
    private TextField model;

    @FXML
    private ComboBox<String> fromLetterCombo;
    @FXML
    private ComboBox<String> toLetterCombo;

    ObservableList<Auto> AutoList = FXCollections.observableArrayList();

    @FXML
    void sortAuto(ActionEvent event)
    {
        try {
            String sortType = sortBox.getValue();
            Connect.client.sendMessage("sortAuto");
            Connect.client.sendObject(sortType);

            AutoList.clear();
            ArrayList<Auto> sortedList = (ArrayList<Auto>) Connect.client.readObject();
            AutoList.addAll(sortedList);
            autoTable.setItems(AutoList);

        } catch (Exception ex) {
            Logger.getLogger(AutoInformationController.class.getName()).log(Level.SEVERE, null, ex);
        }
    }


    @FXML
    void backToMain(ActionEvent event) {
        BackToMain.getScene().getWindow().hide();

        FXMLLoader loader = new FXMLLoader();

        String fxmlPath;
        if (Objects.equals(Connect.role, "user")) {
            fxmlPath = "/menuClient.fxml";
        } else  {
            fxmlPath = "/menuManager.fxml";
        }

        loader.setLocation(getClass().getResource(fxmlPath));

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
    void filterByMarka(ActionEvent event) {
        String markaPart = marka.getText().trim();

        if(markaPart.isEmpty()) {
            Dialog.showAlertWithNullInput();
            return;
        }

        try {
            Connect.client.sendMessage("filterByMarka");
            Auto filterAuto = new Auto();
            filterAuto.setMarka(markaPart);
            Connect.client.sendObject(filterAuto);

            AutoList.clear();
            ArrayList<Auto> filteredList = (ArrayList<Auto>) Connect.client.readObject();
            AutoList.addAll(filteredList);
            autoTable.setItems(AutoList);

        } catch (Exception ex) {
            Logger.getLogger(AutoInformationController.class.getName()).log(Level.SEVERE, null, ex);

        }
    }

    @FXML
    void filterAutosByLetterRange(ActionEvent event) {
        String fromLetter = fromLetterCombo.getValue();
        String toLetter = toLetterCombo.getValue();

        if (fromLetter == null || toLetter == null) {
            return;
        }

        try {
            Connect.client.sendMessage("filterAutosByLetter");
            Map<String, String> params = new HashMap<>();
            params.put("from", fromLetter);
            params.put("to", toLetter);
            Connect.client.sendObject(params);

            AutoList.clear();
            ArrayList<Auto> filteredList = (ArrayList<Auto>) Connect.client.readObject();
            AutoList.addAll(filteredList);
            autoTable.setItems(AutoList);

        } catch (Exception ex) {
            Logger.getLogger(AutoInformationController.class.getName()).log(Level.SEVERE, null, ex);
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
        sortBox.getItems().addAll("По году выпуска", "По цене");
        sortBox.setValue("По году выпуска");


            List<String> letters = new ArrayList<>();
            for (char c = 'a'; c <= 'z'; c++) {
                letters.add(String.valueOf(c));
            }

            fromLetterCombo.getItems().addAll(letters);
            toLetterCombo.getItems().addAll(letters);

            fromLetterCombo.setValue("a");
            toLetterCombo.setValue("z");


    }

    private ObservableList<Auto> getAuto() {
        ObservableList<Auto> autoList = FXCollections.observableArrayList();
        ArrayList<Auto> AutoList = (ArrayList<Auto>) Connect.client.readObject();
        System.out.println(AutoList);
        autoList.addAll(AutoList);
        return autoList;
    }


    @FXML
    void searchauto(ActionEvent event) {
        if(model.getText() == "")
            Dialog.showAlertWithNullInput();
        else {
            Connect.client.sendMessage("findAuto");
            Auto au = new Auto();
            au.setModel(model.getText());
            Connect.client.sendObject(au);
            try {
                AutoList.clear();
                ArrayList<Auto> autoList = (ArrayList<Auto>) Connect.client.readObject();
                System.out.println(autoList);
                AutoList.addAll(autoList);
                autoTable.setItems(AutoList);
            } catch (Exception ex) {
                Logger.getLogger(AutoInformationController.class.getName()).log(Level.SEVERE, null, ex);
            }
        }
    }

}
