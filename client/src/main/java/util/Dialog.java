package util;

import javafx.scene.control.Alert;

public class Dialog {

    static public void showAlertWithNullInput(){
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Ошибка");
        alert.setHeaderText("Ошибка: Ввод данных");
        alert.setContentText("Заполните пустые поля");
        alert.showAndWait();
    }

    static public void showAlertWithExistLogin(){
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Ошибка");
        alert.setHeaderText("Ошибка: Регистрация/Добавление");
        alert.setContentText("Такой пользователь/Авто уже существует");
        alert.showAndWait();
    }

    static public void showAlertWithExist() {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Ошибка");
        alert.setHeaderText("Ошибка: Покупка");
        alert.setContentText("Такая модель авто уже есть в списке");
        alert.showAndWait();
    }

    static public void showAlertWithNoLogin(){
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Ошибка");
        alert.setHeaderText("Ошибка: Введите правильно логин или пароль");
        alert.setContentText("Такой пользователь не найден в системе");
        alert.showAndWait();
    }



    static public void showAlertWithData(String нетДанныхДляОтчета){
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Ошибка");
        alert.setHeaderText("Ошибка: Сбой задачи");
        alert.setContentText("Проверьте введённые параметры");
        alert.showAndWait();
    }

    static public void correctOperation(){
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Correct");
        alert.setHeaderText("");
        alert.setContentText("Операция прошла успешно");
        alert.showAndWait();
    }


    static public void showAlertWithNoAuto(){
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Ошибка");
        alert.setHeaderText("Ошибка: Введите правильно модель");
        alert.setContentText("Такой автомобиль не найден а системе");
        alert.showAndWait();
    }

    public static void showInformationDialog(String успех, String s) {
    }

    public static void showErrorDialog(String ошибка, String s) {
    }

    public static void showAlert(String ошибка, String s) {

    }

    public static void showAlertWithMessage(String s) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Ошибка");
        alert.setHeaderText("Ошибка: Пароль должен содержать минимум 8 символов");
        alert.setContentText("Проверьте введённые параметры");
        alert.showAndWait();
    }
}
