# Agenda de clientes • Aula 5

**Aluno** Daniel Fontes de Jesus Freitas<br>
**Turma** G101662 · Programação de Aplicativos

Aplicativo Android em Java para cadastrar clientes por nome e telefone. A agenda grava cada cadastro em SQLite e mostra os nomes em ordem alfabética. Ao girar a tela ou abrir o app novamente, a lista é carregada do banco.

## Capturas do aplicativo

As telas foram capturadas em um emulador Android 14 com dados fictícios. A [execução dos testes](https://github.com/DanielWhite001/atividade-5-android-sqlite/actions/runs/49188393586) conferiu os nomes, os telefones e a contagem de clientes.

| Validação do nome | Dois clientes cadastrados | Após encerrar e reabrir |
| :---: | :---: | :---: |
| <img src="docs/capturas/validacao.png" width="250" alt="Mensagem Informe o nome no formulário vazio"> | <img src="docs/capturas/cadastro.png" width="250" alt="Ana e Rita na lista em ordem alfabética"> | <img src="docs/capturas/reabertura.png" width="250" alt="Ana, Bruno e Rita após a reabertura do app"> |

Depois de cadastrar Bruno, a lista passa a ter três clientes. Na horizontal, o formulário e os contatos ficam lado a lado.

<img src="docs/capturas/girada.png" width="765" alt="Agenda na horizontal com três clientes em ordem alfabética">

## Da memória ao SQLite

O [primeiro commit](https://github.com/DanielWhite001/atividade-5-android-sqlite/tree/7307e291a957d49f3452f3fc7e7170b0b57c5a73) reproduz o cadastro em memória da Aula 4. A [migração para SQLite](https://github.com/DanielWhite001/atividade-5-android-sqlite/commit/f1a9e5365cb82dcc71e6506c3cd7658601c19352) mantém o modelo, o validador, a exceção e o adapter.

- [DbHelper](app/src/main/java/com/example/atividade5/DbHelper.java) cria o banco `agenda.db` e a tabela `cliente`, com `id INTEGER PRIMARY KEY AUTOINCREMENT`, `nome TEXT` e `telefone TEXT`. Na atualização da versão 1 para a 2, o método `onUpgrade` cria um índice por nome e ID e preserva os cadastros.
- [ClienteDao](app/src/main/java/com/example/atividade5/ClienteDao.java) mantém os métodos `void adicionar(String nome, String telefone)` e `List<Cliente> listar()`. A gravação usa `ContentValues` e `insert`. A leitura usa `rawQuery` com SQL fixo e ordena por nome e, em caso de empate, por ID. O cursor é fechado com `try-with-resources` e o banco com `helper.close()` em `finally`.
- [MainActivity](app/src/main/java/com/example/atividade5/MainActivity.java) usa o DAO ao criar a tela e depois de cada cadastro. O `ClienteValidador` lança `DadosInvalidosException` se o nome estiver em branco ou o telefone não tiver 10 ou 11 dígitos. O `ClienteAdapter` formata o número só na exibição, preservando zeros à esquerda no banco.

## Como executar

1. Abra a pasta do projeto no Android Studio e sincronize o Gradle. O projeto usa JDK 25 para o Gradle, SDK 37 para compilação e Java 11 para o código do app.
2. Selecione um aparelho ou emulador com Android 7.0 (API 24) ou superior e execute o módulo `app`.
3. Preencha o nome e o telefone com DDD, usando apenas dígitos no telefone, e toque em **Salvar cliente**.

## Como verificar a persistência

Cadastre os clientes fora de ordem. Confira a lista, gire a tela e compare os nomes e telefones. Em seguida, force a parada do aplicativo nas configurações do Android e abra a agenda novamente, sem limpar os dados. Os mesmos clientes devem aparecer na mesma ordem.

O [fluxo de testes](.github/workflows/android.yml) executa os testes do validador e do DAO, incluindo a migração do banco e a gravação de nomes com apóstrofos. O [teste de interface](.github/testar_agenda.py) confere a lista após cada cadastro, depois da rotação e após encerrar o processo e reabrir o app.
