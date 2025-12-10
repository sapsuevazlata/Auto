package Controller;

import ClientWork.Connect;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Side;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.chart.PieChart;
import javafx.scene.control.Button;
import javafx.stage.Stage;
import util.Dialog;

import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.AbstractMap;
import java.util.ArrayList;


public class ProfitController {

    @FXML
    private Button BackToMain;

    @FXML
    private Button Save;

    @FXML
    private PieChart testDriveDiagr;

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
    void save(ActionEvent event) {
        try {
            Connect.client.sendMessage("writeReceiveReport");
            String response = Connect.client.readMessage();

            if (response.startsWith("ERROR:")) {
                Dialog.showAlertWithData(response.substring(6));
            } else if (response.equals("EMPTY")) {
                Dialog.showAlertWithData("Нет данных для отчета");
            } else {
                // Создаем файл прямо в рабочей директории
                String fileName = "profit_report.txt";

                // Записываем данные в файл (существующий файл будет перезаписан)
                try (PrintWriter writer = new PrintWriter(fileName, StandardCharsets.UTF_8)) {
                    writer.write(response);
                }

                Dialog.correctOperation();
                System.out.println("Отчет сохранен в файл: " + new File(fileName).getAbsolutePath());
            }
        } catch (IOException ex) {
            Dialog.showAlertWithData("Ошибка: " + ex.getMessage());
            ex.printStackTrace();
        }
    }

    @FXML
    void initialize() {
        Connect.client.sendMessage("getTestDriveStats");
        ArrayList<AbstractMap.SimpleEntry<String, Integer>> data
                = (ArrayList<AbstractMap.SimpleEntry<String, Integer>>) Connect.client.readObject();

        ObservableList<PieChart.Data> pieChartData = FXCollections.observableArrayList();
        for (AbstractMap.SimpleEntry<String, Integer> point: data) {
            pieChartData.add(new PieChart.Data(point.getKey(), point.getValue()));
        }

        testDriveDiagr.setData(pieChartData);
        testDriveDiagr.setLegendSide(Side.LEFT);

        // Опционально: настройка цветов
        testDriveDiagr.getData().get(0).getNode().setStyle("-fx-pie-color: #4CAF50;"); // Зеленый для оплаченных
        testDriveDiagr.getData().get(1).getNode().setStyle("-fx-pie-color: #F44336;"); // Красный для неоплаченных
    }

}
