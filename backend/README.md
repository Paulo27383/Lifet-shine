# LIFET SHINE API — publicação

Backend inicial para Cloudflare Workers + D1. O código inclui registo/login, sessões com access/refresh tokens, perfis, feed público, publicações, pesquisa de utilizadores, pedidos/aceitação de amizade, conversas, mensagens, notificações e denúncias.

## 1. Criar a base de dados D1

1. Cria/abre uma conta Cloudflare.
2. Cria um API Token com permissões **Workers Scripts: Edit**, **D1: Edit** e leitura da conta.
3. No GitHub, abre **Settings → Secrets and variables → Actions** e cria:
   - `CLOUDFLARE_API_TOKEN`
   - `CLOUDFLARE_ACCOUNT_ID`
   - `LIFET_JWT_SECRET` (valor aleatório forte com pelo menos 32 bytes).
4. O workflow manual cria a base D1 se ainda não existir, aplica as migrações e publica o Worker. Não precisas de escrever o ID D1 manualmente quando usas o workflow.
5. Para deploy local, instala `npm install`, executa `npx wrangler login`, cria a base com `npx wrangler d1 create lifet-shine-db` e substitui `REPLACE_WITH_D1_DATABASE_ID` em `wrangler.toml`.

## 2. Configurar o segredo e publicar

O workflow cria primeiro a versão protegida por uma verificação de configuração, guarda o segredo JWT como secret do Worker e publica novamente. Para deploy local, publica uma primeira versão, executa `npx wrangler secret put JWT_SECRET` e volta a executar `npx wrangler deploy`. O comando pede o valor sem o colocar no código. Nunca o guardes no Git, no APK ou em mensagens públicas.

## 3. Configurar o Android

Depois do deploy, copia o URL HTTPS do Worker, por exemplo `https://lifet-shine-api.<teu-subdominio>.workers.dev`.

No ficheiro local `~/.gradle/gradle.properties` (ou no `gradle.properties` local, que não deve ser enviado com segredos), define:

```properties
LIFET_API_BASE_URL=https://lifet-shine-api.<teu-subdominio>.workers.dev
```

O Gradle transforma esse valor em `BuildConfig.API_BASE_URL`. O cliente Android só aceita HTTPS. Não publiques o URL com placeholders.

## 4. Verificar o serviço

Abre `https://TEU-WORKER/health`. A resposta esperada contém `ok: true`. Depois, testa o registo e login na aplicação Android.

## Rotas implementadas nesta primeira entrega

- `POST /v1/auth/register`, `POST /v1/auth/login`, `POST /v1/auth/refresh`, `POST /v1/auth/logout`
- `GET /v1/me`, `POST /v1/me/profile`
- `GET /v1/feed`, `POST /v1/posts`
- `PUT /v1/posts/:id/reaction`, `DELETE /v1/posts/:id/reaction`, `GET/POST /v1/posts/:id/comments`, `DELETE /v1/comments/:id`
- `GET /v1/users/search`
- `POST /v1/friend-requests`, `GET /v1/friend-requests`, `POST /v1/friend-requests/:id/accept`, `POST /v1/friend-requests/:id/decline`, `GET /v1/friends`, `POST/DELETE /v1/users/:id/block`
- `GET/POST /v1/conversations`, `GET/POST /v1/conversations/:id/messages`, `GET /v1/notifications`, `PATCH /v1/notifications/:id/read`, `POST /v1/reports`
- `GET /v1/notifications`, `POST /v1/reports`

## Limites conhecidos

- Esta é a primeira API operacional prevista; precisa de deploy e testes de aceitação antes de produção.
- Uploads de imagens, cancelamento de pedidos, feed de amigos, paginação de mensagens, push notifications e pesquisa global ainda não estão completos.
- As mensagens são armazenadas no servidor em texto normal. Não anunciar encriptação ponta a ponta.
- O hash de palavra-passe usa PBKDF2-HMAC-SHA256 com 310.000 iterações e salt aleatório por conta. Rever parâmetros e política de autenticação numa auditoria antes de produção.
- Aplicar regras adicionais de abuso/moderação, retenção, privacidade, backups e monitorização antes de abrir ao público.
