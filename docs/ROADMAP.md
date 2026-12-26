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
- [ ] Backend de autenticação e sessões seguras.
- [ ] Persistência de perfis e definições de privacidade.
- [ ] Recuperação e eliminação de conta.

## Etapa 3 — Publicações
- [x] Compositor local e inserção temporária no feed durante a sessão.
- [x] Contrato de API para publicações, feed, media, reações e comentários.
- [ ] Persistência no servidor e feed paginado.
- [ ] Upload seguro de imagens.
- [ ] Reações e comentários reais.

## Etapa 4 — Amigos e descoberta
- [x] Interfaces iniciais de Amigos e Pesquisa.
- [x] Contrato de API para pesquisa, pedidos, bloqueios, denúncias e notificações.
- [ ] Pesquisa ligada a perfis reais e regras de privacidade.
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

O cliente Android tem uma estrutura visual, compositor de publicações apenas local ecrã/sessão, e ecrãs preparados para Amigos, Pesquisa, Perfil e Conta. Estes ecrãs não comunicam com um backend. Ainda não existem contas reais, sincronização entre dispositivos, publicações públicas, amizades, mensagens ou notificações reais.

O ficheiro `docs/SOCIAL_API_CONTRACT.md` especifica contratos planeados; não significa que as rotas estejam implementadas.

## Regra de trabalho

Agrupar funcionalidades por etapas. Não executar compilações ou testes a cada alteração: fazer verificação nos checkpoints combinados e antes de uma versão de lançamento. Não gerar APK sem pedido explícito.
