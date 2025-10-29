/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package conexion;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.ResultSet;
/**
 *
 * @author ccerr
 */
public class Conexion {
    // Datos de conexión personalizados
    private static final String URL = "jdbc:postgresql://localhost:5432/farmacias_blockchain?sslmode=require";
    private static final String USER = "blockchain_user";
    private static final String PASSWORD = "12345";

    public static Connection conectar() {
        Connection conexion = null;
        try {
            conexion = DriverManager.getConnection(URL, USER, PASSWORD);
            System.out.println("✅ Conexión exitosa a la base de datos PostgreSQL (SSL activo).");

            // Verificar si SSL está habilitado
            try (Statement stmt = conexion.createStatement();
                 ResultSet rs = stmt.executeQuery("SHOW ssl;")) {
                if (rs.next()) {
                    System.out.println("🔒 Estado SSL: " + rs.getString(1));
                }
            }

        } catch (SQLException e) {
            System.err.println("❌ Error al conectar a la base de datos:");
            e.printStackTrace();
        }

        return conexion;
    }

    public static void main(String[] args) {
        conectar();
    }
}
