
package id.vortexworld.structure;

import id.vortexworld.biome.BiomeManager;
import id.vortexworld.terrain.TerrainEngine;
import org.bukkit.Material;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.generator.ChunkGenerator.ChunkData;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public final class StructureGenerator {

    private enum Habitat { LAND, FOREST, MOUNTAIN, DESERT, SAVANNA, JUNGLE, SWAMP, COLD, VOLCANIC, CRYSTAL, MUSHROOM, COAST, OCEAN, SKY }
    private enum Shape { RUINS, CAMP, TOWER, TEMPLE, CASTLE, VILLAGE, SHRINE, MINE, BRIDGE, DOCK, SHIP, UNDERWATER, FLOATING, HUT }

    private enum StructureType {
        ANCIENT_RUINS("ancient_ruins", Habitat.LAND, Shape.RUINS, 5, 1),
        ABANDONED_CASTLE("abandoned_castle", Habitat.LAND, Shape.CASTLE, 9, 1),
        WATCHTOWER("watchtower", Habitat.LAND, Shape.TOWER, 3, 2),
        FORGOTTEN_VILLAGE("forgotten_village", Habitat.LAND, Shape.VILLAGE, 8, 1),
        ANCIENT_TEMPLE("ancient_temple", Habitat.LAND, Shape.TEMPLE, 8, 1),
        FOREST_SHRINE("forest_shrine", Habitat.FOREST, Shape.SHRINE, 4, 2),
        HUNTERS_CAMP("hunters_camp", Habitat.FOREST, Shape.CAMP, 3, 3),
        WITCH_HUT("witch_hut", Habitat.SWAMP, Shape.HUT, 3, 2),
        DRUID_CIRCLE("druid_circle", Habitat.FOREST, Shape.SHRINE, 5, 2),
        TREE_SANCTUARY("tree_sanctuary", Habitat.FOREST, Shape.TEMPLE, 6, 1),
        MOUNTAIN_FORTRESS("mountain_fortress", Habitat.MOUNTAIN, Shape.CASTLE, 10, 1),
        SUMMIT_TEMPLE("summit_temple", Habitat.MOUNTAIN, Shape.TEMPLE, 7, 1),
        CLIFF_WATCHTOWER("cliff_watchtower", Habitat.MOUNTAIN, Shape.TOWER, 3, 2),
        MOUNTAIN_MINE("mountain_mine", Habitat.MOUNTAIN, Shape.MINE, 5, 2),
        STONE_BRIDGE("stone_bridge", Habitat.MOUNTAIN, Shape.BRIDGE, 7, 1),
        SKY_BRIDGE("sky_bridge", Habitat.SKY, Shape.BRIDGE, 7, 1),
        DESERT_PYRAMID("desert_pyramid", Habitat.DESERT, Shape.TEMPLE, 8, 1),
        OASIS_SHRINE("oasis_shrine", Habitat.DESERT, Shape.SHRINE, 4, 2),
        CANYON_OUTPOST("canyon_outpost", Habitat.DESERT, Shape.TOWER, 4, 2),
        BURIED_TEMPLE("buried_temple", Habitat.DESERT, Shape.TEMPLE, 7, 1),
        SAVANNA_VILLAGE("savanna_village", Habitat.SAVANNA, Shape.VILLAGE, 7, 1),
        JUNGLE_TEMPLE("jungle_temple", Habitat.JUNGLE, Shape.TEMPLE, 7, 1),
        BAMBOO_MONASTERY("bamboo_monastery", Habitat.JUNGLE, Shape.CASTLE, 7, 1),
        SWAMP_RUINS("swamp_ruins", Habitat.SWAMP, Shape.RUINS, 5, 2),
        MANGROVE_DOCK("mangrove_dock", Habitat.SWAMP, Shape.DOCK, 5, 2),
        FROZEN_CITADEL("frozen_citadel", Habitat.COLD, Shape.CASTLE, 9, 1),
        ICE_SHRINE("ice_shrine", Habitat.COLD, Shape.SHRINE, 4, 2),
        TUNDRA_CAMP("tundra_camp", Habitat.COLD, Shape.CAMP, 3, 3),
        VOLCANIC_ALTAR("volcanic_altar", Habitat.VOLCANIC, Shape.SHRINE, 5, 1),
        LAVA_FORTRESS("lava_fortress", Habitat.VOLCANIC, Shape.CASTLE, 8, 1),
        CRYSTAL_SHRINE("crystal_shrine", Habitat.CRYSTAL, Shape.SHRINE, 5, 1),
        MUSHROOM_HOUSE("mushroom_house", Habitat.MUSHROOM, Shape.HUT, 4, 2),
        COASTAL_LIGHTHOUSE("coastal_lighthouse", Habitat.COAST, Shape.TOWER, 4, 2),
        FISHING_HAMLET("fishing_hamlet", Habitat.COAST, Shape.VILLAGE, 6, 1),
        SHIPWRECK("shipwreck", Habitat.OCEAN, Shape.SHIP, 7, 2),
        SUNKEN_TEMPLE("sunken_temple", Habitat.OCEAN, Shape.UNDERWATER, 8, 1),
        UNDERWATER_RUINS("underwater_ruins", Habitat.OCEAN, Shape.UNDERWATER, 6, 2),
        ATLANTIS_SANCTUM("atlantis_sanctum", Habitat.OCEAN, Shape.UNDERWATER, 9, 1),
        SKY_TEMPLE("sky_temple", Habitat.SKY, Shape.FLOATING, 7, 1),
        CLOUD_CASTLE("cloud_castle", Habitat.SKY, Shape.FLOATING, 9, 1),
        FLOATING_OUTPOST("floating_outpost", Habitat.SKY, Shape.FLOATING, 5, 2);

        final String id;
        final Habitat habitat;
        final Shape shape;
        final int radius;
        final int weight;

        StructureType(String id, Habitat habitat, Shape shape, int radius, int weight) {
            this.id = id;
            this.habitat = habitat;
            this.shape = shape;
            this.radius = radius;
            this.weight = weight;
        }
    }

    private final long seed;
    private final TerrainEngine terrain;
    private final BiomeManager biomes;
    private final boolean structuresEnabled;
    private final boolean dungeonsEnabled;
    private final int structureSpacing;
    private final int dungeonSpacing;
    private final int seaLevel;
    private final double spawnChance;

    public StructureGenerator(long seed, TerrainEngine terrain, FileConfiguration config) {
        this(seed, terrain,
                new BiomeManager(seed, terrain, config.getInt("world.sea-level", 62)),
                config);
    }

    public StructureGenerator(long seed, TerrainEngine terrain, BiomeManager biomes, FileConfiguration config) {
        this.seed = seed;
        this.terrain = terrain;
        this.biomes = biomes;
        structuresEnabled = config.getBoolean("structures.enabled", true);
        dungeonsEnabled = config.getBoolean("dungeons.enabled", true);
        structureSpacing = Math.max(40, config.getInt(
                "structures.spacing",
                spacing(config.getString("structures.frequency", "frequent"), 64)));
        dungeonSpacing = Math.max(32, config.getInt(
                "dungeons.spacing",
                spacing(config.getString("dungeons.frequency", "frequent"), 64)));
        seaLevel = config.getInt("world.sea-level", 62);
        spawnChance = Math.max(0.05, Math.min(1.0,
                config.getDouble("structures.spawn-chance", 0.72)));
    }

    public void generate(int chunkX, int chunkZ, int minY, int maxY, ChunkData data) {
        if (structuresEnabled) generateStructures(chunkX, chunkZ, minY, maxY, data);
        if (dungeonsEnabled) generateDungeons(chunkX, chunkZ, minY, maxY, data);
    }

    private void generateStructures(int chunkX, int chunkZ, int minY, int maxY, ChunkData data) {
        int minX = chunkX * 16;
        int minZ = chunkZ * 16;
        int reach = 18;

        int firstX = Math.floorDiv(minX - reach, structureSpacing);
        int lastX = Math.floorDiv(minX + 15 + reach, structureSpacing);
        int firstZ = Math.floorDiv(minZ - reach, structureSpacing);
        int lastZ = Math.floorDiv(minZ + 15 + reach, structureSpacing);

        for (int cellX = firstX; cellX <= lastX; cellX++) {
            for (int cellZ = firstZ; cellZ <= lastZ; cellZ++) {
                Random random = createRandom(cellX, cellZ, 1000L);
                if (random.nextDouble() > spawnChance) continue;

                int ax = cellX * structureSpacing + 8
                        + random.nextInt(Math.max(1, structureSpacing - 16));
                int az = cellZ * structureSpacing + 8
                        + random.nextInt(Math.max(1, structureSpacing - 16));

                int ground = terrain.getHeight(ax, az);
                Habitat habitat = habitatFor(biomes.getProfileName(ax, az), ground);

                List<StructureType> choices = new ArrayList<>();
                for (StructureType type : StructureType.values()) {
                    if (matches(type.habitat, habitat)) choices.add(type);
                }

                if (choices.isEmpty()) continue;

                StructureType selected = weightedPick(choices, random);
                if (!validLocation(selected, ax, az, ground, minY, maxY)) continue;

                build(selected, ax, az, ground, chunkX, chunkZ,
                        minY, maxY, data, random);
            }
        }
    }

    private void build(
            StructureType type,
            int ax,
            int az,
            int ground,
            int cx,
            int cz,
            int min,
            int max,
            ChunkData data,
            Random random
    ) {
        int r = type.radius;
        Material stone = stoneFor(type.habitat);
        Material accent = accentFor(type.habitat);

        int y = type.habitat == Habitat.OCEAN
                ? Math.max(min + 2, Math.min(seaLevel - 10, ground + 2))
                : ground;

        if (type.shape == Shape.FLOATING) {
            y = Math.min(max - 18, ground + 28 + random.nextInt(12));
        }

        switch (type.shape) {
            case RUINS -> {
                for (int x = -r; x <= r; x++) {
                    for (int z = -r; z <= r; z++) {
                        if (Math.abs(x) != r && Math.abs(z) != r) continue;
                        if (random.nextDouble() < 0.28) continue;

                        int height = 1 + random.nextInt(4);
                        for (int h = 1; h <= height; h++) {
                            put(data, cx, cz, ax + x, y + h, az + z,
                                    h == height ? accent : stone, min, max);
                        }
                    }
                }
                put(data, cx, cz, ax, y + 1, az,
                        Material.MOSSY_COBBLESTONE, min, max);
            }

            case CAMP -> {
                for (int x = -r; x <= r; x++) {
                    for (int z = -r; z <= r; z++) {
                        if ((Math.abs(x) == r || Math.abs(z) == r) && ((x + z) & 1) == 0) {
                            put(data, cx, cz, ax + x, y + 1, az + z,
                                    Material.OAK_LOG, min, max);
                        }
                    }
                }
                put(data, cx, cz, ax, y + 1, az, Material.CAMPFIRE, min, max);
                put(data, cx, cz, ax + 2, y + 1, az, Material.BARREL, min, max);
                put(data, cx, cz, ax - 2, y + 1, az, Material.WHITE_WOOL, min, max);
            }

            case TOWER -> {
                for (int x = -r; x <= r; x++) {
                    for (int z = -r; z <= r; z++) {
                        if (Math.abs(x) == r && Math.abs(z) == r) {
                            for (int h = 1; h <= 10; h++) {
                                put(data, cx, cz, ax + x, y + h, az + z,
                                        h == 10 ? accent : stone, min, max);
                            }
                        }
                    }
                }
                for (int x = -r; x <= r; x++) {
                    for (int z = -r; z <= r; z++) {
                        if (Math.abs(x) == r || Math.abs(z) == r) {
                            put(data, cx, cz, ax + x, y + 10, az + z, accent, min, max);
                        }
                    }
                }
                put(data, cx, cz, ax, y + 11, az, Material.LANTERN, min, max);
            }

            case TEMPLE -> {
                for (int x = -r; x <= r; x++) {
                    for (int z = -r; z <= r; z++) {
                        if (Math.abs(x) == r || Math.abs(z) == r) {
                            put(data, cx, cz, ax + x, y + 1, az + z, stone, min, max);
                        }
                        if (Math.abs(x) == r - 1 && Math.abs(z) == r - 1) {
                            for (int h = 1; h <= 6; h++) {
                                put(data, cx, cz, ax + x, y + h, az + z, accent, min, max);
                            }
                        }
                    }
                }
                for (int x = -r + 1; x < r; x++) {
                    for (int z = -r + 1; z < r; z++) {
                        put(data, cx, cz, ax + x, y + 7, az + z, stone, min, max);
                    }
                }
                put(data, cx, cz, ax, y + 2, az, Material.GOLD_BLOCK, min, max);
            }

            case CASTLE -> {
                for (int x = -r; x <= r; x++) {
                    for (int z = -r; z <= r; z++) {
                        if (Math.abs(x) == r || Math.abs(z) == r) {
                            for (int h = 1; h <= 5; h++) {
                                put(data, cx, cz, ax + x, y + h, az + z, stone, min, max);
                            }
                        }
                    }
                }
                int[][] corners = {{-r, -r}, {-r, r}, {r, -r}, {r, r}};
                for (int[] corner : corners) {
                    for (int h = 1; h <= 9; h++) {
                        put(data, cx, cz, ax + corner[0], y + h, az + corner[1],
                                h >= 8 ? accent : stone, min, max);
                    }
                }
            }

            case VILLAGE -> {
                house(ax - r / 2, az - r / 2, y, stone, Material.OAK_PLANKS,
                        cx, cz, min, max, data);
                house(ax + r / 2, az - r / 2, y, stone, Material.SPRUCE_PLANKS,
                        cx, cz, min, max, data);
                house(ax - r / 2, az + r / 2, y, stone, Material.BIRCH_PLANKS,
                        cx, cz, min, max, data);
                put(data, cx, cz, ax, y + 1, az, Material.BELL, min, max);
            }

            case SHRINE -> {
                for (int x = -r; x <= r; x++) {
                    for (int z = -r; z <= r; z++) {
                        if (Math.abs(x) == r || Math.abs(z) == r) {
                            put(data, cx, cz, ax + x, y + 1, az + z, stone, min, max);
                        }
                    }
                }
                for (int h = 1; h <= 5; h++) {
                    put(data, cx, cz, ax, y + h, az, accent, min, max);
                }
                put(data, cx, cz, ax, y + 6, az, Material.GLOWSTONE, min, max);
            }

            case MINE -> {
                for (int step = 0; step <= r + 3; step++) {
                    int z = az - step;
                    put(data, cx, cz, ax - 2, y + 1, z, Material.OAK_LOG, min, max);
                    put(data, cx, cz, ax + 2, y + 1, z, Material.OAK_LOG, min, max);
                    put(data, cx, cz, ax - 2, y + 3, z, Material.OAK_LOG, min, max);
                    put(data, cx, cz, ax + 2, y + 3, z, Material.OAK_LOG, min, max);
                    for (int x = -1; x <= 1; x++) {
                        for (int h = 1; h <= 2; h++) {
                            put(data, cx, cz, ax + x, y + h, z, Material.AIR, min, max);
                        }
                    }
                }
                put(data, cx, cz, ax, y + 1, az - r, Material.RAIL, min, max);
            }

            case BRIDGE -> {
                for (int x = -r - 3; x <= r + 3; x++) {
                    put(data, cx, cz, ax + x, y, az, stone, min, max);
                    put(data, cx, cz, ax + x, y, az + 1, stone, min, max);
                    if (Math.abs(x) == r + 3) {
                        for (int h = 1; h <= 4; h++) {
                            put(data, cx, cz, ax + x, y + h, az - 1, accent, min, max);
                            put(data, cx, cz, ax + x, y + h, az + 2, accent, min, max);
                        }
                    }
                }
            }

            case DOCK -> {
                for (int z = 0; z <= r + 5; z++) {
                    for (int x = -2; x <= 2; x++) {
                        put(data, cx, cz, ax + x, y, az + z,
                                Material.SPRUCE_PLANKS, min, max);
                        if (x == -2 || x == 2) {
                            put(data, cx, cz, ax + x, y - 1, az + z,
                                    Material.SPRUCE_LOG, min, max);
                        }
                    }
                }
            }

            case SHIP -> {
                for (int z = -r; z <= r; z++) {
                    int half = Math.max(1, r - Math.abs(z) / 2);
                    for (int x = -half; x <= half; x++) {
                        if (Math.abs(x) == half || Math.abs(z) == r) {
                            put(data, cx, cz, ax + x, y, az + z,
                                    Material.SPRUCE_PLANKS, min, max);
                        }
                    }
                }
                for (int h = 1; h <= 8; h++) {
                    put(data, cx, cz, ax, y + h, az, Material.OAK_LOG, min, max);
                }
                for (int x = -3; x <= 3; x++) {
                    put(data, cx, cz, ax + x, y + 6, az, Material.WHITE_WOOL, min, max);
                }
            }

            case UNDERWATER -> {
                for (int x = -r; x <= r; x++) {
                    for (int z = -r; z <= r; z++) {
                        if (Math.abs(x) == r || Math.abs(z) == r) {
                            for (int h = 0; h <= 4; h++) {
                                put(data, cx, cz, ax + x, y + h, az + z, stone, min, max);
                            }
                        }
                    }
                }
                for (int x = -r + 1; x < r; x++) {
                    for (int z = -r + 1; z < r; z++) {
                        put(data, cx, cz, ax + x, y + 5, az + z, stone, min, max);
                    }
                }
                put(data, cx, cz, ax, y + 1, az, Material.SEA_LANTERN, min, max);
            }

            case FLOATING -> {
                for (int x = -r - 2; x <= r + 2; x++) {
                    for (int z = -r - 2; z <= r + 2; z++) {
                        double distance = Math.sqrt(x * x + z * z);
                        if (distance > r + 1) continue;
                        int depth = Math.max(1, (int) Math.ceil((r + 1 - distance) / 2.0));
                        for (int h = 0; h < depth; h++) {
                            put(data, cx, cz, ax + x, y - h, az + z, stone, min, max);
                        }
                        if (distance <= r - 1) {
                            put(data, cx, cz, ax + x, y + 1, az + z, accent, min, max);
                        }
                    }
                }
                for (int x = -2; x <= 2; x++) {
                    for (int z = -2; z <= 2; z++) {
                        if (Math.abs(x) == 2 || Math.abs(z) == 2) {
                            for (int h = 2; h <= 5; h++) {
                                put(data, cx, cz, ax + x, y + h, az + z, stone, min, max);
                            }
                        }
                    }
                }
                put(data, cx, cz, ax, y + 6, az, Material.GLOWSTONE, min, max);
            }

            case HUT -> {
                for (int x = -r; x <= r; x++) {
                    for (int z = -r; z <= r; z++) {
                        if (Math.abs(x) == r || Math.abs(z) == r) {
                            for (int h = 1; h <= 3; h++) {
                                put(data, cx, cz, ax + x, y + h, az + z,
                                        h == 3 ? accent : stone, min, max);
                            }
                        }
                        if (Math.abs(x) + Math.abs(z) <= r) {
                            put(data, cx, cz, ax + x,
                                    y + 4 - Math.min(2, (Math.abs(x) + Math.abs(z)) / 2),
                                    az + z, Material.MANGROVE_PLANKS, min, max);
                        }
                    }
                }
                put(data, cx, cz, ax + 1, y + 1, az, Material.CAULDRON, min, max);
            }
        }
    }

    private void house(int ax, int az, int y, Material wall, Material roof,
                       int cx, int cz, int min, int max, ChunkData data) {
        for (int x = -2; x <= 2; x++) {
            for (int z = -2; z <= 2; z++) {
                if (Math.abs(x) == 2 || Math.abs(z) == 2) {
                    for (int h = 1; h <= 3; h++) {
                        put(data, cx, cz, ax + x, y + h, az + z, wall, min, max);
                    }
                }
                if (Math.max(Math.abs(x), Math.abs(z)) <= 2) {
                    put(data, cx, cz, ax + x,
                            y + 4 - Math.max(Math.abs(x), Math.abs(z)) / 2,
                            az + z, roof, min, max);
                }
            }
        }
        put(data, cx, cz, ax, y + 1, az - 2, Material.AIR, min, max);
    }

    private Habitat habitatFor(String profile, int height) {
        String p = profile == null ? "" : profile.toLowerCase();

        if (p.contains("ocean")) return Habitat.OCEAN;
        if (p.contains("coast") || p.contains("beach")) return Habitat.COAST;
        if (p.contains("desert") || p.contains("badlands")) return Habitat.DESERT;
        if (p.contains("savanna")) return Habitat.SAVANNA;
        if (p.contains("jungle") || p.contains("tropical")) return Habitat.JUNGLE;
        if (p.contains("swamp") || p.contains("mangrove")) return Habitat.SWAMP;
        if (p.contains("snow") || p.contains("frozen") || p.contains("ice") || p.contains("taiga")) return Habitat.COLD;
        if (p.contains("mushroom")) return Habitat.MUSHROOM;
        if (p.contains("forest") || p.contains("grove") || p.contains("pine")
                || p.contains("birch") || p.contains("cherry")) return Habitat.FOREST;
        if (p.contains("mountain") || p.contains("peak") || p.contains("alpine")
                || p.contains("highland") || height >= 112) return Habitat.MOUNTAIN;

        return Habitat.LAND;
    }

    private boolean matches(Habitat required, Habitat actual) {
        if (required == actual) return true;

        return switch (required) {
            case LAND -> actual != Habitat.OCEAN && actual != Habitat.COAST && actual != Habitat.SKY;
            case FOREST -> actual == Habitat.FOREST || actual == Habitat.MUSHROOM;
            case SAVANNA -> actual == Habitat.SAVANNA || actual == Habitat.LAND;
            case VOLCANIC, CRYSTAL, SKY -> actual == Habitat.MOUNTAIN;
            default -> false;
        };
    }

    private boolean validLocation(StructureType type, int x, int z,
                                  int ground, int min, int max) {
        if (ground < min + 4 || ground + 18 >= max) return false;
        if (type.habitat == Habitat.OCEAN) return ground < seaLevel - 3;
        if (type.habitat == Habitat.COAST) return ground <= seaLevel + 5 && ground >= seaLevel - 2;
        if (type.habitat == Habitat.SKY) return ground > seaLevel + 8;
        if (ground <= seaLevel + 1) return false;

        int low = Integer.MAX_VALUE;
        int high = Integer.MIN_VALUE;

        for (int dx = -type.radius; dx <= type.radius; dx += Math.max(1, type.radius)) {
            for (int dz = -type.radius; dz <= type.radius; dz += Math.max(1, type.radius)) {
                int height = terrain.getHeight(x + dx, z + dz);
                low = Math.min(low, height);
                high = Math.max(high, height);
            }
        }

        return high - low <= (type.habitat == Habitat.MOUNTAIN ? 12 : 6);
    }

    private StructureType weightedPick(List<StructureType> types, Random random) {
        int total = 0;
        for (StructureType type : types) total += type.weight;

        int pick = random.nextInt(Math.max(1, total));
        for (StructureType type : types) {
            pick -= type.weight;
            if (pick < 0) return type;
        }
        return types.get(0);
    }

    private Material stoneFor(Habitat habitat) {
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

    private Material accentFor(Habitat habitat) {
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

    private void generateDungeons(int chunkX, int chunkZ, int minY, int maxY, ChunkData data) {
        int minX = chunkX * 16;
        int minZ = chunkZ * 16;

        int firstX = Math.floorDiv(minX - 14, dungeonSpacing);
        int lastX = Math.floorDiv(minX + 29, dungeonSpacing);
        int firstZ = Math.floorDiv(minZ - 14, dungeonSpacing);
        int lastZ = Math.floorDiv(minZ + 29, dungeonSpacing);

        for (int cx = firstX; cx <= lastX; cx++) {
            for (int cz = firstZ; cz <= lastZ; cz++) {
                Random random = createRandom(cx, cz, 2000L);

                int ax = cx * dungeonSpacing + 14
                        + random.nextInt(Math.max(1, dungeonSpacing - 28));
                int az = cz * dungeonSpacing + 14
                        + random.nextInt(Math.max(1, dungeonSpacing - 28));

                int surface = terrain.getHeight(ax, az);
                int roomY = surface - 20 - random.nextInt(12);

                if (roomY < minY + 5 || roomY + 8 >= maxY) continue;

                for (int x = -5; x <= 5; x++) {
                    for (int z = -5; z <= 5; z++) {
                        boolean edge = Math.abs(x) == 5 || Math.abs(z) == 5;

                        for (int h = 0; h <= 5; h++) {
                            Material block = h == 0 || h == 5 || edge
                                    ? Material.DEEPSLATE_BRICKS : Material.AIR;
                            put(data, chunkX, chunkZ, ax + x, roomY + h,
                                    az + z, block, minY, maxY);
                        }
                    }
                }

                put(data, chunkX, chunkZ, ax, roomY + 1, az, Material.SPAWNER, minY, maxY);
                put(data, chunkX, chunkZ, ax + 2, roomY + 1, az, Material.CHEST, minY, maxY);
            }
        }
    }

    private void put(ChunkData data, int chunkX, int chunkZ, int worldX, int y,
                     int worldZ, Material material, int minY, int maxY) {
        int x = worldX - chunkX * 16;
        int z = worldZ - chunkZ * 16;

        if (x < 0 || x >= 16 || z < 0 || z >= 16 || y < minY || y >= maxY) return;
        data.setBlock(x, y, z, material);
    }

    private Random createRandom(int x, int z, long salt) {
        return new Random(hash(x, z) ^ seed ^ salt);
    }

    private long hash(int x, int z) {
        long value = seed;
        value ^= (long) x * 341873128712L;
        value ^= (long) z * 132897987541L;
        value = (value ^ (value >>> 30)) * 0xbf58476d1ce4e5b9L;
        value = (value ^ (value >>> 27)) * 0x94d049bb133111ebL;
        return value ^ (value >>> 31);
    }

    private int spacing(String frequency, int fallback) {
        if (frequency == null) return fallback;

        return switch (frequency.toLowerCase()) {
            case "frequent" -> 64;
            case "moderate" -> 96;
            case "rare" -> 160;
            default -> fallback;
        };
    }
}
