package service;

import java.sql.SQLException;

final class ErrorMySQL {
    private static final int DUPLIKAT = 1062;
    private static final int DIPAKAI_TABEL_LAIN = 1451;

    private ErrorMySQL() {}

    static boolean duplikat(SQLException e) {
        return e.getErrorCode() == DUPLIKAT;
    }

    static boolean dipakaiTabelLain(SQLException e) {
        return e.getErrorCode() == DIPAKAI_TABEL_LAIN;
    }
}
