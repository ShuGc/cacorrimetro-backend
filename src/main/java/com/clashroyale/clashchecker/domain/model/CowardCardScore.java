package com.clashroyale.clashchecker.domain.model;

import java.util.Arrays;
import java.util.Optional;

/**
 * Puntaje de cobardía por carta según el consenso de la comunidad.
 * 0 = honorable, 10 = cobarde supremo
 */
public enum CowardCardScore {

    // === TIER 10: COBARDÍA MÁXIMA ===
    MEGA_KNIGHT("Mega Knight", 10, "El rey de los cobardes. Solo tíralo y ve cómo ganas sin pensar."),
    ELITE_BARBARIANS("Elite Barbarians", 10, "Las ratas del midladder. Rage + Ebarbs = crímenes de guerra."),
    ELECTRO_GIANT("Electro Giant", 10, "Caminas hacia la torre y el otro se defiende solo. Patético."),

    // === TIER 9: CASI EL MÁXIMO ===
    BALLOON("Balloon", 9, "Lumberloon y a rezar. Cero neuronas activadas."),
    FREEZE("Freeze", 9, "La carta más cobarde jamás diseñada. Congelas y ganas. Wow."),
    X_BOW("X-Bow", 9, "Te escondes atrás con Tesla y esperas 6 minutos. Rata profesional."),
    RAGE("Rage", 9, "Ebarbs + Rage. La firma del cobarde certificado."),

    // === TIER 8: MUY COBARDE ===
    WIZARD("Wizard", 8, "La carta favorita de arena 5 que nunca superaste."),
    WITCH("Witch", 8, "Wizard con esqueletos. Mismo nivel de cobardía."),
    SPARKY("Sparky", 8, "Ponla atrás del tanque y reza. Estrategia de genio."),
    ROYAL_GIANT("Royal Giant", 8, "Tira en el puente, dispara a la torre. 'Estrategia'."),
    FURNACE("Furnace", 8, "Spawner cobarde. Deja que las olas hagan el trabajo sucio."),
    GOBLIN_HUT("Goblin Hut", 8, "Spam de spawners. La forma más pasiva de jugar."),
    BARBARIAN_HUT("Barbarian Hut", 8, "7 de elixir para ser un NPC con WiFi."),

    // === TIER 7: BASTANTE COBARDE ===
    LUMBERJACK("Lumberjack", 7, "Solo existe para morir y darle Rage al Balloon. Sad."),
    CLONE("Clone", 7, "La carta del 'me salió una vez de 50 y fue épico'."),
    MIRROR("Mirror", 7, "Para cuando una rata no es suficiente, dos ratas."),
    TORNADO("Tornado", 7, "King tower activate. Wow, qué skill."),
    INFERNO_DRAGON("Inferno Dragon", 7, "Ponlo atrás y mira cómo derrite todo. Impresionante."),
    GOBLIN_BARREL("Goblin Barrel", 7, "Log bait. La definición de jugar como rata."),
    PRINCESS("Princess", 7, "Log bait parte 2: la secuela que nadie pidió."),
    GOBLIN_DRILL("Goblin Drill", 7, "Spawner con esteroides. Rata subterránea."),

    // === TIER 6: COBARDE MODERADO ===
    VALKYRIE("Valkyrie", 6, "La tiras en el medio y resuelve todo. Poca neurona."),
    GOLEM("Golem", 6, "8 elixir en el fondo y esperas 3 minutos. Paciencia de cobarde."),
    LAVA_HOUND("Lava Hound", 6, "Golem pero en el aire. Misma energía de rata."),
    PEKKA("P.E.K.K.A", 6, "Carta de 'no sé defender así que pongo esto'."),
    HOG_RIDER("Hog Rider", 6, "Ciclo de 2.6. Mismo movimiento 200 veces por partida."),
    MORTAR("Mortar", 6, "X-Bow del pobre. Misma estrategia rata."),
    GIANT_SKELETON("Giant Skeleton", 6, "Muere y hace boom. Wow, qué profundo."),
    GRAVEYARD("Graveyard", 6, "Spam de esqueletos random. Suerte > skill."),
    TESLA("Tesla", 6, "Se esconde bajo tierra como su dueño se esconde del skill."),

    // === TIER 5: ALGO COBARDE ===
    MEGA_MINION("Mega Minion", 5, "Carta genérica segura. No aporta cobardía extrema."),
    BABY_DRAGON("Baby Dragon", 5, "Splash aéreo seguro. El 'no puedo pensar' del aire."),
    BOWLER("Bowler", 5, "Empuja todo para atrás. Molesto pero no máximo cobarde."),
    EXECUTIONER("Executioner", 5, "Boomerang brain. Tíralo y mira."),
    MINION_HORDE("Minion Horde", 5, "Apuesta de 5 elixir. Cobarde o genio, según el arrows."),
    GIANT("Giant", 5, "Tanque clásico. Cobardía moderada."),
    ROCKET("Rocket", 5, "Ciclar rockets a la torre. Rata paciencuda."),
    LIGHTNING("Lightning", 5, "Mismo que rocket pero perezoso para apuntar."),
    INFERNO_TOWER("Inferno Tower", 5, "Defensa de cobarde que no quiere atacar."),
    BOMB_TOWER("Bomb Tower", 5, "Edificio defensivo pasivo. Meh."),

    // === TIER 4: POCO COBARDE ===
    KNIGHT("Knight", 4, "El mini tanque honesto. Poco cobarde."),
    MUSKETEER("Musketeer", 4, "Carta equilibrada. Algo de respeto."),
    FIREBALL("Fireball", 4, "Hechizo estándar. Normal."),
    POISON("Poison", 4, "Control de área legítimo."),
    MINI_PEKKA("Mini P.E.K.K.A", 4, "Pancakes. Al menos es divertida."),
    HUNTER("Hunter", 4, "Requiere posicionamiento. Algo de skill."),
    DARK_PRINCE("Dark Prince", 4, "Bridge spam pero con estilo."),
    PRINCE("Prince", 4, "La carga es satisfactoria. Semi-honorable."),
    BANDIT("Bandit", 4, "El dash requiere timing. Respetable."),
    BATTLE_RAM("Battle Ram", 4, "Bridge spam clásico pero honesto."),
    GOBLIN_GANG("Goblin Gang", 4, "Barato y versátil. Está bien."),
    GUARDS("Guards", 4, "Escudos. Decisión inteligente."),

    // === TIER 3: HONORABLE ===
    ARCHERS("Archers", 3, "Carta simple y honesta."),
    CANNON("Cannon", 3, "Defensa barata y humilde."),
    TOMBSTONE("Tombstone", 3, "Distracción legítima."),
    GOBLIN_CAGE("Goblin Cage", 3, "Requiere timing para el Brawler."),
    MAGIC_ARCHER("Magic Archer", 3, "Geometría aplicada. Respeto."),
    ELECTRO_WIZARD("Electro Wizard", 3, "Stun útil, no abusivo."),
    ICE_WIZARD("Ice Wizard", 3, "Slowdown defensivo. Juego inteligente."),
    FISHERMAN("Fisherman", 3, "Hook requiere skill y timing."),
    ROYAL_GHOST("Royal Ghost", 3, "Invisible pero no cobarde."),
    MOTHER_WITCH("Mother Witch", 3, "Anti-swarm con cerebro."),

    // === TIER 2: MUY HONORABLE ===
    MINER("Miner", 2, "Chip damage con placement skill."),
    WALL_BREAKERS("Wall Breakers", 2, "Alto riesgo, alta recompensa."),
    DART_GOBLIN("Dart Goblin", 2, "Glass cannon. Muere si lo miras."),
    FIRECRACKER("Firecracker", 2, "Se mueve sola. Única en su tipo."),
    ICE_GOLEM("Ice Golem", 2, "Kite master. Requiere cerebro."),
    SKELETON_ARMY("Skeleton Army", 2, "Si funciona bien, si no, F."),
    BARBARIANS("Barbarians", 2, "Honestos. Caminan y pegan."),
    BATS("Bats", 2, "2 elixir de puro skill."),
    SPEAR_GOBLINS("Spear Goblins", 2, "Baratos y frágiles. Respeto."),
    GOBLINS("Goblins", 2, "Ciclo rápido y honesto."),

    // === TIER 1: JUGADOR DE HONOR ===
    SKELETONS("Skeletons", 1, "1 elixir de puro IQ. Larry es un héroe."),
    ICE_SPIRIT("Ice Spirit", 1, "El espíritu del skill. Freeze de 1 elixir con timing."),
    ELECTRO_SPIRIT("Electro Spirit", 1, "Chain stun con cerebro."),
    FIRE_SPIRIT("Fire Spirit", 1, "Splash barato y valiente."),
    HEAL_SPIRIT("Heal Spirit", 1, "Sacrificio por el equipo."),
    THE_LOG("The Log", 1, "El hechizo más skill del juego."),
    ZAP("Zap", 1, "Timing perfecto = victoria."),
    ARROWS("Arrows", 1, "Predicción legítima."),
    SNOWBALL("Snowball", 1, "Knockback con skill."),
    BARBARIAN_BARREL("Barbarian Barrel", 1, "Distancia + barbarian. Top tier skill.");

    private final String cardName;
    private final int cowardScore;
    private final String roast;

    CowardCardScore(String cardName, int cowardScore, String roast) {
        this.cardName = cardName;
        this.cowardScore = cowardScore;
        this.roast = roast;
    }

    public String getCardName() {
        return cardName;
    }

    public int getCowardScore() {
        return cowardScore;
    }

    public String getRoast() {
        return roast;
    }

    public static Optional<CowardCardScore> fromCardName(String name) {
        return Arrays.stream(values())
                .filter(card -> card.cardName.equalsIgnoreCase(name))
                .findFirst();
    }

    public static int getScoreForCard(String cardName) {
        return fromCardName(cardName)
                .map(CowardCardScore::getCowardScore)
                .orElse(5); // Default: cobardía media si no está catalogada
    }

    public static String getRoastForCard(String cardName) {
        return fromCardName(cardName)
                .map(CowardCardScore::getRoast)
                .orElse("Carta no catalogada. Probablemente cobarde igual.");
    }
}
