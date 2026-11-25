# CineArquivo

Um diário pessoal para organizar os filmes assistidos e os que você planeja assistir, com gênero, avaliação e comentários.

## Integrantes

- Eliézer Gabriel
- Stéfani Mello
- João Henrique

## Proposta

O CineArquivo ajuda a manter uma lembrança dos filmes vistos e uma lista para as próximas sessões. Possui cadastro e login locais, uma tela principal com filtros e um formulário para cadastrar ou editar filmes. Cada conta tem sua própria lista.

Na tela principal, use os filtros **Todos**, **Assistidos** e **Planejo assistir**. Toque em um filme para editar seus dados, alterar ou excluir o comentário e remover o registro com confirmação.

A barra inferior mantém as abas **Diário**, **Favoritos** e **Odiados** sempre visíveis, mesmo ao rolar as listas. Favoritos reúne filmes assistidos com notas a partir de quatro estrelas e Odiados reúne os que receberam até duas estrelas. Todas as telas mostram as avaliações na escala de cinco estrelas. Filmes planejados não entram nessas listas.

O cadastro exige nome e gênero. Filmes assistidos precisam de uma nota de meia a cinco estrelas; a data é preenchida com o dia atual e pode ser alterada no calendário. Local e comentário são opcionais. Filmes planejados ficam sem nota, data ou local. Ao assistir a um deles, use **Editar filme**, selecione **Assistido** e dê sua nota.

Os registros continuam disponíveis depois de fechar o app. O banco utiliza a versão 3, com migrações que preservam os filmes das versões anteriores. Na atualização, os filmes anteriores ao cadastro são associados ao primeiro usuário criado no aparelho. A nota permanece de 0 a 10 no banco e é dividida por dois para aparecer em cinco estrelas na interface.

## Tecnologias

- Kotlin e Android Studio
- Activities, DialogFragment e layouts XML
- Room (SQLite) para salvar os filmes no aparelho
- Material Components para os campos e botões

## Como executar

1. Abra esta pasta no Android Studio.
2. Aguarde a sincronização do Gradle.
3. Escolha um emulador ou conecte um aparelho Android (API 24 ou superior).
4. Execute a configuração `app`.
5. Toque em **Criar uma conta** e informe nome, e-mail, senha com pelo menos oito caracteres e confirmação da senha. O cadastro entra automaticamente no diário.
6. Use **Sair** na tela principal para voltar ao login e testar a entrada com o e-mail e a senha cadastrados.

Os dados são armazenados localmente no dispositivo. Desinstalar o aplicativo apaga o banco local.

Para testar no celular, instale o APK da versão **1.3** sobre a versão anterior. O aplicativo continua usando o mesmo banco local. Na pasta `app/build/outputs/apk/debug/`, o arquivo padrão gerado pelo Gradle é `app-debug.apk`.

## Cadastro e login

As contas são locais ao aparelho, sem servidor ou recuperação de senha por e-mail. O cadastro valida os campos e impede e-mails repetidos, ignorando diferenças entre maiúsculas e minúsculas. As senhas são armazenadas como hash PBKDF2-HMAC-SHA256 com salt aleatório e 600.000 iterações; a biblioteca Bouncy Castle mantém compatibilidade com Android 7.0. O cálculo é executado fora da thread da interface.

A sessão guarda apenas o identificador e o nome do usuário em SharedPreferences. Ao sair, a sessão e a pilha de telas são encerradas. As consultas do diário, favoritos, odiados e edição incluem o usuário atual.

- `LoginActivity` e `RegisterActivity`: formulários, validações e fluxo de entrada.
- `User` e `UserDao`: representação e persistência das contas no Room.
- `PasswordHasher`: geração do salt, cálculo e comparação do hash.
- `AuthSession`: sessão, entrada, saída e proteção das telas.
- `AuthUi`: espaçamento das telas de autenticação em relação às barras e ao teclado.

## Telas

As telas desta versão são login, cadastro de usuário, diário principal, cadastro/edição de filme, favoritos e odiados. As capturas estão em [prints/README.md](prints/README.md).

## Código do diário

- `MainActivity`: carrega os filmes em `onResume`, aplica os filtros e apresenta as opções de cada registro.
- `EditCommentDialogFragment`: apresenta o diálogo de edição de comentário e devolve o texto para a tela principal.
- `AddMovieActivity`: preenche e valida o formulário. Sem um ID, adiciona um filme; com um ID, edita o registro existente.
- `MovieAdapter`: preenche os cartões da lista a partir dos objetos `Movie`.
- `MovieNavigation`: configura a barra inferior comum e a navegação entre Diário, Favoritos e Odiados.
- `MovieDao` e `AppDatabase`: fazem o CRUD no Room e a migração do banco.

## Uso de Fragment

Ao escolher **Editar comentário**, a `MainActivity` abre o `EditCommentDialogFragment` usando o `supportFragmentManager`. O fragment recebe os dados do filme em um `Bundle`, cria o diálogo em `onCreateDialog` e envia o resultado com `setFragmentResult`. A Activity recebe o identificador do filme e o comentário, salva no Room apenas se o filme pertencer ao usuário atual e atualiza a lista. Cancelar fecha o diálogo sem salvar.

O texto em edição é guardado em `onSaveInstanceState`, para continuar disponível quando o Android recria a tela, como ao girar o aparelho. As seis Activities continuam responsáveis pelas telas do aplicativo.
