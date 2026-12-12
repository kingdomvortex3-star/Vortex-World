
package id.vortexworld.world;

import id.vortexworld.VortexWorld;
import id.vortexworld.generator.VortexChunkGenerator;

import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.WorldCreator;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;

public final class WorldManager {

    private final VortexWorld plugin;

    public WorldManager(VortexWorld plugin) {
        this.plugin = plugin;
    }

    public World createWorld(String name, String type, Long requestedSeed) {

        if (!isValidName(name)) {
            return null;
        }

        World existing = Bukkit.getWorld(name);

        if (existing != null) {
            return existing;
        }

        long seed = requestedSeed != null
                ? requestedSeed
                : plugin.getConfig().getLong("world.default-seed", 0);

        if (seed == 0L) {
            seed = new java.security.SecureRandom().nextLong();
        }

        WorldCreator creator = new WorldCreator(name);
        creator.environment(World.Environment.NORMAL);
        creator.seed(seed);

        switch (type.toLowerCase()) {
            case "normal" -> {
    // Menggunakan generator vanilla.
            }

            case "vortex" -> creator.generator(
                    new VortexChunkGenerator(seed, plugin.getConfig())
            );

            default -> {
                return null;
            }
        }

        return creator.createWorld();
    }

    public boolean deleteWorld(String name) {

        if (!isValidName(name)) {
            return false;
        }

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

        if (!folder.getParent().equals(container)
                || !Files.isDirectory(folder)) {
            return false;
        }

        try (var paths = Files.walk(folder)) {
            List<Path> sorted = paths
                    .sorted(Comparator.reverseOrder())
                    .toList();

            for (Path path : sorted) {
                Files.deleteIfExists(path);
            }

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
        return Bukkit.getWorld(name);
    }

    private boolean isValidName(String name) {
        return name != null
                && name.matches("[a-zA-Z0-9_-]{1,32}")
                && !name.equalsIgnoreCase(".")
                && !name.equalsIgnoreCase("..");
    }
}
