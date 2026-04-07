package dao;

import java.sql.Connection;
import java.sql.DriverManager;

public class ConnexionBD {

    private static Connection connexion;

    public static Connection getConnexion() {
        if (connexion == null) {
            try {
                connexion = DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/mon_mini_facturation",
                    "root",
                    "yasser18112005"
                );
            } catch(Exception e) {
                e.printStackTrace();
            }
        }
        return connexion;
    }
}
