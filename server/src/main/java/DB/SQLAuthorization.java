package DB;

import Autosalon.Authorization;
import Autosalon.PasswordHasher;
import Autosalon.Role;

import java.sql.*;

public class SQLAuthorization implements ISQLAuthorization {
    private static SQLAuthorization instance;
    private ConnectionDB dbConnection;

    private SQLAuthorization() throws SQLException, ClassNotFoundException {
        dbConnection = ConnectionDB.getInstance();
    }

    public static synchronized SQLAuthorization getInstance() throws SQLException, ClassNotFoundException {
        if (instance == null) {
            instance = new SQLAuthorization();
        }
        return instance;
    }

    public Role getRole(Authorization auth) {
        Role role = new Role();
        Connection conn = null;
        CallableStatement stmt = null;

        try {
            conn = ConnectionDB.getInstance().getConnection();
            stmt = conn.prepareCall("{call find_login_hash(?, ?, ?, ?)}");

            stmt.setString(1, auth.getLogin());
            stmt.registerOutParameter(2, Types.VARCHAR); // db_password
            stmt.registerOutParameter(3, Types.INTEGER); // id_user
            stmt.registerOutParameter(4, Types.VARCHAR); // usrole

            stmt.execute();

            String dbHash = stmt.getString(2);
            int id = stmt.getInt(3);
            String roleStr = stmt.getString(4);

            if (PasswordHasher.checkPassword(auth.getPassword(), dbHash)) {
                role.setId(id);
                role.setRole(roleStr);
            }

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try { if (stmt != null) stmt.close(); } catch (Exception ignored) {}
            try { if (conn != null) conn.close(); } catch (Exception ignored) {}
        }

        return role;
    }

}
