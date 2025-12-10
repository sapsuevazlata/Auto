package DB;

import Autosalon.Auto;
import Autosalon.TestDrive;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SQLAuto implements ISQLAuto {
    private static SQLAuto instance;
    private ConnectionDB dbConnection;

    private SQLAuto() throws SQLException, ClassNotFoundException {
        dbConnection = ConnectionDB.getInstance();
    }

    public static synchronized SQLAuto getInstance() throws SQLException, ClassNotFoundException {
        if (instance == null) {
            instance = new SQLAuto();
        }
        return instance;
    }

    public ArrayList<Auto> getAuto() {
        String query = "SELECT id_auto, marka, model, god_vypuska, cvet, tip_topliva, cena, status FROM Auto";
        ArrayList<String[]> result = dbConnection.getArrayResult(query);
        ArrayList<Auto> autoList = new ArrayList<>();

        for (String[] items : result) {
            Auto auto = new Auto();
            auto.setId_auto(Integer.parseInt(items[0]));
            auto.setMarka(items[1]);
            auto.setModel(items[2]);
            auto.setGod_vypuska(items[3]);
            auto.setCvet(items[4]);
            auto.setTip_topliva(items[5]);
            auto.setCena(items[6]);
            auto.setStatus(items[7]);
            autoList.add(auto);
        }
        return autoList;
    }

    public boolean changeAuto(Auto obj) {
        String proc = "{call change_auto(?,?,?,?,?,?,?,?)}";
        try (CallableStatement callableStatement = ConnectionDB.getInstance().getConnection().prepareCall(proc)) {
            callableStatement.setString(1, obj.getLastModel());
            callableStatement.setString(2, obj.getMarka());
            callableStatement.setString(3, obj.getModel());
            callableStatement.setString(4, obj.getGod_vypuska());
            callableStatement.setString(5, obj.getCvet());
            callableStatement.setString(6, obj.getTip_topliva());
            callableStatement.setString(7, obj.getCena());
            callableStatement.setString(8, obj.getStatus());
            callableStatement.execute();
        } catch (SQLIntegrityConstraintViolationException e) {
            System.out.println("ошибка");
            return false;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
        return true;
    }

    public boolean payTestDrive(TestDrive testDrive) {
        String query = "UPDATE testdrive t JOIN auto a ON t.id_auto = a.id_auto " +
                "SET t.pay = ? " +
                "WHERE a.model = ? AND t.day = ?";
        try (PreparedStatement stmt = dbConnection.getPreparedStatement(query)) {
            stmt.setString(1, testDrive.getPay());
            stmt.setString(2, testDrive.getModel());
            stmt.setString(3, testDrive.getDay());
            int updatedRows = stmt.executeUpdate();
            return updatedRows > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } catch (ClassNotFoundException e) {
            throw new RuntimeException(e);
        }
    }

    public ArrayList<TestDrive> getTestDriveStats() {
        String str = "SELECT SUM(CASE WHEN pay = 'оплачено' THEN 1 ELSE 0 END) as paid, " +
                "SUM(CASE WHEN pay = 'не оплачено' THEN 1 ELSE 0 END) as unpaid FROM testdrive";
        ArrayList<String[]> result = dbConnection.getArrayResult(str);
        ArrayList<TestDrive> statsList = new ArrayList<>();
        for (String[] items : result) {
            TestDrive stat = new TestDrive();
            stat.setPaidCount(Integer.parseInt(items[0]));
            stat.setUnpaidCount(Integer.parseInt(items[1]));
            statsList.add(stat);
        }
        return statsList;
    }

    public boolean deleteAuto(Auto obj) {
        String proc = "{call delete_auto(?, ?)}";
        try (Connection conn = ConnectionDB.getInstance().getConnection();
             CallableStatement callableStatement = conn.prepareCall(proc)) {

            String model = obj.getModel();
            System.out.println("Пытаемся удалить авто с моделью: " + model);

            callableStatement.setString(1, model.toLowerCase());
            callableStatement.registerOutParameter(2, Types.INTEGER);

            callableStatement.execute();

            int rowsAffected = callableStatement.getInt(2);
            System.out.println("Удалено строк: " + rowsAffected);

            return rowsAffected > 0;

        } catch (SQLException | ClassNotFoundException e) {
            System.out.println("Ошибка при удалении авто: " + e.getMessage());
            return false;
        }
    }

    public boolean deleteBuy(Auto obj) {
        String proc = "{call delete_buy(?)}";
        try (CallableStatement callableStatement = ConnectionDB.getInstance().getConnection().prepareCall(proc)) {
            callableStatement.setString(1, obj.getModel());
            int affectedRows = callableStatement.executeUpdate();
            return affectedRows > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public ArrayList<Auto> sort(String sortType) {
        String orderBy = sortType.equals("По цене") ? "cena" : "god_vypuska";
        String str = "SELECT id_auto, marka, model, god_vypuska, cvet, tip_topliva, cena, status " +
                "FROM Auto ORDER BY " + orderBy;

        ArrayList<String[]> result = dbConnection.getArrayResult(str);
        ArrayList<Auto> autoList = new ArrayList<>();
        for (String[] items : result) {
            Auto auto = new Auto();
            auto.setId_auto(Integer.parseInt(items[0]));
            auto.setMarka(items[1]);
            auto.setModel(items[2]);
            auto.setGod_vypuska(items[3]);
            auto.setCvet(items[4]);
            auto.setTip_topliva(items[5]);
            auto.setCena(items[6]);
            auto.setStatus(items[7]);
            autoList.add(auto);
        }
        return autoList;
    }

    public ArrayList<Auto> filterByMarka(Auto a) {
        String sql = "SELECT id_auto, marka, model, god_vypuska, cvet, tip_topliva, cena, status " +
                "FROM Auto WHERE marka LIKE '%" + a.getMarka() + "%'";
        ArrayList<String[]> result = dbConnection.getArrayResult(sql);
        ArrayList<Auto> autoList = new ArrayList<>();

        for (String[] items : result) {
            Auto auto = new Auto();
            auto.setId_auto(Integer.parseInt(items[0]));
            auto.setMarka(items[1]);
            auto.setModel(items[2]);
            auto.setGod_vypuska(items[3]);
            auto.setCvet(items[4]);
            auto.setTip_topliva(items[5]);
            auto.setCena(items[6]);
            auto.setStatus(items[7]);
            autoList.add(auto);
        }
        return autoList;
    }

    public ArrayList<Auto> filterByLetterRange(String fromLetter, String toLetter) {
        String sql = "SELECT id_auto, marka, model, god_vypuska, cvet, tip_topliva, cena, status " +
                "FROM Auto WHERE UPPER(SUBSTRING(model, 1, 1)) BETWEEN '" + fromLetter.toUpperCase() +
                "' AND '" + toLetter.toUpperCase() + "' ORDER BY marka";
        ArrayList<String[]> result = dbConnection.getArrayResult(sql);
        ArrayList<Auto> autoList = new ArrayList<>();

        for (String[] items : result) {
            Auto auto = new Auto();
            auto.setId_auto(Integer.parseInt(items[0]));
            auto.setMarka(items[1]);
            auto.setModel(items[2]);
            auto.setGod_vypuska(items[3]);
            auto.setCvet(items[4]);
            auto.setTip_topliva(items[5]);
            auto.setCena(items[6]);
            auto.setStatus(items[7]);
            autoList.add(auto);
        }
        return autoList;
    }

    public ArrayList<Auto> find(Auto a) {
        String str = "SELECT id_auto, marka, model, god_vypuska, cvet, tip_topliva, cena, status " +
                "FROM Auto WHERE model = '" + a.getModel() + "'";
        ArrayList<String[]> result = dbConnection.getArrayResult(str);
        ArrayList<Auto> autoList = new ArrayList<>();
        for (String[] items : result) {
            Auto auto = new Auto();
            auto.setId_auto(Integer.parseInt(items[0]));
            auto.setMarka(items[1]);
            auto.setModel(items[2]);
            auto.setGod_vypuska(items[3]);
            auto.setCvet(items[4]);
            auto.setTip_topliva(items[5]);
            auto.setCena(items[6]);
            auto.setStatus(items[7]);
            autoList.add(auto);
        }
        return autoList;
    }

    public ArrayList<Auto> getAllBoughtAutos(String userLogin) {
        if (userLogin == null || userLogin.trim().isEmpty()) {
            System.out.println("[ОШИБКА] Логин не передан");
            return new ArrayList<>();
        }

        String sql = "SELECT a.id_auto, a.marka, a.model, a.god_vypuska, a.cvet, a.tip_topliva, a.cena, a.status " +
                "FROM buy b JOIN auto a ON b.id_auto = a.id_auto WHERE b.user_login = '" + userLogin.replace("'", "''") + "'";

        System.out.println("Выполняем запрос: " + sql);
        ArrayList<String[]> result = dbConnection.getArrayResult(sql);
        ArrayList<Auto> boughtAutoList = new ArrayList<>();

        for (String[] items : result) {
            Auto auto = new Auto();
            auto.setId_auto(Integer.parseInt(items[0]));
            auto.setMarka(items[1]);
            auto.setModel(items[2]);
            auto.setGod_vypuska(items[3]);
            auto.setCvet(items[4]);
            auto.setTip_topliva(items[5]);
            auto.setCena(items[6]);
            auto.setStatus(items[7]);
            boughtAutoList.add(auto);
        }

        System.out.println("Найдено записей: " + boughtAutoList.size());
        return boughtAutoList;
    }

    public boolean checkIfAlreadyBought(String model, String userLogin) {
        String query = "SELECT COUNT(*) FROM buy b JOIN auto a ON b.id_auto = a.id_auto " +
                "WHERE a.model = ? AND b.user_login = ?";
        try (PreparedStatement stmt = dbConnection.getPreparedStatement(query)) {
            stmt.setString(1, model);
            stmt.setString(2, userLogin);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } catch (ClassNotFoundException e) {
            throw new RuntimeException(e);
        }
        return false;
    }

    public ArrayList<Auto> findBuy(Auto a) {
        String str = "SELECT id_auto, marka, model, god_vypuska, cvet, tip_topliva, cena, status " +
                "FROM Auto WHERE model = '" + a.getModel() + "'";
        ArrayList<String[]> result = dbConnection.getArrayResult(str);
        ArrayList<Auto> autoList = new ArrayList<>();
        for (String[] items : result) {
            Auto auto = new Auto();
            auto.setId_auto(Integer.parseInt(items[0]));
            auto.setMarka(items[1]);
            auto.setModel(items[2]);
            auto.setGod_vypuska(items[3]);
            auto.setCvet(items[4]);
            auto.setTip_topliva(items[5]);
            auto.setCena(items[6]);
            auto.setStatus(items[7]);
            autoList.add(auto);
        }
        return autoList;
    }

    public boolean insertBuy(Auto obj, String userLogin) {
        String proc = "{call insert_buy(?,?)}";
        try (CallableStatement callableStatement = ConnectionDB.getInstance().getConnection().prepareCall(proc)) {
            callableStatement.setInt(1, obj.getId_auto());
            callableStatement.setString(2, userLogin);
            int rowsAffected = callableStatement.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLIntegrityConstraintViolationException e) {
            System.out.println("ошибка");
            return false;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean insert(Auto obj) {
        String proc = "{call insert_auto(?,?,?,?,?,?,?)}";
        try (CallableStatement callableStatement = ConnectionDB.getInstance().getConnection().prepareCall(proc)) {
            callableStatement.setString(1, obj.getMarka());
            callableStatement.setString(2, obj.getModel());
            callableStatement.setString(3, obj.getGod_vypuska());
            callableStatement.setString(4, obj.getCvet());
            callableStatement.setString(5, obj.getTip_topliva());
            callableStatement.setString(6, obj.getCena());
            callableStatement.setString(7, obj.getStatus());
            callableStatement.execute();
        } catch (SQLIntegrityConstraintViolationException e) {
            System.out.println("ошибка");
            return false;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
        return true;
    }

    public boolean checkIfModelTimeTaken(String model, String day) {
        String query = "SELECT COUNT(*) FROM testdrive t " +
                "JOIN auto a ON t.id_auto = a.id_auto " +
                "WHERE a.model = ? AND t.day = ?";
        try (PreparedStatement stmt = dbConnection.getPreparedStatement(query)) {
            stmt.setString(1, model);
            stmt.setString(2, day);
            ResultSet rs = stmt.executeQuery();
            return rs.next() && rs.getInt(1) > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } catch (ClassNotFoundException e) {
            throw new RuntimeException(e);
        }
    }

    public boolean checkIfUserModelTime(String userLogin, String model, String day) {
        String query = "SELECT COUNT(*) FROM testdrive t " +
                "JOIN auto a ON t.id_auto = a.id_auto " +
                "WHERE t.user_login = ? AND a.model = ? AND t.day = ?";
        try (PreparedStatement stmt = dbConnection.getPreparedStatement(query)) {
            stmt.setString(1, userLogin);
            stmt.setString(2, model);
            stmt.setString(3, day);
            ResultSet rs = stmt.executeQuery();
            return rs.next() && rs.getInt(1) > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } catch (ClassNotFoundException e) {
            throw new RuntimeException(e);
        }
    }


    public boolean insertTestDrive(Auto auto, String userLogin, String phone, String day) {
        String query = "INSERT INTO testdrive (user_login, phone_number, day, status, time, pay, id_auto) " +
                "VALUES (?, ?, ?, 'ожидание', 'не установлено', 'не оплачено', ?)";
        try (PreparedStatement stmt = dbConnection.getPreparedStatement(query)) {
            stmt.setString(1, userLogin);
            stmt.setString(2, phone);
            stmt.setString(3, day);
            stmt.setInt(4, auto.getId_auto());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } catch (ClassNotFoundException e) {
            throw new RuntimeException(e);
        }
    }


    public ArrayList<TestDrive> getUserTestDrives(String userLogin) {
        String query = "SELECT t.id, t.phone_number, t.day, t.status, t.time, t.pay, " +
                "a.marka, a.model, a.god_vypuska " +
                "FROM testdrive t JOIN auto a ON t.id_auto = a.id_auto " +
                "WHERE t.user_login = ?";
        ArrayList<TestDrive> drives = new ArrayList<>();

        try (PreparedStatement stmt = dbConnection.getPreparedStatement(query)) {
            stmt.setString(1, userLogin);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                TestDrive td = new TestDrive();
                td.setId(rs.getInt("id"));
                td.setPhoneNumber(rs.getString("phone_number"));
                td.setDay(rs.getString("day"));
                td.setStatus(rs.getString("status"));
                td.setTime(rs.getString("time"));
                td.setPay(rs.getString("pay"));

                // Данные об автомобиле
                td.setMarka(rs.getString("marka"));
                td.setModel(rs.getString("model"));
                td.setGod_vypuska(rs.getString("god_vypuska"));

                drives.add(td);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } catch (ClassNotFoundException e) {
            throw new RuntimeException(e);
        }
        return drives;
    }

    public ArrayList<TestDrive> getUserTestDrives() {
        String query = "SELECT t.id, t.phone_number, t.day, t.status, t.time, t.pay, " +
                "a.marka, a.model, a.god_vypuska " +
                "FROM testdrive t JOIN auto a ON t.id_auto = a.id_auto";
        ArrayList<TestDrive> drives = new ArrayList<>();

        try (PreparedStatement stmt = dbConnection.getPreparedStatement(query)) {
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                TestDrive td = new TestDrive();
                td.setId(rs.getInt("id"));
                td.setPhoneNumber(rs.getString("phone_number"));
                td.setDay(rs.getString("day"));
                td.setStatus(rs.getString("status"));
                td.setTime(rs.getString("time"));
                td.setPay(rs.getString("pay"));

                // Данные об автомобиле
                td.setMarka(rs.getString("marka"));
                td.setModel(rs.getString("model"));
                td.setGod_vypuska(rs.getString("god_vypuska"));

                drives.add(td);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } catch (ClassNotFoundException e) {
            throw new RuntimeException(e);
        }
        return drives;
    }

    public boolean approvalTestDrive(TestDrive testDrive) {
        String query = "UPDATE testdrive t JOIN auto a ON t.id_auto = a.id_auto " +
                "SET t.time = ?, t.status = ? " +
                "WHERE a.model = ? AND t.day = ?";
        try (PreparedStatement stmt = dbConnection.getPreparedStatement(query)) {
            stmt.setString(1, testDrive.getTime());
            stmt.setString(2, testDrive.getStatus());
            stmt.setString(3, testDrive.getModel());
            stmt.setString(4, testDrive.getDay());
            int updatedRows = stmt.executeUpdate();
            return updatedRows > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } catch (ClassNotFoundException e) {
            throw new RuntimeException(e);
        }
    }
}