package TrabalhoPoo;

import java.sql.*;
import java.util.List;
import java.util.Scanner;

public class Compra {
    private static CarrinhoDeCompras carrinho = new CarrinhoDeCompras();
    private static Scanner sc = new Scanner(System.in);

    public static void iniciarCompra() {
        int opcaoCompra;

        do {
            System.out.println("\n=== MENU DE COMPRAS ===");
            System.out.println("1. Ver catálogo de produtos");
            System.out.println("2. Adicionar item ao carrinho");
            System.out.println("3. Ver carrinho");
            System.out.println("4. Finalizar compra");
            System.out.println("0. Voltar ao menu principal");
            System.out.print("Escolha uma opção: ");

            try {
                opcaoCompra = sc.nextInt();
                sc.nextLine();

                switch (opcaoCompra) {
                    case 1:
                        exibirCatalogo();
                        break;
                    case 2:
                        adicionarAoCarrinho();
                        break;
                    case 3:
                        carrinho.mostrarCarrinho();
                        break;
                    case 4:
                        if (finalizarCompra()) {
                            return;
                        }
                        break;
                    case 0:
                        System.out.println("Voltando ao menu principal...");
                        break;
                    default:
                        System.out.println("Opção inválida!");
                }
            } catch (Exception e) {
                System.out.println("Erro: Digite um número válido!");
                sc.nextLine();
                opcaoCompra = -1;
            }

        } while (opcaoCompra != 0);
    }

    private static void exibirCatalogo() {
        try {
            ConsultaItem consulta = new ConsultaItem();
            List<ConsultaItem.Produto> produtos = consulta.readAll();

            System.out.println("\n=== CATÁLOGO DE PRODUTOS ===");
            if (produtos.isEmpty()) {
                System.out.println("Nenhum produto disponível.");
            } else {
                for (ConsultaItem.Produto p : produtos) {
                    System.out.println("ID: " + p.getId() +
                            " | Produto: " + p.getNome() +
                            " | Preço: R$ " + String.format("%.2f", p.getPreco()) +
                            " | Estoque: " + p.getQuantidade());
                }
            }
        } catch (Exception e) {
            System.out.println("Erro ao carregar catálogo: " + e.getMessage());
        }
    }

    private static void adicionarAoCarrinho() {
        try {
            exibirCatalogo();

            System.out.print("\nDigite o ID do produto que deseja comprar: ");
            int idProduto = sc.nextInt();

            System.out.print("Digite a quantidade: ");
            int quantidade = sc.nextInt();
            sc.nextLine();

            // Buscar o produto pelo ID
            ConsultaItem consulta = new ConsultaItem();
            List<ConsultaItem.Produto> produtos = consulta.readAll();
            ConsultaItem.Produto produtoSelecionado = null;

            for (ConsultaItem.Produto produto : produtos) {
                if (produto.getId() == idProduto) {
                    produtoSelecionado = produto;
                    break;
                }
            }

            if (produtoSelecionado == null) {
                System.out.println("Produto não encontrado!");
                return;
            }

            if (quantidade <= 0) {
                System.out.println("Quantidade inválida!");
                return;
            }

            if (quantidade > produtoSelecionado.getQuantidade()) {
                System.out.println("Quantidade indisponível! Estoque atual: " + produtoSelecionado.getQuantidade());
                return;
            }

            carrinho.adicionarItem(produtoSelecionado, quantidade);

        } catch (Exception e) {
            System.out.println("Erro ao adicionar item: " + e.getMessage());
            sc.nextLine();
        }
    }

    private static boolean finalizarCompra() {
        if (carrinho.estaVazio()) {
            System.out.println("Carrinho vazio! Adicione itens antes de finalizar.");
            return false;
        }

        System.out.println("\n=== RESUMO DA COMPRA ===");
        carrinho.mostrarCarrinho();

        System.out.print("\nDeseja confirmar a compra? (S/N): ");
        String confirmacao = sc.nextLine();

        if (confirmacao.equalsIgnoreCase("S")) {
            try {
                registrarCompraNoBanco();
                System.out.println("Compra finalizada com sucesso!");
                System.out.println("Obrigado pela preferência!");
                carrinho.limparCarrinho();
                return true;
            } catch (Exception e) {
                System.out.println("Erro ao finalizar compra: " + e.getMessage());
                return false;
            }
        } else {
            System.out.println("Compra cancelada.");
            return false;
        }
    }

    private static void registrarCompraNoBanco() throws SQLException, ClassNotFoundException {
        System.out.println("Compra registrada no sistema...");
    }
}