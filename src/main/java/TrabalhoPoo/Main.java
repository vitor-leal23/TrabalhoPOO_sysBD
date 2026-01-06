package TrabalhoPoo;

import java.sql.SQLException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        ClienteDAO clienteDAO = new ClienteDAO();
        int opcao;

        do {
            System.out.println("\n-------------------------------------------");
            System.out.println("|              LOJA VIRTUAL               |");
            System.out.println("|                                         |");
            System.out.println("|             1 - Cadastro                |");
            System.out.println("|             2 - Realizar Compra         |");
            System.out.println("|             3 - Catálogo                |");
            System.out.println("|             4 - Consultar Pedido        |");
            System.out.println("|             5 - Editar Meu Cadastro     |");
            System.out.println("|             6 - Gerenciar Produtos      |");
            System.out.println("|             7 - Cancelar Pedido         |");
            System.out.println("|             0 - Sair                    |");
            System.out.println("-------------------------------------------");
            System.out.print("Escolha uma opção: ");

            try {
                opcao = sc.nextInt();
                sc.nextLine();

                switch (opcao) {
                    case 1:
                        cadastrarCliente(clienteDAO, sc);
                        break;
                    case 2:
                        verificarEIniciarCompra(clienteDAO, sc);
                        break;
                    case 3:
                        exibirCatalogo();
                        break;
                    case 4:
                        consultarPedido(sc);
                        break;
                    case 5:
                        editarCadastro(clienteDAO, sc);
                        break;
                    case 6:
                        gerenciarProdutos(sc);
                        break;
                    case 7:
                        cancelarPedidoMenuPrincipal(sc);
                        break;
                    case 0:
                        System.out.println("Saindo do sistema...");
                        break;
                    default:
                        System.out.println("Opção inválida!");
                }
            } catch (Exception e) {
                System.out.println("Erro: Digite um número válido!");
                sc.nextLine();
                opcao = -1;
            }

        } while (opcao != 0);

        sc.close();
    }

    private static void cadastrarCliente(ClienteDAO clienteDAO, Scanner sc) {
        try {
            System.out.println("\n=== CADASTRO DE CLIENTE ===");

            Cliente cliente = new Cliente();

            System.out.print("Nome: ");
            cliente.setNome(sc.nextLine());

            System.out.print("CPF (apenas números, ex: 12345678901): ");
            String cpfStr = sc.nextLine();
            Long cpf = Long.parseLong(cpfStr.replaceAll("[^0-9]", ""));
            cliente.setCpf(cpf);

            System.out.print("Telefone: ");
            cliente.setTelefone(sc.nextLine());

            System.out.print("Endereço: ");
            cliente.setEndereco(sc.nextLine());

            System.out.print("Data de Nascimento (DD/MM/AAAA): ");
            String dataStr = sc.nextLine();

            try {
                SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
                Date dataNascimento = sdf.parse(dataStr);
                cliente.setDataNascimento(dataNascimento);
            } catch (ParseException e) {
                System.out.println("Formato de data inválido! Use DD/MM/AAAA.");
                return;
            }

            clienteDAO.create(cliente);
            System.out.println("Cadastro efetuado com sucesso!\n");

        } catch (NumberFormatException e) {
            System.out.println("Erro: CPF deve conter apenas números!");
        } catch (Exception e) {
            System.out.println("Erro ao cadastrar cliente: " + e.getMessage());
        }
    }

    private static void verificarEIniciarCompra(ClienteDAO clienteDAO, Scanner sc) {
        try {
            System.out.println("\n=== VERIFICAÇÃO DE CADASTRO ===");
            System.out.print("Digite seu CPF (apenas números): ");
            String cpfStr = sc.nextLine();
            Long cpf = Long.parseLong(cpfStr.replaceAll("[^0-9]", ""));

            if (clienteDAO.verificarCadastro(cpf)) {
                System.out.println("Cadastro verificado com sucesso!");
                System.out.println("Redirecionando para o sistema de compras...\n");

                Cliente cliente = clienteDAO.buscarPorCpf(cpf);
                if (cliente != null) {
                    System.out.println("Bem-vindo, " + cliente.getNome() + "!");
                }

                Compra.iniciarCompra(cpf);
            } else {
                System.out.println("CPF não cadastrado!");
                System.out.println("É necessário se cadastrar antes de realizar compras.");
                System.out.print("Deseja se cadastrar agora? (S/N): ");
                String resposta = sc.nextLine();

                if (resposta.equalsIgnoreCase("S")) {
                    cadastrarCliente(clienteDAO, sc);
                }
            }
        } catch (NumberFormatException e) {
            System.out.println("Erro: CPF deve conter apenas números!");
        } catch (Exception e) {
            System.out.println("Erro ao verificar cadastro: " + e.getMessage());
        }
    }

    private static void exibirCatalogo() {
        try {
            ProdutoDAO produtoDAO = new ProdutoDAO();
            List<ProdutoDAO.Produto> produtos = produtoDAO.listarTodos();

            System.out.println("\n=== CATÁLOGO DE PRODUTOS ===");
            if (produtos.isEmpty()) {
                System.out.println("Nenhum produto disponível.");
            } else {
                System.out.println("Total de produtos: " + produtos.size());
                for (ProdutoDAO.Produto p : produtos) {
                    System.out.println(p);
                }
            }
        } catch (Exception e) {
            System.out.println("Erro ao carregar catálogo: " + e.getMessage());
        }
    }

    private static void consultarPedido(Scanner sc) {
        try {
            System.out.println("\n=== CONSULTA DE PEDIDO ===");
            System.out.print("Digite o número do pedido: ");
            int idPedido = sc.nextInt();
            sc.nextLine();

            PedidoDAO pedidoDAO = new PedidoDAO();
            PedidoDAO.Pedido pedido = pedidoDAO.buscarPedidoPorId(idPedido);

            if (pedido == null) {
                System.out.println("Pedido não encontrado!");
                return;
            }

            System.out.println("\n=== DETALHES DO PEDIDO ===");
            System.out.println(pedido);

            System.out.print("\nDeseja ver os itens deste pedido? (S/N): ");
            String resposta = sc.nextLine();

            if (resposta.equalsIgnoreCase("S")) {
                List<PedidoDAO.ItemPedidoDetalhado> itens = pedidoDAO.buscarItensPedido(idPedido);

                System.out.println("\n=== ITENS DO PEDIDO #" + idPedido + " ===");
                System.out.println("---------------------------------------------------------------------");
                System.out.println("Produto                          | Preço Unitário | Quantidade | Subtotal");
                System.out.println("---------------------------------------------------------------------");

                double total = 0;
                if (itens.isEmpty()) {
                    System.out.println("Nenhum item encontrado para este pedido.");
                } else {
                    for (PedidoDAO.ItemPedidoDetalhado item : itens) {
                        System.out.println(item);
                        total += item.getSubtotal();
                    }
                    System.out.println("---------------------------------------------------------------------");
                    System.out.printf("TOTAL DO PEDIDO: R$ %.2f%n", total);
                    System.out.println("Total de itens: " + itens.size());
                }
            }

        } catch (Exception e) {
            System.out.println("Erro ao consultar pedido: " + e.getMessage());
            sc.nextLine();
        }
    }

    private static void gerenciarProdutos(Scanner sc) {
        try {
            System.out.println("\n=== GERENCIAMENTO DE PRODUTOS ===");
            System.out.println("1. Listar todos os produtos");
            System.out.println("2. Buscar produto por ID");
            System.out.println("3. Buscar produto por nome");
            System.out.println("4. Buscar por categoria");
            System.out.println("0. Voltar");
            System.out.print("Escolha uma opção: ");

            int opcaoProduto = sc.nextInt();
            sc.nextLine();

            ProdutoDAO produtoDAO = new ProdutoDAO();

            switch (opcaoProduto) {
                case 1:
                    List<ProdutoDAO.Produto> produtos = produtoDAO.listarTodos();
                    System.out.println("\n=== TODOS OS PRODUTOS ===");
                    for (ProdutoDAO.Produto p : produtos) {
                        System.out.println(p);
                    }
                    break;

                case 2:
                    System.out.print("Digite o ID do produto: ");
                    int idProduto = sc.nextInt();
                    sc.nextLine();
                    ProdutoDAO.Produto produto = produtoDAO.buscarPorId(idProduto);
                    if (produto != null) {
                        System.out.println("\n=== PRODUTO ENCONTRADO ===");
                        System.out.println(produto);
                    } else {
                        System.out.println("Produto não encontrado!");
                    }
                    break;

                case 3:
                    System.out.print("Digite o nome do produto: ");
                    String nome = sc.nextLine();
                    List<ProdutoDAO.Produto> produtosPorNome = produtoDAO.buscarPorNome(nome);
                    System.out.println("\n=== PRODUTOS ENCONTRADOS ===");
                    for (ProdutoDAO.Produto p : produtosPorNome) {
                        System.out.println(p);
                    }
                    break;

                case 4:
                    System.out.print("Digite a categoria: ");
                    String categoria = sc.nextLine();
                    List<ProdutoDAO.Produto> produtosPorCategoria = produtoDAO.buscarPorCategoria(categoria);
                    System.out.println("\n=== PRODUTOS DA CATEGORIA: " + categoria + " ===");
                    for (ProdutoDAO.Produto p : produtosPorCategoria) {
                        System.out.println(p);
                    }
                    break;

                case 0:
                    break;

                default:
                    System.out.println("Opção inválida!");
            }
        } catch (Exception e) {
            System.out.println("Erro ao gerenciar produtos: " + e.getMessage());
            sc.nextLine();
        }
    }

    private static void editarCadastro(ClienteDAO clienteDAO, Scanner sc) {
        try {
            System.out.println("\n=== EDIÇÃO DE CADASTRO ===");
            System.out.print("Digite seu CPF para verificação (apenas números): ");
            String cpfStr = sc.nextLine();
            Long cpf = Long.parseLong(cpfStr.replaceAll("[^0-9]", ""));

            if (!clienteDAO.verificarCadastro(cpf)) {
                System.out.println("CPF não cadastrado!");
                System.out.println("É necessário se cadastrar antes de editar dados.");
                System.out.print("Deseja se cadastrar agora? (S/N): ");
                String resposta = sc.nextLine();

                if (resposta.equalsIgnoreCase("S")) {
                    cadastrarCliente(clienteDAO, sc);
                }
                return;
            }

            Cliente cliente = clienteDAO.buscarPorCpf(cpf);
            if (cliente == null) {
                System.out.println("Erro ao carregar dados do cliente!");
                return;
            }

            int opcaoEdicao;
            do {
                System.out.println("\n=== MEUS DADOS CADASTRAIS ===");
                System.out.println("1. Ver meus dados");
                System.out.println("2. Editar nome");
                System.out.println("3. Editar telefone");
                System.out.println("4. Editar endereço");
                System.out.println("5. Editar data de nascimento");
                System.out.println("6. Editar todos os dados");
                System.out.println("0. Voltar ao menu principal");
                System.out.print("Escolha uma opção: ");

                opcaoEdicao = sc.nextInt();
                sc.nextLine();

                switch (opcaoEdicao) {
                    case 1:
                        exibirDadosCliente(cliente);
                        break;
                    case 2:
                        editarNome(clienteDAO, cliente, sc);
                        break;
                    case 3:
                        editarTelefone(clienteDAO, cliente, sc);
                        break;
                    case 4:
                        editarEndereco(clienteDAO, cliente, sc);
                        break;
                    case 5:
                        editarDataNascimento(clienteDAO, cliente, sc);
                        break;
                    case 6:
                        editarTodosDados(clienteDAO, cliente, sc);
                        break;
                    case 0:
                        System.out.println("Voltando ao menu principal...");
                        break;
                    default:
                        System.out.println("Opção inválida!");
                }
            } while (opcaoEdicao != 0);

        } catch (NumberFormatException e) {
            System.out.println("Erro: CPF deve conter apenas números!");
        } catch (Exception e) {
            System.out.println("Erro ao editar cadastro: " + e.getMessage());
        }
    }

    private static void exibirDadosCliente(Cliente cliente) {
        System.out.println("\n=== MEUS DADOS ===");
        System.out.println("Nome: " + cliente.getNome());
        System.out.println("CPF: " + cliente.getCpf());
        System.out.println("Telefone: " + cliente.getTelefone());
        System.out.println("Endereço: " + cliente.getEndereco());
        System.out.println("Data de Nascimento: " + cliente.getDataNascimentoFormatada());
    }

    private static void editarNome(ClienteDAO clienteDAO, Cliente cliente, Scanner sc) {
        try {
            System.out.println("\n=== EDITAR NOME ===");
            System.out.println("Nome atual: " + cliente.getNome());
            System.out.print("Digite o novo nome: ");
            String novoNome = sc.nextLine();

            if (novoNome.trim().isEmpty()) {
                System.out.println("Nome não pode ser vazio!");
                return;
            }

            cliente.setNome(novoNome);
            boolean sucesso = clienteDAO.atualizarCliente(cliente);

            if (sucesso) {
                System.out.println("Nome atualizado com sucesso!");
            } else {
                System.out.println("Erro ao atualizar nome!");
            }
        } catch (Exception e) {
            System.out.println("Erro ao editar nome: " + e.getMessage());
        }
    }

    private static void editarTelefone(ClienteDAO clienteDAO, Cliente cliente, Scanner sc) {
        try {
            System.out.println("\n=== EDITAR TELEFONE ===");
            System.out.println("Telefone atual: " + cliente.getTelefone());
            System.out.print("Digite o novo telefone: ");
            String novoTelefone = sc.nextLine();

            if (novoTelefone.trim().isEmpty()) {
                System.out.println("Telefone não pode ser vazio!");
                return;
            }

            cliente.setTelefone(novoTelefone);
            boolean sucesso = clienteDAO.atualizarCliente(cliente);

            if (sucesso) {
                System.out.println("Telefone atualizado com sucesso!");
            } else {
                System.out.println("Erro ao atualizar telefone!");
            }
        } catch (Exception e) {
            System.out.println("Erro ao editar telefone: " + e.getMessage());
        }
    }

    private static void editarEndereco(ClienteDAO clienteDAO, Cliente cliente, Scanner sc) {
        try {
            System.out.println("\n=== EDITAR ENDEREÇO ===");
            System.out.println("Endereço atual: " + cliente.getEndereco());
            System.out.print("Digite o novo endereço: ");
            String novoEndereco = sc.nextLine();

            if (novoEndereco.trim().isEmpty()) {
                System.out.println("Endereço não pode ser vazio!");
                return;
            }

            cliente.setEndereco(novoEndereco);
            boolean sucesso = clienteDAO.atualizarCliente(cliente);

            if (sucesso) {
                System.out.println("Endereço atualizado com sucesso!");
            } else {
                System.out.println("Erro ao atualizar endereço!");
            }
        } catch (Exception e) {
            System.out.println("Erro ao editar endereço: " + e.getMessage());
        }
    }

    private static void editarDataNascimento(ClienteDAO clienteDAO, Cliente cliente, Scanner sc) {
        try {
            System.out.println("\n=== EDITAR DATA DE NASCIMENTO ===");
            System.out.println("Data de nascimento atual: " + cliente.getDataNascimentoFormatada());
            System.out.print("Digite a nova data de nascimento (DD/MM/AAAA): ");
            String novaDataStr = sc.nextLine();

            try {
                SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
                Date novaData = sdf.parse(novaDataStr);
                cliente.setDataNascimento(novaData);

                boolean sucesso = clienteDAO.atualizarCliente(cliente);

                if (sucesso) {
                    System.out.println("Data de nascimento atualizada com sucesso!");
                } else {
                    System.out.println("Erro ao atualizar data de nascimento!");
                }
            } catch (ParseException e) {
                System.out.println("Formato de data inválido! Use DD/MM/AAAA.");
            }
        } catch (Exception e) {
            System.out.println("Erro ao editar data de nascimento: " + e.getMessage());
        }
    }

    private static void editarTodosDados(ClienteDAO clienteDAO, Cliente cliente, Scanner sc) {
        try {
            System.out.println("\n=== EDITAR TODOS OS DADOS ===");
            System.out.println("Dados atuais:");
            exibirDadosCliente(cliente);
            System.out.println("\nDigite os novos dados:");

            System.out.print("Novo nome [" + cliente.getNome() + "]: ");
            String novoNome = sc.nextLine();
            if (!novoNome.trim().isEmpty()) {
                cliente.setNome(novoNome);
            }

            System.out.print("Novo telefone [" + cliente.getTelefone() + "]: ");
            String novoTelefone = sc.nextLine();
            if (!novoTelefone.trim().isEmpty()) {
                cliente.setTelefone(novoTelefone);
            }

            System.out.print("Novo endereço [" + cliente.getEndereco() + "]: ");
            String novoEndereco = sc.nextLine();
            if (!novoEndereco.trim().isEmpty()) {
                cliente.setEndereco(novoEndereco);
            }

            System.out.print("Nova data de nascimento (DD/MM/AAAA) [" + cliente.getDataNascimentoFormatada() + "]: ");
            String novaDataStr = sc.nextLine();
            if (!novaDataStr.trim().isEmpty()) {
                try {
                    SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
                    Date novaData = sdf.parse(novaDataStr);
                    cliente.setDataNascimento(novaData);
                } catch (ParseException e) {
                    System.out.println("Formato de data inválido! Mantendo data anterior.");
                }
            }

            boolean sucesso = clienteDAO.atualizarCliente(cliente);

            if (sucesso) {
                System.out.println("\nTodos os dados foram atualizados com sucesso!");
                System.out.println("\nDados atualizados:");
                exibirDadosCliente(cliente);
            } else {
                System.out.println("Erro ao atualizar dados!");
            }
        } catch (Exception e) {
            System.out.println("Erro ao editar dados: " + e.getMessage());
        }
    }

    // NOVO MÉTODO: Cancelar pedido pelo menu principal
    private static void cancelarPedidoMenuPrincipal(Scanner sc) {
        try {
            System.out.println("\n=== CANCELAMENTO DE PEDIDO ===");
            System.out.print("Digite seu CPF para verificação (apenas números): ");
            String cpfStr = sc.nextLine();
            Long cpf = Long.parseLong(cpfStr.replaceAll("[^0-9]", ""));

            ClienteDAO clienteDAO = new ClienteDAO();
            if (!clienteDAO.verificarCadastro(cpf)) {
                System.out.println("CPF não cadastrado!");
                System.out.print("Deseja se cadastrar? (S/N): ");
                String resposta = sc.nextLine();

                if (resposta.equalsIgnoreCase("S")) {
                    cadastrarCliente(clienteDAO, sc);
                }
                return;
            }

            iniciarCancelamento(cpf, sc);

        } catch (NumberFormatException e) {
            System.out.println("Erro: CPF deve conter apenas números!");
        } catch (Exception e) {
            System.out.println("Erro ao processar cancelamento: " + e.getMessage());
        }
    }

    private static void iniciarCancelamento(Long clienteCpf, Scanner sc) {
        try {
            PedidoDAO pedidoDAO = new PedidoDAO();
            List<PedidoDAO.Pedido> pedidos = pedidoDAO.buscarPedidosPorCliente(clienteCpf);

            if (pedidos.isEmpty()) {
                System.out.println("Você não tem pedidos para cancelar.");
                return;
            }

            System.out.println("\n=== SEUS PEDIDOS ===");
            for (PedidoDAO.Pedido pedido : pedidos) {
                System.out.println("\n--- Pedido #" + pedido.getIdPedido() + " ---");
                System.out.println("Data: " + pedido.getDataPedido());
                System.out.println("Status: " + pedido.getStatus());
                System.out.println("Valor Total: R$ " + String.format("%.2f", pedido.getValorTotal()));

                if ("EM PROCESSAMENTO".equals(pedido.getStatus())) {
                    System.out.println("✅ Pode ser cancelado");
                } else {
                    System.out.println("❌ Não pode ser cancelado (status: " + pedido.getStatus() + ")");
                }
            }

            System.out.print("\nDigite o número do pedido que deseja cancelar (0 para voltar): ");
            int idPedido = sc.nextInt();
            sc.nextLine();

            if (idPedido == 0) {
                System.out.println("Operação cancelada.");
                return;
            }

            if (!pedidoDAO.pedidoPertenceAoCliente(idPedido, clienteCpf)) {
                System.out.println("Erro: Este pedido não pertence a você!");
                return;
            }

            if (!pedidoDAO.pedidoPodeSerCancelado(idPedido)) {
                System.out.println("Erro: Este pedido não pode ser cancelado!");
                System.out.println("Motivo: Pedido já foi processado ou enviado.");
                return;
            }

            System.out.println("\n=== CONFIRMAÇÃO DE CANCELAMENTO ===");
            System.out.println("ATENÇÃO: Esta ação NÃO pode ser desfeita!");
            System.out.println("1. O pedido será completamente removido");
            System.out.println("2. Os itens serão devolvidos ao estoque");
            System.out.println("3. O valor será estornado (se aplicável)");
            System.out.print("\nTem certeza que deseja cancelar o pedido #" + idPedido + "? (S/N): ");

            String confirmacao = sc.nextLine();

            if (confirmacao.equalsIgnoreCase("S")) {
                boolean sucesso = pedidoDAO.cancelarPedido(idPedido, clienteCpf);

                if (sucesso) {
                    System.out.println("\n✅ PEDIDO CANCELADO COM SUCESSO!");
                    System.out.println("Pedido #" + idPedido + " foi removido do sistema.");
                    System.out.println("Os itens foram devolvidos ao estoque.");
                } else {
                    System.out.println("\n❌ ERRO AO CANCELAR PEDIDO!");
                    System.out.println("Tente novamente mais tarde.");
                }
            } else {
                System.out.println("Cancelamento não confirmado. O pedido permanece ativo.");
            }

        } catch (NumberFormatException e) {
            System.out.println("Erro: Digite um número válido!");
        } catch (SQLException e) {
            System.out.printf("Erro no banco de dados: %s%n", e.getMessage());
        } catch (Exception e) {
            System.out.println("Erro ao cancelar pedido: " + e.getMessage());
        }
    }
}