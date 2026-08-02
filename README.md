# Clash Royale Deck Checker

Aplicacion full-stack para explorar cartas de Clash Royale, generar mazos aleatorios/balanceados y construir mazos personalizados con un sistema de calificacion inteligente.

## Arquitectura

```
┌─────────────────────────────┐      ┌─────────────────────────────┐
│   Frontend (React 19)       │      │   Backend (Spring Boot 4.0) │
│   Puerto: 3000              │─────>│   Puerto: 8080              │
│   clash-royale-frontend/    │      │   ClashChecker/             │
└─────────────────────────────┘      └──────────────┬──────────────┘
                                                    │
                                                    v
                                     ┌─────────────────────────────┐
                                     │  Clash Royale Official API  │
                                     │  api.clashroyale.com/v1     │
                                     └─────────────────────────────┘
```

## Tech Stack

### Backend
- **Java 21** + **Spring Boot 4.0**
- **Spring WebFlux** (WebClient para consumir API externa)
- **Spring WebMVC** (REST Controllers)
- **Lombok** (reduccion de boilerplate)
- **Arquitectura Hexagonal** (Domain / Application / Infrastructure)

### Frontend
- **React 19** (Create React App)
- **Axios** (HTTP client)
- **CSS puro** (sin framework de estilos)

## Funcionalidades

### 1. Explorador de Cartas
- Listado de todas las cartas de Clash Royale (obtenidas de la API oficial)
- Filtrado por rareza (Comun, Rara, Epica, Legendaria, Campeon)
- Ordenamiento por nombre, costo de elixir o rareza
- Indicador visual de cartas con evolucion

### 2. Generador de Mazos
- **Mazo Aleatorio**: 8 cartas seleccionadas al azar
- **Mazo Balanceado**: Seleccion inteligente con variedad de costos de elixir (bajo, medio, alto)
- Calificacion automatica del mazo generado

### 3. Constructor de Mazos Personalizado
- Seleccion manual de 8 cartas con busqueda y filtros
- Nombre personalizado para el mazo
- Analisis y calificacion al enviar

### 4. Sistema de Rating (Calificacion)
Cada mazo recibe una puntuacion de 0 a 10 basada en:

| Metrica | Peso | Descripcion |
|---------|------|-------------|
| Composicion | 40% | Tiene win condition, hechizos, anti-aerea, tanque |
| Elixir | 25% | Costo promedio optimo (3.0 - 4.0) |
| Versatilidad | 20% | Variedad de costos (bajo, medio, alto) |
| Balance de Rareza | 15% | Diversidad de rarezas, no exceso de legendarias |

Ademas identifica:
- **Fortalezas**: Buen balance de hechizos, defensa antiaerea, etc.
- **Debilidades**: Falta de win condition, vulnerable a aereas, etc.
- **Recomendacion**: Desde "Excelente! Mazo competitivo" hasta "Debil - Regenera el mazo"

## Estructura del Backend (Hexagonal)

```
src/main/java/com/clashroyale/clashchecker/
├── ClashCheckerApplication.java
├── domain/
│   ├── model/          # Entidades: Card, Deck, DeckStats, DeckRating, CardCategory, CardType
│   └── port/           # Interfaces: CardRepository, GetAllCardsUseCase, GenerateRandomDeckUseCase, CreateCustomDeckUseCase
├── application/
│   ├── dto/            # CreateDeckRequest, CardDTO, DeckDTO, DeckStatsDTO, DeckRatingDTO
│   └── service/        # CardService, DeckService, DeckRatingService, CardCategorizationService
└── infrastructure/
    ├── adapter/        # CardController, DeckController, CardRepositoryAdapter
    ├── client/         # ClashRoyaleApiClient, response DTOs
    └── config/         # WebClientConfig (Bearer token auth)
```

## Estructura del Frontend

```
clash-royale-frontend/src/
├── App.js              # Componente principal, navegacion, explorador de cartas
├── DeckGenerator.jsx   # Vista de generacion de mazos (aleatorio/balanceado)
├── DeckBuilder.jsx     # Vista de constructor de mazos personalizados
├── App.css             # Estilos del explorador
├── DeckGenerator.css   # Estilos del generador
├── DeckBuilder.css     # Estilos del constructor
├── index.js            # Entry point
└── assets/
    └── elixir.png      # Icono de elixir
```

## API Endpoints

| Metodo | Endpoint | Descripcion |
|--------|----------|-------------|
| GET | `/api/v1/cards` | Obtener todas las cartas |
| GET | `/api/v1/decks/random` | Generar mazo aleatorio |
| GET | `/api/v1/decks/balanced` | Generar mazo balanceado |
| POST | `/api/v1/decks/custom` | Crear mazo personalizado |

### POST /api/v1/decks/custom - Body

```json
{
  "cardIds": [26000000, 26000001, 26000002, 26000003, 26000004, 26000005, 26000006, 26000007],
  "deckName": "Mi Mazo"
}
```

### Respuesta de Deck (ejemplo)

```json
{
  "id": "uuid",
  "name": "Balanced Deck",
  "cards": [...],
  "averageElixirCost": 3.8,
  "stats": {
    "totalCards": 8,
    "averageElixir": 3.8,
    "commonCards": 3,
    "rareCards": 2,
    "epicCards": 2,
    "legendaryCards": 1,
    "championCards": 0
  },
  "rating": {
    "overallRating": 7.5,
    "elixirScore": 10.0,
    "rarityBalance": 8.0,
    "versatility": 10.0,
    "synergy": 6.5,
    "recommendation": "Bueno - Divertido para jugar",
    "strengths": ["Costo de elixir optimo", "Balance perfecto de hechizos"],
    "weaknesses": ["Poca defensa antiaerea (solo 1 carta)"]
  }
}
```

## Requisitos

- **Java 21** (JDK)
- **Node.js 18+** y npm
- **Token de API de Clash Royale** (ya configurado en application.properties)

## Como Ejecutar

### Backend

```bash
cd ClashChecker
./mvnw spring-boot:run
```

El servidor arranca en `http://localhost:8080`

### Frontend

```bash
cd clash-royale-frontend
npm install
npm start
```

La app arranca en `http://localhost:3000`

## Configuracion

### application.properties (Backend)

```properties
clashroyale.api.base-url=https://api.clashroyale.com/v1
clashroyale.api.token=TU_TOKEN_AQUI
server.port=8080
cors.allowed-origins=http://localhost:3000,http://localhost:5173
```

El token se obtiene en [developer.clashroyale.com](https://developer.clashroyale.com). Esta vinculado a una IP especifica.

## Categorias de Cartas

El sistema clasifica cada carta en una de estas categorias para evaluar la composicion:

| Categoria | Ejemplo | Rol |
|-----------|---------|-----|
| Win Condition | Hog Rider, Giant, Balloon | Carta principal para destruir torres |
| Hechizo Grande | Fireball, Rocket, Lightning | Dano de area grande |
| Hechizo Pequeno | Zap, Log, Arrows | Anti-enjambre |
| Anti-Aerea | Musketeer, Mega Minion, Wizard | Defensa contra tropas aereas |
| Edificio | Tesla, Inferno Tower, Cannon | Torres defensivas |
| Tanque | Knight, Valkyrie, PEKKA | Absorbe dano |
| Enjambre | Skeleton Army, Goblin Gang | Tropas numerosas |
| Soporte | Ice Spirit, Heal Spirit, Witch | Apoyo general |
