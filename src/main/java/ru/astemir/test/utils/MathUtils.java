package ru.astemir.test.utils;

import java.util.Random;

public class MathUtils {

    public static final Random RANDOM = new Random();
    public static final double PI2 = 2 * Math.PI;

    public static float randomFloat(float from, float to){
        return from + RANDOM.nextFloat() * (to - from);
    }

    public static float lerp(float from, float to, float t){
        return from + (to - from) * t;
    }

    public static double lerp(double from, double to, double t){
        return from + (to - from) * t;
    }

    public static float lerpRot(float from, float to, float t) {
        float delta = ((to - from) % 360 + 540) % 360 - 180;
        return from + delta * t;
    }

    public static double lerpRot(double from, double to, double t) {
        double delta = ((to - from) % 360 + 540) % 360 - 180;
        return from + delta * t;
    }
}
