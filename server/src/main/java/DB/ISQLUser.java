package DB;

import Autosalon.Role;
import Autosalon.User;

import java.util.ArrayList;

public interface ISQLUser {
    ArrayList<User> findUser(User obj);
    Role insert(User obj);
    boolean deleteUser(User obj);
    ArrayList<User> getUser();
}
