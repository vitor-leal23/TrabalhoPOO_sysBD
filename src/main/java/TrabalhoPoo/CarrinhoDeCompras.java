package TrabalhoPoo;

import java.util.ArrayList;
import java.util.List;

public class CarrinhoDeCompras {

    public static class ItemCarrinho {
        private int idProduto;
        private String nome;
        private double preco;
        private int quantidade;
        private int quantidadeEstoque;

        public ItemCarrinho() {}

        public ItemCarrinho(int idProduto, String nome, double preco, int quantidade, int quantidadeEstoque) {
            this.idProduto = idProduto;
            this.nome = nome;
            this.preco = preco;
            this.quantidade = quantidade;
            this.quantidadeEstoque = quantidadeEstoque;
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

        public int getQuantidadeEstoque() {
            return quantidadeEstoque;
        }

        public void setQuantidadeEstoque(int quantidadeEstoque) {
            this.quantidadeEstoque = quantidadeEstoque;
        }

        public double getSubtotal() {
            return preco * quantidade;
        }

        @Override
        public String toString() {
            return String.format("ID: %d | Produto: %s | Preço: R$ %.2f | Quantidade: %d | Subtotal: R$ %.2f",
                    idProduto, nome, preco, quantidade, getSubtotal());
        }
    }

    private List<ItemCarrinho> itens;
    private double total;

    public CarrinhoDeCompras() {
        itens = new ArrayList<>();
        total = 0.0;
    }

    public void adicionarItem(ProdutoDAO.Produto produto, int quantidade) {
        ItemCarrinho item = new ItemCarrinho();
        item.setIdProduto(produto.getIdProduto());
        item.setNome(produto.getNome());
        item.setPreco(produto.getPrecoUnitario());
        item.setQuantidade(quantidade);
        item.setQuantidadeEstoque(produto.getQuantidadeEstoque());
        itens.add(item);

        total += produto.getPrecoUnitario() * quantidade;
        System.out.println("Item adicionado ao carrinho!");
        System.out.println("Total atual: R$ " + String.format("%.2f", total));
    }

    public void mostrarCarrinho() {
        if (itens.isEmpty()) {
            System.out.println("Carrinho vazio!");
        } else {
            System.out.println("\n=== SEU CARRINHO ===");
            for (ItemCarrinho item : itens) {
                System.out.println(item);
            }
            System.out.println("TOTAL DA COMPRA: R$ " + String.format("%.2f", total));
        }
    }

    public double getTotal() {
        return total;
    }

    public List<ItemCarrinho> getItens() {
        return itens;
    }

    public void limparCarrinho() {
        itens.clear();
        total = 0.0;
    }

    public boolean estaVazio() {
        return itens.isEmpty();
    }
}