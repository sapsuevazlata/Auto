package DB;

import Autosalon.Admin;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.ArrayList;

public class SQLAdmin implements ISQLAdmin {
    private static SQLAdmin instance;
    private ConnectionDB dbConnection;

    private SQLAdmin() throws SQLException, ClassNotFoundException {
        dbConnection = ConnectionDB.getInstance();
    }

    public static synchronized SQLAdmin getInstance() throws SQLException, ClassNotFoundException {
        if (instance == null) {
            instance = new SQLAdmin();
        }
        return instance;
    }

    public ArrayList<Admin> get() {
        String str = "select `keys`.login, `keys`.`password` from admins" +
                " join `keys` on `keys`.id_keys = admins.id_keys;";
        ArrayList<String[]> result = dbConnection.getArrayResult(str);
        ArrayList<Admin> infList = new ArrayList<>();
        for (String[] items : result) {
            Admin admin = new Admin();
            admin.setLogin(items[0]);
            admin.setPassword(items[1]);
            infList.add(admin);
        }
        return infList;
    }

    @Override
    public boolean changeAdmin(Admin obj) {
        String proc = "{call change_admin(?,?)}";
        Connection conn = null;
        CallableStatement callableStatement = null;

        try {
            // Получаем соединение
            conn = ConnectionDB.getInstance().getConnection();

            // Проверяем соединение (аналогично вашему примеру)
            if (conn == null || conn.isClosed()) {
                conn = ConnectionDB.getInstance().getNewConnection();
            }

            callableStatement = conn.prepareCall(proc);

            // Используем уже захешированный пароль (как в вашем insert)
            callableStatement.setString(1, obj.getLogin());
            callableStatement.setString(2, obj.getPassword()); // пароль уже хеширован

            callableStatement.execute();

        } catch (SQLIntegrityConstraintViolationException e) {
            System.out.println("Ошибка изменения админа: " + e.getMessage());
            return false;
        } catch (SQLException | ClassNotFoundException e) {
            e.printStackTrace();
            return false;
        } finally {
            // Закрываем ресурсы в том же порядке, что и в вашем примере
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

}
