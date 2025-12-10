package DB;


import Autosalon.Auto;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

class SQLAutoTest {

    @Test
    void find() throws SQLException, ClassNotFoundException {
        SQLFactory sqlFactory = new SQLFactory();
        Auto objAuto = new Auto();
        objAuto.setModel("f");
        ArrayList<Auto> au = sqlFactory.getAutos().find(objAuto);
        assertEquals("qwert", au.get(0).getMarka());
    }
}