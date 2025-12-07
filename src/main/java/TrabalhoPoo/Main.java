package TrabalhoPoo;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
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

            System.out.print("CPF: ");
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

                Compra.iniciarCompra();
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
            ConsultaItem consulta = new ConsultaItem();
            java.util.List<ConsultaItem.Produto> produtos = consulta.readAll();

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
}