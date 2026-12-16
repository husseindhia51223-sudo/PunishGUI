package com.huss.punishgui;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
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

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class PunishPlugin extends JavaPlugin implements Listener {

    private final Map<UUID, String> targets = new HashMap<>();

    @Override
    public void onEnable() {
        Bukkit.getPluginManager().registerEvents(this, this);
        getLogger().info("PunishGUI enabled!");
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!command.getName().equalsIgnoreCase("punish")) {
            return false;
        }
        if (!(sender instanceof Player admin)) {
            sender.sendMessage("Only players can use this command.");
            return true;
        }
        if (!admin.hasPermission("punishgui.use")) {
            admin.sendMessage(ChatColor.RED + "You do not have permission.");
            return true;
        }
        if (args.length < 1) {
            admin.sendMessage(ChatColor.YELLOW + "Usage: /punish <player>");
            return true;
        }
        targets.put(admin.getUniqueId(), args[0]);
        openPunishGui(admin, args[0]);
        return true;
    }

    private void openPunishGui(Player admin, String targetName) {
        Inventory gui = Bukkit.createInventory(null, 27, ChatColor.DARK_RED + "Punish: " + targetName);
        gui.setItem(11, makeItem(Material.BARRIER, ChatColor.RED + "Ban Player"));
        gui.setItem(13, makeItem(Material.IRON_BOOTS, ChatColor.GOLD + "Kick Player"));
        gui.setItem(15, makeItem(Material.PAPER, ChatColor.YELLOW + "Mute Player"));
        admin.openInventory(gui);
    }

    private ItemStack makeItem(Material material, String name) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(name);
            item.setItemMeta(meta);
        }
        return item;
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player admin)) {
            return;
        }
        String title = event.getView().getTitle();
        if (!title.startsWith(ChatColor.DARK_RED + "Punish: ")) {
            return;
        }
        event.setCancelled(true);
        ItemStack clicked = event.getCurrentItem();
        if (clicked == null || !clicked.hasItemMeta()) {
            return;
        }
        String targetName = targets.get(admin.getUniqueId());
        if (targetName == null) {
            admin.closeInventory();
            return;
        }
        String itemName = clicked.getItemMeta().getDisplayName();
        if (itemName.contains("Ban")) {
            Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "ban " + targetName + " Ruled by PunishGUI");
            admin.sendMessage(ChatColor.GREEN + "Banned " + targetName);
        } else if (itemName.contains("Kick")) {
            Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "kick " + targetName + " Ruled by PunishGUI");
            admin.sendMessage(ChatColor.GREEN + "Kicked " + targetName);
        } else if (itemName.contains("Mute")) {
            Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "mute " + targetName + " 10m");
            admin.sendMessage(ChatColor.GREEN + "Muted " + targetName);
        }
        admin.closeInventory();
    }
        }
