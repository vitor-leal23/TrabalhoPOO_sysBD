package TrabalhoPoo;

import java.sql.*;
import java.text.ParseException;
import java.text.SimpleDateFormat;

public class ClienteDAO {
    public void create(Cliente cliente) throws SQLException {
        String sql = "INSERT INTO cliente (nome_cliente, cpf_cliente, telefone_cliente, endereco_cliente, data_nasc_cliente) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = ConexaoBD.getConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, cliente.getNome());
            stmt.setLong(2, cliente.getCpf());
            stmt.setString(3, cliente.getTelefone());
            stmt.setString(4, cliente.getEndereco());

            // Converter java.util.Date para java.sql.Date
            if (cliente.getDataNascimento() != null) {
                java.sql.Date dataSql = new java.sql.Date(cliente.getDataNascimento().getTime());
                stmt.setDate(5, dataSql);
            } else {
                stmt.setDate(5, null);
            }

            int affectedRows = stmt.executeUpdate();
            if (affectedRows == 0) {
                throw new SQLException("Falha ao cadastrar cliente!");
            }

        }
    }

    public boolean verificarCadastro(Long cpf) throws SQLException, ClassNotFoundException {
        String sql = "SELECT COUNT(*) FROM cliente WHERE cpf_cliente = ?";

        try (Connection conn = ConexaoBD.getConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, cpf);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        }
        return false;
    }

    public Cliente buscarPorCpf(Long cpf) throws SQLException, ClassNotFoundException {
        String sql = "SELECT nome_cliente, cpf_cliente, telefone_cliente, endereco_cliente, data_nasc_cliente FROM cliente WHERE cpf_cliente = ?";

        try (Connection conn = ConexaoBD.getConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, cpf);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                Cliente cliente = new Cliente();
                cliente.setNome(rs.getString("nome_cliente"));
                cliente.setCpf(rs.getLong("cpf_cliente"));
                cliente.setTelefone(rs.getString("telefone_cliente"));
                cliente.setEndereco(rs.getString("endereco_cliente"));

                // Recuperar java.sql.Date e converter para java.util.Date
                java.sql.Date dataSql = rs.getDate("data_nasc_cliente");
                if (dataSql != null) {
                    cliente.setDataNascimento(new java.util.Date(dataSql.getTime()));
                }

                return cliente;
            }
        }
        return null;
    }
}