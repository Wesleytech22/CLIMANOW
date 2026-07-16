# ⛅ ClimaNow

App Android de previsão do tempo construído como referência de **boas práticas modernas**: Clean Architecture, MVVM/UDF, **Room** (offline-first), **Ktor Client**, **Hilt**, Jetpack Compose e localização via Fused Location Provider.

Usa a API **Open-Meteo** (clima + geocoding) — **gratuita e sem API key**, então o projeto roda sem nenhuma configuração extra.

## 📟 Feito para rodar no Sunmi V2

Este projeto foi ajustado para terminais **Sunmi V2** (Android 7.1 / API 25):

- **Zero Google Play Services** — o Sunmi V2 normalmente não tem GMS, então a localização usa apenas o `LocationManager` nativo (`GmsFreeLocationTracker`). Nenhuma dependência do Fused Location Provider.
- **🧾 Impressão do ticket do clima** na impressora térmica embutida de 58mm, via SDK oficial da Sunmi (`com.sunmi:printerlibrary`). O botão de imprimir só aparece quando o serviço da impressora conecta — em qualquer outro aparelho o app funciona normalmente, sem o botão.
- `minSdk 24` cobre o Android 7.1 do V2 com folga; a UI em Compose se adapta bem à tela 720×1440.
- O repositório Maven da Sunmi já está configurado no `settings.gradle.kts`.

> Dica: a troca do rastreador de localização (GMS → LocationManager) não tocou em nenhuma outra camada do app, porque o domínio depende do contrato `LocationTracker` — é exatamente o tipo de flexibilidade que a Clean Architecture compra.

## ✨ Funcionalidades

- Clima da **localização atual** (permissão em runtime com Accompanist)
- **Busca de cidades** com debounce reativo (Flow + `flatMapLatest`)
- **Favoritas** persistidas no Room, observadas em tempo real
- Previsão **horária (24h)** e **diária (7 dias)**
- **Offline-first**: cache no Room com TTL de 15 min; sem internet, mostra os últimos dados salvos
- **Impressão de ticket do clima** na térmica embutida (Sunmi)
- Tema claro/escuro Material 3

## 🏛️ Arquitetura

```
presentation  →  domain  ←  data
 (Compose,        (models,     (Room, Ktor,
  ViewModel)      use cases,    FusedLocation,
                  contratos)    repositórios)
```

- **domain** é 100% Kotlin puro: não conhece Android, Room nem Ktor.
- **data** implementa os contratos do domínio (`WeatherRepository`, `CityRepository`, `LocationTracker`).
- **presentation** segue UDF: estado imutável (`StateFlow<UiState>`) + eventos únicos (`Channel`).

### Fluxo offline-first (WeatherRepositoryImpl)

1. Emite o cache do Room imediatamente (se existir)
2. Se o cache tem menos de 15 min e não é pull-to-refresh → para aqui (economiza rede)
3. Caso contrário, busca a Open-Meteo via Ktor, grava no Room e emite os dados frescos
4. Se a rede falhar, o usuário continua vendo o cache + recebe um snackbar

## 🧱 Stack

| Camada | Tecnologia |
|---|---|
| UI | Jetpack Compose + Material 3 + Navigation type-safe |
| Estado | ViewModel + StateFlow + collectAsStateWithLifecycle |
| DI | Hilt (KSP) |
| Rede | **Ktor Client** (ContentNegotiation, Timeout, Retry, Logging) |
| Banco | **Room** (KSP, Flow, schema exportado) |
| Localização | LocationManager nativo (sem GMS) + Accompanist Permissions |
| Impressora | Sunmi printerlibrary (bind gracioso) |
| Serialização | kotlinx.serialization |
| Testes | JUnit4, MockK, Turbine, **Ktor MockEngine** |

## 🚀 Como rodar

1. Abra a pasta no **Android Studio** (Ladybug ou superior)
2. Aguarde o Gradle Sync
3. Rode direto no Sunmi V2 (ADB via USB ou Wi-Fi) ou em qualquer device/emulador API 24+

Sem chaves de API. Sem configuração. É só rodar. 🎉

## 🧪 Testes

```bash
./gradlew testDebugUnitTest
```

- `WeatherConditionTest` — mapeamento dos códigos WMO
- `SearchCitiesUseCaseTest` — regra de negócio da busca (MockK + Turbine)
- `OpenMeteoApiTest` — parsing real da resposta com Ktor MockEngine

## 📁 Estrutura de pacotes

```
com.climanow
├── core/          Resource, AppError, DispatcherProvider
├── di/            Módulos Hilt (Network, Database, Location, Binds)
├── data/
│   ├── local/     Room: entities, DAOs, database
│   ├── remote/    Ktor: DTOs + OpenMeteoApi
│   ├── location/  GmsFreeLocationTracker (LocationManager, sem GMS)
│   ├── printer/   SunmiWeatherPrinter (ticket na térmica 58mm)
│   ├── mapper/    DTO ↔ Entity ↔ Model
│   └── repository/
├── domain/
│   ├── model/     WeatherInfo, City, WeatherCondition…
│   ├── location/  contrato LocationTracker
│   ├── repository/ contratos
│   └── usecase/   5 use cases injetáveis
└── presentation/
    ├── home/      HomeScreen + HomeViewModel + UiState
    ├── search/    SearchScreen + SearchViewModel (debounce)
    ├── components/
    └── theme/
```

## 💡 Ideias para evoluir

- WorkManager para atualizar o clima em background
- Widget de tela inicial (Glance)
- DataStore para preferências (°C/°F)
- Migrations reais no Room (trocar o `fallbackToDestructiveMigration`)
- Testes de UI com Compose Testing
# CLIMANOW
