package ru.astemir.test.entity.task;

import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.entity.AbstractArrow;
import org.bukkit.entity.LivingEntity;
import org.bukkit.util.Vector;
import ru.astemir.test.utils.MathUtils;
import ru.astemir.test.utils.VectorUtils;

public class TestArrowTask extends EntityTask<AbstractArrow>{

    private final Vector velocity, direction;
    private float acceleration = 0.0F;

    public TestArrowTask(AbstractArrow arrow, Vector direction) {
        super(arrow);
        this.direction = direction;
        this.velocity = new Vector();
        arrow.setGravity(false);
        arrow.setCritical(false);
        arrow.setVelocity(new Vector());
    }

    @Override
    public void accept(ScheduledTask scheduledTask) {
        AbstractArrow arrow = this.getEntity();
        World world = arrow.getWorld();
        Location location = arrow.getLocation();
        if (arrow.getTicksLived() >= 60){
            arrow.remove();
            return;
        }
        if (!arrow.isInBlock()) {
            this.acceleration = MathUtils.lerp(this.acceleration, 6.0F, 0.025F);
            VectorUtils.set(this.velocity,
                (float) this.direction.getX()*this.acceleration,
                (float) (this.direction.getY()*this.acceleration),
                (float) (this.direction.getZ()*this.acceleration)
            );
            arrow.setVelocity(this.velocity);
            arrow.setDamage(this.acceleration*4.0F);
            if (this.acceleration >= 1.5F){
                world.spawnParticle(Particle.LAVA, location, 1, 0, 0,  0, 0.0);
            }else
            if (this.acceleration >= 0.75F){
                world.spawnParticle(Particle.FLAME, location, 1, 0, 0,  0, 0.0);
            }
        }else{
            if (this.acceleration >= 1.5F) {
                BlackholeTask.run(location, 4.0F);
                arrow.remove();
            }
        }
    }
}