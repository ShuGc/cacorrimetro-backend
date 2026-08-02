package com.clashroyale.clashchecker.domain.model;

import java.util.Arrays;
import java.util.Optional;

public enum CardType {
    // WIN CONDITIONS
    HOG_RIDER("Hog Rider", CardCategory.WIN_CONDITION),
    GIANT("Giant", CardCategory.WIN_CONDITION),
    BALLOON("Balloon", CardCategory.WIN_CONDITION),
    ROYAL_GIANT("Royal Giant", CardCategory.WIN_CONDITION),
    GOLEM("Golem", CardCategory.WIN_CONDITION),
    LAVA_HOUND("Lava Hound", CardCategory.WIN_CONDITION),
    X_BOW("X-Bow", CardCategory.WIN_CONDITION),
    MORTAR("Mortar", CardCategory.WIN_CONDITION),
    GOBLIN_GIANT("Goblin Giant", CardCategory.WIN_CONDITION),
    WALL_BREAKERS("Wall Breakers", CardCategory.WIN_CONDITION),
    BATTLE_RAM("Battle Ram", CardCategory.WIN_CONDITION),
    RAM_RIDER("Ram Rider", CardCategory.WIN_CONDITION),
    GRAVEYARD("Graveyard", CardCategory.WIN_CONDITION),
    MINER("Miner", CardCategory.WIN_CONDITION),
    GOBLIN_BARREL("Goblin Barrel", CardCategory.WIN_CONDITION),
    ROYAL_HOG("Royal Hogs", CardCategory.WIN_CONDITION),
    THREE_MUSKETEERS("Three Musketeers", CardCategory.WIN_CONDITION),
    SPARKY("Sparky", CardCategory.WIN_CONDITION),

    // SPELL BIG
    ROCKET("Rocket", CardCategory.SPELL_BIG),
    LIGHTNING("Lightning", CardCategory.SPELL_BIG),
    POISON("Poison", CardCategory.SPELL_BIG),
    FIREBALL("Fireball", CardCategory.SPELL_BIG),
    EARTHQUAKE("Earthquake", CardCategory.SPELL_BIG),

    // SPELL SMALL
    THE_LOG("The Log", CardCategory.SPELL_SMALL),
    ZAP("Zap", CardCategory.SPELL_SMALL),
    ARROWS("Arrows", CardCategory.SPELL_SMALL),
    SNOWBALL("Snowball", CardCategory.SPELL_SMALL),
    BARBARIAN_BARREL("Barbarian Barrel", CardCategory.SPELL_SMALL),
    TORNADO("Tornado", CardCategory.SPELL_SMALL),
    FREEZE("Freeze", CardCategory.SPELL_SMALL),
    RAGE("Rage", CardCategory.SPELL_SMALL),
    CLONE("Clone", CardCategory.SPELL_SMALL),
    MIRROR("Mirror", CardCategory.SPELL_SMALL),

    // ANTI AIR
    MUSKETEER("Musketeer", CardCategory.ANTI_AIR),
    ARCHERS("Archers", CardCategory.ANTI_AIR),
    WIZARD("Wizard", CardCategory.ANTI_AIR),
    EXECUTIONER("Executioner", CardCategory.ANTI_AIR),
    BABY_DRAGON("Baby Dragon", CardCategory.ANTI_AIR),
    MEGA_MINION("Mega Minion", CardCategory.ANTI_AIR),
    MINIONS("Minions", CardCategory.ANTI_AIR),
    MINION_HORDE("Minion Horde", CardCategory.ANTI_AIR),
    BATS("Bats", CardCategory.ANTI_AIR),
    HUNTER("Hunter", CardCategory.ANTI_AIR),
    MAGIC_ARCHER("Magic Archer", CardCategory.ANTI_AIR),
    ELECTRO_WIZARD("Electro Wizard", CardCategory.ANTI_AIR),
    ICE_WIZARD("Ice Wizard", CardCategory.ANTI_AIR),
    FIRECRACKER("Firecracker", CardCategory.ANTI_AIR),
    MOTHER_WITCH("Mother Witch", CardCategory.ANTI_AIR),
    ELECTRO_DRAGON("Electro Dragon", CardCategory.ANTI_AIR),
    INFERNO_DRAGON("Inferno Dragon", CardCategory.ANTI_AIR),
    PRINCESS("Princess", CardCategory.ANTI_AIR),
    DART_GOBLIN("Dart Goblin", CardCategory.ANTI_AIR),

    // BUILDINGS
    TESLA("Tesla", CardCategory.BUILDING),
    CANNON("Cannon", CardCategory.BUILDING),
    INFERNO_TOWER("Inferno Tower", CardCategory.BUILDING),
    BOMB_TOWER("Bomb Tower", CardCategory.BUILDING),
    TOMBSTONE("Tombstone", CardCategory.BUILDING),
    GOBLIN_CAGE("Goblin Cage", CardCategory.BUILDING),
    FURNACE("Furnace", CardCategory.BUILDING),
    ELIXIR_COLLECTOR("Elixir Collector", CardCategory.BUILDING),
    BARBARIAN_HUT("Barbarian Hut", CardCategory.BUILDING),
    GOBLIN_HUT("Goblin Hut", CardCategory.BUILDING),
    GOBLIN_DRILL("Goblin Drill", CardCategory.BUILDING),

    // TANKS
    KNIGHT("Knight", CardCategory.TANK),
    VALKYRIE("Valkyrie", CardCategory.TANK),
    MINI_PEKKA("Mini P.E.K.K.A", CardCategory.TANK),
    PEKKA("P.E.K.K.A", CardCategory.TANK),
    MEGA_KNIGHT("Mega Knight", CardCategory.TANK),
    PRINCE("Prince", CardCategory.TANK),
    DARK_PRINCE("Dark Prince", CardCategory.TANK),
    GIANT_SKELETON("Giant Skeleton", CardCategory.TANK),
    ELECTRO_GIANT("Electro Giant", CardCategory.TANK),
    BOWLER("Bowler", CardCategory.TANK),
    LUMBERJACK("Lumberjack", CardCategory.TANK),
    BANDIT("Bandit", CardCategory.TANK),
    ROYAL_GHOST("Royal Ghost", CardCategory.TANK),

    // SWARM
    SKELETON_ARMY("Skeleton Army", CardCategory.SWARM),
    GOBLIN_GANG("Goblin Gang", CardCategory.SWARM),
    SKELETONS("Skeletons", CardCategory.SWARM),
    GOBLINS("Goblins", CardCategory.SWARM),
    SPEAR_GOBLINS("Spear Goblins", CardCategory.SWARM),
    GUARDS("Guards", CardCategory.SWARM),
    BARBARIANS("Barbarians", CardCategory.SWARM),
    SKELETON_BARREL("Skeleton Barrel", CardCategory.SWARM),
    SKELETON_DRAGONS("Skeleton Dragons", CardCategory.SWARM),

    // SUPPORT
    ICE_SPIRIT("Ice Spirit", CardCategory.SUPPORT),
    FIRE_SPIRIT("Fire Spirit", CardCategory.SUPPORT),
    ELECTRO_SPIRIT("Electro Spirit", CardCategory.SUPPORT),
    HEAL_SPIRIT("Heal Spirit", CardCategory.SUPPORT),
    ICE_GOLEM("Ice Golem", CardCategory.SUPPORT),
    BATTLE_HEALER("Battle Healer", CardCategory.SUPPORT),
    ROYAL_DELIVERY("Royal Delivery", CardCategory.SUPPORT),
    FISHERMAN("Fisherman", CardCategory.SUPPORT),
    NIGHT_WITCH("Night Witch", CardCategory.SUPPORT),
    WITCH("Witch", CardCategory.SUPPORT);

    private final String cardName;
    private final CardCategory category;

    CardType(String cardName, CardCategory category) {
        this.cardName = cardName;
        this.category = category;
    }

    public String getCardName() {
        return cardName;
    }

    public CardCategory getCategory() {
        return category;
    }

    public static Optional<CardType> fromCardName(String name) {
        return Arrays.stream(values())
                .filter(cardType -> cardType.cardName.equalsIgnoreCase(name))
                .findFirst();
    }

    public static CardCategory getCategoryForCard(String cardName) {
        return fromCardName(cardName)
                .map(CardType::getCategory)
                .orElse(CardCategory.SUPPORT);
    }
}
