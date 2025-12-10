package DB;


import Autosalon.Authorization;
import Autosalon.Role;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;



class SQLAuthorizationTest {

    @Test
    void TestGetRole() throws SQLException, ClassNotFoundException {
        SQLFactory sqlFactory = new SQLFactory();
        Authorization objAuthorization = new Authorization();
        objAuthorization.setLogin("w");
        objAuthorization.setPassword("wwwwwwww");
        Role r = sqlFactory.getRole().getRole(objAuthorization);
        Assertions.assertTrue(r.getRole().equals("user"));
    }
}

