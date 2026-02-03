package ru.astemir.test.entity;

import org.bukkit.util.Vector;
import ru.astemir.test.utils.MathUtils;
import ru.astemir.test.utils.VectorUtils;
import java.util.TreeMap;

public class PositionAnimator {

    private final TreeMap<Float, Vector> poses = new TreeMap<>();
    private float duration = 0.0F;

    public PositionAnimator add(float timeInSeconds, float x, float y, float z) {
        this.poses.put(timeInSeconds, new Vector(x, y, z));
        this.duration = timeInSeconds;
        return this;
    }

    public void update(float currentTime, Vector position) {
        if (this.poses.isEmpty()) return;
        if (currentTime >= this.duration) {
            applyPose(position, this.poses.lastEntry().getValue());
            return;
        }
        var lowEntry = this.poses.floorEntry(currentTime);
        var highEntry = this.poses.ceilingEntry(currentTime);
        if (lowEntry == null) {
            applyPose(position, highEntry.getValue());
            return;
        }
        if (highEntry == null || Float.compare(lowEntry.getKey(), highEntry.getKey()) == 0) {
            applyPose(position, lowEntry.getValue());
            return;
        }
        float t1 = lowEntry.getKey();
        float t2 = highEntry.getKey();
        float alpha = Math.max(0, Math.min(1, (currentTime - t1) / (t2 - t1)));
        Vector p1 = lowEntry.getValue();
        Vector p2 = highEntry.getValue();
        VectorUtils.set(position,
            MathUtils.lerp((float) p1.getX(), (float) p2.getX(), alpha),
            MathUtils.lerp((float) p1.getY(), (float) p2.getY(), alpha),
            MathUtils.lerp((float) p1.getZ(), (float) p2.getZ(), alpha)
        );
    }

    public boolean isDone(float timeInSeconds){
        return timeInSeconds> this.duration;
    }

    private void applyPose(Vector pos, Vector other) {
        VectorUtils.set(pos, other);
    }
}