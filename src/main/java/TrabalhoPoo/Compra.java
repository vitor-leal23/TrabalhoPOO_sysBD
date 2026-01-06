package TrabalhoPoo;

import java.sql.*;
import java.util.List;
import java.util.Scanner;

public class Compra {
    private static CarrinhoDeCompras carrinho = new CarrinhoDeCompras();
    private static Scanner sc = new Scanner(System.in);
    private static Long clienteCpfAtual;

    public static void iniciarCompra(Long clienteCpf) {
        clienteCpfAtual = clienteCpf;
        int opcaoCompra;

        do {
            System.out.println("\n=== MENU DE COMPRAS ===");
            System.out.println("1. Ver catálogo de produtos");
            System.out.println("2. Adicionar item ao carrinho");
            System.out.println("3. Ver carrinho");
            System.out.println("4. Finalizar compra");
            System.out.println("5. Meus pedidos");
            System.out.println("6. Cancelar pedido");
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
                    case 5:
                        mostrarMeusPedidos(clienteCpf);
                        break;
                    case 6:
                        cancelarPedido(clienteCpf);
                        break;
                    case 0:
                        System.out.println("Voltando ao menu principal...");
                        carrinho.limparCarrinho();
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
            ProdutoDAO produtoDAO = new ProdutoDAO();
            List<ProdutoDAO.Produto> produtos = produtoDAO.listarTodos();

            System.out.println("\n=== CATÁLOGO DE PRODUTOS ===");
            if (produtos.isEmpty()) {
                System.out.println("Nenhum produto disponível.");
            } else {
                for (ProdutoDAO.Produto p : produtos) {
                    System.out.println(p);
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

            ProdutoDAO produtoDAO = new ProdutoDAO();
            ProdutoDAO.Produto produto = produtoDAO.buscarPorId(idProduto);

            if (produto == null) {
                System.out.println("Produto não encontrado!");
                return;
            }

            if (quantidade <= 0) {
                System.out.println("Quantidade inválida!");
                return;
            }

            if (quantidade > produto.getQuantidadeEstoque()) {
                System.out.println("Quantidade indisponível! Estoque atual: " + produto.getQuantidadeEstoque());
                return;
            }

            carrinho.adicionarItem(produto, quantidade);

        } catch (Exception e) {
            System.out.println("Erro ao adicionar item: " + e.getMessage());
            sc.nextLine();
        }
    }

    private static void mostrarMeusPedidos(Long clienteCpf) {
        try {
            PedidoDAO pedidoDAO = new PedidoDAO();
            List<PedidoDAO.Pedido> pedidos = pedidoDAO.buscarPedidosPorCliente(clienteCpf);

            System.out.println("\n=== MEUS PEDIDOS ===");
            if (pedidos.isEmpty()) {
                System.out.println("Você não tem pedidos registrados.");
            } else {
                for (PedidoDAO.Pedido pedido : pedidos) {
                    System.out.println("\n--- Pedido #" + pedido.getIdPedido() + " ---");
                    System.out.println("Data: " + pedido.getDataPedido());
                    System.out.println("Status: " + pedido.getStatus());
                    System.out.println("Valor Total: R$ " + String.format("%.2f", pedido.getValorTotal()));
                    System.out.println("Endereço de Entrega: " + pedido.getEnderecoEntrega());

                    if ("EM PROCESSAMENTO".equals(pedido.getStatus())) {
                        System.out.println("⚠️  Este pedido pode ser cancelado (Opção 6)");
                    }
                }
            }
        } catch (Exception e) {
            System.out.println("Erro ao carregar pedidos: " + e.getMessage());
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
                ClienteDAO clienteDAO = new ClienteDAO();
                Cliente cliente = clienteDAO.buscarPorCpf(clienteCpfAtual);

                if (cliente == null) {
                    System.out.println("Erro: Cliente não encontrado!");
                    return false;
                }

                String enderecoEntrega = cliente.getEndereco();
                System.out.println("\nEndereço de entrega (cadastrado): " + enderecoEntrega);

                PedidoDAO pedidoDAO = new PedidoDAO();
                int idPedido = pedidoDAO.criarPedido(clienteCpfAtual, carrinho.getTotal(), enderecoEntrega);

                ProdutoDAO produtoDAO = new ProdutoDAO();
                for (CarrinhoDeCompras.ItemCarrinho item : carrinho.getItens()) {
                    pedidoDAO.salvarItemPedido(idPedido, item.getIdProduto(), item.getQuantidade(), item.getPreco());
                    produtoDAO.atualizarEstoque(item.getIdProduto(), item.getQuantidade());
                }

                System.out.println("\n=== COMPRA FINALIZADA COM SUCESSO! ===");
                System.out.println("Pedido #" + idPedido + " criado.");
                System.out.println("Status: EM PROCESSAMENTO");
                System.out.println("Valor Total: R$ " + String.format("%.2f", carrinho.getTotal()));
                System.out.println("Endereço de Entrega: " + enderecoEntrega);
                System.out.println("\nAnote o número do seu pedido: " + idPedido);
                System.out.println("Você pode consultar ou cancelar (se em processamento) na opção 4 ou 7 do menu principal.");
                System.out.println("Obrigado pela preferência!");

                carrinho.limparCarrinho();
                return true;
            } catch (SQLException e) {
                System.out.println("Erro de banco de dados: " + e.getMessage());
                return false;
            } catch (Exception e) {
                System.out.println("Erro ao finalizar compra: " + e.getMessage());
                return false;
            }
        } else {
            System.out.println("Compra cancelada.");
            return false;
        }
    }


    private static void cancelarPedido(Long clienteCpf) {
        try {
            System.out.println("\n=== CANCELAR PEDIDO ===");

            mostrarMeusPedidos(clienteCpf);

            System.out.print("\nDigite o número do pedido que deseja cancelar (0 para voltar): ");
            int idPedido = sc.nextInt();
            sc.nextLine();

            if (idPedido == 0) {
                System.out.println("Operação cancelada.");
                return;
            }

            PedidoDAO pedidoDAO = new PedidoDAO();

            if (!pedidoDAO.pedidoPertenceAoCliente(idPedido, clienteCpf)) {
                System.out.println("Erro: Este pedido não pertence a você ou não existe!");
                return;
            }

            if (!pedidoDAO.pedidoPodeSerCancelado(idPedido)) {
                System.out.println("Erro: Este pedido não pode ser cancelado!");
                System.out.println("Motivo: Pedido já foi processado ou enviado.");
                System.out.println("Para mais informações, contate o suporte.");
                return;
            }

            System.out.println("\n=== CONFIRMAÇÃO DE CANCELAMENTO ===");
            System.out.println("ATENÇÃO: Esta ação não pode ser desfeita!");
            System.out.println("Todos os itens serão devolvidos ao estoque.");
            System.out.print("Tem certeza que deseja cancelar o pedido #" + idPedido + "? (S/N): ");

            String confirmacao = sc.nextLine();

            if (confirmacao.equalsIgnoreCase("S")) {
                boolean sucesso = pedidoDAO.cancelarPedido(idPedido, clienteCpf);

                if (sucesso) {
                    System.out.println("\n✅ Pedido #" + idPedido + " cancelado com sucesso!");
                    System.out.println("Os itens foram devolvidos ao estoque.");
                } else {
                    System.out.println("\n❌ Erro ao cancelar pedido!");
                    System.out.println("Tente novamente mais tarde.");
                }
            } else {
                System.out.println("Cancelamento não confirmado. O pedido permanece ativo.");
            }

        } catch (NumberFormatException e) {
            System.out.println("Erro: Digite um número válido!");
        } catch (SQLException e) {
            System.out.println("Erro no banco de dados: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Erro ao cancelar pedido: " + e.getMessage());
        }
    }
}