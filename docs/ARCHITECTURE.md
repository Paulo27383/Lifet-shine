# LifeT Shine — Arquitetura inicial

## Estado atual

- Cliente móvel: Android nativo com Kotlin e Jetpack Compose.
- Identificador Android: `com.lifetshine.app`.
- SDK mínimo: 23; compile/target SDK: 35; JDK 17.
- O cliente atual é um protótipo de interface. Ainda não existe API de produção ligada à aplicação.
- Primeira API: Cloudflare Workers + D1, com configuração e migrações em `backend/`.
- A API está no código, mas ainda não foi publicada nem validada remotamente.
- O armazenamento de media ainda não foi implementado.

## Estrutura de responsabilidades pretendida

```text
Aplicação Android
      |
      | HTTPS / JSON
      v
API de aplicação
      |
      +-- Identidade e sessões
      +-- Perfis e privacidade
      +-- Feed e publicações
      +-- Relações e pesquisa
      +-- Mensagens e notificações
      +-- Moderação e auditoria
      |
      +-- Base de dados relacional
      +-- Armazenamento privado de media
```

A aplicação nunca deve ligar diretamente à base de dados de produção nem incluir credenciais privilegiadas.

## Módulos do domínio

- Identidade: utilizadores, credenciais, sessões e recuperação de conta.
- Perfis: informação pública, avatar e preferências de privacidade.
- Grafo social: amizades, pedidos, bloqueios e denúncias.
- Publicações: texto, anexos, visibilidade e feed.
- Interações: reações, comentários e partilhas.
- Mensagens: conversas, membros, mensagens e anexos.
- Notificações: eventos, preferências e entrega.
- Confiança e segurança: denúncias, moderação e auditoria.

## Baseline de segurança

- Guardar palavras-passe com Argon2id ou algoritmo atual equivalente; nunca em texto simples.
- Exigir autorização no servidor em todas as operações privadas ou de escrita.
- Identificar o utilizador pelo token validado no servidor; nunca confiar num `user_id` enviado pelo cliente para determinar autoria.
- Validar e limitar todos os dados recebidos no servidor.
- Usar HTTPS em qualquer ambiente publicado.
- Manter segredos em variáveis de ambiente ou gestor de segredos, nunca no Git.
- Aplicar rate limits em autenticação, pesquisa, mensagens e ações propensas a abuso.
- Validar MIME real, tamanho e conteúdo dos ficheiros; não confiar apenas na extensão.
- Aplicar bloqueios e privacidade em feed, pesquisa, perfil e mensagens.
- Registar ações administrativas e de moderação sem incluir palavras-passe, tokens ou dados secretos.

## Privacidade e dados

- Conteúdo privado nunca pode ser devolvido por endpoints públicos.
- O utilizador deve controlar visibilidade do perfil e das publicações.
- Recolher apenas dados necessários e definir retenção antes do lançamento.
- Definir exportação, eliminação e anonimização de dados.
- Dados fictícios só podem ser usados em demonstrações/testes e devem estar identificados.

## Entrega e validação

A implementação será feita em lotes: identidade, publicação, relações, mensagens, moderação e lançamento. Cada etapa requer persistência, autorização no servidor, tratamento de falhas e testes apropriados antes de ser considerada concluída.

O workflow `.github/workflows/android.yml` está configurado para execução manual (`workflow_dispatch`), sem iniciar testes automaticamente a cada push. Não executar verificações de compilação a cada alteração; reservar os testes para checkpoints acordados e pré-lançamento.
