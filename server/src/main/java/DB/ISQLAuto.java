package DB;

import Autosalon.Auto;
import Autosalon.TestDrive;

import java.util.ArrayList;
import java.util.List;

public interface ISQLAuto {
    ArrayList<Auto> getAuto();
    boolean insert(Auto obj);
    boolean changeAuto(Auto obj);
    boolean deleteAuto(Auto obj);
    ArrayList<Auto> find(Auto obj);
    ArrayList<Auto> filterByLetterRange(String fromLetter, String toLetter);
    ArrayList<Auto> filterByMarka(Auto a);
    boolean insertBuy(Auto obj, String userLogin);
    ArrayList<TestDrive> getUserTestDrives(String userLogin);
    boolean insertTestDrive(Auto auto, String userLogin, String phone, String day);
    boolean approvalTestDrive(TestDrive testDrive);
    ArrayList<TestDrive> getUserTestDrives();
    ArrayList<TestDrive> getTestDriveStats();
}