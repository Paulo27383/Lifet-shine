# LifeT Shine — Roadmap

Este roteiro distingue interface preparada de funcionalidades realmente operacionais. Uma etapa só é concluída depois de implementação, testes e verificação de segurança.

## Etapa 0 — Base do repositório
- [x] Documentação inicial e estrutura Android.
- [x] Definir baseline de segurança.
- [ ] Escolher e registar stack de backend, base de dados e alojamento.
- [x] Manter workflow de testes Android apenas por execução manual.

## Etapa 1 — Aplicação Android
- [x] Estrutura visual mobile-first em Kotlin e Jetpack Compose.
- [x] Navegação vertical, cabeçalho e feed vertical.
- [x] Paleta preto, branco e laranja.
- [ ] Acessibilidade, estados de erro e componentes reutilizáveis completos.
- [ ] Verificação funcional num dispositivo Android.

## Etapa 2 — Identidade e perfis
- [x] Interface inicial de conta e perfil.
- [x] Contrato de API para registo, login, sessões e privacidade.
- [x] Primeira implementação da API de autenticação e sessões (ainda por publicar e validar).
- [ ] Backend de autenticação e sessões validado em ambiente remoto.
- [ ] Persistência de perfis e definições de privacidade.
- [ ] Recuperação e eliminação de conta.

## Etapa 3 — Publicações
- [x] Compositor local e inserção temporária no feed durante a sessão.
- [x] Contrato de API para publicações, feed, media, reações e comentários.
- [x] Primeira implementação de persistência de publicações e feed público na API.
- [ ] Feed paginado e visibilidade completa validados.
- [ ] Upload seguro de imagens.
- [ ] Reações e comentários reais.

## Etapa 4 — Amigos e descoberta
- [x] Interfaces iniciais de Amigos e Pesquisa.
- [x] Contrato de API para pesquisa, pedidos, bloqueios, denúncias e notificações.
- [x] Primeira pesquisa de perfis ligada à API.
- [ ] Pesquisa e privacidade completas validadas.
- [ ] Pedidos de amizade persistentes.
- [ ] Bloqueios, denúncias e notificações funcionais.

## Etapa 5 — Mensagens e segurança
- [x] Contrato de API para conversas, mensagens, anexos e notificações.
- [x] Regras planeadas de autorização, idempotência, rate limits e auditoria.
- [ ] Conversas e mensagens persistentes.
- [ ] Sincronização e notificações push.
- [ ] Moderação operacional e prevenção de abuso.

## Etapa 6 — Preparação para lançamento
- [ ] Testes unitários, integração e segurança no checkpoint acordado.
- [ ] Backups, monitorização e recuperação.
- [ ] Política de privacidade e termos de utilização.
- [ ] Deploy de produção e testes de aceitação.
- [ ] Gerar APK de lançamento apenas mediante pedido explícito.

## Estado real

O repositório contém agora uma primeira API Cloudflare Workers + D1 e o cliente Android já tem pontos de ligação para registo/login, feed, publicação, pesquisa de membros e edição de perfil. O servidor ainda não foi publicado: é necessário criar a base D1, definir o segredo JWT e executar o workflow manual. Até esse deploy e aos testes de aceitação, não considerar o serviço disponível para utilizadores.

O ficheiro `docs/SOCIAL_API_CONTRACT.md` especifica contratos planeados; não significa que as rotas estejam implementadas.

## Regra de trabalho

Agrupar funcionalidades por etapas. Não executar compilações ou testes a cada alteração: fazer verificação nos checkpoints combinados e antes de uma versão de lançamento. Não gerar APK sem pedido explícito.
