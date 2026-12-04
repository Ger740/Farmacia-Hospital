package Datos;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class dConexion {
    private static final String URL = "jdbc:mysql://localhost:3306/db_farmacia";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    public static Connection conectar() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("Driver JDBC de MySQL no encontrado.", e);
        }
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}


