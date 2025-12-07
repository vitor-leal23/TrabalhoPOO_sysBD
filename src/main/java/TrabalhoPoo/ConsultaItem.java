package TrabalhoPoo;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ConsultaItem {

    public static class Produto {
        private int id;
        private String nome;
        private double preco;
        private int quantidade;

        public Produto() {}

        public Produto(int id, String nome, double preco, int quantidade) {
            this.id = id;
            this.nome = nome;
            this.preco = preco;
            this.quantidade = quantidade;
        }

        public int getId() {
            return id;
        }

        public void setId(int id) {
            this.id = id;
        }

        public String getNome() {
            return nome;
        }

        public void setNome(String nome) {
            this.nome = nome;
        }

        public double getPreco() {
            return preco;
        }

        public void setPreco(double preco) {
            this.preco = preco;
        }

        public int getQuantidade() {
            return quantidade;
        }

        public void setQuantidade(int quantidade) {
            this.quantidade = quantidade;
        }

        @Override
        public String toString() {
            return String.format("ID: %d | Produto: %s | Preço: R$ %.2f | Quantidade: %d",
                    id, nome, preco, quantidade);
        }
    }

    public List<Produto> readAll() throws SQLException, ClassNotFoundException {
        List<Produto> produtos = new ArrayList<>();
        String sql = "SELECT id_item, nome_produto, preco_unitario, quantidade FROM item_pedido";

        try (Connection conn = ConexaoBD.getConexao();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Produto produto = new Produto();
                produto.setId(rs.getInt("id_item"));
                produto.setNome(rs.getString("nome_produto"));
                produto.setPreco(rs.getDouble("preco_unitario"));
                produto.setQuantidade(rs.getInt("quantidade"));
                produtos.add(produto);
            }

        } catch (SQLException e) {
            throw new SQLException("Erro ao consultar itens no banco de dados: " + e.getMessage(), e);
        }

        return produtos;
    }

    public Produto buscarPorId(int id) throws SQLException, ClassNotFoundException {
        String sql = "SELECT id_item, nome_produto, preco_unitario, quantidade FROM item_pedido WHERE id_item = ?";

        try (Connection conn = ConexaoBD.getConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Produto produto = new Produto();
                    produto.setId(rs.getInt("id_item"));
                    produto.setNome(rs.getString("nome_produto"));
                    produto.setPreco(rs.getDouble("preco_unitario"));
                    produto.setQuantidade(rs.getInt("quantidade"));
                    return produto;
                }
            }

        } catch (SQLException e) {
            throw new SQLException("Erro ao buscar item por ID: " + e.getMessage(), e);
        }

        return null;
    }

}