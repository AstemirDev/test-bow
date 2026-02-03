package ru.astemir.test.entity.task;

import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import org.apache.commons.lang3.RandomUtils;
import org.bukkit.*;
import org.bukkit.entity.*;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.FireworkMeta;
import org.bukkit.util.Vector;
import ru.astemir.test.TestBowPlugin;
import ru.astemir.test.entity.PositionAnimator;
import ru.astemir.test.utils.MathUtils;
import java.util.UUID;

public class AngelTask extends EntityTask<Vex>{

    private static final float Y_SPAWN_OFFSET = 20;

    private static final PositionAnimator POS_ANIMATOR = new PositionAnimator()
        .add(0.0F, 0, 0, 20)
        .add(3.0F, 0, -Y_SPAWN_OFFSET+2,0)
        .add(3.5F, 0, -Y_SPAWN_OFFSET+2,0)
        .add(3.75F, 0, -Y_SPAWN_OFFSET+2.5F,0)
        .add(4.0F, 0, -Y_SPAWN_OFFSET+2,0)
        .add(6.0F, 0, -Y_SPAWN_OFFSET+2,0)
        .add(8.0F, 0, Y_SPAWN_OFFSET, 0);

    private final UUID playerUUID;
    private final ItemStack itemStack;
    private final Location location;
    private final Vector spawnPos, position, rotation;

    private int tickCount;
    private boolean droppedItem;

    public AngelTask(Vex vex, UUID playerUUID, ItemStack itemStack) {
        super(vex);
        this.playerUUID = playerUUID;
        this.itemStack = itemStack;
        this.spawnPos = new Vector(vex.getX(), vex.getY(), vex.getZ());
        this.position = new Vector();
        this.rotation = new Vector();
        this.location = new Location(vex.getWorld(), vex.getX(), vex.getY(), vex.getZ());
        vex.setAI(false);
        vex.setSilent(true);
        vex.setInvulnerable(true);
        vex.getEquipment().setItem(EquipmentSlot.HAND,  itemStack);
    }

    @Override
    public void accept(ScheduledTask scheduledTask) {
        Vex vex = this.getEntity();
        float timeInSeconds = this.tickCount / 20.0F;
        this.handleTimeline(vex, timeInSeconds);
        this.updatePosition(timeInSeconds);
        vex.teleportAsync(this.location);
        this.tickCount++;
    }

    private void handleTimeline(Vex vex, float timeInSeconds){
        World world = vex.getWorld();
        Player player = Bukkit.getPlayer(this.playerUUID);
        if (timeInSeconds >= 7.5F || player == null) {
            this.playSound(Sound.ENTITY_DRAGON_FIREBALL_EXPLODE, 3.0F, 2.0F);
            this.discard();
            return;
        }
        if (timeInSeconds == 7.0F) {
            this.spawnFirework();
        }
        if (timeInSeconds > 6.0F && tickCount % 2 == 0) {
            world.spawnParticle(Particle.FIREWORK, this.location.getX(), this.location.getY() - 1.5F, this.location.getZ(), 1, Math.random() * 0.05F, 0, Math.random() * 0.05F, 0.0F);
        } else if (timeInSeconds == 6.0F) {
            this.playSound(Sound.ENTITY_FIREWORK_ROCKET_LAUNCH, 1.5F, 1.9F, 2.0F);
        }
        if (timeInSeconds < 5.0F) {
            this.lookAtEntity(player);
        } else {
            this.lerpRot(-90.0F, this.tickCount * 30, 0.1F, 0.5F);
        }
        if (timeInSeconds >= 4.5F && !this.droppedItem) {
            this.playSound(Sound.ENTITY_SNOWBALL_THROW, 1.0F, 1.5F, 1.6F);
            this.dropItem();
            vex.swingMainHand();
        }
        if (timeInSeconds == 3.0F || timeInSeconds == 4.0F) {
            this.playSound(Sound.ENTITY_GHAST_AMBIENT, 1.0F, 1.9F, 2.0F);
        }
        if (timeInSeconds > 0.5F && timeInSeconds < 1.5F){
            this.animatePlayer(player);
        }
    }

    private void updatePosition(float time) {
        POS_ANIMATOR.update(time, this.position);
        this.location.set(
            this.spawnPos.getX() + this.position.getX(),
            this.spawnPos.getY() + this.position.getY(),
            this.spawnPos.getZ() + this.position.getZ()
        );
        this.location.setYaw((float) this.rotation.getY());
        this.location.setPitch((float) this.rotation.getX());
    }

    private void animatePlayer(Player player){
        Vex vex = this.getEntity();
        Location playerLoc = player.getLocation();
        float dirX = (float) (playerLoc.getX()-vex.getX());
        float dirY = (float) (playerLoc.getY()-vex.getY()+vex.getHeight());
        float dirZ = (float) (playerLoc.getZ()-vex.getZ());
        double xz = Math.sqrt(dirX * dirX + dirZ * dirZ);
        float yaw = (float) Math.toDegrees(Math.atan2(dirX, -dirZ));
        float pitch = (xz < 0.001) ? (dirY > 0 ? -90.0f : 90.0f) : (float) Math.toDegrees(Math.atan(dirY / xz));
        player.setRotation(MathUtils.lerpRot(player.getYaw(), yaw, 0.1F), MathUtils.lerpRot(player.getPitch(), pitch, 0.1F));
        player.setVelocity(player.getLocation().getDirection().multiply(-0.15F));
    }

    private void spawnFirework(){
        Firework firework = this.location.getWorld().spawn(this.location, Firework.class);
        firework.setSilent(true);
        FireworkMeta meta = firework.getFireworkMeta();
        meta.addEffect(FireworkEffect.builder()
                .with(FireworkEffect.Type.BALL_LARGE)
                .withFade(Color.RED)
                .withColor(Color.fromRGB(164, 221, 224),
                    Color.fromRGB(45, 63, 87))
            .build());
        firework.setFireworkMeta(meta);
        firework.detonate();
    }

    private void lookAtEntity(Entity target){
        float dirX = (float) (target.getX()-this.location.getX());
        float dirY = (float) (target.getY()-this.location.getY());
        float dirZ = (float) (target.getZ()-this.location.getZ());
        double xz = Math.sqrt(dirX * dirX + dirZ * dirZ);
        float yaw = (float) Math.toDegrees(Math.atan2(-dirX, dirZ));
        float pitch = (xz < 0.001) ? (dirY > 0 ? -90.0f : 90.0f) : (float) Math.toDegrees(Math.atan(-dirY / xz));
        this.lerpRot(pitch, yaw, 0.3F, 0.3F);
    }

    private void lerpRot(float pitch, float yaw, float pitchSpeed, float yawSpeed){
        this.rotation.setX(MathUtils.lerpRot((float) this.rotation.getX(), pitch, pitchSpeed));
        this.rotation.setY(MathUtils.lerpRot((float) this.rotation.getY(), yaw, yawSpeed));
    }

    private void dropItem(){
        if (!this.droppedItem){
            EntityEquipment equipment = this.getEntity().getEquipment();
            equipment.setItem(EquipmentSlot.HAND, null);
            Item item = this.location.getWorld().dropItem(this.location, this.itemStack);
            item.setVelocity(this.location.getDirection().multiply(0.2F));
            ItemEffectTask.run(item, new ItemEffectTask(item), null, 1, 1);
            this.droppedItem = true;
        }
    }

    private void discard(){
        if (!this.droppedItem){
            this.dropItem();
        }
        this.removeEntity();
    }

    public static void run(Location location, UUID playerUUID, ItemStack itemStack){
        Location spawnLoc = location.add(0, Y_SPAWN_OFFSET, 0);
        Vex vex = location.getWorld().spawn(spawnLoc, Vex.class);
        AngelTask task = new AngelTask(vex, playerUUID, itemStack);
        AngelTask.run(vex, task, task::discard, 1, 1);
    }
}
