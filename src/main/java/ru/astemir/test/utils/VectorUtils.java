package ru.astemir.test.utils;

import org.bukkit.util.Vector;

public class VectorUtils {

    public static Vector lerp(Vector from, Vector to, Vector dist, float t){
        dist.setX(MathUtils.lerp((float) from.getX(), (float) to.getX(), t));
        dist.setY(MathUtils.lerp((float) from.getY(), (float) to.getY(), t));
        dist.setZ(MathUtils.lerp((float) from.getZ(), (float) to.getZ(), t));
        return dist;
    }

    public static Vector set(Vector vector, Vector other){
        return vector.setX(other.getX()).setY(other.getY()).setZ(other.getZ());
    }

    public static Vector set(Vector vector, float x, float y, float z){
        return vector.setX(x).setY(y).setZ(z);
    }
}
