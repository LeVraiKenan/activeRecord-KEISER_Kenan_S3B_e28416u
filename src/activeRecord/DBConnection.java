package activeRecord;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    private static DBConnection instance = null;
    private Connection connection;

    private String host = "localhost";
    private String port = "3306";
    private String nomDB = "testpersonne";
    private String user = "root";
    private String password = "";

    private DBConnection() {
        createConnection();
    }

    private void createConnection() {
        try {
            String url = "jdbc:mysql://" + host + ":" + port + "/" + nomDB;

            connection = DriverManager.getConnection(url, user, password);

        } catch (SQLException e) {
            throw new RuntimeException("Erreur connexion DB : " + e.getMessage());
        }
    }

    public static DBConnection getInstance() {
        if (instance == null) {
            instance = new DBConnection();
        }
        return instance;
    }

    public Connection getConnection() {
        return connection;
    }

    public void setNomDB(String nomDB) {
        this.nomDB = nomDB;

        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException ignored) {}

        createConnection();
    }
}
