package DB;


import java.sql.SQLException;

public class SQLFactory extends AbstractFactory {


    public SQLManager getManagers() throws SQLException, ClassNotFoundException {
        return SQLManager.getInstance();
    }

    public SQLUser getUsers() throws SQLException, ClassNotFoundException {
        return SQLUser.getInstance();
    }

    public SQLAuthorization getRole() throws SQLException, ClassNotFoundException {
        return SQLAuthorization.getInstance();
    }

    public SQLAuto getAutos() throws SQLException, ClassNotFoundException {
        return SQLAuto.getInstance();
    }

    public SQLAuto getTestDrive() throws SQLException, ClassNotFoundException {
        return SQLAuto.getInstance();
    }

    public SQLAuto getBuyAutos() throws SQLException, ClassNotFoundException {
        return SQLAuto.getInstance();
    }

    public SQLAdmin getAdmin() throws SQLException, ClassNotFoundException {
        return SQLAdmin.getInstance();

    }
    
}
