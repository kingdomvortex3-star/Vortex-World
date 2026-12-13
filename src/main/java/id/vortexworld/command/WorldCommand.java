
package id.vortexworld.command;

import id.vortexworld.VortexWorld;
import id.vortexworld.structure.StructureLocator;
import id.vortexworld.world.WorldManager;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public final class WorldCommand implements CommandExecutor, TabCompleter {

    private final VortexWorld plugin;
    private final WorldManager manager;

    private static final String PREFIX =
            ChatColor.DARK_PURPLE + "[VortexWorld] "
                    + ChatColor.GRAY;

    private static final List<String> STRUCTURE_TYPES = List.of(
            "ancient_ruins",
            "abandoned_castle",
            "watchtower",
            "forgotten_village",
            "ancient_temple",
            "forest_shrine",
            "hunters_camp",
            "witch_hut",
            "druid_circle",
            "tree_sanctuary",
            "mountain_fortress",
            "summit_temple",
            "cliff_watchtower",
            "mountain_mine",
            "stone_bridge",
            "sky_bridge",
            "desert_pyramid",
            "oasis_shrine",
            "canyon_outpost",
            "buried_temple",
            "savanna_village",
            "jungle_temple",
            "bamboo_monastery",
            "swamp_ruins",
            "mangrove_dock",
            "frozen_citadel",
            "ice_shrine",
            "tundra_camp",
            "volcanic_altar",
            "lava_fortress",
            "crystal_shrine",
            "mushroom_house",
            "coastal_lighthouse",
            "fishing_hamlet",
            "shipwreck",
            "sunken_temple",
            "underwater_ruins",
            "atlantis_sanctum",
            "sky_temple",
            "cloud_castle",
            "floating_outpost",
            "dungeon",
            "temple",
            "ruins",
            "tower",
            "camp"
    );

    public WorldCommand(VortexWorld plugin) {
        this.plugin = plugin;
        this.manager = plugin.getWorldManager();
    }

    private void send(CommandSender sender, String message) {
        sender.sendMessage(PREFIX + message);
    }

    @Override
    public boolean onCommand(
            CommandSender sender,
            Command command,
            String label,
            String[] args
    ) {
        if (args.length == 0 || args[0].equalsIgnoreCase("help")) {
            help(sender);
            return true;
        }

        switch (args[0].toLowerCase()) {

            case "create" -> {
                if (!sender.hasPermission("vortexworld.create")) {
                    send(sender, "Kamu tidak memiliki izin.");
                    return true;
                }

                if (args.length < 3 || args.length > 4) {
                    send(sender, "Gunakan: /vw create <nama> <normal|vortex> [seed]");
                    return true;
                }

                String name = args[1];
                String type = args[2].toLowerCase();

                if (!type.equals("normal") && !type.equals("vortex")) {
                    send(sender, "Tipe generator harus normal atau vortex.");
                    return true;
                }

                Long seed = null;

                if (args.length == 4) {
                    try {
                        seed = Long.parseLong(args[3]);
                    } catch (NumberFormatException exception) {
                        send(sender, "Seed harus berupa angka.");
                        return true;
                    }
                }

                send(sender, "Sedang membuat dunia " + name + "...");

                try {
                    World world = manager.createWorld(name, type, seed);

                    if (world == null) {
                        send(sender, "Dunia gagal dibuat atau nama tidak valid.");
                    } else {
                        send(sender, "Dunia " + world.getName() + " berhasil dibuat!");
                        send(sender, "Generator: " + type.toUpperCase());
                        send(sender, "Seed: " + world.getSeed());
                    }

                } catch (Exception exception) {
                    plugin.getLogger().severe(
                            "Gagal membuat dunia: " + exception.getMessage()
                    );
                    send(sender, "Terjadi kesalahan saat membuat dunia.");
                }
            }

            case "delete" -> {
                if (!sender.hasPermission("vortexworld.delete")) {
                    send(sender, "Kamu tidak memiliki izin.");
                    return true;
                }

                if (args.length != 2) {
                    send(sender, "Gunakan: /vw delete <nama>");
                    return true;
                }

                String name = args[1];

                if (manager.getWorld(name) != null) {
                    send(sender, "Dunia harus di-unload terlebih dahulu.");
                    send(sender, "Demi keamanan, dunia aktif tidak bisa dihapus.");
                    return true;
                }

                boolean deleted = manager.deleteWorld(name);

                send(sender, deleted
                        ? "Dunia " + name + " berhasil dihapus."
                        : "Dunia tidak ditemukan atau gagal dihapus.");
            }

            case "tp" -> {
                if (!sender.hasPermission("vortexworld.teleport")) {
                    send(sender, "Kamu tidak memiliki izin.");
                    return true;
                }

                if (!(sender instanceof Player player)) {
                    send(sender, "Command ini hanya bisa digunakan player.");
                    return true;
                }

                if (args.length != 2) {
                    send(sender, "Gunakan: /vw tp <nama>");
                    return true;
                }

                World world = manager.getWorld(args[1]);

                if (world == null) {
                    send(sender, "Dunia tidak ditemukan atau belum dimuat.");
                    return true;
                }

                player.teleportAsync(world.getSpawnLocation());
                send(sender, "Teleport menuju " + world.getName() + "...");
            }

            case "locate" -> {
                if (!sender.hasPermission("vortexworld.teleport")) {
                    send(sender, "Kamu tidak memiliki izin.");
                    return true;
                }

                if (!(sender instanceof Player player)) {
                    send(sender, "Command ini hanya bisa digunakan player.");
                    return true;
                }

                if (args.length != 2) {
                    send(sender, "Gunakan: /vw locate <structure_id|dungeon>");
                    return true;
                }

                locateStructure(player, args[1], false);
            }

            case "tpstructure" -> {
                if (!sender.hasPermission("vortexworld.teleport")) {
                    send(sender, "Kamu tidak memiliki izin.");
                    return true;
                }

                if (!(sender instanceof Player player)) {
                    send(sender, "Command ini hanya bisa digunakan player.");
                    return true;
                }

                if (args.length != 2) {
                    send(sender, "Gunakan: /vw tpstructure <structure_id|dungeon>");
                    return true;
                }

                locateStructure(player, args[1], true);
            }

            case "list" -> {
                send(sender, "Daftar dunia:");

                for (World world : manager.getWorlds()) {
                    send(sender, "- " + world.getName());
                }
            }

            case "seed" -> {
                if (!(sender instanceof Player player)) {
                    send(sender, "Command ini hanya bisa digunakan player.");
                    return true;
                }

                send(sender, "Seed dunia: " + player.getWorld().getSeed());
            }

            case "info" -> {
                if (!(sender instanceof Player player)) {
                    send(sender, "Command ini hanya bisa digunakan player.");
                    return true;
                }

                World world = player.getWorld();

                send(sender, "Informasi Dunia:");
                send(sender, "Nama: " + world.getName());
                send(sender, "Seed: " + world.getSeed());
                send(sender, "Environment: " + world.getEnvironment());
                send(sender, "Jumlah player: " + world.getPlayers().size());
            }

            case "reload" -> {
                if (!sender.hasPermission("vortexworld.admin")) {
                    send(sender, "Kamu tidak memiliki izin.");
                    return true;
                }

                plugin.reloadPluginConfig();
                send(sender, "Konfigurasi berhasil dimuat ulang.");
                send(sender, "Pengaturan baru berlaku untuk dunia yang dibuat berikutnya.");
            }

            default -> help(sender);
        }

        return true;
    }

    private void locateStructure(
            Player player,
            String type,
            boolean teleport
    ) {
        String normalized = type.toLowerCase();

        if (!STRUCTURE_TYPES.contains(normalized)) {
            send(player, "Jenis struktur tidak dikenal.");
            send(player, "Gunakan ID struktur dari daftar tab-complete atau dungeon.");
            return;
        }

        World world = player.getWorld();

        StructureLocator locator = new StructureLocator(
                world.getSeed(),
                plugin.getConfig()
        );

        send(player, "Sedang mencari " + normalized + "...");

        StructureLocator.Result result = locator.findNearest(
                world,
                player.getLocation().getBlockX(),
                player.getLocation().getBlockZ(),
                normalized
        );

        if (result == null) {
            send(player, "Struktur tidak ditemukan dalam area pencarian.");
            send(player, "Coba cari lagi dari lokasi lain.");
            return;
        }

        send(player, "Struktur ditemukan: " + result.type().toUpperCase());
        send(player, "Koordinat: X " + result.x()
                + " Y " + result.y()
                + " Z " + result.z());

        send(player, "Jarak: " + Math.round(result.distance()) + " blok.");

        if (teleport) {
            Location destination = new Location(
                    world,
                    result.x() + 0.5,
                    result.y(),
                    result.z() + 0.5
            );

            player.teleportAsync(destination);
            send(player, "Teleport menuju struktur...");
        }
    }

    private void help(CommandSender sender) {
        send(sender, "ᴠᴏʀᴛᴇxᴡᴏʀʟᴅ ᴄᴏᴍᴍᴀɴᴅѕ");
        send(sender, "/vw create <nama> <normal|vortex> [seed]");
        send(sender, "/vw delete <nama>");
        send(sender, "/vw tp <nama>");
        send(sender, "/vw locate <structure_id>");
        send(sender, "/vw tpstructure <structure_id>");
        send(sender, "/vw list");
        send(sender, "/vw seed");
        send(sender, "/vw info");
        send(sender, "/vw reload");
    }

    @Override
    public List<String> onTabComplete(
            CommandSender sender,
            Command command,
            String alias,
            String[] args
    ) {
        List<String> result = new ArrayList<>();

        if (args.length == 1) {
            result.addAll(List.of(
                    "help",
                    "create",
                    "delete",
                    "tp",
                    "locate",
                    "tpstructure",
                    "list",
                    "seed",
                    "info",
                    "reload"
            ));

        } else if (args.length == 3
                && args[0].equalsIgnoreCase("create")) {
            result.addAll(List.of("normal", "vortex"));

        } else if (args.length == 2
                && List.of("tp", "delete").contains(args[0].toLowerCase())) {
            for (World world : Bukkit.getWorlds()) {
                result.add(world.getName());
            }

        } else if (args.length == 2
                && (args[0].equalsIgnoreCase("locate")
                || args[0].equalsIgnoreCase("tpstructure"))) {
            result.addAll(STRUCTURE_TYPES);
        }

        String current = args[args.length - 1].toLowerCase();

        return result.stream()
                .filter(value -> value.toLowerCase().startsWith(current))
                .toList();
    }
}
