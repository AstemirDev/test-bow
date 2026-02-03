package ru.astemir.test.entity.task;

import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import org.bukkit.*;
import org.bukkit.entity.BlockDisplay;
import org.bukkit.entity.Display;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.entity.LivingEntity;
import org.bukkit.util.Transformation;
import org.bukkit.util.Vector;
import ru.astemir.test.utils.MathUtils;

public class BlackholeTask extends EntityTask<BlockDisplay> {

    private final Transformation transformation;
    private final float radius;

    public BlackholeTask(BlockDisplay entity, float radius) {
        super(entity);
        this.radius = radius;
        this.transformation = entity.getTransformation();
        this.transformation.getTranslation().set(0.0F);
        this.transformation.getScale().mul(0.0F);
        entity.setTransformation(this.transformation);
        entity.setBlock(Material.CRYING_OBSIDIAN.createBlockData());
        entity.setGlowing(true);
        entity.setGlowColorOverride(Color.fromARGB(128, 255, 0, 255));
        this.animate(this.radius, 0.0F, 0);
    }

    @Override
    public void accept(ScheduledTask scheduledTask) {
        BlockDisplay display = this.getEntity();
        World world = display.getWorld();
        Location location = display.getLocation();
        int ticksLived = display.getTicksLived();
        if (ticksLived == 1){
            for (int i = 0;i<20;i++)
                world.spawnParticle(Particle.PORTAL, location.getX()+MathUtils.randomFloat(-this.radius/2.0F, this.radius/2.0F), location.getY()+MathUtils.randomFloat(0.0F, this.radius/2.0F), location.getZ()+MathUtils.randomFloat(-this.radius/2.0F, this.radius/2.0F), 10,0.0F, 0.0F, 0.0F, 0.0F);
            this.animate(this.radius, this.radius*4.0F, 5);
            this.playSound(Sound.ENTITY_DRAGON_FIREBALL_EXPLODE, 2.0F, 0.55F, 0.65F);
            this.playSound(Sound.ENTITY_WARDEN_SONIC_BOOM, 2.5F, 1.85F, 1.95F);
        }
        if (ticksLived == 5){
            for (LivingEntity livingEntity : world.getNearbyLivingEntities(location, this.radius/2.0F)) {
                float dirX = (float) (livingEntity.getX() - location.getX());
                float dirZ = (float) (livingEntity.getZ() - location.getZ());
                livingEntity.setVelocity(new Vector(dirX*0.5F, 1.5F, dirZ*0.5F));
            }
            this.animate(this.radius, 0.0F, 10);
        }
        if (ticksLived >= 20){
            display.remove();
        }
    }

    private void animate(float scaleX, float scaleY, int lerpTime){
        BlockDisplay display = this.getEntity();
        display.setInterpolationDelay(0);
        display.setInterpolationDuration(lerpTime);
        this.transformation.getScale().set(scaleX, scaleY/2.0F, scaleX);
        this.transformation.getTranslation().set( -scaleX / 2.0f,  0.0F,  -scaleX / 2.0f);
        display.setTransformation(this.transformation);
    }

    public static void run(Location location, float radius){
        BlockDisplay display = location.getWorld().spawn(location, BlockDisplay.class);
        display.setRotation(0.0F, 0.0F);
        BlackholeTask.run(display, new BlackholeTask(display, radius), null, 1, 1);
    }
}
