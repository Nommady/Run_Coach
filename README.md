# RunCoach

App Android + Wear OS (Galaxy Watch 4+) que monitora sua corrida no relógio e dá avisos de ritmo por áudio no celular ("acelera", "diminui o ritmo").

## Arquitetura

```
[Galaxy Watch]                          [Celular]
RunTrackingService                      CoachListenerService
  └─ Health Services (SPEED, HR)          └─ TTS pt-BR + audio ducking
  └─ CoachEngine (zonas de pace)
  └─ MessageClient ──/runcoach/advice──►
```

- **wear/** — app do relógio. `CoachEngine.kt` é lógica pura (testável com JUnit sem emulador).
- **mobile/** — app do celular. Só escuta mensagens e fala.
- Os dois módulos usam o **mesmo `applicationId`** (`com.jorge.runcoach`) — isso é obrigatório pro Data Layer funcionar.

## Gerar os APKs sem Android Studio (GitHub Actions)

1. Crie um repositório no GitHub e suba esta pasta (`git init && git add . && git commit -m "init" && git push`).
2. Na aba **Actions** do repositório, o workflow "Build APKs" roda sozinho a cada push (ou manualmente em "Run workflow").
3. Ao terminar (~5 min), baixe os artefatos **runcoach-mobile-apk** e **runcoach-wear-apk**.
4. Instale o mobile no celular e o wear no relógio (via ADB: `adb install app.apk`). São APKs de debug — pra distribuir na Play Store depois, precisa configurar assinatura de release.

## Como rodar

1. Abra a pasta no Android Studio (Koala ou mais novo).
2. Crie dois devices no Device Manager: um Wear OS (API 30+) e um phone, e **pareie os emuladores** (Device Manager → ⋮ → Pair Wearable). Ou use seus aparelhos reais via ADB Wi-Fi.
3. Instale `mobile` no celular e `wear` no relógio.
4. No relógio, abra o app, aceite as permissões e toque em "Iniciar corrida".

## Testando sem correr

- No emulador Wear OS: **Extended Controls → Virtual sensors → Health** permite simular exercício.
- Ou escreva testes JUnit pro `CoachEngine` — ele não depende de Android:

```kotlin
val coach = CoachEngine(targetPaceMinSecPerKm = 330, targetPaceMaxSecPerKm = 360)
// 2.5 m/s ≈ 6:40/km => deve mandar acelerar
assertEquals(Advice.SPEED_UP, coach.evaluate(2.5, nowMs = 0))
```

## Ajustes rápidos

- Zonas de pace: valores default em `CoachEngine.kt` (segundos por km).
- Intervalo entre avisos: `minIntervalMs` (default 20s).
- Frases do coach: `CoachListenerService.kt` no mobile.

## Próximos passos sugeridos

1. Tela de config no celular (zonas por pace ou FC) sincronizada via `DataClient`.
2. Aviso a cada km com pace parcial.
3. Histórico de corridas (Room no celular).
4. Migrar UI do relógio pra Compose for Wear OS.
