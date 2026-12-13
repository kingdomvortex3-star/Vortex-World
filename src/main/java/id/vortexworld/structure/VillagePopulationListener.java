
package id.vortexworld.structure;

import id.vortexworld.VortexWorld;
import id.vortexworld.generator.VortexChunkGenerator;
import id.vortexworld.terrain.TerrainEngine;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.IronGolem;
import org.bukkit.entity.Villager;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.world.ChunkPopulateEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public final class VillagePopulationListener implements Listener {

    private static final String VILLAGE_TAG = "vortexworld_village";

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
                128,
                plugin.getConfig().getInt("villages.spacing", 512)
        );

        double chance = plugin.getConfig().getDouble(
                "villages.spawn-chance", 0.18
        );

        int chunkMinX = event.getChunk().getX() << 4;
        int chunkMinZ = event.getChunk().getZ() << 4;

        int firstCellX = Math.floorDiv(chunkMinX - spacing, spacing);
        int lastCellX = Math.floorDiv(chunkMinX + 15 + spacing, spacing);
        int firstCellZ = Math.floorDiv(chunkMinZ - spacing, spacing);
        int lastCellZ = Math.floorDiv(chunkMinZ + 15 + spacing, spacing);

        for (int cellX = firstCellX; cellX <= lastCellX; cellX++) {
            for (int cellZ = firstCellZ; cellZ <= lastCellZ; cellZ++) {
                long villageSeed = mix(world.getSeed()
                        ^ ((long) cellX * 341873128712L)
                        ^ ((long) cellZ * 132897987541L));

                Random random = new Random(villageSeed);

                if (random.nextDouble() > chance) {
                    continue;
                }

                int centerX = cellX * spacing + spacing / 2
                        + random.nextInt(Math.max(1, spacing / 3))
                        - spacing / 6;

                int centerZ = cellZ * spacing + spacing / 2
                        + random.nextInt(Math.max(1, spacing / 3))
                        - spacing / 6;

                if ((centerX >> 4) != event.getChunk().getX()
                        || (centerZ >> 4) != event.getChunk().getZ()) {
                    continue;
                }

                if (hasVillageEntities(world, centerX, centerZ)) {
                    continue;
                }

                spawnVillagePopulation(world, centerX, centerZ, villageSeed);
            }
        }
    }

    private void spawnVillagePopulation(
            World world,
            int centerX,
            int centerZ,
            long seed
    ) {
        Random random = new Random(seed ^ 0x6A09E667F3BCC909L);

        List<VillagerSpot> spots = new ArrayList<>();

        spots.add(new VillagerSpot(-13, -10,
                Villager.Profession.FARMER));
        spots.add(new VillagerSpot(13, -10,
                Villager.Profession.FISHERMAN));
        spots.add(new VillagerSpot(-13, 10,
                Villager.Profession.CARTOGRAPHER));
        spots.add(new VillagerSpot(13, 10,
                Villager.Profession.FLETCHER));
        spots.add(new VillagerSpot(19, 0,
                Villager.Profession.TOOLSMITH));
        spots.add(new VillagerSpot(-19, 0,
                Villager.Profession.LIBRARIAN));
        spots.add(new VillagerSpot(0, 20,
                Villager.Profession.FARMER));
        spots.add(new VillagerSpot(19, 17,
                Villager.Profession.ARMORER));

        for (VillagerSpot spot : spots) {
            int x = centerX + spot.offsetX;
            int z = centerZ + spot.offsetZ;

            Location location = findSafeLocation(world, x, z);

            if (location == null) {
                continue;
            }

            Villager villager = world.spawn(
                    location,
                    Villager.class,
                    entity -> {
                        entity.setProfession(spot.profession);
                        entity.setVillagerLevel(2);
                        entity.setVillagerExperience(20);
                        entity.setAdult();
                        entity.setPersistent(true);
                        entity.addScoreboardTag(VILLAGE_TAG);
                    }
            );

            villager.setCanPickupItems(false);
        }

        spawnVillageGuard(world, centerX - 3, centerZ + 3);
    }

    private void spawnVillageGuard(World world, int x, int z) {
        Location location = findSafeLocation(world, x, z);

        if (location == null) {
            return;
        }

        IronGolem golem = world.spawn(
                location,
                IronGolem.class,
                entity -> {
                    entity.setPlayerCreated(false);
                    entity.setPersistent(true);
                    entity.addScoreboardTag(VILLAGE_TAG);
                }
        );

        golem.setCanPickupItems(false);
    }

    private Location findSafeLocation(World world, int x, int z) {
        int y = world.getHighestBlockYAt(x, z) + 1;

        if (y < world.getMinHeight()
                || y + 1 >= world.getMaxHeight()) {
            return null;
        }

        Material ground = world.getBlockAt(x, y - 1, z).getType();
        Material feet = world.getBlockAt(x, y, z).getType();
        Material head = world.getBlockAt(x, y + 1, z).getType();

        if (!ground.isSolid()
                || !feet.isAir()
                || !head.isAir()) {
            return null;
        }

        return new Location(
                world,
                x + 0.5,
                y,
                z + 0.5
        );
    }

    private boolean hasVillageEntities(
            World world,
            int centerX,
            int centerZ
    ) {
        Location center = new Location(
                world,
                centerX + 0.5,
                world.getMinHeight(),
                centerZ + 0.5
        );

        for (Entity entity : world.getNearbyEntities(
                center,
                64,
                world.getMaxHeight() - world.getMinHeight(),
                64
        )) {
            if (entity.getScoreboardTags().contains(VILLAGE_TAG)) {
                return true;
            }
        }

        return false;
    }

    private static long mix(long value) {
        value ^= value >>> 30;
        value *= 0xbf58476d1ce4e5b9L;
        value ^= value >>> 27;
        value *= 0x94d049bb133111ebL;
        value ^= value >>> 31;
        return value;
    }

    private static final class VillagerSpot {

        private final int offsetX;
        private final int offsetZ;
        private final Villager.Profession profession;

        private VillagerSpot(
                int offsetX,
                int offsetZ,
                Villager.Profession profession
        ) {
            this.offsetX = offsetX;
            this.offsetZ = offsetZ;
            this.profession = profession;
        }
    }
}
