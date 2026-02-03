package ru.astemir.test.entity.task;

import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import org.bukkit.Sound;
import org.bukkit.SoundCategory;
import org.bukkit.entity.Entity;
import ru.astemir.test.TestBowPlugin;
import ru.astemir.test.utils.MathUtils;

import java.util.function.Consumer;

public abstract class EntityTask<T extends Entity> implements Consumer<ScheduledTask>{

    private final T entity;

    public EntityTask(T entity) {
        this.entity = entity;
    }

    public void playSound(Sound sound, float volume, float pitch){
        this.entity.getWorld().playSound(this.entity.getLocation(),  sound, SoundCategory.NEUTRAL, volume, pitch);
    }

    public void playSound(Sound sound, float volume, float minPitch, float maxPitch){
        this.playSound(sound, volume, MathUtils.randomFloat(minPitch, maxPitch));
    }

    public void removeEntity(){
        this.entity.remove();
    }

    public T getEntity() {
        return entity;
    }

    public static <T extends Entity> void run(T entity, EntityTask<T> entityTask, Runnable retired, int delayTicks, int periodTicks){
        entity.getScheduler().runAtFixedRate(TestBowPlugin.getInstance(), entityTask, retired, delayTicks,periodTicks);
    }
}
