package ru.astemir.test.entity.task;

import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.World;
import org.bukkit.entity.Item;
import org.bukkit.inventory.ItemStack;

public class ItemEffectTask extends EntityTask<Item> {

    public ItemEffectTask(Item item) {
        super(item);
        ItemStack itemStack = item.getItemStack();
        item.setGlowing(true);
        item.customName(itemStack.displayName());
        item.setCustomNameVisible(true);
        item.setPickupDelay(0);
    }

    @Override
    public void accept(ScheduledTask scheduledTask) {
        Item item = this.getEntity();
        World world = item.getWorld();
        Location location = item.getLocation();
        int ticksLived = item.getTicksLived();
        if (ticksLived % 4 == 0) {
            world.spawnParticle(Particle.FLAME, location.getX(), location.getY() + 0.25F, location.getZ(), 1, 0.1F, 0.1F, 0.1F, 0.0F);
        }
        if (ticksLived % 8 == 0) {
            world.spawnParticle(Particle.TOTEM_OF_UNDYING, location.getX(), location.getY() + 0.25F, location.getZ(), 1, 0.1F, 0.1F, 0.1F, 0.0F);
        }
    }
}
