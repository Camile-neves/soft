import java.util.ArrayList;
import java.util.Scanner;

import bean.AutorBean;
import bean.ClienteBean;
import bean.EmprestimoBean;
import bean.ItemPedidoBean;
import bean.LivroBean;
import bean.PedidoBean;
import bean.ProdutoBean;
import controller.ClienteController;
import controller.AutorController;
import controller.EmprestimoController;
import controller.ItemPedidoController;
import controller.LivroAutorController;
import controller.LivroController;
import controller.PedidoController;
import controller.ProdutoController;


public class Principal {

    /** Lê um inteiro, repetindo a pergunta até o usuário digitar um valor válido. */
    public static int lerInt(Scanner sc) {

        while (true) {

            try {

                return Integer.parseInt(sc.nextLine().trim());

            } catch (NumberFormatException e) {

                System.out.print("Valor inválido. Digite um número inteiro: ");
            }
        }
    }

    /** Lê um decimal (aceita vírgula), repetindo até o valor ser válido. */
    public static double lerDouble(Scanner sc) {

        while (true) {

            try {

                return Double.parseDouble(sc.nextLine().trim().replace(",", "."));

            } catch (NumberFormatException e) {

                System.out.print("Valor inválido. Digite um número: ");
            }
        }
    }

    public static void pausar(Scanner sc) {

        System.out.println("\nPressione ENTER para continuar...");
        sc.nextLine();
    }

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        ClienteController controller =
                new ClienteController();
        LivroController livroController =
                new LivroController();
        AutorController autorController =
                new AutorController();
        LivroAutorController livroAutorController =
                new LivroAutorController();
        ProdutoController produtoController =
                new ProdutoController();
        PedidoController pedidoController =
                new PedidoController();
        ItemPedidoController itemPedidoController =
                new ItemPedidoController();
        EmprestimoController emprestimoController =
                new EmprestimoController();
        int opcao;

        do {

            System.out.println("\n==================================================");
            System.out.println("         SISTEMA CAFÉ LITERÁRIO");
            System.out.println("==================================================");

            System.out.println("\n--- CLIENTE ---");
            System.out.println(" 1 - Inserir Cliente");
            System.out.println(" 2 - Listar Clientes");
            System.out.println(" 3 - Remover Cliente");

            System.out.println("\n--- LIVRO ---");
            System.out.println(" 4 - Inserir Livro");
            System.out.println(" 5 - Listar Livros");
            System.out.println(" 6 - Remover Livro");

            System.out.println("\n--- PRODUTO ---");
            System.out.println(" 7 - Inserir Produto");
            System.out.println(" 8 - Listar Produtos");
            System.out.println(" 9 - Remover Produto");

            System.out.println("\n--- COMANDA ---");
            System.out.println("10 - Criar Comanda");
            System.out.println("11 - Listar Comandas");
            System.out.println("12 - Remover Comanda");

            System.out.println("\n--- ITEM_DA_COMADA ---");
            System.out.println("13 - Adicionar Produto a Comanda");
            System.out.println("14 - Listar Produtos das Comandas");
            System.out.println("15 - Remover Produto da Comanda");

            System.out.println("\n--- EMPRÉSTIMO ---");
            System.out.println("16 - Inserir Empréstimo");
            System.out.println("17 - Listar Empréstimos");
            System.out.println("18 - Remover Empréstimo");

            System.out.println("\n--- CONSULTAS ---");
            System.out.println("19 - Pedidos com Produtos");
            System.out.println("20 - Clientes com Gasto Acima da Média");
            System.out.println("21 - Produto Mais Vendido");

            System.out.println("\n--- AUTOR ---");
            System.out.println(" 22 - Inserir Autor");
            System.out.println(" 23 - Listar Autores");
            System.out.println(" 24 - Remover Autor");
            System.out.println();

            System.out.println(" 0 - Sair");

            System.out.print("\nEscolha uma opção: ");

            opcao = lerInt(sc);

            switch (opcao) {

                case 1:

                    System.out.print("Nome: ");
                    String nome = sc.nextLine();
                    if(!nome.matches("[A-Za-zÀ-ÿ ]+")) {

                        System.out.println(
                            "Erro: o nome deve conter apenas letras.");
                    
                        pausar(sc);
                        break;
                    }

                    System.out.print("Email: ");
                    String email = sc.nextLine();
                    if(!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {

                        System.out.println(
                            "Erro: email inválido.");
                    
                        pausar(sc);
                        break;
                    }

                    System.out.print("Telefone: ");
                    String telefone = sc.nextLine();
                    if(!telefone.matches("\\d+")) {

                        System.out.println(
                            "Erro: telefone deve conter apenas números.");
                    
                        pausar(sc);
                        break;
                    }

                    ClienteBean cliente =
                            new ClienteBean(
                                    nome,
                                    email,
                                    telefone);

                    if (controller.inserir(cliente)) {

                        System.out.println(
                                "Cliente inserido com sucesso!");
                    }

                    pausar(sc);
                    break;

                case 2:

                    ArrayList<ClienteBean> lista =
                            controller.listar();

                    System.out.println("\n==========================================================================");
                    System.out.printf("%-5s %-25s %-30s %-15s\n",
                            "ID", "NOME", "EMAIL", "TELEFONE");
                    System.out.println("==========================================================================");

                    for (ClienteBean c : lista) {

                        System.out.printf("%-5d %-25s %-30s %-15s\n",
                                c.getIdCliente(),
                                c.getNome(),
                                c.getEmail(),
                                c.getTelefone());
                    }
                    pausar(sc);
                    break;

                case 3:
                    ArrayList<ClienteBean> listaClientes =
                                controller.listar();

                        System.out.println("\nCLIENTES CADASTRADOS:");

                        for(ClienteBean c : listaClientes) {

                        System.out.println(
                                c.getIdCliente()
                                + " - "
                                + c.getNome());
                        }

                    System.out.print("ID: ");

                    int id = lerInt(sc);

                    if (controller.remover(id)) {

                        System.out.println(
                                "Cliente removido!");
                    }

                    pausar(sc);
                    break;
                case 4:

                    ArrayList<AutorBean> autores =
                            autorController.listar();

                    if(autores.isEmpty()) {

                        System.out.println(
                                "Não há autores cadastrados. Cadastre um autor primeiro.");

                        pausar(sc);
                        break;
                    }

                    System.out.print("Título: ");
                    String titulo = sc.nextLine().trim();

                    if(titulo.isEmpty()) {

                        System.out.println(
                                "O título não pode ficar vazio.");

                        pausar(sc);
                        break;
                    }

                    System.out.print("Preço: ");

                    double preco = lerDouble(sc);

                    if(preco < 0) {

                        System.out.println(
                                "Preço inválido.");

                        pausar(sc);
                        break;
                    }

                    System.out.println(
                            "\nAUTORES CADASTRADOS");
                    System.out.println(
                            "====================================");

                    for(AutorBean a : autores) {

                        System.out.printf(
                                "%d - %s%n",
                                a.getIdAutor(),
                                a.getNome());
                    }

                    // Os autores são escolhidos ANTES de gravar o livro, assim
                    // nenhum livro fica salvo sem autor. (No código antigo, um ID
                    // inválido encerrava o laço, pois o "continue" de um do-while
                    // salta para a condição, onde "continuar" ainda estava vazio.)
                    LivroBean livro = new LivroBean();

                    livro.setTitulo(titulo);
                    livro.setPreco(preco);

                    String continuar = "S";

                    while(continuar.equalsIgnoreCase("S")) {

                        System.out.print(
                                "\nID do autor: ");

                        int idAutor = lerInt(sc);

                        AutorBean escolhido = null;

                        for(AutorBean a : autores) {

                            if(a.getIdAutor() == idAutor) {

                                escolhido = a;
                                break;
                            }
                        }

                        if(escolhido == null) {

                            System.out.println(
                                    "Autor não encontrado.");

                            continue;
                        }

                        boolean jaVinculado = false;

                        for(AutorBean a : livro.getAutores()) {

                            if(a.getIdAutor() == idAutor) {

                                jaVinculado = true;
                                break;
                            }
                        }

                        if(jaVinculado) {

                            System.out.println(
                                    "Este autor já está vinculado ao livro.");

                            continue;
                        }

                        livro.adicionarAutor(escolhido);

                        System.out.println(
                                "Autor adicionado!");

                        System.out.print(
                                "Deseja adicionar outro autor? (S/N): ");

                        continuar = sc.nextLine().trim();
                    }

                    if(livroController.inserir(livro)) {

                        System.out.println(
                                "\nLivro inserido com sucesso!");
                    }

                    pausar(sc);
                    break;

                case 5:

                    ArrayList<LivroBean> livros =
                            livroController.listar();
                
                    System.out.println("\n================================================================================================");
                    System.out.printf("%-5s %-35s %-35s %-10s%n",
                            "ID",
                            "TÍTULO",
                            "AUTORES",
                            "PREÇO");
                
                    System.out.println("================================================================================================");
                
                    for(LivroBean l : livros) {
                
                        ArrayList<AutorBean> autoresLivro =
                                livroAutorController
                                .listarAutoresLivro(
                                        l.getIdLivro());
                
                        String nomesAutores = "";
                
                        for(AutorBean a : autoresLivro) {
                
                            if(!nomesAutores.isEmpty()) {
                
                                nomesAutores += ", ";
                            }
                
                            nomesAutores += a.getNome();
                        }
                
                        System.out.printf(
                                "%-5d %-35s %-35s R$ %-10.2f%n",
                                l.getIdLivro(),
                                l.getTitulo(),
                                nomesAutores,
                                l.getPreco());
                    }
                
                    System.out.println("================================================================================================");
                
                    System.out.println(
                            "Total de livros: "
                            + livros.size());
                
                    pausar(sc);
                    break;
                
                case 6:

                    ArrayList<LivroBean> listaLivros =
                            livroController.listar();
                
                    System.out.println("\nLIVROS CADASTRADOS:");
                
                    for(LivroBean l : listaLivros) {
                
                        System.out.println(
                                l.getIdLivro()
                                + " - "
                                + l.getTitulo());
                    }
                
                    System.out.print(
                                "ID do livro para remover: ");
                        
                        int idLivro =
                                lerInt(sc);
                        
                        if(livroController.remover(idLivro)) {
                        
                        
                        System.out.println(
                                "Livro removido com sucesso!");
                }
                
                    pausar(sc);
                    break;
                case 7:

                        String nomeProduto;
                
                        while(true) {
                
                        System.out.print("Nome: ");
                        nomeProduto = sc.nextLine();
                
                        if(nomeProduto.matches(".*\\d.*")) {
                
                                System.out.println(
                                        "O nome do produto não pode conter números.");
                        }
                        else if(nomeProduto.trim().isEmpty()) {
                
                                System.out.println(
                                        "Digite um nome válido.");
                        }
                        else {
                
                                break;
                        }
                        }
                
                        String categoria;
                
                        while(true) {
                
                        System.out.print("Categoria: ");
                        categoria = sc.nextLine();
                
                        if(categoria.matches(".*\\d.*")) {
                
                                System.out.println(
                                        "A categoria não pode conter números.");
                        }
                        else if(categoria.trim().isEmpty()) {
                
                                System.out.println(
                                        "Digite uma categoria válida.");
                        }
                        else {
                
                                break;
                        }
                        }
                
                        double precoProduto = 0;
                
                        while(true) {
                
                        try {
                
                                System.out.print("Preço: ");
                
                                precoProduto =
                                        Double.parseDouble(
                                                sc.nextLine().replace(",", "."));
                
                                if(precoProduto <= 0) {
                
                                System.out.println(
                                        "O preço deve ser maior que zero.");
                                }
                                else {
                
                                break;
                                }
                
                        } catch(Exception e) {
                
                                System.out.println(
                                        "Digite apenas números para o preço.");
                        }
                        }
                
                        ProdutoBean produto =
                                new ProdutoBean(
                                        nomeProduto,
                                        categoria,
                                        precoProduto);
                
                        if(produtoController.inserir(produto)) {
                
                        System.out.println(
                                "Produto inserido!");
                        }
                
                        pausar(sc);
                        break;
                case 8:

                    ArrayList<ProdutoBean> produtos =
                            produtoController.listar();
                
                    System.out.println("\n==============================================================");
                    System.out.printf("%-5s %-25s %-20s %-10s\n",
                            "ID", "PRODUTO", "CATEGORIA", "PREÇO");
                    System.out.println("==============================================================");

                    for (ProdutoBean p : produtos) {

                        System.out.printf("%-5d %-25s %-20s R$ %-10.2f\n",
                                p.getIdProduto(),
                                p.getNome(),
                                p.getCategoria(),
                                p.getPreco());
                    }
                
                    pausar(sc);
                    break;
                case 9:
                    ArrayList<ProdutoBean> listaProdutos =
                                produtoController.listar();

                        System.out.println("\nPRODUTOS CADASTRADOS:");

                        for(ProdutoBean p : listaProdutos) {

                        System.out.println(
                                p.getIdProduto()
                                + " - "
                                + p.getNome());
                        }

                    System.out.print("ID: ");
                
                    int idProduto = lerInt(sc);
                
                    if(produtoController.remover(idProduto)) {

                        System.out.println(
                            "Produto removido com sucesso!");
                    }
                
                    pausar(sc);
                    break;
                case 10:

                        ArrayList<ClienteBean> listarClientes =
                                controller.listar();

                        System.out.println("\n========================================");
                        System.out.println("CLIENTES CADASTRADOS");
                        System.out.println("========================================");

                        for(ClienteBean c : listarClientes) {

                                System.out.println(
                                        c.getIdCliente()
                                        + " - "
                                        + c.getNome());
                        }

                        System.out.print("\nID Cliente: ");

                        int idClientePedido =
                                lerInt(sc);

                        java.sql.Date dataPedido =
                                new java.sql.Date(
                                        System.currentTimeMillis());

                        PedidoBean pedido =
                                new PedidoBean(
                                        dataPedido,
                                        0,
                                        idClientePedido);

                        if(pedidoController.inserir(pedido)) {

                                System.out.println(
                                        "\nComanda criada com sucesso!");
                        }

                        pausar(sc);
                        break;
                case 11:

                        pedidoController.listarComandasDetalhado();
                
                        pausar(sc);
                        break;
                case 12:
                        pedidoController.listarPedidosParaSelecao();

                    System.out.print("ID Pedido: ");
                
                    int idPedido =
                            lerInt(sc);
                
                    if(pedidoController.remover(idPedido)) {

                        System.out.println(
                                "Pedido removido com sucesso!");
                        }
                
                    pausar(sc);
                    break;
                case 13:
                        pedidoController.listarComandasComCliente();

                        System.out.print("N° da Comanda: ");
                        int pedidoItem =
                                lerInt(sc);
                        

                        String outroProduto;

                        do {
                                ArrayList<ProdutoBean> listarProdutos =
                                        produtoController.listar();

                                System.out.println("\n========================================");
                                System.out.println("PRODUTOS DISPONÍVEIS");
                                System.out.println("========================================");

                                for(ProdutoBean p : listarProdutos) {

                                System.out.printf(
                                        "%d - %s (R$ %.2f)\n",
                                        p.getIdProduto(),
                                        p.getNome(),
                                        p.getPreco());
                                }

                                System.out.print("ID Produto: ");
                                int produtoItem =
                                        lerInt(sc);

                                System.out.print("Quantidade: ");
                                int quantidade = lerInt(sc);

                                double valor =
                                        produtoController.buscarPreco(
                                                produtoItem);

                                if(valor <= 0) {

                                        System.out.println(
                                                "Produto não encontrado.");
                                }
                                else if(quantidade <= 0) {

                                        System.out.println(
                                                "A quantidade deve ser maior que zero.");
                                }
                                else {

                                        // arredonda para 2 casas (evita 0.1*3 = 0.30000000000000004)
                                        double subtotal =
                                                Math.round(valor * quantidade * 100.0) / 100.0;

                                        System.out.println(
                                                "Subtotal do item: R$ "
                                                + String.format("%.2f", subtotal));

                                        ItemPedidoBean item =
                                                new ItemPedidoBean(
                                                        pedidoItem,
                                                        produtoItem,
                                                        quantidade,
                                                        subtotal);

                                        if(itemPedidoController.inserir(item)) {

                                                double totalAcumuladoComanda =
                                                        pedidoController.buscarValorComanda(
                                                                pedidoItem);

                                                System.out.println(
                                                        "Produto adicionado à comanda!");
                                                System.out.println(
                                                        "Total acumulado da comanda: R$ "
                                                        + String.format("%.2f", totalAcumuladoComanda));
                                        }
                                }

                                System.out.print(
                                        "\nAdicionar outro produto na mesma comanda? (S/N): ");

                                outroProduto = sc.nextLine();

                        } while(outroProduto.equalsIgnoreCase("S"));

                        pausar(sc);
                        break;
                case 14:

                        itemPedidoController.listarDetalhado();
            
                        pausar(sc);
                        break;
                case 15:

                        itemPedidoController.listarParaRemocao();

                        System.out.print(
                                "ID para remover o produto desejado: ");

                        int idItem =
                                lerInt(sc);

                        if(itemPedidoController.remover(idItem)) {

                                System.out.println(
                                "Produto removido da comanda com sucesso!");
                        }

                        pausar(sc);
                        break;
                case 16:

                    java.time.LocalDate hoje = java.time.LocalDate.now();

                    java.sql.Date dataEmprestimo =
                            java.sql.Date.valueOf(hoje);

                    System.out.println(
                        "Data do empréstimo: "
                        + dataEmprestimo);

                    java.sql.Date dataDevolucao = null;

                    while(dataDevolucao == null) {

                        try {

                            System.out.print(
                                    "Data Devolução (AAAA-MM-DD): ");

                            dataDevolucao =
                                    java.sql.Date.valueOf(
                                            sc.nextLine().trim());

                        } catch(Exception e) {

                            System.out.println(
                                "Data inválida! Utilize apenas números no formato AAAA-MM-DD.");
                        }
                    }

                    // Diferença em dias de calendário. A versão anterior subtraía
                    // milissegundos (agora - meia-noite), e uma devolução para
                    // amanhã resultava em 0 dias e era rejeitada.
                    long dias =
                            java.time.temporal.ChronoUnit.DAYS.between(
                                    hoje,
                                    dataDevolucao.toLocalDate());

                    if(dias <= 0) {

                        System.out.println(
                                "A data de devolução deve ser posterior à data do empréstimo.");

                        pausar(sc);
                        break;
                    }

                    System.out.println(
                            "Período do empréstimo: "
                            + dias
                            + " dias");

                    ArrayList<ClienteBean> clientes =
                                controller.listar();

                        System.out.println("\nCLIENTES CADASTRADOS");
                        System.out.println("====================================");

                        for(ClienteBean c : clientes) {

                        System.out.printf(
                                "%-5d %s%n",
                                c.getIdCliente(),
                                c.getNome());
                        }
                    System.out.print(
                            "ID Cliente: ");
                
                    int idClienteEmp =
                            lerInt(sc);
                    ArrayList<LivroBean> livrosID =
                                livroController.listar();

                        System.out.println("\nLIVROS DISPONÍVEIS");
                        System.out.println("====================================");

                        for(LivroBean l : livrosID) {

                        System.out.printf(
                                "%-5d %s%n",
                                l.getIdLivro(),
                                l.getTitulo());
                        }
                    System.out.print(
                            "ID Livro: ");
                
                    int idLivroEmp =
                            lerInt(sc);
                
                    EmprestimoBean emp =
                            new EmprestimoBean(
                                    dataEmprestimo,
                                    dataDevolucao,
                                    idClienteEmp,
                                    idLivroEmp);
                
                    if(emprestimoController.inserir(emp)) {
                
                        System.out.println(
                            "Empréstimo cadastrado com sucesso!");
                    }
                
                    pausar(sc);
                    break;
                case 17:

                        emprestimoController
                                .listarEmprestimosDetalhados();

                        pausar(sc);
                        break;
                case 18:
                        emprestimoController.listarParaRemocao();

                        System.out.print(
                                "\nID Empréstimo: ");

                        int idEmprestimo =
                                lerInt(sc);

                        if(emprestimoController.remover(idEmprestimo)) {

                        System.out.println(
                                "Empréstimo removido com sucesso!");
                        }

                        pausar(sc);
                        break;
                    
                case 19:
                    System.out.println("\n======================================================================================");
                    System.out.printf("%-20s %-10s %-20s %-12s %-12s\n",
                            "CLIENTE",
                            "COMANDA",
                            "PRODUTO",
                            "QUANTIDADE",
                            "SUBTOTAL");
                    System.out.println("======================================================================================");
                                        
                        pedidoController
                            .listarPedidosComProdutos();
                    
                    pausar(sc);
                    break;
                case 20:

                    pedidoController
                            .clientesAcimaDaMedia();
                
                    pausar(sc);
                    break;
                case 21:

                    produtoController.produtoMaisVendido();
                
                    pausar(sc);
                
                    break;
                case 22:

                    String nomeAutor;
                
                    while(true) {
                
                        System.out.print("Nome do autor: ");
                        nomeAutor = sc.nextLine();
                
                        if(!nomeAutor.matches("[A-Za-zÀ-ÿ.' -]+")) {
                
                            System.out.println(
                                    "O nome do autor deve conter apenas letras.");
                
                            continue;
                        }
                
                        if(autorController.existeAutor(nomeAutor)) {
                
                            System.out.println(
                                    "Autor já cadastrado.");
                
                            break;
                        }
                
                        AutorBean autor =
                                new AutorBean();
                
                        autor.setNome(nomeAutor);
                
                        if(autorController.inserir(autor)) {
                
                            System.out.println(
                                    "Autor inserido com sucesso!");
                
                            break; // sai do while
                        }
                    }
                
                    pausar(sc);
                    break;
                case 23:

                    ArrayList<AutorBean> listarAutores =
                            autorController.listar();
                
                    System.out.println("\n========================================");
                    System.out.println("AUTORES CADASTRADOS");
                    System.out.println("========================================");
                
                    System.out.printf(
                            "%-5s %-30s%n",
                            "ID",
                            "NOME");
                
                    System.out.println("========================================");
                
                    for(AutorBean a : listarAutores) {
                
                        System.out.printf(
                                "%-5d %-30s%n",
                                a.getIdAutor(),
                                a.getNome());
                    }
                
                    pausar(sc);
                    break;
                case 24:

                    ArrayList<AutorBean> listaAutores =
                            autorController.listar();
                
                    System.out.println("\n========================================");
                    System.out.println("AUTORES CADASTRADOS");
                    System.out.println("========================================");
                
                    for(AutorBean a : listaAutores) {
                
                        System.out.printf(
                                "%-5d %s%n",
                                a.getIdAutor(),
                                a.getNome());
                    }
                
                    System.out.println("========================================");
                
                    System.out.print(
                            "ID do autor para remover: ");
                
                    int idAutor =
                            lerInt(sc);
                
                    if(autorController.remover(idAutor)) {
                
                        System.out.println(
                                "Autor removido com sucesso!");
                    }
                
                    pausar(sc);
                    break;
            }

        } while (opcao != 0);

        sc.close();
    }
}
