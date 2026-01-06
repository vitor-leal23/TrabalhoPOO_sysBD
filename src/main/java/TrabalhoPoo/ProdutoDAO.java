package TrabalhoPoo;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProdutoDAO {

    public static class Produto {
        private int idProduto;
        private String nome;
        private String descricao;
        private double precoUnitario;
        private int quantidadeEstoque;
        private String categoria;

        public Produto() {}

        public Produto(int idProduto, String nome, String descricao, double precoUnitario, int quantidadeEstoque, String categoria) {
            this.idProduto = idProduto;
            this.nome = nome;
            this.descricao = descricao;
            this.precoUnitario = precoUnitario;
            this.quantidadeEstoque = quantidadeEstoque;
            this.categoria = categoria;
        }

        public int getIdProduto() {
            return idProduto;
        }

        public void setIdProduto(int idProduto) {
            this.idProduto = idProduto;
        }

        public String getNome() {
            return nome;
        }

        public void setNome(String nome) {
            this.nome = nome;
        }

        public String getDescricao() {
            return descricao;
        }

        public void setDescricao(String descricao) {
            this.descricao = descricao;
        }

        public double getPrecoUnitario() {
            return precoUnitario;
        }

        public void setPrecoUnitario(double precoUnitario) {
            this.precoUnitario = precoUnitario;
        }

        public int getQuantidadeEstoque() {
            return quantidadeEstoque;
        }

        public void setQuantidadeEstoque(int quantidadeEstoque) {
            this.quantidadeEstoque = quantidadeEstoque;
        }

        public String getCategoria() {
            return categoria;
        }

        public void setCategoria(String categoria) {
            this.categoria = categoria;
        }

        @Override
        public String toString() {
            return String.format("ID: %d | Produto: %s | Preço: R$ %.2f | Estoque: %d | Categoria: %s",
                    idProduto, nome, precoUnitario, quantidadeEstoque, categoria);
        }
    }

    public List<Produto> listarTodos() throws SQLException, ClassNotFoundException {
        List<Produto> produtos = new ArrayList<>();
        String sql = "SELECT id_produto, nome_produto, descricao, preco_unitario, quantidade_estoque, categoria FROM produto ORDER BY nome_produto";

        try (Connection conn = ConexaoBD.getConexao();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Produto produto = new Produto();
                produto.setIdProduto(rs.getInt("id_produto"));
                produto.setNome(rs.getString("nome_produto"));
                produto.setDescricao(rs.getString("descricao"));
                produto.setPrecoUnitario(rs.getDouble("preco_unitario"));
                produto.setQuantidadeEstoque(rs.getInt("quantidade_estoque"));
                produto.setCategoria(rs.getString("categoria"));
                produtos.add(produto);
            }
        }
        return produtos;
    }

    public Produto buscarPorId(int idProduto) throws SQLException, ClassNotFoundException {
        String sql = "SELECT id_produto, nome_produto, descricao, preco_unitario, quantidade_estoque, categoria FROM produto WHERE id_produto = ?";

        try (Connection conn = ConexaoBD.getConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idProduto);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                Produto produto = new Produto();
                produto.setIdProduto(rs.getInt("id_produto"));
                produto.setNome(rs.getString("nome_produto"));
                produto.setDescricao(rs.getString("descricao"));
                produto.setPrecoUnitario(rs.getDouble("preco_unitario"));
                produto.setQuantidadeEstoque(rs.getInt("quantidade_estoque"));
                produto.setCategoria(rs.getString("categoria"));
                return produto;
            }
        }
        return null;
    }

    public List<Produto> buscarPorCategoria(String categoria) throws SQLException, ClassNotFoundException {
        List<Produto> produtos = new ArrayList<>();
        String sql = "SELECT id_produto, nome_produto, descricao, preco_unitario, quantidade_estoque, categoria FROM produto WHERE categoria ILIKE ? ORDER BY nome_produto";

        try (Connection conn = ConexaoBD.getConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, "%" + categoria + "%");
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Produto produto = new Produto();
                produto.setIdProduto(rs.getInt("id_produto"));
                produto.setNome(rs.getString("nome_produto"));
                produto.setDescricao(rs.getString("descricao"));
                produto.setPrecoUnitario(rs.getDouble("preco_unitario"));
                produto.setQuantidadeEstoque(rs.getInt("quantidade_estoque"));
                produto.setCategoria(rs.getString("categoria"));
                produtos.add(produto);
            }
        }
        return produtos;
    }

    public List<Produto> buscarPorNome(String nomeProduto) throws SQLException, ClassNotFoundException {
        List<Produto> produtos = new ArrayList<>();
        String sql = "SELECT id_produto, nome_produto, descricao, preco_unitario, quantidade_estoque, categoria FROM produto WHERE nome_produto ILIKE ? ORDER BY nome_produto";

        try (Connection conn = ConexaoBD.getConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, "%" + nomeProduto + "%");
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Produto produto = new Produto();
                produto.setIdProduto(rs.getInt("id_produto"));
                produto.setNome(rs.getString("nome_produto"));
                produto.setDescricao(rs.getString("descricao"));
                produto.setPrecoUnitario(rs.getDouble("preco_unitario"));
                produto.setQuantidadeEstoque(rs.getInt("quantidade_estoque"));
                produto.setCategoria(rs.getString("categoria"));
                produtos.add(produto);
            }
        }
        return produtos;
    }

    public boolean atualizarEstoque(int idProduto, int quantidade) throws SQLException, ClassNotFoundException {
        String sql = "UPDATE produto SET quantidade_estoque = quantidade_estoque - ? WHERE id_produto = ? AND quantidade_estoque >= ?";

        try (Connection conn = ConexaoBD.getConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, quantidade);
            stmt.setInt(2, idProduto);
            stmt.setInt(3, quantidade);

            int affectedRows = stmt.executeUpdate();
            return affectedRows > 0;
        }
    }
}