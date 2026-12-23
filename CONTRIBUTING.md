# Contribuindo / Contributing

## PT-BR

1. Abra uma issue descrevendo bug ou proposta antes de PRs grandes.
2. Fork, branch descritiva, commits claros (Conventional Commits bem-vindo).
3. Rode os testes antes de enviar: `.\gradlew.bat test` (PowerShell) ou `./gradlew test`.
4. Não inclua segredos: `google-services.json`, keystores e `.env` nunca vão para o repositório.
5. Mudanças em regras do Firestore devem vir com testes em `firestore.test.js`.
6. Textos de interface em pt-BR e en-US quando aplicável.

## English

1. Open an issue first for large changes.
2. Fork, descriptive branch, clear commits.
3. Run tests before submitting: `./gradlew test`.
4. Never commit secrets (keystores, `google-services.json`, `.env`).
5. Firestore rule changes need tests in `firestore.test.js`.

## Notas de arquitetura

- O Firebase só é inicializado automaticamente quando o
  `google-services.json` foi processado pelo plugin e gerou os recursos
  `google_app_id`/`google_api_key`. Sem esse arquivo nenhum `FirebaseApp`
  existe e qualquer acesso a `Firebase.auth`/`FirebaseFirestore` lança
  `IllegalStateException` ("Default FirebaseApp is not initialized"), o
  que derrubava o app na abertura (v1.1.0). Toda entrada que toca o
  Firebase deve passar pela verificação em `FirebaseAvailability.kt`.
- As estatísticas do resumo do período são derivadas no cliente
  (`MeasurementStats.kt`); nenhum campo novo é gravado no Firestore.
- O código não leva comentários: nomes e estrutura carregam a intenção;
  contexto operacional vai para esta documentação.
