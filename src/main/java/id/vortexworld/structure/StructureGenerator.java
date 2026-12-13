
package id.vortexworld.structure;

import id.vortexworld.biome.BiomeManager;
import id.vortexworld.terrain.TerrainEngine;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.generator.ChunkGenerator.ChunkData;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public final class StructureGenerator {

    private enum Habitat {
        LAND, FOREST, MOUNTAIN, DESERT, SAVANNA, JUNGLE,
        SWAMP, COLD, VOLCANIC, CRYSTAL, MUSHROOM, COAST,
        OCEAN, SKY
    }

    private enum StructureType {
        ANCIENT_RUINS("ancient_ruins",Habitat.LAND,5,2),
        ABANDONED_CASTLE("abandoned_castle",Habitat.LAND,9,1),
        WATCHTOWER("watchtower",Habitat.LAND,3,2),
        FORGOTTEN_VILLAGE("forgotten_village",Habitat.LAND,8,1),
        ANCIENT_TEMPLE("ancient_temple",Habitat.LAND,8,1),
        FOREST_SHRINE("forest_shrine",Habitat.FOREST,4,2),
        HUNTERS_CAMP("hunters_camp",Habitat.FOREST,3,3),
        WITCH_HUT("witch_hut",Habitat.SWAMP,3,2),
        DRUID_CIRCLE("druid_circle",Habitat.FOREST,5,2),
        TREE_SANCTUARY("tree_sanctuary",Habitat.FOREST,6,1),
        MOUNTAIN_FORTRESS("mountain_fortress",Habitat.MOUNTAIN,10,1),
        SUMMIT_TEMPLE("summit_temple",Habitat.MOUNTAIN,7,1),
        CLIFF_WATCHTOWER("cliff_watchtower",Habitat.MOUNTAIN,3,2),
        MOUNTAIN_MINE("mountain_mine",Habitat.MOUNTAIN,5,2),
        STONE_BRIDGE("stone_bridge",Habitat.MOUNTAIN,7,1),
        SKY_BRIDGE("sky_bridge",Habitat.SKY,7,1),
        DESERT_PYRAMID("desert_pyramid",Habitat.DESERT,8,1),
        OASIS_SHRINE("oasis_shrine",Habitat.DESERT,4,2),
        CANYON_OUTPOST("canyon_outpost",Habitat.DESERT,4,2),
        BURIED_TEMPLE("buried_temple",Habitat.DESERT,7,1),
        SAVANNA_VILLAGE("savanna_village",Habitat.SAVANNA,7,1),
        JUNGLE_TEMPLE("jungle_temple",Habitat.JUNGLE,7,1),
        BAMBOO_MONASTERY("bamboo_monastery",Habitat.JUNGLE,7,1),
        SWAMP_RUINS("swamp_ruins",Habitat.SWAMP,5,2),
        MANGROVE_DOCK("mangrove_dock",Habitat.SWAMP,5,2),
        FROZEN_CITADEL("frozen_citadel",Habitat.COLD,9,1),
        ICE_SHRINE("ice_shrine",Habitat.COLD,4,2),
        TUNDRA_CAMP("tundra_camp",Habitat.COLD,3,3),
        VOLCANIC_ALTAR("volcanic_altar",Habitat.VOLCANIC,5,1),
        LAVA_FORTRESS("lava_fortress",Habitat.VOLCANIC,8,1),
        CRYSTAL_SHRINE("crystal_shrine",Habitat.CRYSTAL,5,1),
        MUSHROOM_HOUSE("mushroom_house",Habitat.MUSHROOM,4,2),
        COASTAL_LIGHTHOUSE("coastal_lighthouse",Habitat.COAST,4,2),
        FISHING_HAMLET("fishing_hamlet",Habitat.COAST,6,1),
        SHIPWRECK("shipwreck",Habitat.OCEAN,7,2),
        SUNKEN_TEMPLE("sunken_temple",Habitat.OCEAN,8,1),
        UNDERWATER_RUINS("underwater_ruins",Habitat.OCEAN,6,2),
        ATLANTIS_SANCTUM("atlantis_sanctum",Habitat.OCEAN,9,1),
        SKY_TEMPLE("sky_temple",Habitat.SKY,7,1),
        CLOUD_CASTLE("cloud_castle",Habitat.SKY,9,1),
        FLOATING_OUTPOST("floating_outpost",Habitat.SKY,5,2);

        final String id;
        final Habitat habitat;
        final int radius;
        final int weight;

        StructureType(String id, Habitat habitat, int radius, int weight) {
            this.id = id;
            this.habitat = habitat;
            this.radius = radius;
            this.weight = weight;
        }
    }

    private final long seed;
    private final TerrainEngine terrain;
    private final BiomeManager biomes;
    private final boolean enabled;
    private final int spacing;
    private final int seaLevel;
    private final double spawnChance;

    public StructureGenerator(
            long seed,
            TerrainEngine terrain,
            FileConfiguration config
    ) {
        this(
                seed,
                terrain,
                new BiomeManager(
                        seed,
                        terrain,
                        config.getInt("world.sea-level", 62)
                ),
                config
        );
    }

    public StructureGenerator(
            long seed,
            TerrainEngine terrain,
            BiomeManager biomes,
            FileConfiguration config
    ) {
        this.seed = seed;
        this.terrain = terrain;
        this.biomes = biomes;

        enabled = config.getBoolean("structures.enabled", true);
        spacing = Math.max(40, config.getInt("structures.spacing", 160));
        seaLevel = config.getInt("world.sea-level", 62);

        spawnChance = Math.max(
                0.05,
                Math.min(
                        1.0,
                        config.getDouble("structures.spawn-chance", 0.38)
                )
        );
    }

    public void generate(
            int chunkX,
            int chunkZ,
            int minY,
            int maxY,
            ChunkData data
    ) {
        if (!enabled) return;

        int minX = chunkX * 16;
        int minZ = chunkZ * 16;
        int reach = 18;

        int firstX = Math.floorDiv(minX - reach, spacing);
        int lastX = Math.floorDiv(minX + 15 + reach, spacing);
        int firstZ = Math.floorDiv(minZ - reach, spacing);
        int lastZ = Math.floorDiv(minZ + 15 + reach, spacing);

        for (int gx = firstX; gx <= lastX; gx++) {
            for (int gz = firstZ; gz <= lastZ; gz++) {
                Placement placement = select(gx, gz, minY, maxY);

                if (placement != null) {
                    build(
                            placement,
                            chunkX,
                            chunkZ,
                            minY,
                            maxY,
                            data
                    );
                }
            }
        }
    }

    private record Placement(
            StructureType type,
            int x,
            int z,
            int ground,
            Random random
    ) {}

    private Placement select(int gx, int gz, int minY, int maxY) {
        Random random = random(gx, gz, 1000L);

        if (random.nextDouble() > spawnChance) {
            return null;
        }

        int x = gx * spacing + 8
                + random.nextInt(Math.max(1, spacing - 16));

        int z = gz * spacing + 8
                + random.nextInt(Math.max(1, spacing - 16));

        int ground = terrain.getHeight(x, z);

        if (ground < minY + 4 || ground + 20 >= maxY) {
            return null;
        }

        Habitat actual = habitat(
                biomes.getProfileName(x, z),
                ground
        );

        List<StructureType> choices = new ArrayList<>();

        for (StructureType type : StructureType.values()) {
            if (matches(type.habitat, actual)) {
                choices.add(type);
            }
        }

        if (choices.isEmpty()) return null;

        StructureType chosen = weighted(choices, random);

        if (!valid(chosen, x, z, ground, minY, maxY)) {
            return null;
        }

        return new Placement(chosen, x, z, ground, random);
    }

    public StructureLocator.Result findNearest(
            World world,
            int playerX,
            int playerZ,
            String requested
    ) {
        if (!enabled || requested == null) return null;

        String target = switch (requested.toLowerCase().replace('-', '_')) {
            case "temple" -> "ancient_temple";
            case "ruins", "ruin" -> "ancient_ruins";
            case "tower" -> "watchtower";
            case "camp" -> "hunters_camp";
            default -> requested.toLowerCase().replace('-', '_');
        };

        int centerX = Math.floorDiv(playerX, spacing);
        int centerZ = Math.floorDiv(playerZ, spacing);

        StructureLocator.Result best = null;
        double bestDistance = Double.MAX_VALUE;
        int radius = 48;

        for (int gx = centerX - radius; gx <= centerX + radius; gx++) {
            for (int gz = centerZ - radius; gz <= centerZ + radius; gz++) {
                Placement p = select(
                        gx,
                        gz,
                        world.getMinHeight(),
                        world.getMaxHeight()
                );

                if (p == null || !p.type.id.equals(target)) {
                    continue;
                }

                double dx = p.x - playerX;
                double dz = p.z - playerZ;
                double distance = Math.sqrt(dx * dx + dz * dz);

                if (distance < bestDistance) {
                    bestDistance = distance;

                    int y;

                    if (p.type.habitat == Habitat.OCEAN) {
                        y = Math.max(
                                world.getMinHeight() + 3,
                                Math.min(seaLevel - 10, p.ground + 3)
                        );
                    } else if (p.type.habitat == Habitat.SKY) {
                        y = Math.min(
                                world.getMaxHeight() - 20,
                                Math.max(p.ground + 30, seaLevel + 36)
                        );
                    } else {
                        y = p.ground + 1;
                    }

                    best = new StructureLocator.Result(
                            p.type.id,
                            p.x,
                            y,
                            p.z,
                            distance
                    );
                }
            }
        }

        return best;
    }

    private void build(
            Placement p,
            int chunkX,
            int chunkZ,
            int minY,
            int maxY,
            ChunkData data
    ) {
        StructureType type = p.type;
        int y = p.ground;

        if (type.habitat == Habitat.OCEAN) {
            y = Math.max(
                    minY + 3,
                    Math.min(seaLevel - 12, p.ground + 2)
            );
        }

        if (type.habitat == Habitat.SKY) {
            y = Math.min(
                    maxY - 20,
                    Math.max(p.ground + 28, seaLevel + 35)
            );
        }

        Material stone = stone(type.habitat);
        Material accent = accent(type.habitat);
        Material wood = wood(type.habitat);

        String[] rows = layout(type);

        for (int rz = 0; rz < 9; rz++) {
            for (int rx = 0; rx < 9; rx++) {
                char c = rows[rz].charAt(rx);

                int x = p.x + rx - 4;
                int z = p.z + rz - 4;

                if (c == ' ') continue;

                put(
                        data,
                        chunkX,
                        chunkZ,
                        x,
                        y,
                        z,
                        floor(type.habitat),
                        minY,
                        maxY
                );

                switch (c) {
                    case '#' -> {
                        for (int h = 1; h <= 3; h++) {
                            put(data, chunkX, chunkZ, x, y + h, z,
                                    h == 3 ? accent : stone, minY, maxY);
                        }
                    }

                    case 'T' -> {
                        for (int h = 1; h <= 8; h++) {
                            put(data, chunkX, chunkZ, x, y + h, z,
                                    h == 8 ? accent : stone, minY, maxY);
                        }
                    }

                    case 'P' -> {
                        for (int h = 1; h <= 5; h++) {
                            put(data, chunkX, chunkZ, x, y + h, z,
                                    h == 5 ? accent : stone, minY, maxY);
                        }
                    }

                    case 'R' -> {
                        for (int h = 1; h <= 5; h++) {
                            put(data, chunkX, chunkZ, x, y + h, z,
                                    h == 5 ? accent : stone, minY, maxY);
                        }
                    }

                    case 'H' -> house(
                            data, chunkX, chunkZ, x, y, z,
                            stone, wood, minY, maxY
                    );

                    case 'A' -> tent(
                            data, chunkX, chunkZ, x, y, z,
                            wood, minY, maxY
                    );

                    case 'B' -> put(
                            data, chunkX, chunkZ, x, y + 1, z,
                            wood, minY, maxY
                    );

                    case '=' -> put(
                            data, chunkX, chunkZ, x, y + 2, z,
                            Material.OAK_FENCE, minY, maxY
                    );

                    case 'S' -> put(
                            data, chunkX, chunkZ, x, y + 1, z,
                            Material.STONE_BRICK_STAIRS, minY, maxY
                    );

                    case 'F' -> put(
                            data, chunkX, chunkZ, x, y + 1, z,
                            Material.OAK_FENCE, minY, maxY
                    );

                    case 'C' -> put(
                            data, chunkX, chunkZ, x, y + 1, z,
                            Material.CHEST, minY, maxY
                    );

                    case 'L' -> put(
                            data, chunkX, chunkZ, x, y + 2, z,
                            Material.LANTERN, minY, maxY
                    );

                    case 'W' -> put(
                            data, chunkX, chunkZ, x, y + 1, z,
                            type.habitat == Habitat.VOLCANIC
                                    ? Material.LAVA
                                    : Material.WATER,
                            minY,
                            maxY
                    );

                    case 'O' -> {
                        for (int h = 1; h <= 4; h++) {
                            put(data, chunkX, chunkZ, x, y + h, z,
                                    stone, minY, maxY);
                        }
                    }

                    case 'D' -> {
                        put(data, chunkX, chunkZ, x, y + 1, z,
                                Material.AIR, minY, maxY);
                        put(data, chunkX, chunkZ, x, y + 2, z,
                                Material.AIR, minY, maxY);
                    }

                    default -> {
                    }
                }
            }
        }

        extras(
                type,
                p.x,
                p.z,
                y,
                chunkX,
                chunkZ,
                minY,
                maxY,
                data,
                accent,
                wood
        );
    }

    private String[] layout(StructureType t) {
        String encoded = switch (t) {
            case ANCIENT_RUINS ->
                    "#########/ #..#...##/##.....##/#.......#/....R..../#.......#/#..#....##/##....###/#########".replace(" ", "");

            case ABANDONED_CASTLE ->
                    "T###T####T/#.......#T/#.###.###.#/#.#.....#.#/#.#..C..#.#/#.#.....#.#/#.###.###.#/#.......#T/T####T###T";

            case WATCHTOWER ->
                    "....T..../....T..../....T..../....T..../...###.../....T..../....T..../....T..../....L....";

            case FORGOTTEN_VILLAGE ->
                    "H...H..../........./..C...L../........./....B..../........./..L...C../........./H...H....";

            case ANCIENT_TEMPLE ->
                    "#########/#########/##.....##/##.###.##/#..#R#..#/#..###..#/##.....##/#########/#########";

            case FOREST_SHRINE ->
                    "..P...P../........./P.......P/........./....R..../........./P.......P/........./..P...P..";

            case HUNTERS_CAMP ->
                    "A.......A/........./..C...C../........./....L..../........./..F...F../........./A.......A";

            case WITCH_HUT ->
                    "..P...P../.#######./.#.....#./.#..C..#./.#.....#./.#######./....S..../....S..../....S....";

            case DRUID_CIRCLE ->
                    "....P..../..P...P../........./P...R...P/........./..P...P../....P..../....L..../.........";

            case TREE_SANCTUARY ->
                    "....T..../...TTT.../..TTTTT../...TTT.../....T..../..P...P../........./..P...P../....L....";

            case MOUNTAIN_FORTRESS ->
                    "T#######T/#.......#/#.#####.#/#.#...#.#/#.#.C.#.#/#.#...#.#/#.#####.#/#.......#/T#######T";

            case SUMMIT_TEMPLE ->
                    "....T..../...###.../..#####../.#######./####R####/.#######./..#####../...###.../....L....";

            case CLIFF_WATCHTOWER ->
                    "T###...../..#....../..#....../..#....../..#....../..#....../..#....../..#....../..L======";

            case MOUNTAIN_MINE ->
                    "..TTTTT../..#...#../..#...#../..#...#../..#C..#../..#####../...===.../...===.../...===...";

            case STONE_BRIDGE ->
                    "....P..../...###.../..#####../========= /========= /========= /..#####../...###.../....P....".replace(" ", "");

            case SKY_BRIDGE ->
                    "T=======T/........./........./........./========= /........./........./........./T=======T".replace(" ", "");

            case DESERT_PYRAMID ->
                    "#########/#########/##.....##/##.....##/#...R...#/#.......#/##.....##/#########/#########";

            case OASIS_SHRINE ->
                    "..P...P../........./..WWWWW../..W...W../..W.R.W../..W...W../..WWWWW../........./..P...P..";

            case CANYON_OUTPOST ->
                    "T#######T/#.......#/..F...F../........./....C..../........./..F...F../#.......#/T#######T";

            case BURIED_TEMPLE ->
                    "#########/##.....##/#..###..#/#.#...#.#/#.#.R.#.#/#.#...#.#/#..###..#/##..D..##/#########";

            case SAVANNA_VILLAGE ->
                    "H...H..../........./..F...F../........./....L..../........./..F...F../........./H...H....";

            case JUNGLE_TEMPLE ->
                    "....R..../...###.../..#####../.#######./####D####/.#######./..##S##../...SSS.../....SS...";

            case BAMBOO_MONASTERY ->
                    "P.......P/.#######./.#.....#./.#.###.#./.#..R..#./.#.###.#./.#.....#./.#######./P.......P";

            case SWAMP_RUINS ->
                    "P...W...P/........./..P...P../........./....R..../........./..P...P../........./P...W...P";

            case MANGROVE_DOCK ->
                    "....H..../....B..../....B..../....B..../BBBBBBBBB/....B..../....B..../....B..../....B....";

            case FROZEN_CITADEL ->
                    "T#######T/#P.....P#/#.......#/#...C...#/#.......#/#.......#/#P.....P#/#.......#/T#######T";

            case ICE_SHRINE ->
                    "..P...P../...###.../..#...#../.#..R..#./#...L...#/.#.....#./..#...#../...###.../..P...P..";

            case TUNDRA_CAMP ->
                    "A.......A/........./....C..../........./..P.L.P../........./....C..../........./A.......A";

            case VOLCANIC_ALTAR ->
                    "..P...P../...WWW.../..WWWWW../.WW.R.WW./.WW...WW./.WWWWW.W./..WWWWW../...WWW.../..P...P..";

            case LAVA_FORTRESS ->
                    "T#######T/#W.....W#/#.#####.#/#.#...#.#/#.#.R.#.#/#.#...#.#/#.#####.#/#W.....W#/T#######T";

            case CRYSTAL_SHRINE ->
                    "..P...P../...L.L.../..#...#../.#..R..#./L...R...L/.#..R..#./..#...#../...L.L.../..P...P..";

            case MUSHROOM_HOUSE ->
                    "....R..../...RRR.../..RRRRR../..RRRRR../...HHH.../...HCH.../...HHH.../........./..L...L..";

            case COASTAL_LIGHTHOUSE ->
                    "....T..../....T..../....T..../...###.../...###.../...###.../..#####../..#####../BBBBBBBBB";

            case FISHING_HAMLET ->
                    "H...H..../....B..../....B..../....B..../BBBBBBBBB/....B..../....C..../........./H...H....";

            case SHIPWRECK ->
                    "....T..../...BBB.../..BBBBB../.BBBBBBB./BBBBBBBBB/.BBBBBBB./..BBBBB../...CCC.../....B....";

            case SUNKEN_TEMPLE ->
                    "P#######P/#.......#/#.#####.#/#.#...#.#/#.#.R.#.#/#.#...#.#/#.#####.#/#.......#/P#######P";

            case UNDERWATER_RUINS ->
                    "P.......P/........./..P...P../........./....C..../........./..P...P../........./P.......P";

            case ATLANTIS_SANCTUM ->
                    "..P...P../.#######./.#.....#./.#.###.#./#..RLR..#/.#.###.#./.#.....#./.#######./..P...P..";

            case SKY_TEMPLE ->
                    "....P..../...###.../..#####../.#######./####R####/.#######./..#####../...###.../....P....";

            case CLOUD_CASTLE ->
                    "T###T###T/#.......#/#.#####.#/#.#...#.#/#.#.R.#.#/#.#...#.#/#.#####.#/#.......#/T###T###T";

            case FLOATING_OUTPOST ->
                    "....T..../...BBB.../..B...B../.B..H..B./.B.....B./.B..C..B./..B...B../...BBB.../....L....";
        };

        String[] raw = encoded.split("/");
        String[] rows = new String[9];

        for (int i = 0; i < 9; i++) {
            String row = i < raw.length ? raw[i] : "";

            if (row.length() > 9) {
                row = row.substring(0, 9);
            }

            while (row.length() < 9) {
                row += " ";
            }

            rows[i] = row;
        }

        return rows;
    }

    private void extras(
            StructureType t,
            int x,
            int z,
            int y,
            int cx,
            int cz,
            int min,
            int max,
            ChunkData d,
            Material accent,
            Material wood
    ) {
        if (t == StructureType.ANCIENT_RUINS
                || t == StructureType.SWAMP_RUINS
                || t == StructureType.UNDERWATER_RUINS) {
            put(d,cx,cz,x,y+1,z,Material.MOSSY_COBBLESTONE,min,max);
            put(d,cx,cz,x+2,y+1,z+2,Material.CRACKED_STONE_BRICKS,min,max);
        }

        if (t == StructureType.FORGOTTEN_VILLAGE
                || t == StructureType.SAVANNA_VILLAGE
                || t == StructureType.FISHING_HAMLET) {
            put(d,cx,cz,x,y+1,z,Material.BELL,min,max);
            put(d,cx,cz,x+2,y+1,z,Material.BARREL,min,max);
        }

        if (t == StructureType.WITCH_HUT) {
            put(d,cx,cz,x,y+1,z,Material.CAULDRON,min,max);
            put(d,cx,cz,x+1,y+1,z,Material.BREWING_STAND,min,max);
        }

        if (t == StructureType.HUNTERS_CAMP
                || t == StructureType.TUNDRA_CAMP) {
            put(d,cx,cz,x,y+1,z,Material.CAMPFIRE,min,max);
        }

        if (t == StructureType.MOUNTAIN_MINE) {
            for (int i = 1; i < 8; i++) {
                put(d,cx,cz,x,y+1,z-i,Material.RAIL,min,max);
            }
        }

        if (t == StructureType.MANGROVE_DOCK
                || t == StructureType.COASTAL_LIGHTHOUSE
                || t == StructureType.FISHING_HAMLET) {
            put(d,cx,cz,x+5,y+1,z+3,Material.BARREL,min,max);
        }

        if (t == StructureType.SHIPWRECK) {
            put(d,cx,cz,x,y+2,z,Material.OAK_LOG,min,max);
            put(d,cx,cz,x+2,y+1,z+1,Material.CHEST,min,max);
        }

        if (t == StructureType.DESERT_PYRAMID
                || t == StructureType.ANCIENT_TEMPLE
                || t == StructureType.JUNGLE_TEMPLE) {
            put(d,cx,cz,x,y+1,z,Material.GOLD_BLOCK,min,max);
        }

        if (t == StructureType.CRYSTAL_SHRINE) {
            put(d,cx,cz,x,y+6,z,Material.AMETHYST_CLUSTER,min,max);
        }

        if (t == StructureType.VOLCANIC_ALTAR
                || t == StructureType.LAVA_FORTRESS) {
            put(d,cx,cz,x,y,z,Material.MAGMA_BLOCK,min,max);
        }

        if (t == StructureType.ICE_SHRINE
                || t == StructureType.SKY_TEMPLE
                || t == StructureType.CLOUD_CASTLE) {
            put(d,cx,cz,x,y+7,z,Material.SEA_LANTERN,min,max);
        }

        if (t == StructureType.MUSHROOM_HOUSE) {
            put(d,cx,cz,x+1,y+1,z,Material.FLOWER_POT,min,max);
        }
    }

    private void house(
            ChunkData d,
            int cx,
            int cz,
            int x,
            int y,
            int z,
            Material wall,
            Material roof,
            int min,
            int max
    ) {
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                if (Math.abs(dx) == 2 || Math.abs(dz) == 2) {
                    for (int h = 1; h <= 3; h++) {
                        put(d,cx,cz,x+dx,y+h,z+dz,wall,min,max);
                    }
                }

                put(
                        d,
                        cx,
                        cz,
                        x+dx,
                        y+4-Math.max(Math.abs(dx),Math.abs(dz))/2,
                        z+dz,
                        roof,
                        min,
                        max
                );
            }
        }

        put(d,cx,cz,x,y+1,z-2,Material.AIR,min,max);
        put(d,cx,cz,x,y+2,z-2,Material.AIR,min,max);
    }

    private void tent(
            ChunkData d,
            int cx,
            int cz,
            int x,
            int y,
            int z,
            Material cloth,
            int min,
            int max
    ) {
        put(d,cx,cz,x,y+1,z,Material.SPRUCE_LOG,min,max);

        for (int dx = -2; dx <= 2; dx++) {
            for (int h = 0; h < 3; h++) {
                put(d,cx,cz,x+dx,y+3-h,z-1+h,cloth,min,max);
                put(d,cx,cz,x+dx,y+3-h,z+1-h,cloth,min,max);
            }
        }
    }

    private void put(
            ChunkData d,
            int cx,
            int cz,
            int wx,
            int y,
            int wz,
            Material material,
            int min,
            int max
    ) {
        int lx = wx - cx * 16;
        int lz = wz - cz * 16;

        if (lx < 0 || lx > 15 || lz < 0 || lz > 15
                || y < min || y >= max) {
            return;
        }

        d.setBlock(lx, y, lz, material);
    }

    private Habitat habitat(String profile, int height) {
        String p = profile == null ? "" : profile.toLowerCase();

        if (p.contains("ocean")) return Habitat.OCEAN;
        if (p.contains("coast") || p.contains("beach")) return Habitat.COAST;
        if (p.contains("desert") || p.contains("badlands")) return Habitat.DESERT;
        if (p.contains("savanna")) return Habitat.SAVANNA;
        if (p.contains("jungle") || p.contains("tropical")) return Habitat.JUNGLE;
        if (p.contains("swamp") || p.contains("mangrove")) return Habitat.SWAMP;
        if (p.contains("snow") || p.contains("frozen")
                || p.contains("ice") || p.contains("taiga")) return Habitat.COLD;
        if (p.contains("mushroom")) return Habitat.MUSHROOM;
        if (p.contains("volcanic")) return Habitat.VOLCANIC;
        if (p.contains("crystal")) return Habitat.CRYSTAL;

        if (p.contains("forest") || p.contains("grove")
                || p.contains("pine") || p.contains("birch")
                || p.contains("cherry")) {
            return Habitat.FOREST;
        }

        if (p.contains("mountain") || p.contains("peak")
                || p.contains("alpine") || p.contains("highland")
                || height >= 112) {
            return Habitat.MOUNTAIN;
        }

        return Habitat.LAND;
    }

    private boolean matches(Habitat need, Habitat actual) {
        if (need == actual) return true;

        return switch (need) {
            case LAND ->
                    actual != Habitat.OCEAN
                            && actual != Habitat.COAST
                            && actual != Habitat.SKY;

            case FOREST ->
                    actual == Habitat.FOREST
                            || actual == Habitat.MUSHROOM;

            case SAVANNA ->
                    actual == Habitat.SAVANNA
                            || actual == Habitat.LAND;

            case VOLCANIC, CRYSTAL, SKY ->
                    actual == Habitat.MOUNTAIN;

            default -> false;
        };
    }

    private boolean valid(
            StructureType type,
            int x,
            int z,
            int ground,
            int min,
            int max
    ) {
        if (ground < min + 4 || ground + 20 >= max) return false;

        if (type.habitat == Habitat.OCEAN) {
            return ground < seaLevel - 3;
        }

        if (type.habitat == Habitat.COAST) {
            return ground <= seaLevel + 5 && ground >= seaLevel - 2;
        }

        if (type.habitat == Habitat.SKY) {
            return ground > seaLevel + 8;
        }

        if (ground <= seaLevel + 1) return false;

        int low = Integer.MAX_VALUE;
        int high = Integer.MIN_VALUE;

        for (int dx = -type.radius; dx <= type.radius;
             dx += Math.max(1, type.radius)) {
            for (int dz = -type.radius; dz <= type.radius;
                 dz += Math.max(1, type.radius)) {
                int h = terrain.getHeight(x + dx, z + dz);
                low = Math.min(low, h);
                high = Math.max(high, h);
            }
        }

        return high - low <= (type.habitat == Habitat.MOUNTAIN ? 12 : 6);
    }

    private StructureType weighted(List<StructureType> list, Random random) {
        int total = 0;

        for (StructureType type : list) {
            total += type.weight;
        }

        int pick = random.nextInt(Math.max(1, total));

        for (StructureType type : list) {
            pick -= type.weight;

            if (pick < 0) {
                return type;
            }
        }

        return list.get(0);
    }

    private Material stone(Habitat habitat) {
        return switch (habitat) {
            case DESERT, SAVANNA -> Material.CUT_SANDSTONE;
            case COLD -> Material.PACKED_ICE;
            case SWAMP -> Material.MOSSY_STONE_BRICKS;
            case OCEAN, COAST -> Material.PRISMARINE_BRICKS;
            case VOLCANIC -> Material.POLISHED_BLACKSTONE_BRICKS;
            case CRYSTAL -> Material.AMETHYST_BLOCK;
            case MUSHROOM -> Material.MUSHROOM_STEM;
            default -> Material.STONE_BRICKS;
        };
    }

    private Material accent(Habitat habitat) {
        return switch (habitat) {
            case DESERT, SAVANNA -> Material.SMOOTH_SANDSTONE;
            case COLD -> Material.BLUE_ICE;
            case SWAMP -> Material.MOSS_BLOCK;
            case OCEAN, COAST -> Material.SEA_LANTERN;
            case VOLCANIC -> Material.MAGMA_BLOCK;
            case CRYSTAL -> Material.AMETHYST_CLUSTER;
            case MUSHROOM -> Material.RED_MUSHROOM_BLOCK;
            default -> Material.CHISELED_STONE_BRICKS;
        };
    }

    private Material wood(Habitat habitat) {
        return switch (habitat) {
            case COLD -> Material.SPRUCE_PLANKS;
            case SWAMP -> Material.MANGROVE_PLANKS;
            case JUNGLE -> Material.JUNGLE_PLANKS;
            case SAVANNA, DESERT -> Material.ACACIA_PLANKS;
            case MUSHROOM -> Material.DARK_OAK_PLANKS;
            default -> Material.OAK_PLANKS;
        };
    }

    private Material floor(Habitat habitat) {
        return switch (habitat) {
            case DESERT -> Material.SANDSTONE;
            case SAVANNA -> Material.COARSE_DIRT;
            case COLD -> Material.PACKED_ICE;
            case SWAMP -> Material.MUD;
            case OCEAN, COAST -> Material.PRISMARINE;
            case VOLCANIC -> Material.BLACKSTONE;
            case CRYSTAL -> Material.CALCITE;
            case MUSHROOM -> Material.MYCELIUM;
            default -> Material.COBBLESTONE;
        };
    }

    private Random random(int x, int z, long salt) {
        return new Random(hash(x, z) ^ seed ^ salt);
    }

    private long hash(int x, int z) {
        long value = seed;

        value ^= (long) x * 341873128712L;
        value ^= (long) z * 132897987541L;

        value = (value ^ (value >>> 30))
                * 0xbf58476d1ce4e5b9L;

        value = (value ^ (value >>> 27))
                * 0x94d049bb133111ebL;

        return value ^ (value >>> 31);
    }
}
