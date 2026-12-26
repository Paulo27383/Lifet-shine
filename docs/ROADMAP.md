# LifeT Shine — Roadmap

Este roteiro distingue interface preparada de funcionalidades realmente operacionais. Uma etapa só é concluída depois de implementação, testes e verificação de segurança.

## Etapa 0 — Base do repositório
- [x] Documentação inicial e estrutura Android.
- [x] Definir baseline de segurança.
- [x] Escolher Cloudflare Workers + D1 para a primeira API.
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
- [x] Primeira persistência de perfil na API e integração no Android.
- [ ] Definições de privacidade completas.
- [ ] Recuperação e eliminação de conta.

## Etapa 3 — Publicações
- [x] Compositor Android ligado à API para publicações persistentes quando há sessão.
- [x] Contrato de API para publicações, feed, media, reações e comentários.
- [x] Primeira implementação de persistência de publicações e feed público na API.
- [ ] Feed paginado e visibilidade completa validados.
- [ ] Upload seguro de imagens.
- [x] Primeiros endpoints de reações e comentários na API.
- [ ] Interfaces Android de reações e comentários.

## Etapa 4 — Amigos e descoberta
- [x] Interfaces iniciais de Amigos e Pesquisa.
- [x] Contrato de API para pesquisa, pedidos, bloqueios, denúncias e notificações.
- [x] Primeira pesquisa de perfis ligada à API.
- [ ] Pesquisa e privacidade completas validadas.
- [x] Pedidos de amizade e aceitação/recusa implementados na API.
- [ ] Gestão de pedidos e lista de amigos completa no Android.
- [x] Endpoints iniciais de bloqueios, denúncias e notificações.
- [x] Ecrã Android de notificações.

## Etapa 5 — Mensagens e segurança
- [x] Contrato de API para conversas, mensagens, anexos e notificações.
- [x] Regras planeadas de autorização, idempotência, rate limits e auditoria.
- [x] Conversas e mensagens persistentes implementadas na API.
- [x] Ecrãs Android de conversas e mensagens.
- [ ] Sincronização e notificações push.
- [ ] Moderação operacional e prevenção de abuso.

## Etapa 6 — Preparação para lançamento
- [ ] Testes unitários, integração e segurança no checkpoint acordado.
- [ ] Backups, monitorização e recuperação.
- [ ] Política de privacidade e termos de utilização.
- [ ] Deploy de produção e testes de aceitação.
- [ ] Gerar APK de lançamento apenas mediante pedido explícito.

## Estado real

O repositório contém uma primeira API Cloudflare Workers + D1. O cliente Android tem ligação para registo/login, feed, publicação, pesquisa de membros, edição de perfil, mensagens e notificações. O servidor ainda não foi publicado nem validado remotamente. Para o publicar, é necessário configurar os três segredos Cloudflare/GitHub e executar manualmente o workflow de deploy; esse workflow cria a base D1 se ainda não existir. Depois, configurar o URL HTTPS do Worker em LIFET_API_BASE_URL e fazer o checkpoint de testes antes de disponibilizar a aplicação.

O ficheiro `docs/SOCIAL_API_CONTRACT.md` distingue rotas implementadas das funcionalidades ainda planeadas. A implementação existente não foi ainda testada em ambiente remoto.

## Regra de trabalho

Agrupar funcionalidades por etapas. Não executar compilações ou testes a cada alteração: fazer verificação nos checkpoints combinados e antes de uma versão de lançamento. Não gerar APK sem pedido explícito.
