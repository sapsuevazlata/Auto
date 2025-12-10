package DB;

import Autosalon.PasswordHasher;
import Autosalon.Role;
import Autosalon.User;

import java.sql.*;
import java.util.ArrayList;

public class SQLUser implements ISQLUser {
    private static SQLUser instance;
    private ConnectionDB dbConnection;

    private SQLUser() throws SQLException, ClassNotFoundException {
        dbConnection = ConnectionDB.getInstance();
    }

    public static synchronized SQLUser getInstance() throws SQLException, ClassNotFoundException {
        if (instance == null) {
            instance = new SQLUser();
        }
        return instance;
    }

    @Override
    public ArrayList<User> findUser(User obj) {
        String str = "SELECT `keys`.login, firstname, lastname " +
                "FROM user " +
                "JOIN `keys` ON `keys`.id_keys = user.id_keys " +
                "WHERE `keys`.login = \"" + obj.getLogin() + "\";";
        ArrayList<String[]> result = dbConnection.getArrayResult(str);
        ArrayList<User> userList = new ArrayList<>();
        for (String[] items: result){
            User user = new User();
            user.setLogin(items[0]);
            user.setFirstname(items[1]);
            user.setLastname(items[2]);
            userList.add(user);
        }
        return userList;
    }

    public boolean deleteUser(User obj) {
        String proc = "{call delete_user(?)}";
        try (CallableStatement callableStatement = ConnectionDB.getInstance().getConnection().prepareCall(proc)) {
            callableStatement.setString(1, obj.getLogin());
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

    @Override
    public ArrayList<User> getUser() {
        String str = "SELECT `keys`.login, firstname, lastname " +
                "FROM user " +
                "JOIN `keys` ON `keys`.id_keys = user.id_keys;";
        ArrayList<String[]> result = dbConnection.getArrayResult(str);
        ArrayList<User> infList = new ArrayList<>();
        for (String[] items: result){
            User user = new User();
            user.setLogin(items[0]);
            user.setFirstname(items[1]);
            user.setLastname(items[2]);
            infList.add(user);
        }
        return infList;
    }


    @Override
    public Role insert(User user) {
        String proc = "{call insert_user(?,?,?,?,?)}";
        Role r = new Role();
        Connection conn = null;
        CallableStatement callableStatement = null;

        try {
            // Получаем новое соединение
            conn = ConnectionDB.getInstance().getConnection();

            // Проверяем, что соединение действительно открыто
            if (conn == null || conn.isClosed()) {
                conn = ConnectionDB.getInstance().getNewConnection();
            }

            callableStatement = conn.prepareCall(proc);

            String hashedPassword = user.getPassword(); // уже захешировано клиентом


            callableStatement.setString(1, user.getFirstname());
            callableStatement.setString(2, user.getLastname());
            callableStatement.setString(3, user.getLogin());
            callableStatement.setString(4, hashedPassword);
            callableStatement.registerOutParameter(5, Types.INTEGER);

            callableStatement.execute();

            r.setId(callableStatement.getInt(5));
            r.setRole("user");

        } catch (SQLIntegrityConstraintViolationException e) {
            System.out.println("Пользователь уже существует");
        } catch (SQLException | ClassNotFoundException e) {
            e.printStackTrace();
        } finally {
            // Закрываем ресурсы вручную в правильном порядке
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
        return r;
    }
}
