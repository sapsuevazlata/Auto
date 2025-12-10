package DB;

import java.sql.SQLException;

public abstract class AbstractFactory {
    public abstract SQLManager getManagers() throws SQLException, ClassNotFoundException;
    public abstract SQLUser getUsers() throws SQLException, ClassNotFoundException;
    public abstract SQLAuthorization getRole() throws SQLException, ClassNotFoundException;
    public abstract SQLAdmin getAdmin() throws SQLException, ClassNotFoundException;
    public abstract SQLAuto getAutos() throws SQLException, ClassNotFoundException;
    public abstract SQLAuto getTestDrive() throws SQLException, ClassNotFoundException;
    public abstract SQLAuto getBuyAutos() throws SQLException, ClassNotFoundException;
}
