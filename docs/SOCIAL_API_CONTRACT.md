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
