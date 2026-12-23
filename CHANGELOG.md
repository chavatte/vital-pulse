# Changelog

Formato baseado em [Keep a Changelog](https://keepachangelog.com/pt-BR/1.1.0/); versionamento [SemVer](https://semver.org/lang/pt-BR/).

## [Não lançado]

### Removido
- Todos os comentários de código (Kotlin, Gradle, XML, JS, regras do
  Firestore e ProGuard) para clean code; informações operacionais que
  viviam em comentários foram movidas para o CONTRIBUTING.md. Sem mudança
  de lógica.

### Alterado
- README reescrito no padrão visual dos demais projetos do autor
  (terminal verde-neon, badges, bilíngue PT-BR/EN), com fatos atualizados:
  licença GPL-3.0-or-later definitiva, funcionalidades da v1.2.0 e
  decisão de manter o Firebase (sem F-Droid).

### Removido
- Limpeza de arquivos inúteis: `metadata.json`, `firebase-blueprint.json`,
  `.env.example` e o plugin Secrets do Gradle (só servia ao `GEMINI_API_KEY`
  comentado), testes template do Android Studio (`Example*`), `colors.xml`
  sem uso, strings órfãs, dependências comentadas e comentários do AI Studio
  no `build.gradle.kts`, e os metadados `fastlane/` do plano F-Droid
  abandonado.

## [1.2.0] - 2026-12-21

### Adicionado
- Tela de abertura (splash) terminal verde-neon/ciano sobre preto.
- Card "Resumo do período" no Dashboard: médias de 7 e 30 dias, % de
  aferições normais, sistólica manhã/noite e sequência de dias aferindo.
- Exportação CSV das aferições via compartilhamento do Android.
- Testes unitários das estatísticas e do CSV.

### Alterado
- Notificação de alerta usa o ícone monocromático `ic_stat_pulse`.

## [1.1.5] - 2026-12-21

### Adicionado
- `app/google-services.json` atualizado após o registro do SHA-1 e do
  SHA-256 da keystore de release no app Android do Firebase: agora traz
  `oauth_client` tipos 1 e 3. Login com Google passa a depender apenas
  de o APK estar assinado com essa keystore.

## [1.1.4] - 2026-12-20

### Adicionado
- `app/google-services.json` atualizado, agora com `oauth_client` tipo 3
  (provedor Google ativado no Firebase): o plugin gera o
  `default_web_client_id` real e o placeholder foi removido de
  `strings.xml`. Login com Google depende ainda do SHA-1 da assinatura
  registrado no app Android do Firebase.

## [1.1.3] - 2026-12-20

### Corrigido
- Firestore apontava para o banco do projeto antigo do AI Studio
  (`firestore_database_id` em `firebase_applet_config.xml`), inexistente no
  projeto `vital-pulse-2e309`. Agora usa o banco `(default)`:
  `FirebaseFirestore.getInstance()` no `MainActivity`, `firebase.json`
  atualizado e `firebase_applet_config.xml` removido.

## [1.1.2] - 2026-12-20

### Adicionado
- `app/google-services.json` real do projeto Firebase `vital-pulse-2e309`
  (app `io.github.chavatte.vitalpulse`): o Firebase passa a inicializar e o
  app abre no fluxo normal, sem a tela de configuração pendente.

### Pendente
- O arquivo ainda não traz `oauth_client` (provedor Google e SHA-1 não
  configurados no Firebase), então o placeholder `default_web_client_id`
  em `strings.xml` foi mantido para o build compilar e o login com Google
  segue inativo até a ativação (ver README, "Login com Google").

## [1.1.1] - 2026-12-20

### Corrigido
- Crash na abertura sem `google-services.json`: o app acessava `Firebase.auth`
  antes de qualquer FirebaseApp existir. Agora a inicialização verifica a
  configuração e mostra tela de "configuração pendente" em vez de fechar.


## [Unreleased]

### Added
- Documentação do projeto (README bilíngue, PRIVACY, CONTRIBUTING, SECURITY).
- Tela Sobre/About com aviso não-médico e links do autor.
- Tela Sobre, identidade visual discreta, CI e release automatizada no GitHub.
- Workflows de CI e de release assinada por tag.

### Changed
- Identidade visual discreta: verde-neon/ciano sobre preto, tipografia monoespaçada nos destaques.

### Fixed
- Build no CI: `default_web_client_id` ausente sem `google-services.json` quebrava a compilação (`AuthHelper.kt`). Adicionado placeholder documentado em `strings.xml`; login com Google real exige o `google-services.json` do Firebase Console (ver README, "Login com Google").

## [0.1.0] - não lançado
- Estrutura inicial PulsoVital: dashboard, gráficos, condições, alertas, autenticação Firebase e análise de aferições.
