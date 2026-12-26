# LIFET SHINE — Contrato inicial das fases 3 e 4

Este documento define o comportamento esperado da publicação social e da descoberta. É um contrato de implementação, não prova de que os endpoints já existam.

## Regras comuns

- Todas as rotas privadas exigem sessão válida.
- O servidor identifica o utilizador pelo token; nunca aceita um `author_id` fornecido pelo cliente como prova de identidade.
- Validar tamanho, formato e conteúdo de todos os campos no servidor.
- Aplicar limites de frequência a publicações, comentários, reações, pesquisas e pedidos de amizade.
- A visibilidade é verificada no servidor em cada leitura: pública, seguidores ou apenas o autor.
- Nunca devolver emails, hashes de palavra-passe, tokens ou dados privados em pesquisa pública.
- Uploads usam URLs temporárias assinadas; validar MIME real, tamanho e extensão no servidor.

## Fase 3 — Publicações

### Endpoints previstos

| Método | Rota | Finalidade |
|---|---|---|
| GET | `/v1/feed` | Feed paginado e filtrado por permissões |
| POST | `/v1/posts` | Criar publicação |
| GET | `/v1/posts/{postId}` | Consultar publicação visível |
| PATCH | `/v1/posts/{postId}` | Editar publicação do autor |
| DELETE | `/v1/posts/{postId}` | Apagar publicação do autor |
| POST | `/v1/posts/{postId}/media-upload` | Solicitar URL de upload |
| PUT | `/v1/posts/{postId}/reaction` | Criar/alterar reação |
| DELETE | `/v1/posts/{postId}/reaction` | Remover reação |
| GET | `/v1/posts/{postId}/comments` | Listar comentários paginados |
| POST | `/v1/posts/{postId}/comments` | Comentar |
| DELETE | `/v1/comments/{commentId}` | Apagar comentário próprio ou moderado |

### Modelo lógico

- `posts`: id, author_id, body, visibility, created_at, updated_at, deleted_at.
- `post_media`: id, post_id, storage_key, mime_type, byte_size, width, height, moderation_state.
- `reactions`: id, post_id, user_id, reaction_type, created_at; unicidade por post e utilizador.
- `comments`: id, post_id, author_id, body, parent_comment_id, created_at, deleted_at.

### Regras

- Texto da publicação: máximo inicial de 2.000 caracteres.
- Comentário: máximo inicial de 1.000 caracteres.
- Feed usa cursor, não paginação por offset.
- Uma reação por utilizador e publicação; alterar reação não cria duplicados.
- Remoção lógica e trilho de auditoria para ações de moderação.
- O cliente mostra claramente estados de envio, falha e repetição sem duplicar publicações.

## Fase 4 — Ligações e descoberta

### Endpoints previstos

| Método | Rota | Finalidade |
|---|---|---|
| GET | `/v1/users/search?q=&cursor=` | Pesquisar perfis públicos |
| GET | `/v1/users/{userId}/profile` | Consultar perfil conforme privacidade |
| POST | `/v1/friend-requests` | Enviar pedido |
| POST | `/v1/friend-requests/{requestId}/accept` | Aceitar pedido |
| POST | `/v1/friend-requests/{requestId}/decline` | Recusar pedido |
| DELETE | `/v1/friends/{userId}` | Remover amizade |
| POST | `/v1/users/{userId}/block` | Bloquear utilizador |
| DELETE | `/v1/users/{userId}/block` | Desbloquear |
| POST | `/v1/reports` | Denunciar conta ou conteúdo |
| GET | `/v1/notifications` | Listar notificações |
| PATCH | `/v1/notifications/preferences` | Atualizar preferências |

### Modelo lógico

- `friend_requests`: id, sender_id, receiver_id, status, created_at, responded_at.
- `friendships`: user_low_id, user_high_id, created_at; relação única e ordenada.
- `blocks`: blocker_id, blocked_id, created_at.
- `reports`: id, reporter_id, target_type, target_id, reason, details, status, created_at.
- `notifications`: id, recipient_id, actor_id, type, target_id, read_at, created_at.
- `notification_preferences`: user_id, notification_type, enabled.

### Regras

- Não permitir pedidos para si próprio, duplicados ou pedidos incompatíveis com bloqueios.
- Um bloqueio impede interações e deve ser aplicado em pesquisa, feed, perfil e mensagens.
- Denúncias não revelam a identidade do denunciante ao denunciado.
- A pesquisa só devolve perfis que podem ser descobertos conforme as definições de privacidade.
- Notificações não devem expor conteúdo privado a terceiros.

## Estado atual do cliente Android

- O compositor permite escrever uma publicação e inseri-la no feed apenas durante a sessão atual do ecrã.
- As publicações locais não são sincronizadas, não persistem após fechar o ecrã e não são visíveis a outros utilizadores.
- As áreas Amigos e Pesquisar são interfaces preparadas; não consultam ainda um servidor.
- Likes e ações demonstrativas não devem ser tratados como interações sociais reais.
- A ligação de backend, autenticação, base de dados, armazenamento e moderação continua pendente.

## Critérios de conclusão

Uma fase só é considerada concluída depois de existir backend funcional, autorização testada, persistência, tratamento de erros, testes de integração e verificação de privacidade. A interface isolada não satisfaz estes critérios.


## Fase 2 — Identidade, sessões e privacidade

### Endpoints previstos

| Método | Rota | Finalidade |
|---|---|---|
| POST | `/v1/auth/register` | Criar conta e iniciar verificação de email |
| POST | `/v1/auth/login` | Autenticar e criar sessão |
| POST | `/v1/auth/refresh` | Renovar sessão com token rotativo |
| POST | `/v1/auth/logout` | Revogar a sessão atual |
| POST | `/v1/auth/password/forgot` | Solicitar recuperação sem revelar se o email existe |
| POST | `/v1/auth/password/reset` | Definir nova palavra-passe com token de uso único |
| GET | `/v1/me` | Consultar a conta autenticada |
| PATCH | `/v1/me/profile` | Atualizar perfil próprio |
| PATCH | `/v1/me/privacy` | Atualizar descoberta e visibilidade |
| DELETE | `/v1/me` | Solicitar eliminação da conta |

### Regras de segurança

- Guardar palavras-passe apenas com Argon2id ou algoritmo equivalente atual; nunca guardar texto simples.
- Access tokens curtos e refresh tokens rotativos, revogáveis e armazenados de forma segura.
- Respostas de login e recuperação não devem permitir enumerar contas.
- Aplicar limites de tentativas, atrasos progressivos e proteção contra abuso.
- Validar email, nome de utilizador e palavra-passe no servidor; normalizar identificadores antes de verificar unicidade.
- A eliminação deve revogar sessões e definir um processo documentado para apagar ou anonimizar dados associados.
- Nunca registar palavras-passe, tokens ou códigos de recuperação nos logs.

## Fase 5 — Mensagens privadas

### Endpoints previstos

| Método | Rota | Finalidade |
|---|---|---|
| GET | `/v1/conversations` | Listar conversas do utilizador autenticado |
| POST | `/v1/conversations` | Criar conversa ou obter conversa existente |
| GET | `/v1/conversations/{conversationId}/messages` | Listar mensagens com cursor |
| POST | `/v1/conversations/{conversationId}/messages` | Enviar mensagem |
| PATCH | `/v1/messages/{messageId}` | Marcar mensagem como lida, quando permitido |
| DELETE | `/v1/messages/{messageId}` | Apagar ou ocultar mensagem segundo a política definida |

### Modelo lógico

- `conversations`: id, type, created_at, updated_at.
- `conversation_members`: conversation_id, user_id, joined_at, last_read_at, muted_at.
- `messages`: id, conversation_id, sender_id, body, created_at, edited_at, deleted_at, delivery_state.
- `message_attachments`: id, message_id, storage_key, mime_type, byte_size, moderation_state.

### Regras

- Só membros ativos da conversa podem ler ou enviar mensagens.
- O servidor confirma a participação em cada operação; conhecer um ID não concede acesso.
- Bloqueios, denúncias e limites de frequência aplicam-se também às mensagens.
- Limitar tamanho e tipo de anexos; validar o conteúdo real no servidor.
- Não afirmar que existe encriptação ponta a ponta até implementar e auditar um protocolo apropriado.
- A ordenação e sincronização usam identificadores/cursor do servidor, não a hora declarada pelo dispositivo.

## Notificações, moderação e auditoria

- Notificações são derivadas de eventos autorizados no servidor e só podem ser consultadas pelo destinatário.
- Eventos mínimos: pedido de amizade, pedido aceite, reação, comentário e nova mensagem.
- Preferências de notificação devem ser respeitadas antes do envio.
- Denúncias têm estados controlados no servidor, acesso restrito à equipa autorizada e trilho de auditoria.
- Ações de moderação devem registar ator, motivo, alvo, data e resultado; não expor dados do denunciante.
- Push notifications podem transportar apenas identificadores mínimos; o cliente consulta o conteúdo após autenticação.

## Contratos de resposta e erros

- Respostas de coleção incluem `items` e `next_cursor`; cursor ausente indica fim da coleção.
- Erros usam formato estável: `code`, `message` e `request_id`; nunca incluem stack traces ou segredos.
- Códigos esperados incluem `UNAUTHENTICATED`, `FORBIDDEN`, `NOT_FOUND`, `VALIDATION_ERROR`, `RATE_LIMITED` e `CONFLICT`.
- Operações de criação aceitam uma chave de idempotência para evitar duplicação em reenvios após falha de rede.

## Estado de implementação

Todas as rotas desta especificação continuam planeadas. Este contrato não representa um servidor implementado, autenticação ativa, mensagens entregues ou notificações enviadas.


## Implementação no repositório (26-12-2026)

A primeira implementação do Worker está em `backend/src/index.ts`, com esquema D1 em `backend/migrations/0001_initial.sql`. Estão codificados endpoints de autenticação/sessões, perfil, feed público, criação de publicações, reações, comentários, pesquisa de membros, pedidos/aceitação/recusa de amizade, listagem de amigos, bloqueios, conversas, mensagens, notificações e denúncias.

O cliente Android chama actualmente os serviços de conta, feed/publicação, pesquisa de membros, edição de perfil, conversas, mensagens e notificações. Comentários, reações, gestão de pedidos, bloqueios e denúncias ainda precisam de integração de interface no cliente.

**Não está publicado nem validado remotamente.** Upload de media, recuperação de palavra-passe, verificação de email, privacidade avançada, notificações push, pesquisa global e ferramentas de moderação continuam pendentes. Antes de produção, fazer testes de integração, revisão de segurança, políticas de privacidade, backups e monitorização.
