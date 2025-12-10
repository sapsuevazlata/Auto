package DB;

import Autosalon.Manager;

import java.sql.*;
import java.util.ArrayList;

public class SQLManager implements ISQLManager {
    private static SQLManager instance;
    private ConnectionDB dbConnection;

    private SQLManager() throws SQLException, ClassNotFoundException {
        dbConnection = ConnectionDB.getInstance();
    }

    public static synchronized SQLManager getInstance() throws SQLException, ClassNotFoundException {
        if (instance == null) {
            instance = new SQLManager();
        }
        return instance;
    }



    public boolean deleteManager(Manager obj) {
        String proc = "{call delete_manager(?)}";
        try (CallableStatement callableStatement = ConnectionDB.getInstance().getConnection().prepareCall(proc)) {
            callableStatement.setString(1, obj.getLogin());
            callableStatement.execute();
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }

        return true;
    }


    @Override
    public boolean insert(Manager obj) {
        String proc = "{call insert_manager(?,?,?,?)}";
        Connection conn = null;
        CallableStatement callableStatement = null;

        try {
            // Получаем соединение
            conn = ConnectionDB.getInstance().getConnection();

            // Переподключение, если соединение закрыто
            if (conn == null || conn.isClosed()) {
                conn = ConnectionDB.getInstance().getNewConnection();
            }

            callableStatement = conn.prepareCall(proc);

            callableStatement.setString(1, obj.getFirstname());
            callableStatement.setString(2, obj.getLastname());
            callableStatement.setString(3, obj.getLogin());
            callableStatement.setString(4, obj.getPassword()); // пароль должен быть уже захеширован

            callableStatement.execute();
        } catch (SQLIntegrityConstraintViolationException e) {
            System.out.println("Менеджер с таким логином уже существует");
            return false;
        } catch (SQLException | ClassNotFoundException e) {
            e.printStackTrace();
            return false;
        } finally {
            try {
                if (callableStatement != null) callableStatement.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
            try {
                if (conn != null) conn.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }

        return true;
    }


    public boolean changeManager(Manager obj) {
        String proc = "{call change_manager(?,?,?,?,?)}";
        Connection conn = null;
        CallableStatement callableStatement = null;

        try {
            // Получаем соединение (как в вашем примере insert)
            conn = ConnectionDB.getInstance().getConnection();

            // Проверяем соединение
            if (conn == null || conn.isClosed()) {
                conn = ConnectionDB.getInstance().getNewConnection();
            }

            callableStatement = conn.prepareCall(proc);

            // Устанавливаем параметры (пароль уже должен быть хешированным)
            callableStatement.setString(1, obj.getLastlogin());
            callableStatement.setString(2, obj.getFirstname());
            callableStatement.setString(3, obj.getLastname());
            callableStatement.setString(4, obj.getLogin());
            callableStatement.setString(5, obj.getPassword()); // предполагается, что пароль уже хеширован

            callableStatement.execute();

        } catch (SQLIntegrityConstraintViolationException e) {
            System.out.println("Ошибка изменения менеджера: " + e.getMessage());
            return false;
        } catch (SQLException | ClassNotFoundException e) {
            e.printStackTrace();
            return false;
        } finally {
            // Закрываем ресурсы в том же порядке, что и в insert
            try {
                if (callableStatement != null) callableStatement.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
            try {
                if (conn != null) conn.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        return true;
    }

    public ArrayList<Manager> getManager() {
        String str = "select `keys`.login, firstname, lastname" +
                " from manager" +
                " join `keys` on `keys`.`id_keys` = manager.id_keys" ;
        ArrayList<String[]> result = dbConnection.getArrayResult(str);
        ArrayList<Manager> managerList = new ArrayList<>();
        for (String[] items: result){
            Manager manager = new Manager();
            manager.setLogin(items[0]);
            manager.setFirstname(items[1]);
            manager.setLastname(items[2]);
            managerList.add( manager);
        }
        return managerList;
    }

}
