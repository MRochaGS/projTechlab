1. Função (para que serve o sistema)

O Techlab controla o parque de equipamentos de TI de uma organização e os chamados de suporte abertos para eles. Com ele é possível cadastrar servidores, estações de trabalho e dispositivos de rede, acompanhar o status de cada um (ativo, em manutenção, inativo ou descartado) e registrar problemas com prioridade e data. O sistema também calcula o custo de manutenção mensal de cada equipamento e o total do parque, e avisa a equipe quando algo importante acontece, como um chamado crítico.

2. Linguagem (por que Java)

O projeto é escrito em Java 21, uma linguagem orientada a objetos e fortemente tipada. Isso a torna adequada à disciplina, porque oferece classes abstratas, interfaces, herança, polimorfismo e exceções verificadas como recursos nativos. O projeto usa também recursos modernos da linguagem, como enum (para status e prioridade), record (para os DTOs), streams (para filtrar e ordenar coleções) e a classe LocalDateTime (para datas). Tudo isso reduz código repetitivo e deixa as regras mais fáceis de ler.

3. Ferramentas (o que é usado para construir e rodar)
JDK 21: fornece o compilador (javac) e a máquina virtual (java).
SQLite: banco relacional em um único arquivo (techlab.db), sem precisar instalar servidor.
Driver JDBC sqlite-jdbc: biblioteca que conecta o Java ao SQLite; fica na pasta db/.
Makefile: automatiza a compilação e a execução (make, make run, make run-csv, make clean). No Windows, os mesmos passos podem ser feitos direto pelo PowerShell.
Arquivo CSV: formato de texto usado na primeira etapa de persistência.
4. Arquitetura (como o código é organizado)

O código é dividido em pacotes, cada um com uma responsabilidade:

negocio: as entidades e regras (ativos, chamado, enums);
interfaces: os contratos entre as camadas;
dao: o acesso a dados (SQLite e CSV);
db: a conexão e a criação das tabelas;
servico: as regras de uso, como filtros e notificações;
dto: os objetos que expõem só os dados necessários;
excecoes: os erros próprios do domínio.

As camadas conversam por interfaces, então dá para trocar o CSV pelo SQLite (ou por outro banco) sem alterar os serviços.

5. Código: modelo de domínio

AtivoTI é a classe abstrata que guarda o que todo equipamento tem: id, código de patrimônio, modelo, status e data de aquisição. Os atributos são privados, e os setters rejeitam valores inválidos (texto vazio, data no futuro, RAM menor ou igual a zero). Servidor, EstacaoTrabalho e DispositivoRede herdam dela e acrescentam seus campos, além de implementar o cálculo do custo mensal, que é um exemplo de polimorfismo. ChamadoSuporte liga um problema a um ativo.

6. Código: contratos e exceções

Três interfaces definem o que cada parte deve oferecer: IConexaoBD (abrir conexão e criar tabelas), IPersistencia (salvar, buscar, listar, atualizar e deletar) e INotificavel (enviar avisos). Quando algo falha, o sistema lança exceções próprias, como EquipamentoNaoEncontradoException e FalhaConexaoBDException, em vez de devolver null ou uma mensagem genérica. Assim quem chama o código sabe exatamente o que deu errado e pode reagir.

7. Persistência (como os dados são guardados)

A gravação foi feita em duas etapas, com a mesma interface IPersistencia. Na primeira, AtivoCsvDAO grava os ativos em um arquivo CSV, uma linha por equipamento. Na etapa final, AtivoDAO e ChamadoDAO usam o SQLite por JDBC, com tabelas relacionadas por chave estrangeira. Remover um ativo apaga também os chamados dele (ON DELETE CASCADE). Todas as consultas usam PreparedStatement, o que impede que texto digitado seja interpretado como comando SQL.

8. Consultas em memória (coleções e DTOs)

Os serviços carregam os dados e trabalham com coleções genéricas e streams. É possível filtrar por status ou tipo, buscar por parte do modelo, ordenar por data de aquisição, agrupar por tipo e somar o custo mensal. Os chamados são ordenados do mais crítico para o menos urgente. Os DTOs (AtivoDTO e ChamadoDTO) entregam só os campos necessários para exibição, sem expor as entidades inteiras.

9. Execução e verificação

Para executar, compila-se o projeto e roda-se a classe Main, que faz uma demonstração completa: cria três ativos, lista, filtra, atualiza, provoca erros de propósito e abre chamados. Foi também executado um teste que passou por todos os métodos do CRUD de ativos e chamados, inclusive tentativas de SQL Injection, com 20 verificações e nenhuma falha. A saída da demonstração serve como evidência de que cada requisito foi atendido.

10. Limites e evolução

O projeto é uma aplicação de console, sem interface gráfica ou web, sem login e sem menu interativo. Os chamados são gravados apenas no banco (o CSV guarda só os ativos). Para o futuro, dá para trocar o SQLite por MySQL ou PostgreSQL criando uma nova implementação de IConexaoBD, e acrescentar uma interface para o usuário sem mexer nas regras de negócio.

11. Compilação e execução

Recomendo que o usuário utilize o make na hora de rodar o codigo
make          # compila
make run      # compila e executa com SQLite
make run-csv  # compila e executa com CSV
make clean    # limpa
