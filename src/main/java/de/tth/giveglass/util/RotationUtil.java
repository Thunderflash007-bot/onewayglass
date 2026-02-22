package de.tth.giveglass.util;

import org.bukkit.block.BlockFace;
import org.bukkit.util.Vector;
import org.joml.Quaternionf;

public final class RotationUtil {

    private RotationUtil() {
    }

    public static BlockFace toHorizontalFacing(BlockFace facing) {
        return switch (facing) {
            case NORTH, SOUTH, EAST, WEST -> facing;
            default -> BlockFace.NORTH;
        };
    }

    public static Vector directionForFacing(BlockFace facing) {
        return switch (toHorizontalFacing(facing)) {
            case NORTH -> new Vector(0.0D, 0.0D, -1.0D);
            case SOUTH -> new Vector(0.0D, 0.0D, 1.0D);
            case EAST -> new Vector(1.0D, 0.0D, 0.0D);
            case WEST -> new Vector(-1.0D, 0.0D, 0.0D);
            default -> new Vector(0.0D, 0.0D, -1.0D);
        };
    }

    public static Quaternionf createYRotation(BlockFace facing) {
        float degrees = switch (toHorizontalFacing(facing)) {
            case NORTH -> 180.0F;
            case SOUTH -> 0.0F;
            case EAST -> -90.0F;
            case WEST -> 90.0F;
            default -> 180.0F;
        };

        return new Quaternionf().rotateY((float) Math.toRadians(degrees));
    }
}
