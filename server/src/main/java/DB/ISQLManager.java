package DB;

import Autosalon.Manager;

import java.util.ArrayList;

public interface ISQLManager {
    boolean insert(Manager obj);
    boolean changeManager(Manager obj);
    boolean deleteManager(Manager obj);
    ArrayList<Manager> getManager();
}
