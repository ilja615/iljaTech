package com.github.ilja615.iljatech.util;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;

public class DirectionUtil {
    public static Direction getClosestDirection(Direction face, Vec3 clickLocation, BlockPos blockPos, boolean oppositeMiddleFace) {
        double x = clickLocation.x() - blockPos.getX();
        double y = clickLocation.y() - blockPos.getY();
        double z = clickLocation.z() - blockPos.getZ();

        Direction closest = oppositeMiddleFace ? face.getOpposite() : face;
        double minDistance = 0.25D;

        Direction[] directions;
        double[] distances;

        switch (face.getAxis()) {
            case Y -> {
                directions = new Direction[]{
                        Direction.WEST, Direction.EAST,
                        Direction.NORTH, Direction.SOUTH
                };
                distances = new double[]{
                        x, 1 - x,
                        z, 1 - z
                };
            }
            case X -> {
                directions = new Direction[]{
                        Direction.DOWN, Direction.UP,
                        Direction.NORTH, Direction.SOUTH
                };
                distances = new double[]{
                        y, 1 - y,
                        z, 1 - z
                };
            }
            case Z -> {
                directions = new Direction[]{
                        Direction.DOWN, Direction.UP,
                        Direction.WEST, Direction.EAST
                };
                distances = new double[]{
                        y, 1 - y,
                        x, 1 - x
                };
            }
            default -> {
                return closest;
            }
        }

        for (int i = 0; i < distances.length; i++) {
            if (distances[i] < minDistance) {
                minDistance = distances[i];
                closest = directions[i];
            }
        }

        return closest;
    }
}
