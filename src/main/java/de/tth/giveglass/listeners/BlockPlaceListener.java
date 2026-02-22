package de.tth.giveglass.listeners;

import de.tth.giveglass.manager.GlassManager;
import de.tth.giveglass.util.RotationUtil;
import java.util.Optional;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.BlockDisplay;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Transformation;
import org.bukkit.util.Vector;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public final class BlockPlaceListener implements Listener {

    private static final double LAYER_OFFSET = 0.001D;

    private final GlassManager glassManager;

    public BlockPlaceListener(GlassManager glassManager) {
        this.glassManager = glassManager;
    }

    @EventHandler(ignoreCancelled = true)
    public void onBlockPlace(BlockPlaceEvent event) {
        ItemStack itemInHand = event.getItemInHand();
        if (!glassManager.isGiveGlassItem(itemInHand)) {
            return;
        }

        Block placedBlock = event.getBlockPlaced();
        if (placedBlock.getType() != Material.BARRIER) {
            return;
        }

        Optional<Material> backMaterialOptional = glassManager.getBackMaterial(itemInHand);
        if (backMaterialOptional.isEmpty()) {
            return;
        }

        Material backMaterial = backMaterialOptional.get();
        BlockFace facing = RotationUtil.toHorizontalFacing(event.getPlayer().getFacing());
        Quaternionf rotation = RotationUtil.createYRotation(facing);
        Vector forward = RotationUtil.directionForFacing(facing).multiply(LAYER_OFFSET);

        Location blockLocation = placedBlock.getLocation();
        glassManager.removeDisplaysAt(blockLocation);

        BlockDisplay frontDisplay = spawnLayerDisplay(blockLocation.clone().add(forward), Material.GLASS, rotation);
        BlockDisplay backDisplay = spawnLayerDisplay(blockLocation.clone().subtract(forward), backMaterial, rotation);

        if (frontDisplay == null || backDisplay == null) {
            if (frontDisplay != null) {
                frontDisplay.remove();
            }
            if (backDisplay != null) {
                backDisplay.remove();
            }
            return;
        }

        glassManager.registerDisplays(blockLocation, frontDisplay.getUniqueId(), backDisplay.getUniqueId());
    }

    private BlockDisplay spawnLayerDisplay(Location location, Material material, Quaternionf rotation) {
        if (location.getWorld() == null) {
            return null;
        }

        return location.getWorld().spawn(location, BlockDisplay.class, blockDisplay -> {
            blockDisplay.setBlock(material.createBlockData());
            blockDisplay.setPersistent(false);
            blockDisplay.setInterpolationDuration(0);
            blockDisplay.setInterpolationDelay(0);
            blockDisplay.setTransformation(new Transformation(
                    new Vector3f(0.0F, 0.0F, 0.0F),
                    new Quaternionf(rotation),
                    new Vector3f(1.0F, 1.0F, 1.0F),
                    new Quaternionf()
            ));
        });
    }
}
