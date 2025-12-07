package TrabalhoPoo;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexaoBD {


    static {
        try {
            Class.forName("org.postgresql.Driver");
        } catch (ClassNotFoundException e) {
            System.err.println("Driver PostgreSQL não encontrado!");
        }
    }

    public static Connection getConexao() throws SQLException {
        try {

            return DriverManager.getConnection(
                    "jdbc:postgresql://localhost:5433/TrabalhoPoo",
                    "postgres",
                    "240322"
            );
        } catch (SQLException e) {
            System.err.println("Erro ao conectar ao banco de dados: " + e.getMessage());
            throw e;
        }
    }
}