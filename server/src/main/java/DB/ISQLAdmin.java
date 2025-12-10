package DB;

import Autosalon.Admin;

import java.util.ArrayList;

public interface ISQLAdmin {
    ArrayList<Admin> get();
    boolean changeAdmin(Admin obj);
}
