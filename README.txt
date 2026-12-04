PROJETO TF-SOFT - VERSAO COM 35 TESTES REDUZIDOS

O que foi alterado:
- Mantidos somente os testes dos models Cliente, Produto, Pedido, ItemPedido,
  Autor, Livro e Emprestimo.
- Cada model possui 5 testes: insercao com sucesso, tentativa de inserir dados
  invalidos, listagem, exclusao e tratamento de erro.
- Total: 35 testes.
- Nao foram incluidos testes de LivroAutor, Beans ou Controllers.
- Os codigos de producao em src, o pom.xml e os auxiliares FakeJdbc e Console
  foram mantidos. Os auxiliares sao usados pelos testes e nao sao funcionalidades
  adicionais do sistema.

Como executar:
1. Extraia o arquivo ZIP.
2. Abra um terminal dentro da pasta tf_soft (a pasta que contem pom.xml).
3. Execute: mvn clean test

Validacao realizada neste ambiente:
- Os arquivos Java de producao foram compilados com sucesso usando javac.
- Os arquivos de teste tambem passaram pela verificacao de compilacao Java.
- Nao foi possivel executar os testes JUnit/Maven neste ambiente porque o comando
  mvn e as bibliotecas JUnit nao estao instalados.
- Execute mvn clean test no seu computador para confirmar a execucao dos 35 testes.
