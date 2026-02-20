package com.mcadmingui.mcguimap;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.World;
import org.bukkit.Location;
import org.bukkit.Chunk;
import org.bukkit.block.Block;
import org.bukkit.BanList;
import org.bukkit.GameMode;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

public class MCGuiMap extends JavaPlugin implements Listener {

    private Map<Player, String> playerMenuState = new HashMap<>();

    @Override
    public void onEnable() {
        getServer().getPluginManager().registerEvents(this, this);
        getLogger().info("MCGuiMap enabled!");
    }

    @Override
    public void onDisable() {
        getLogger().info("MCGuiMap disabled!");
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("Only players can use this command.");
            return true;
        }
        Player player = (Player) sender;
        if (cmd.getName().equalsIgnoreCase("adminmap")) {
            if (player.hasPermission("mcguimap.admin")) {
                openMainMenu(player);
            } else {
                player.sendMessage("You don't have permission to use this command.");
            }
            return true;
        }
        return false;
    }

    private void openMainMenu(Player player) {
        Inventory inv = Bukkit.createInventory(null, 27, "Admin Menu");
        inv.setItem(10, createItem(Material.PLAYER_HEAD, "View Players"));
        inv.setItem(12, createItem(Material.MAP, "View Map"));
        inv.setItem(14, createItem(Material.COMMAND_BLOCK, "Control Players"));
        // inv.setItem(16, createItem(Material.STRUCTURE_BLOCK, "View Structures"));
        // Fill remaining slots with gray stained glass to prevent unusable slots
        for (int i = 0; i < 27; i++) {
            if (inv.getItem(i) == null) {
                inv.setItem(i, createItem(Material.GRAY_STAINED_GLASS_PANE, " "));
            }
        }
        player.openInventory(inv);
        playerMenuState.put(player, "main");
    }

    private ItemStack createItem(Material material, String name) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(name);
        item.setItemMeta(meta);
        return item;
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player)) return;
        Player player = (Player) event.getWhoClicked();
        String state = playerMenuState.get(player);
        if (state == null) return;

        event.setCancelled(true);
        ItemStack clicked = event.getCurrentItem();
        if (clicked == null || !clicked.hasItemMeta()) return;

        String name = clicked.getItemMeta().getDisplayName();

        if (state.equals("main")) {
            if (name.equals("View Players")) {
                openPlayerMenu(player);
            } else if (name.equals("View Map")) {
                openMapMenu(player);
            } else if (name.equals("Control Players")) {
                openControlMenu(player);
            } // else if (name.equals("View Structures")) {
            //     openStructureMenu(player);
            // }
        } else if (state.equals("players")) {
            // Handle player selection
            for (Player p : Bukkit.getOnlinePlayers()) {
                if (name.equals(p.getName())) {
                    // For now, just teleport admin to player
                    player.teleport(p.getLocation());
                    player.sendMessage("Teleported to " + p.getName());
                    player.closeInventory();
                    playerMenuState.remove(player);
                    break;
                }
            }
        } else if (state.equals("control")) {
            // Similar to players, but for control
            for (Player p : Bukkit.getOnlinePlayers()) {
                if (name.equals(p.getName())) {
                    openPlayerControlMenu(player, p);
                    break;
                }
            }
        } else if (state.startsWith("playercontrol")) {
            Player target = getTargetFromState(player);
            if (target != null) {
                if (name.equals("Teleport to Me")) {
                    target.teleport(player.getLocation());
                    player.sendMessage("Teleported " + target.getName() + " to you.");
                } else if (name.equals("Kick")) {
                    target.kickPlayer("Kicked by admin.");
                    player.sendMessage("Kicked " + target.getName());
                } else if (name.equals("Ban")) {
                    Bukkit.getBanList(org.bukkit.BanList.Type.NAME).addBan(target.getName(), "Banned by admin", null, player.getName());
                    target.kickPlayer("You have been banned.");
                    player.sendMessage("Banned " + target.getName());
                } else if (name.equals("Kill")) {
                    target.setHealth(0);
                    player.sendMessage("Killed " + target.getName());
                } else if (name.equals("Clear Inventory")) {
                    target.getInventory().clear();
                    player.sendMessage("Cleared " + target.getName() + "'s inventory");
                } else if (name.equals("Survival")) {
                    target.setGameMode(GameMode.SURVIVAL);
                    player.sendMessage("Set " + target.getName() + " to Survival mode");
                } else if (name.equals("Creative")) {
                    target.setGameMode(GameMode.CREATIVE);
                    player.sendMessage("Set " + target.getName() + " to Creative mode");
                } else if (name.equals("Spectator")) {
                    target.setGameMode(GameMode.SPECTATOR);
                    player.sendMessage("Set " + target.getName() + " to Spectator mode");
                }
                player.closeInventory();
                playerMenuState.remove(player);
            }
        } // else if (state.equals("structures")) {
            // Handle structure selection
            // ... commented out
        // }
        // Add more handlers as needed
    }

    private void openPlayerMenu(Player player) {
        Inventory inv = Bukkit.createInventory(null, 54, "Online Players");
        int slot = 0;
        for (Player p : Bukkit.getOnlinePlayers()) {
            if (slot >= 54) break;
            inv.setItem(slot++, createItem(Material.PLAYER_HEAD, p.getName()));
        }
        // Fill remaining slots with gray stained glass to prevent unusable slots
        for (int i = slot; i < 54; i++) {
            inv.setItem(i, createItem(Material.GRAY_STAINED_GLASS_PANE, " "));
        }
        player.openInventory(inv);
        playerMenuState.put(player, "players");
    }

    private void openMapMenu(Player player) {
        // Simple map: show chunks around player
        // Give the player a filled map
        ItemStack map = new ItemStack(Material.FILLED_MAP);
        ItemMeta meta = map.getItemMeta();
        meta.setDisplayName("Admin Map");
        map.setItemMeta(meta);
        player.getInventory().addItem(map);
        player.sendMessage("Map added to your inventory!");
        // Don't open inventory, just give the item
    }

    private Material getChunkMaterial(Chunk chunk) {
        // Simple: check if chunk has structures or something
        for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {
                Block block = chunk.getBlock(x, 63, z); // Surface
                Material type = block.getType();
                if (type != Material.GRASS_BLOCK && type != Material.DIRT) {
                    return getSafeMaterial(type);
                }
            }
        }
        return Material.GRASS_BLOCK;
    }

    private Material getSafeMaterial(Material original) {
        // Return safe materials that are supported in Bedrock
        switch (original) {
            case STONE:
            case DIRT:
            case GRASS_BLOCK:
            case SAND:
            case GRAVEL:
            case COBBLESTONE:
            case OAK_LOG:
            case WATER:
                return original;
            case SHORT_GRASS:
                return Material.GRASS_BLOCK;
            case TALL_GRASS:
                return Material.SHORT_GRASS;
            default:
                return Material.STONE; // Default safe material
        }
    }

    private void openControlMenu(Player player) {
        Inventory inv = Bukkit.createInventory(null, 54, "Control Players");
        int slot = 0;
        for (Player p : Bukkit.getOnlinePlayers()) {
            if (slot >= 54) break;
            inv.setItem(slot++, createItem(Material.PLAYER_HEAD, p.getName()));
        }
        // Fill remaining slots with gray stained glass
        for (int i = slot; i < 54; i++) {
            inv.setItem(i, createItem(Material.GRAY_STAINED_GLASS_PANE, " "));
        }
        player.openInventory(inv);
        playerMenuState.put(player, "control");
    }

    private void openPlayerControlMenu(Player admin, Player target) {
        Inventory inv = Bukkit.createInventory(null, 27, "Control " + target.getName());
        inv.setItem(0, createItem(Material.ENDER_PEARL, "Teleport to Me"));
        inv.setItem(1, createItem(Material.BARRIER, "Kick"));
        inv.setItem(2, createItem(Material.ANVIL, "Ban"));
        inv.setItem(3, createItem(Material.DIAMOND_SWORD, "Kill"));
        inv.setItem(4, createItem(Material.CHEST, "Clear Inventory"));
        inv.setItem(5, createItem(Material.GRASS_BLOCK, "Survival"));
        inv.setItem(6, createItem(Material.CRAFTING_TABLE, "Creative"));
        inv.setItem(7, createItem(Material.ENDER_EYE, "Spectator"));
        // Fill remaining slots
        for (int i = 8; i < 27; i++) {
            inv.setItem(i, createItem(Material.GRAY_STAINED_GLASS_PANE, " "));
        }
        admin.openInventory(inv);
        playerMenuState.put(admin, "playercontrol:" + target.getName());
    }

    private Player getTargetFromState(Player player) {
        String state = playerMenuState.get(player);
        if (state != null && state.startsWith("playercontrol:")) {
            String name = state.substring("playercontrol:".length());
            return Bukkit.getPlayer(name);
        }
        return null;
    }

    // private void openStructureMenu(Player player) {
    //     ... commented out
    // }
}