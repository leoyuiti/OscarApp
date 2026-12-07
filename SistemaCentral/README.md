# Sistema Central – Oscar App

API REST em PHP + MySQL (XAMPP). Todas as respostas são JSON.

## Instalação
1. Inicie Apache e MySQL no XAMPP.
2. phpMyAdmin → Importar → `banco/oscar.sql`.
3. Copie `oscar-api` para `C:\xampp\htdocs\oscar-api`.

## Endpoints

| Método | Endpoint | Corpo | Respostas |
|---|---|---|---|
| POST | `/oscar-api/login.php` | `{"login","senha"}` | 200 `{sucesso, usuarioId, nome, token, jaVotou, filmeVotado, diretorVotado}` · 400 campos vazios · 401 login/senha incorretos |
| POST | `/oscar-api/votar.php` | `{"usuarioId","token","filmeId","filmeNome","diretorId","diretorNome"}` | 200 voto registrado · 400 dados inválidos ou filme/diretor fora dos indicados · 401 token inválido · 409 usuário já votou |
| POST | `/oscar-api/indicados.php` | — | 200 `{filmes, diretores}` quantidade carregada no banco · 502 JSONs indisponíveis |

- **Token:** `login.php` chama `token.php`, que gera um número de 0 a 100, cria uma nova sessão na tabela `sessao` e desativa as anteriores. Só o token do último login é aceito.
- **Indicados:** `filme.json` e `diretor.json` são lidos de `URL_FILMES` e `URL_DIRETORES` (`config.php`). Se o servidor da Academia não responder, são usadas as cópias locais da pasta `oscar-api`. A cada voto, as tabelas `filme` e `diretor` são atualizadas com o conteúdo atual dos JSONs, e o voto só é aceito se o filme e o diretor estiverem entre os indicados.

## Usuários de teste (senha `oscar123`)

| login | situação |
|---|---|
| ana | já votou |
| bruno, carla | já logaram, sem voto |
| diego, elisa | nunca usados |
