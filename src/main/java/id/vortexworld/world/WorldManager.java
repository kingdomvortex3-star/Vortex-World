
package id.vortexworld.world;

import id.vortexworld.VortexWorld;
import id.vortexworld.generator.VortexChunkGenerator;

import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.WorldCreator;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.SecureRandom;
import java.util.Comparator;
import java.util.List;

public final class WorldManager {

    private final VortexWorld plugin;
    private final SecureRandom secureRandom = new SecureRandom();

    public WorldManager(VortexWorld plugin) {
        this.plugin = plugin;
    }

    public World createWorld(String name, String type, Long requestedSeed) {

        if (!isValidName(name) || type == null) {
            return null;
        }

        World existing = Bukkit.getWorld(name);

        if (existing != null) {
            return existing;
        }

        String generatorType = type.toLowerCase();

        if (!generatorType.equals("normal")
                && !generatorType.equals("vortex")) {
            return null;
        }

        long seed = requestedSeed != null
                ? requestedSeed
                : plugin.getConfig().getLong("world.default-seed", 0L);

        if (seed == 0L) {
            seed = secureRandom.nextLong();

            if (seed == 0L) {
                seed = 1L;
            }
        }

        WorldCreator creator = new WorldCreator(name);

        creator.environment(World.Environment.NORMAL);
        creator.seed(seed);

        switch (generatorType) {

            case "normal" -> {
                // Menggunakan generator vanilla Minecraft.
            }

            case "vortex" -> creator.generator(
                    new VortexChunkGenerator(
                            seed,
                            plugin.getConfig()
                    )
            );
        }

        try {
            World world = creator.createWorld();

            if (world == null) {
                plugin.getLogger().warning(
                        "Gagal membuat dunia: " + name
                );
                return null;
            }

            plugin.getLogger().info(
                    "Dunia berhasil dibuat: " + name
                            + " | Generator: " + generatorType
                            + " | Seed: " + seed
            );

            return world;

        } catch (Exception exception) {

            plugin.getLogger().severe(
                    "Gagal membuat dunia " + name + ": "
                            + exception.getMessage()
            );

            exception.printStackTrace();
            return null;
        }
    }

    public boolean deleteWorld(String name) {

        if (!isValidName(name)) {
            return false;
        }

        // Dunia yang sedang dimuat tidak boleh dihapus.
        World world = Bukkit.getWorld(name);

        if (world != null) {
            return false;
        }

        Path container = Bukkit.getWorldContainer()
                .toPath()
                .toAbsolutePath()
                .normalize();

        Path folder = container.resolve(name)
                .toAbsolutePath()
                .normalize();

        // Mencegah penghapusan folder di luar direktori dunia.
        if (!container.equals(folder.getParent())) {
            return false;
        }

        if (!Files.isDirectory(folder)) {
            return false;
        }

        try (var paths = Files.walk(folder)) {

            List<Path> sorted = paths
                    .sorted(Comparator.reverseOrder())
                    .toList();

            for (Path path : sorted) {
                Files.deleteIfExists(path);
            }

            plugin.getLogger().info(
                    "Dunia berhasil dihapus: " + name
            );

            return true;

        } catch (IOException exception) {

            plugin.getLogger().severe(
                    "Gagal menghapus dunia " + name + ": "
                            + exception.getMessage()
            );

            return false;
        }
    }

    public List<World> getWorlds() {
        return Bukkit.getWorlds();
    }

    public World getWorld(String name) {

        if (name == null || name.isBlank()) {
            return null;
        }

        return Bukkit.getWorld(name);
    }

    public boolean isWorldLoaded(String name) {
        return getWorld(name) != null;
    }

    private boolean isValidName(String name) {

        return name != null
                && name.matches("[a-zA-Z0-9_-]{1,32}")
                && !name.equalsIgnoreCase(".")
                && !name.equalsIgnoreCase("..");
    }
}
