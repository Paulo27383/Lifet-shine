# LIFET SHINE

Rede social mobile-first. O cliente Android é desenvolvido em Kotlin + Jetpack Compose; a primeira API usa Cloudflare Workers e D1.

## Estado actual

- Cliente Android com navegação vertical, feed, compositor, conta, perfil e pesquisa de membros.
- API inicial implementada no repositório: registo/login, sessões com renovação, perfis, publicações, feed público, pesquisa de utilizadores, pedidos de amizade, mensagens, notificações e denúncias.
- Cliente Android ligado à API para conta, feed/publicação, pesquisa de membros, edição de perfil, mensagens privadas e notificações.
- **O backend ainda precisa de ser publicado na conta Cloudflare e configurado no Android.** Não está disponível publicamente enquanto essa configuração não for feita.
- Funcionalidades ainda não completas incluem upload de imagens, comentários, bloqueios, push notifications e pesquisa global.

## Estrutura

```text
app/                         # Cliente Android Kotlin / Jetpack Compose
backend/                     # Cloudflare Workers + D1
  src/index.ts               # API HTTP
  migrations/                # Esquema SQL
  wrangler.toml              # Configuração de deploy
docs/                        # Arquitectura, roadmap e contrato de API
.github/workflows/           # Workflows manuais
```

## Publicar a API

Segue o guia [backend/README.md](backend/README.md). Em resumo: criar a base D1, actualizar o `database_id` em `backend/wrangler.toml`, configurar `JWT_SECRET` e publicar o Worker.

O workflow `Publicar API LIFET SHINE` é manual e requer os segredos GitHub `CLOUDFLARE_API_TOKEN`, `CLOUDFLARE_ACCOUNT_ID` e `LIFET_JWT_SECRET`.

## Ligar o Android

Define `LIFET_API_BASE_URL` no `gradle.properties` local ou em `~/.gradle/gradle.properties`, usando o URL HTTPS real do Worker. Não coloques segredos no APK ou no Git.

## Documentação

- [Guia de publicação da API](backend/README.md)
- [Arquitectura](docs/ARCHITECTURE.md)
- [Roadmap](docs/ROADMAP.md)
- [Contrato da API social](docs/SOCIAL_API_CONTRACT.md)
- [Política de segurança](SECURITY.md)

## Entrega

Os workflows de testes e deploy são manuais. Não são gerados APKs automaticamente a cada alteração. Um APK de lançamento só será preparado mediante pedido explícito.
