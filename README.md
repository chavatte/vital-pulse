<p align="center">  
<img src="https://readme-typing-svg.demolab.com?font=Fira+Code&weight=600&size=20&pause=1000&color=00FF00&center=true&vCenter=true&width=760&lines=Initializing+VITAL_PULSE...;Blood+pressure+logging+%7C+Android+%7C+Kotlin;Security+by+Design+%7C+LGPD;Access+granted." alt="Terminal Output" />  
</p>

<p align="center">  
<img src="https://img.shields.io/badge/STATUS-ACTIVE-111111?style=for-the-badge" alt="Status" />  
<img src="https://img.shields.io/badge/PLATFORM-ANDROID-111111?style=for-the-badge" alt="Platform" />  
<img src="https://img.shields.io/badge/LICENSE-GPL--3.0--or--later-111111?style=for-the-badge" alt="License" />  
</p>

<pre style="font-size: 0.5rem;">
                              \\\\\\\
                           \\\\\\\\\\\\
                          \\\\\\\\\\\\\\\
-------------,-|           |C>   // )\\\\|    .o88b. db   db  .d8b.  db    db  .d8b.  d888888b d888888b d88888b
           ,','|          /    || ,'/////|   d8P  Y8 88   88 d8' '8b 88    88 d8' '8b '~~88~~' '~~88~~' 88'
---------,','  |         (,    ||   /////    8P      88ooo88 88ooo88 Y8    8P 88ooo88    88       88    88ooooo
         ||    |          \\  ||||//''''|    8b      88~~~88 88~~~88 '8b  d8' 88~~~88    88       88    88~~~~~
         ||    |           |||||||     _|    Y8b  d8 88   88 88   88  '8bd8'  88   88    88       88    88.
         ||    |______      ''''\____/ \      'Y88P' YP   YP YP   YP    YP    YP   YP    YP       YP    Y88888P
         ||    |     ,|         _/_____/ \
         ||  ,'    ,' |        /          |                 ___________________________________________
         ||,'    ,'   |       |         \  |              / \                                           \
_________|/    ,'     |      /           | |             |  |                                            |
_____________,'      ,',_____|      |    | |              \ |      chavatte@duck.com                     |
             |     ,','      |      |    | |                |                   home.chavatte.dpdns.org  |
             |   ,','    ____|_____/    /  |                |    ________________________________________|___
             | ,','  __/ |             /   |                |  /                                            /
_____________|','   ///_/-------------/   |                 \_/____________________________________________/
              |===========,'
</pre>

<p align="center">  
<img src="docs/assets/vital-pulse-banner.webp" alt="Vital Pulse — coração digital em verde-neon com linha de ECG" width="100%" />  
</p>

# 🫀 VITAL PULSE // PULSOVITAL

> **Registro e análise de aferições de pressão arterial · Android · Kotlin + Jetpack Compose**
>
> [Portfólio](https://home.chavatte.dpdns.org/) · [LinkedIn](https://www.linkedin.com/in/jcchavatte/) · [ORCID 0009-0001-8432-4349](https://orcid.org/0009-0001-8432-4349)

**PT-BR** · [English below](#english)

```text
┌─────────────────────────────────────────────────────────────┐
│ VITAL_PULSE STATUS                                          │
├─────────────────────────────────────────────────────────────┤
│ operator      : João Carlos Chavatte                        │
│ brand         : Chavatte Security                           │
│ applicationId : io.github.chavatte.vitalpulse               │
│ version       : 1.2.0                                       │
│ stack         : Kotlin / Compose / Firebase                 │
└─────────────────────────────────────────────────────────────┘
```

> ⚠️ **Aviso importante:** o Vital Pulse é uma ferramenta de registro e acompanhamento pessoal. Ele **não é um dispositivo médico**, não diagnostica, não trata e não substitui orientação de profissionais de saúde. Em caso de sintomas ou valores extremos, procure atendimento médico.

---

## 📡 FUNCIONALIDADES

- Registro de aferições (sistólica, diastólica, pulso, data/hora e observações)
- Dashboard com resumo do período: médias de 7 e 30 dias, % de aferições normais, sistólica manhã/noite e sequência de dias aferindo
- Gráficos de tendência
- Classificação por faixas de referência e tela de condições
- Alertas configuráveis com notificação
- Exportação CSV das aferições via compartilhamento do Android
- Autenticação com Google e sincronização via Firebase Auth/Firestore
- Tela de abertura e tela Sobre com identidade terminal verde-neon/ciano sobre preto

## 🛡️ PRIVACIDADE E SEGURANÇA

Dados de saúde são dados pessoais sensíveis (LGPD, art. 5º, II). Veja [PRIVACY.md](PRIVACY.md) para o que é coletado, onde fica, retenção e como apagar. As regras do Firestore seguem default-deny com validação de dono e de campos; mudanças nelas exigem testes em `firestore.test.js` (ver [CONTRIBUTING.md](CONTRIBUTING.md)).

O app usa Firebase (Auth + Firestore) por decisão do autor; por isso não é distribuído pelo F-Droid, que proíbe dependências proprietárias como o Firebase.

## ⚙️ STACK

```yaml
app:
  - Kotlin
  - Jetpack Compose (Material 3)
  - Android (minSdk 24, targetSdk 36)
backend:
  - Firebase Authentication (Google)
  - Cloud Firestore (banco default, southamerica-east1)
build:
  - Gradle (Kotlin DSL) + version catalog
  - GitHub Actions (CI e release assinada)
```

## 🔧 COMO COMPILAR

Requisitos: JDK 17 e Android SDK.

```powershell
# Windows / PowerShell 7
.\gradlew.bat assembleDebug
.\gradlew.bat test
```

```bash
./gradlew assembleDebug
./gradlew test
```

> O wrapper do Gradle não é versionado neste repositório; se `gradlew`/`gradlew.bat` não existirem no clone, regenere com `gradle wrapper` (o CI faz isso automaticamente).

## 🔐 LOGIN COM GOOGLE E ASSINATURA

O `app/google-services.json` do projeto `vital-pulse-2e309` (app `io.github.chavatte.vitalpulse`) está no repositório com `oauth_client` tipos 1 e 3: o provedor Google está ativado no Firebase Authentication e o SHA-1 e o SHA-256 da keystore de release estão registrados no app Android. Para o login funcionar no aparelho, o APK precisa estar assinado com essa keystore (alias `upload`, fora do repositório). Ao trocar a keystore, registre o novo SHA-1 e baixe o `google-services.json` atualizado.

Releases são geradas pelo workflow `.github/workflows/release.yml`, com APK de release assinado a partir dos secrets do repositório e `SHA256SUMS.txt` ao lado do artefato.

## 💚 APOIE O PROJETO

Se o Vital Pulse te ajuda, considere apoiar o desenvolvimento:

- ****GitHub Sponsors:**** https://github.com/sponsors/chavatte
- ****Pix:**** https://pix.chavatte.dpdns.org/

## 📄 LICENÇA

GPL-3.0-or-later. Ver [LICENSE](https://LICENSE).

## 👁️ AUTOR

```bash
root@vitalpulse:~$ ./sobre

João Carlos Chavatte — Chavatte Security · São Carlos, SP
Senior DevSecOps & Threat Intelligence Engineer
```

[Portfólio](https://home.chavatte.dpdns.org/) · [LinkedIn](https://www.linkedin.com/in/jcchavatte/) · [ORCID](https://orcid.org/0009-0001-8432-4349)

<p align="center">
  <sub>VITAL_PULSE // CHAVATTE SECURITY // SECURITY THROUGH ENGINEERING</sub>
</p>

---

<a name="english"></a>
## English

**Vital Pulse** is an Android app (Kotlin + Jetpack Compose) to log blood pressure measurements, follow trends in charts, classify readings by reference ranges, receive configurable alerts and export measurements as CSV.

> ⚠️ **Important:** Vital Pulse is a personal logging and tracking tool. It is **not a medical device**, does not diagnose or treat, and does not replace professional medical advice. If you have symptoms or extreme readings, seek medical care.

### Features

- Measurement logging (systolic, diastolic, pulse, date/time, notes)
- Period summary: 7/30-day averages, % of normal readings, morning/evening systolic, day streak
- Trend charts and reference-range classification
- Configurable alerts with notifications
- CSV export through the Android share sheet
- Google sign-in and sync via Firebase Auth/Firestore

### Privacy

Health data is sensitive personal data under Brazil's LGPD. See [PRIVACY.md](PRIVACY.md). Firestore rules are default-deny with owner and field validation. The app uses Firebase by the author's decision, so it is not distributed through F-Droid.

### Build

Requirements: JDK 17 and the Android SDK.

```bash
./gradlew assembleDebug
./gradlew test
```

The Gradle wrapper is not versioned in this repository; regenerate it with `gradle wrapper` if needed (CI does this automatically). Google sign-in requires an APK signed with the registered release keystore; see the PT-BR section above.

### Support

If Vital Pulse helps you, consider supporting its development via [GitHub Sponsors](https://github.com/sponsors/chavatte) or [Pix](https://pix.chavatte.dpdns.org/).

### License

GPL-3.0-or-later. See [LICENSE](LICENSE).

### Author

João Carlos Chavatte — Chavatte Security · São Carlos, SP, Brazil
[Portfolio](https://home.chavatte.dpdns.org/) · [LinkedIn](https://www.linkedin.com/in/jcchavatte/) · [ORCID](https://orcid.org/0009-0001-8432-4349)
