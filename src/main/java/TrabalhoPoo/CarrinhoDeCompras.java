package TrabalhoPoo;

import java.util.ArrayList;
import java.util.List;

public class CarrinhoDeCompras {
    private List<ConsultaItem.Produto> itens;
    private double total;

    public CarrinhoDeCompras() {
        itens = new ArrayList<>();
        total = 0.0;
    }

    public void adicionarItem(ConsultaItem.Produto produto, int quantidade) {
        ConsultaItem.Produto itemCarrinho = new ConsultaItem.Produto();
        itemCarrinho.setId(produto.getId());
        itemCarrinho.setNome(produto.getNome());
        itemCarrinho.setPreco(produto.getPreco());
        itemCarrinho.setQuantidade(quantidade);
        itens.add(itemCarrinho);

        total += produto.getPreco() * quantidade;
        System.out.println("Item adicionado ao carrinho!");
        System.out.println("Total atual: R$ " + String.format("%.2f", total));
    }

    public void mostrarCarrinho() {
        if (itens.isEmpty()) {
            System.out.println("Carrinho vazio!");
        } else {
            System.out.println("=== SEU CARRINHO ===");
            for (ConsultaItem.Produto item : itens) {
                double subtotal = item.getPreco() * item.getQuantidade();
                System.out.println("ID: " + item.getId() +
                        " | Produto: " + item.getNome() +
                        " | Preço: R$ " + String.format("%.2f", item.getPreco()) +
                        " | Quantidade: " + item.getQuantidade() +
                        " | Subtotal: R$ " + String.format("%.2f", subtotal));
            }
            System.out.println("TOTAL DA COMPRA: R$ " + String.format("%.2f", total));
        }
    }

    public double getTotal() {
        return total;
    }

    public void limparCarrinho() {
        itens.clear();
        total = 0.0;
    }

    public boolean estaVazio() {
        return itens.isEmpty();
    }
}