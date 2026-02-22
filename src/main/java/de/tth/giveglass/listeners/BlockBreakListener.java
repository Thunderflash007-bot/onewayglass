package de.tth.giveglass.listeners;

import de.tth.giveglass.manager.GlassManager;
import org.bukkit.Material;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;

public final class BlockBreakListener implements Listener {

    private final GlassManager glassManager;

    public BlockBreakListener(GlassManager glassManager) {
        this.glassManager = glassManager;
    }

    @EventHandler(ignoreCancelled = true)
    public void onBlockBreak(BlockBreakEvent event) {
        if (event.getBlock().getType() != Material.BARRIER) {
            return;
        }

        if (!glassManager.hasDisplaysAt(event.getBlock().getLocation())) {
            return;
        }

        glassManager.removeDisplaysAt(event.getBlock().getLocation());
    }
}
