package ServerWork;

import DB.SQLFactory;
import Autosalon.*;

import java.io.*;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.SQLException;
import java.util.*;

public class Worker implements Runnable {
    protected Socket clientSocket = null;

    ObjectOutputStream soos;
    ObjectInputStream sois;
    public Worker(Socket clientSocket) {
        this.clientSocket = clientSocket;
    }

    @Override
    public void run() {
        try {

            soos = new ObjectOutputStream(clientSocket.getOutputStream());
            soos.flush();
            sois = new ObjectInputStream(clientSocket.getInputStream());
            while (true) {
                System.out.println("Получение команды от клиента...");
                String choice = sois.readObject().toString();
                System.out.println(choice);
                System.out.println("Команда получена");

                switch (choice) {
                    case "authorization" -> {
                        System.out.println("Выполняется авторизация пользователя....");
                        Authorization auth = (Authorization) sois.readObject();
                        System.out.println(auth.toString());

                        SQLFactory sqlFactory = new SQLFactory();

                        Role r = sqlFactory.getRole().getRole(auth);
                        System.out.println(r.toString());
                        if (r.getId() != 0 && r.getRole() != "") {
                            soos.writeObject("OK");
                            soos.writeObject(r);
                        } else
                            soos.writeObject("There is no data!");
                    }
                    case "showAdmin" -> {
                        System.out.println("Запрос к БД на получение информации об администраторе: " + clientSocket.getInetAddress().toString());
                        SQLFactory sqlFactory = new SQLFactory();
                        ArrayList<Admin> infList = sqlFactory.getAdmin().get();
                        System.out.println(infList.toString());
                        soos.writeObject(infList);
                    }

                    case "addManager" -> {
                        System.out.println("Запрос к БД на проверку пользователя(таблица teachers), клиент: " + clientSocket.getInetAddress().toString());
                        Manager manager = (Manager) sois.readObject();
                        System.out.println(manager.toString());

                        SQLFactory sqlFactory = new SQLFactory();

                        if (sqlFactory.getManagers().insert(manager)) {
                            soos.writeObject("OK");
                        } else {
                            soos.writeObject("Incorrect Data");
                        }

                    }

                    case "addAuto" -> {
                        System.out.println("Запрос к БД на проверку пользователя(таблица auto), клиент: " + clientSocket.getInetAddress().toString());
                        Auto auto = (Auto) sois.readObject();
                       System.out.println(auto.toString());

                        SQLFactory sqlFactory = new SQLFactory();

                        if (sqlFactory.getAutos().insert(auto)) {
                            soos.writeObject("OK");
                        } else {
                            soos.writeObject("Incorrect Data");
                        }

                   }

                    case "showManager" -> {
                        System.out.println("Запрос к БД на получение информации о менеджерах: " + clientSocket.getInetAddress().toString());
                        SQLFactory sqlFactory = new SQLFactory();
                        ArrayList<Manager> managerList = sqlFactory.getManagers().getManager();
                        System.out.println(managerList.toString());
                        soos.writeObject(managerList);
                    }

                    case "showUser" -> {
                        System.out.println("Запрос к БД на получение информации о пользователях: " + clientSocket.getInetAddress().toString());
                        SQLFactory sqlFactory = new SQLFactory();
                        ArrayList<User> userList = sqlFactory.getUsers().getUser();
                        System.out.println(userList.toString());
                        soos.writeObject(userList);
                    }

                    case "deleteManager" -> {

                        System.out.println("Выполняется удаление менеджера...");
                        Manager manager = (Manager) sois.readObject();
                        System.out.println(manager.toString());

                        SQLFactory sqlFactory = new SQLFactory();

                        if (sqlFactory.getManagers().deleteManager(manager)) {
                            soos.writeObject("OK");
                        } else {
                            soos.writeObject("Error delete manager");
                        }
                    }

                    case "findAuto" -> {
                        System.out.println("Запрос к БД на поиск авто: " + clientSocket.getInetAddress().toString());
                        Auto a = (Auto) sois.readObject();
                        System.out.println(a.toString());
                        SQLFactory sqlFactory = new SQLFactory();
                        ArrayList<Auto> auto = sqlFactory.getAutos().find(a);
                        System.out.println(auto.toString());
                        soos.writeObject(auto);
                    }



                    case "findBuyAuto" -> {
                        System.out.println("Запрос к БД на поиск авто: " + clientSocket.getInetAddress().toString());
                        Auto a = (Auto) sois.readObject();
                        String userLogin = (String) sois.readObject();
                        System.out.println(a.toString());
                        SQLFactory sqlFactory = new SQLFactory();
                        ArrayList<Auto> autoList = sqlFactory.getAutos().findBuy(a);
                        System.out.println(autoList);
                        soos.writeObject(autoList);
                    }

                    case "addBuyAuto" -> {
                        Auto autoToAdd = (Auto) sois.readObject();
                        String userLogin = (String) sois.readObject();
                        SQLFactory sqlFactory = new SQLFactory();
                        boolean added = sqlFactory.getAutos().insertBuy(autoToAdd, userLogin);
                        soos.writeObject(added);
                    }

                    case "checkAlreadyBought" -> {
                        String model = (String) sois.readObject();
                        String userLogin = (String) sois.readObject();
                        SQLFactory sqlFactory = new SQLFactory();
                        boolean alreadyBought = sqlFactory.getAutos().checkIfAlreadyBought(model, userLogin);
                        soos.writeObject(alreadyBought);
                    }

                    case "sortAuto" -> {
                        String sortType = (String) sois.readObject();
                        SQLFactory sqlFactory = new SQLFactory();
                        ArrayList<Auto> sortedAutos = sqlFactory.getAutos().sort(sortType);
                        soos.writeObject(sortedAutos);
                    }
                    case "filterAutosByLetter" -> {
                        Map<String, String> params = (Map<String, String>) sois.readObject();
                        SQLFactory sqlFactory = new SQLFactory();
                        ArrayList<Auto> filteredAutos = sqlFactory.getAutos().filterByLetterRange(
                                params.get("from"),
                                params.get("to")
                        );
                        soos.writeObject(filteredAutos);
                    }
                    case "filterByMarka" -> {
                        Auto a = (Auto) sois.readObject();
                        System.out.println("Фильтрация по марке: " + a.getMarka());
                        SQLFactory sqlFactory = new SQLFactory();
                        ArrayList<Auto> autos = sqlFactory.getAutos().filterByMarka(a);
                        soos.writeObject(autos);
                    }

                    case "deleteAuto" -> {

                        System.out.println("Выполняется удаление авто...");
                        Auto auto = (Auto) sois.readObject();
                        System.out.println(auto.toString());

                        SQLFactory sqlFactory = new SQLFactory();

                        if (sqlFactory.getAutos().deleteAuto(auto)) {
                            soos.writeObject("OK");
                        } else {
                            soos.writeObject("Ошибка при удалении авто");
                        }

                    }

                    case "findTestDriveAuto" -> {
                        Auto a = (Auto) sois.readObject();
                        SQLFactory sqlFactory = new SQLFactory();
                        ArrayList<Auto> autoList = sqlFactory.getAutos().findBuy(a);
                        soos.writeObject(autoList);
                    }

                    case "checkModelTimeTaken" -> {
                        String model = (String) sois.readObject();
                        String day = (String) sois.readObject();
                        SQLFactory sqlFactory = new SQLFactory();
                        boolean timeTaken = sqlFactory.getAutos().checkIfModelTimeTaken(model, day);
                        soos.writeObject(timeTaken);
                    }

                    case "checkUserModelTime" -> {
                        String model = (String) sois.readObject();
                        String day = (String) sois.readObject();
                        String userLogin = (String) sois.readObject();
                        SQLFactory sqlFactory = new SQLFactory();
                        boolean alreadySigned = sqlFactory.getAutos().checkIfUserModelTime(userLogin, model, day);
                        soos.writeObject(alreadySigned);
                    }

                    case "addTestDrive" -> {
                        Auto auto = (Auto) sois.readObject();
                        String userLogin = (String) sois.readObject();
                        String phone = (String) sois.readObject();
                        String day = (String) sois.readObject();

                        SQLFactory sqlFactory = new SQLFactory();
                        boolean success = sqlFactory.getAutos().insertTestDrive(auto, userLogin, phone, day);
                        soos.writeObject(success);
                    }

                    case "deleteBuy" -> {

                        System.out.println("Выполняется удаление авто...");
                        Auto auto = (Auto) sois.readObject();
                        System.out.println(auto.toString());

                        SQLFactory sqlFactory = new SQLFactory();

                        if (sqlFactory.getAutos().deleteBuy(auto)) {
                            soos.writeObject("OK");
                        } else {
                            soos.writeObject("Error delete auto");
                        }

                    }

                    case "changeManager" -> {
                        System.out.println("Запрос к БД на изменение пользователя(таблица manager), клиент: " + clientSocket.getInetAddress().toString());
                        Manager manager = (Manager) sois.readObject();
                        System.out.println(manager.toString());

                        SQLFactory sqlFactory = new SQLFactory();

                        if (sqlFactory.getManagers().changeManager(manager)) {
                            soos.writeObject("OK");
                        } else {
                            soos.writeObject("Incorrect Data");
                        }
                    }

                    case "changeAuto" -> {
                        System.out.println("Запрос к БД на изменение пользователя(таблица auto), клиент: " + clientSocket.getInetAddress().toString());
                        Auto auto = (Auto) sois.readObject();
                        System.out.println(auto.toString());

                        SQLFactory sqlFactory = new SQLFactory();

                        if (sqlFactory.getAutos().changeAuto(auto)) {
                            soos.writeObject("OK");
                        } else {
                            soos.writeObject("Incorrect Data");
                        }
                    }

                    case "changeAdmin" -> {
                        System.out.println("Запрос к БД на изменение пользователя(таблица manager), клиент: " + clientSocket.getInetAddress().toString());
                        Admin admin = (Admin) sois.readObject();
                        System.out.println(admin.toString());

                        SQLFactory sqlFactory = new SQLFactory();

                        if (sqlFactory.getAdmin().changeAdmin(admin)) {
                            soos.writeObject("OK");
                        } else {
                            soos.writeObject("Incorrect Data");
                        }
                    }
                    case "registrationClient" -> {
                        System.out.println("Запрос к БД на проверку пользователя (таблица students), клиент: " + clientSocket.getInetAddress().toString());
                        User user = (User) sois.readObject();
                        System.out.println(user.toString());

                        SQLFactory sqlFactory = new SQLFactory();
                        Role r = sqlFactory.getUsers().insert(user);
                        System.out.println((r.toString()));

                        if (r.getId() != 0 && !r.getRole().isEmpty()) {
                            soos.writeObject("OK");
                            soos.writeObject(r);
                        } else {
                            soos.writeObject("This user is already existed");
                        }
                    }

                    case "payTestDrive" -> {
                        try {
                            System.out.println("Запрос на изменение статуса тест-драйва, клиент: " + clientSocket.getInetAddress());
                            TestDrive testDrive = (TestDrive) sois.readObject();
                            System.out.println(testDrive.toString());

                            SQLFactory sqlFactory = new SQLFactory();

                            if (sqlFactory.getTestDrive().payTestDrive(testDrive)) {
                                soos.writeObject("OK");
                            } else {
                                soos.writeObject("Не удалось изменить статус тест-драйва");
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                            soos.writeObject("Ошибка сервера");
                        }
                    }


                    case "approvalTestDrive" -> {
                        try {
                            System.out.println("Запрос на изменение статуса тест-драйва, клиент: " + clientSocket.getInetAddress());
                            TestDrive testDrive = (TestDrive) sois.readObject();
                            System.out.println(testDrive.toString());

                            SQLFactory sqlFactory = new SQLFactory();

                            if (sqlFactory.getTestDrive().approvalTestDrive(testDrive)) {
                                soos.writeObject("OK");
                            } else {
                                soos.writeObject("Не удалось изменить статус тест-драйва");
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                            soos.writeObject("Ошибка сервера");
                        }
                    }

                    case "showAuto" -> {
                        System.out.println("Запрос к БД на получение информации о машинах: " + clientSocket.getInetAddress().toString());
                        SQLFactory sqlFactory = new SQLFactory();
                        ArrayList<Auto> autoList = sqlFactory.getAutos().getAuto();
                        System.out.println(autoList.toString());
                        soos.writeObject(autoList);
                    }


                    case "getTestDriveStats" -> {
                        System.out.println("Запрос в БД на получение статистики тест-драйвов");
                        SQLFactory sqlFactory = new SQLFactory();

                        ArrayList<TestDrive> stats = sqlFactory.getTestDrive().getTestDriveStats();

                        ArrayList<AbstractMap.SimpleEntry<String, Integer>> data = new ArrayList<>();
                        if (!stats.isEmpty()) {
                            TestDrive stat = stats.get(0);
                            data.add(new AbstractMap.SimpleEntry<>("Оплачено", stat.getPaidCount()));
                            data.add(new AbstractMap.SimpleEntry<>("Не оплачено", stat.getUnpaidCount()));
                        }

                        soos.writeObject(data);
                    }


                    case "writeReceiveReport" -> {
                        SQLFactory sqlFactory = new SQLFactory();
                        ArrayList<TestDrive> stats = sqlFactory.getTestDrive().getTestDriveStats();

                        if (stats.isEmpty()) {
                            soos.writeObject("EMPTY");
                        } else {
                            try {
                                // Создаем строковое представление данных
                                StringBuilder report = new StringBuilder();
                                report.append("Отчет по тест-драйвам\n");
                                report.append("=====================\n");
                                report.append(String.format("%-15s %-15s\n", "Оплачено", "Не оплачено"));
                                report.append("-----------------------------\n");

                                for (TestDrive t : stats) {
                                    report.append(String.format("%-15d %-15d\n",
                                            t.getPaidCount(), t.getUnpaidCount()));
                                }

                                // Отправляем как строку
                                soos.writeObject(report.toString());
                            } catch (Exception e) {
                                soos.writeObject("ERROR: " + e.getMessage());
                            }
                        }
                    }

                    case "showBoughtAutos" -> {
                        System.out.println("Запрос к БД на получение информации о купленных автомобилях: " + clientSocket.getInetAddress().toString());
                        String userLogin = (String) sois.readObject();
                        System.out.println("Запрос авто для пользователя: " + userLogin);

                        SQLFactory sqlFactory = new SQLFactory();
                        ArrayList<Auto> boughtAutoList = sqlFactory.getBuyAutos().getAllBoughtAutos(userLogin);

                        soos.writeObject(boughtAutoList);
                    }

                    case "showTestDrive" -> {
                        System.out.println("Запрос к БД на получение информации о купленных автомобилях: " + clientSocket.getInetAddress().toString());
                        String userLogin = (String) sois.readObject();
                        System.out.println("Запрос авто для пользователя: " + userLogin);

                        SQLFactory sqlFactory = new SQLFactory();
                        ArrayList<TestDrive> testDriveList = sqlFactory.getTestDrive().getUserTestDrives(userLogin);

                        soos.writeObject(testDriveList);
                    }

                    case "showTestDriveManager" -> {
                        System.out.println("Запрос к БД на получение информации о купленных автомобилях: " + clientSocket.getInetAddress().toString());


                        SQLFactory sqlFactory = new SQLFactory();
                        ArrayList<TestDrive> testDriveList = sqlFactory.getTestDrive().getUserTestDrives();

                        soos.writeObject(testDriveList);
                    }



                    case "deleteUser" -> {
                        System.out.println("Выполняется удаление менеджера...");
                        User user = (User) sois.readObject();
                        System.out.println(user.toString());

                        SQLFactory sqlFactory = new SQLFactory();

                        if (sqlFactory.getUsers().deleteUser(user)) {
                            soos.writeObject("OK");
                        } else {
                            soos.writeObject("Ошибка при удалении менеджера");
                        }
                    }
                    default -> {
                        System.out.println("Неизвестная команда: " + choice);
                        soos.writeObject("Unknown command");
                    }
                }
            }

        } catch (IOException | ClassNotFoundException | SQLException e) {
            System.out.println("Client disconnected.");
        }
    }
}
