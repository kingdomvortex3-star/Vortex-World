
package id.vortexworld.structure;

import id.vortexworld.VortexWorld;
import id.vortexworld.biome.BiomeManager;
import id.vortexworld.generator.VortexChunkGenerator;
import id.vortexworld.terrain.TerrainEngine;

import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Villager;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.world.ChunkPopulateEvent;

import java.util.Random;

public final class VillagePopulationListener implements Listener {

    private final VortexWorld plugin;

    public VillagePopulationListener(VortexWorld plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onChunkPopulate(ChunkPopulateEvent event) {

        World world = event.getWorld();

        if (!(world.getGenerator() instanceof VortexChunkGenerator)) {
            return;
        }

        if (!plugin.getConfig().getBoolean("villages.enabled", true)) {
            return;
        }

        int spacing = Math.max(
                160,
                plugin.getConfig().getInt("villages.spacing", 512)
        );

        double chance = Math.max(
                0.0,
                Math.min(
                        1.0,
                        plugin.getConfig().getDouble(
                                "villages.spawn-chance",
                                0.18
                        )
                )
        );

        long seed = world.getSeed();

        int chunkX = event.getChunk().getX();
        int chunkZ = event.getChunk().getZ();

        TerrainEngine terrain = createTerrain(seed);
        BiomeManager biomes = new BiomeManager(
                seed,
                terrain,
                plugin.getConfig().getInt("world.sea-level", 62)
        );

        int minCellX = Math.floorDiv(chunkX * 16 - 48, spacing);
        int maxCellX = Math.floorDiv(chunkX * 16 + 63, spacing);
        int minCellZ = Math.floorDiv(chunkZ * 16 - 48, spacing);
        int maxCellZ = Math.floorDiv(chunkZ * 16 + 63, spacing);

        for (int cellX = minCellX; cellX <= maxCellX; cellX++) {
            for (int cellZ = minCellZ; cellZ <= maxCellZ; cellZ++) {

                Random random = new Random(
                        seed
                                ^ ((long) cellX * 341873128712L)
                                ^ ((long) cellZ * 132897987541L)
                                ^ 0x6A09E667F3BCC909L
                );

                if (random.nextDouble() > chance) {
                    continue;
                }

                int centerX = cellX * spacing + spacing / 2
                        + random.nextInt(41) - 20;

                int centerZ = cellZ * spacing + spacing / 2
                        + random.nextInt(41) - 20;

                if (Math.floorDiv(centerX, 16) != chunkX
                        || Math.floorDiv(centerZ, 16) != chunkZ) {
                    continue;
                }

                String profile = biomes.getProfileName(centerX, centerZ);

                if (!supportsVillage(profile)) {
                    continue;
                }

                spawnVillageResidents(
                        world,
                        centerX,
                        centerZ,
                        terrain.getHeight(centerX, centerZ),
                        random
                );
            }
        }
    }

    private void spawnVillageResidents(
            World world,
            int centerX,
            int centerZ,
            int groundY,
            Random random
    ) {
        int count = 5 + random.nextInt(5);

        Villager.Profession[] professions = {
                Villager.Profession.FARMER,
                Villager.Profession.LIBRARIAN,
                Villager.Profession.CLERIC,
                Villager.Profession.ARMORER,
                Villager.Profession.TOOLSMITH,
                Villager.Profession.WEAPONSMITH,
                Villager.Profession.BUTCHER,
                Villager.Profession.FLETCHER,
                Villager.Profession.LEATHERWORKER,
                Villager.Profession.MASON,
                Villager.Profession.SHEPHERD,
                Villager.Profession.FISHERMAN
        };

        for (int i = 0; i < count; i++) {

            double angle = (Math.PI * 2.0 * i) / count;
            int radius = 3 + random.nextInt(4);

            int x = centerX + (int) Math.round(Math.cos(angle) * radius);
            int z = centerZ + (int) Math.round(Math.sin(angle) * radius);

            int y = world.getHighestBlockYAt(x, z) + 1;

            Location location = new Location(
                    world,
                    x + 0.5,
                    y,
                    z + 0.5
            );

            if (!isSafeLocation(location)) {
                continue;
            }

            Villager villager = world.spawn(location, Villager.class);

            villager.setAdult();
            villager.setProfession(
                    professions[random.nextInt(professions.length)]
            );
            villager.setAware(true);
            villager.setCanPickupItems(false);
            villager.setRemoveWhenFarAway(false);
            villager.setPersistent(true);
        }
    }

    private boolean isSafeLocation(Location location) {

        if (location.getWorld() == null) {
            return false;
        }

        return location.getBlock().isPassable()
                && location.clone().add(0, 1, 0).getBlock().isPassable()
                && location.clone().subtract(0, 1, 0)
                .getBlock().getType().isSolid();
    }

    private boolean supportsVillage(String profile) {

        if (profile == null) {
            return false;
        }

        String name = profile.toLowerCase();

        return !(name.contains("ocean")
                || name.contains("deep_dark")
                || name.contains("lush_cave")
                || name.contains("dripstone_cave")
                || name.contains("frozen_peaks")
                || name.contains("jagged_mountains")
                || name.contains("river"));
    }

    private TerrainEngine createTerrain(long seed) {

        var config = plugin.getConfig();

        return new TerrainEngine(
                seed,
                config.getDouble("terrain.continental-scale", 0.004),
                config.getDouble("terrain.detail-scale", 0.025),
                config.getDouble("terrain.mountain-scale", 0.009),
                config.getDouble("terrain.mountain-strength", 28.0),
                config.getDouble("terrain.detail-strength", 7.0),
                config.getDouble("world.base-height", 76),
                config.getDouble("world.min-terrain-height", 48),
                config.getDouble("world.max-terrain-height", 145),
                config.getInt("rivers.width", 5),
                config.getInt("rivers.depth", 4)
        );
    }
}
