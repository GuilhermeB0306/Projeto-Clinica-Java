package br.com.clinica.util;

import java.sql.DriverManager;
import java.sql.SQLException;

public class Conexao {
    private static final String URL = "jdbc:mysql://localhost:3306/clinica";
    private static final String USER = "root";
    private static final String PASSWORD = "123456";

    public static java.sql.Connection getConnection() {
        try {
            java.sql.Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
            System.out.println("Conectado ao banco!");
            return conn;
        } catch (SQLException e) {
            System.out.println("Erro ao conectar!");
            e.printStackTrace();
            return null;
        }
    }
}

