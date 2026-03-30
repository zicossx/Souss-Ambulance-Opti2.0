package com.souss.ambulanceopti.repository;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DbConnection {

    public static Connection getConnection() throws SQLException {
        String url = "jdbc:postgresql://localhost:5432/projet-ambulance";
        String user = "postgres"; 
        
        // ⚠️ N'oublie pas de mettre ton vrai mot de passe ici :
        String password = "zico3414"; 

        return DriverManager.getConnection(url, user, password);
    }
}