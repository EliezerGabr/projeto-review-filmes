# CineArquivo

Um diário pessoal para organizar os filmes assistidos e os que você planeja assistir, com gênero, avaliação e comentários.

## Integrantes

- Eliézer Gabriel
- Stéfani Mello
- João Henrique

## Proposta

O CineArquivo ajuda a manter uma lembrança dos filmes vistos e uma lista para as próximas sessões. Há um login demonstrativo, uma tela principal com filtros e um formulário para cadastrar ou editar filmes.

Na tela principal, use os filtros **Todos**, **Assistidos** e **Planejo assistir**. Toque em um filme para editar seus dados, alterar ou excluir o comentário e remover o registro com confirmação.

Os botões **Favoritos** e **Odiados** abrem as listas de filmes assistidos com notas a partir de quatro estrelas (8/10) e até duas estrelas (4/10), respectivamente. Filmes planejados não entram nessas listas.

O cadastro exige nome e gênero. Filmes assistidos precisam de uma nota de meia a cinco estrelas; a data é preenchida com o dia atual e pode ser alterada no calendário. Local e comentário são opcionais. Filmes planejados ficam sem nota, data ou local. Ao assistir a um deles, use **Editar filme**, selecione **Assistido** e dê sua nota.

Os registros continuam disponíveis depois de fechar o app. O banco utiliza a versão 2, com migração que preserva os filmes da versão anterior. A nota permanece de 0 a 10 no banco e é dividida por dois para aparecer em cinco estrelas na interface.

## Tecnologias

- Kotlin e Android Studio
- Activities e layouts XML
- Room (SQLite) para salvar os filmes no aparelho
- Material Components para os campos e botões

## Como executar

1. Abra esta pasta no Android Studio.
2. Aguarde a sincronização do Gradle.
3. Escolha um emulador ou conecte um aparelho Android (API 24 ou superior).
4. Execute a configuração `app`.
5. Na tela de entrada, use um e-mail válido e uma senha com pelo menos quatro caracteres. O acesso é demonstrativo e não consulta um servidor.

Os dados são armazenados localmente no dispositivo. Desinstalar o aplicativo apaga o banco local.

## Telas

As telas desta versão são login, diário principal, cadastro/edição de filme, favoritos e odiados. As capturas das telas do diário estão em [prints/README.md](prints/README.md).

## Código do diário

- `MainActivity`: carrega os filmes em `onResume`, aplica os filtros e apresenta as opções de cada registro.
- `AddMovieActivity`: preenche e valida o formulário. Sem um ID, adiciona um filme; com um ID, edita o registro existente.
- `MovieAdapter`: preenche os cartões da lista a partir dos objetos `Movie`.
- `MovieDao` e `AppDatabase`: fazem o CRUD no Room e a migração do banco.
