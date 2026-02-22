package de.tth.giveglass.commands;

import de.tth.giveglass.manager.GlassManager;
import java.util.Map;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

public final class GiveGlassCommand implements CommandExecutor {

    private final GlassManager glassManager;

    public GiveGlassCommand(GlassManager glassManager) {
        this.glassManager = glassManager;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can use this command.");
            return true;
        }

        if (!player.hasPermission("giveglass.use")) {
            player.sendMessage("You do not have permission to use this command.");
            return true;
        }

        if (args.length != 1) {
            player.sendMessage("Usage: /giveglass <material>");
            return true;
        }

        Material material = Material.matchMaterial(args[0], true);
        if (material == null || !material.isBlock() || material.isAir() || material == Material.BARRIER) {
            player.sendMessage("Invalid material. Please provide a placeable block (not AIR/BARRIER).");
            return true;
        }

        ItemStack giveGlassItem = glassManager.createGiveGlassItem(material);
        Map<Integer, ItemStack> leftovers = player.getInventory().addItem(giveGlassItem);
        if (!leftovers.isEmpty()) {
            for (ItemStack leftover : leftovers.values()) {
                if (leftover != null && leftover.getType() != Material.AIR) {
                    player.getWorld().dropItemNaturally(player.getLocation(), leftover);
                }
            }
        }

        player.sendMessage("You received Hybrid Glass: " + material.name());
        return true;
    }
}
