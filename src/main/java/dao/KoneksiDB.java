package dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class KoneksiDB {
    private static final String HOST     = "localhost";
    private static final int    PORT     = 8889;
    private static final String DATABASE = "dekanatspace";
    private static final String USER     = "root";
    private static final String PASSWORD = "root";

    private static final String URL = "jdbc:mysql://" + HOST + ":" + PORT + "/" + DATABASE
            + "?useSSL=false&allowPublicKeyRetrieval=true";

    private KoneksiDB() {}

    public static Connection getKoneksi() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
