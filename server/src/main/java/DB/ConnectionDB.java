








package DB;

import java.sql.*;
        import java.util.ArrayList;

public class ConnectionDB {
    private static ConnectionDB instance;

    private final String dbHost = "localhost";
    private final String dbPort = "3306";
    private final String dbUser = "root";
    private final String dbPass = "1350Zlata0531!";
    private final String dbName = "autosalon";

    private Connection dbConnection;
    private Statement statement;

    // Приватный конструктор (для Singleton)
    private ConnectionDB() throws ClassNotFoundException, SQLException {
        dbConnection = createConnection();
        statement = dbConnection.createStatement();
    }

    // Метод создания нового подключения
    private Connection createConnection() throws SQLException, ClassNotFoundException {
        String connectionString = "jdbc:mysql://" + dbHost + ":" + dbPort + "/" + dbName +
                "?useSSL=false&serverTimezone=UTC&autoReconnect=true";
        Class.forName("com.mysql.cj.jdbc.Driver");
        return DriverManager.getConnection(connectionString, dbUser, dbPass);
    }

    // Получение нового соединения (вручную, если надо)
    public Connection getNewConnection() throws SQLException, ClassNotFoundException {
        return createConnection();
    }

    // Singleton instance
    public static synchronized ConnectionDB getInstance() throws SQLException, ClassNotFoundException {
        if (instance == null) {
            instance = new ConnectionDB();
        }
        return instance;
    }

    // Геттер с проверкой на закрытие соединения
    public Connection getConnection() throws SQLException, ClassNotFoundException {
        if (dbConnection == null || dbConnection.isClosed()) {
            dbConnection = createConnection();
            statement = dbConnection.createStatement(); // восстановить стейтмент тоже!
        }
        return dbConnection;
    }

    public void execute(String query) {
        try {
            if (statement == null || statement.isClosed()) {
                statement = getConnection().createStatement();
            }
            statement.execute(query);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public ArrayList<String[]> getArrayResult(String str) {
        ArrayList<String[]> masResult = new ArrayList<>();
        try (ResultSet resultSet = getConnection().createStatement().executeQuery(str)) {
            int count = resultSet.getMetaData().getColumnCount();
            while (resultSet.next()) {
                String[] arrayString = new String[count];
                for (int i = 1; i <= count; i++)
                    arrayString[i - 1] = resultSet.getString(i);
                masResult.add(arrayString);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return masResult;
    }

    public PreparedStatement getPreparedStatement(String query) throws SQLException, ClassNotFoundException {
        if (dbConnection == null || dbConnection.isClosed()) {
            // Создаем новое соединение
            String connectionString = "jdbc:mysql://" + dbHost + ":" + dbPort + "/" + dbName +
                    "?useSSL=false&serverTimezone=UTC&autoReconnect=true";
            Class.forName("com.mysql.cj.jdbc.Driver");
            dbConnection = DriverManager.getConnection(connectionString, dbUser, dbPass);
            // Или вызываем метод инициализации соединения, если есть
        }
        return dbConnection.prepareStatement(query);
    }

}
