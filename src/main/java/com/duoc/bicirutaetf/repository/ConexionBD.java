package com.duoc.bicirutaetf.repository;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionBD {

    private static final String URL="jdbc:mysql://localhost:3306/biciruta?useSSL=false&serverTimezone=UTC";
    private static final String User = "root";
    private static final String Password = "";

    //constructor privado para evitar instanciación de esta clase, ya que solo se utilizará para obtener la conexión a la base de datos
    private ConexionBD(){}

    //metodo estático para obtener la conexión a la base de datos que lanza una excepción de tipo SQLException en caso de error
    public static Connection getConnection()throws SQLException {
        return DriverManager.getConnection(URL, User, Password);

    }
    // Cierra explícitamente una conexión abierta propagando cualquier SQLException hacia la capa superior
    public static void closeConnection(Connection conn) throws SQLException {
        if (conn != null && !conn.isClosed()) {
            conn.close();
        }
    }

}
