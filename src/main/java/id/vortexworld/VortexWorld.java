
package id.vortexworld;

import id.vortexworld.command.WorldCommand;
import id.vortexworld.structure.VillagePopulationListener;
import id.vortexworld.world.WorldManager;

import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;

public final class VortexWorld extends JavaPlugin {

    private WorldManager worldManager;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        worldManager = new WorldManager(this);

        getServer().getPluginManager().registerEvents(
                new VillagePopulationListener(this),
                this
        );

        WorldCommand command = new WorldCommand(this);
        PluginCommand vw = getCommand("vw");

        if (vw == null) {
            getLogger().severe("Command /vw tidak ditemukan!");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        vw.setExecutor(command);
        vw.setTabCompleter(command);

        getLogger().info("================================");
        getLogger().info(" VortexWorld v" + getPluginMeta().getVersion());
        getLogger().info(" Advanced Hybrid World Generation");
        getLogger().info(" Village Population: Enabled");
        getLogger().info(" Developer: Vortex Teams");
        getLogger().info("================================");
    }

    @Override
    public void onDisable() {
        getLogger().info("VortexWorld berhasil dinonaktifkan.");
    }

    public WorldManager getWorldManager() {
        return worldManager;
    }

    public void reloadPluginConfig() {
        reloadConfig();
    }
}
