package ru.astemir.test.item.impl;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.*;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.AbstractArrow;
import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityShootBowEvent;
import org.bukkit.event.inventory.CraftItemEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.CraftingInventory;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;
import ru.astemir.test.TestBowPlugin;
import ru.astemir.test.entity.task.AngelTask;
import ru.astemir.test.entity.task.TestArrowTask;
import ru.astemir.test.entity.task.EntityTask;
import ru.astemir.test.item.CustomItem;
import ru.astemir.test.utils.ComponentUtils;

import java.util.List;

public class ItemTestBow extends CustomItem {

    public ItemTestBow(String id) {
        super(id, Material.BOW, meta->{
            meta.addEnchant(Enchantment.INFINITY, 1, false);
            meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
            meta.displayName(ComponentUtils.gradient("Лук Бога", NamedTextColor.RED, NamedTextColor.YELLOW));
            meta.lore(List.of(
                ComponentUtils.text(" При использовании выпускает стрелу", NamedTextColor.GRAY),
                ComponentUtils.text(" которая постепенно набирает разгон", NamedTextColor.GRAY),
                ComponentUtils.text(" в зависимости от которого меняется урон,", NamedTextColor.GRAY),
                ComponentUtils.text(" а при попадании по блоку может даже возникнуть", NamedTextColor.GRAY),
                ComponentUtils.text(" взрыв, который разбрасывает окружающие цели.", NamedTextColor.GRAY),
                Component.empty(),
                ComponentUtils.text("\"Очень крутой лук!\"", NamedTextColor.DARK_GRAY),
                ComponentUtils.text("\"Нет, ну правда...\"", NamedTextColor.DARK_GRAY)
            ));
        });
    }

    @Override
    public void onClick(PlayerInteractEvent event) {
        if (event.getAction().isRightClick()){
            Player player = event.getPlayer();
            if (!player.getInventory().contains(Material.ARROW)) {
                player.getInventory().addItem(new ItemStack(Material.ARROW));
            }
        }
    }

    @Override
    public void onShootArrow(EntityShootBowEvent event) {
        if (event.getProjectile() instanceof AbstractArrow arrow){
            LivingEntity shooter = event.getEntity();
            Location location = shooter.getLocation();
            if (shooter instanceof Player player) {
                player.getInventory().removeItem(new ItemStack(Material.ARROW, 1));
            }
            EntityTask.run(arrow, new TestArrowTask(arrow, location.getDirection()), null, 1, 1);
        }
    }

    @Override
    public void onCraft(CraftItemEvent event) {
        HumanEntity player = event.getWhoClicked();
        CraftingInventory inventory = event.getInventory();
        World world =  player.getWorld();
        Location location = inventory.getLocation();
        if (location != null) {
            ItemStack[] matrix = inventory.getMatrix();
            for (int i = 0; i < matrix.length; i++) {
                if (matrix[i] != null) {
                    int amount = matrix[i].getAmount();
                    if (amount > 1) {
                        matrix[i].setAmount(amount - 1);
                    } else {
                        matrix[i] = null;
                    }
                }
            }
            inventory.setMatrix(matrix);
            AngelTask.run(location.toCenterLocation(), player.getUniqueId(), this.getNewItemStack());
            this.playParticleEffect(location);
            world.strikeLightningEffect(location);
            world.playSound(player.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 1.0F, 1.0F);
            player.closeInventory();
            event.setCurrentItem(null);
        }
    }

    private void playParticleEffect(Location location){
        new BukkitRunnable() {
            double phi = 0;
            public void run() {
                phi += Math.PI / 10;
                for (double t = 0; t <= 2 * Math.PI; t += Math.PI / 16) {
                    for (double y = 0; y <= 2; y += 0.4) {
                        double radius = y * 0.5;
                        double x = radius * Math.cos(t + phi);
                        double z = radius * Math.sin(t + phi);
                        double locX = location.getX()+0.5F+x;
                        double locZ = location.getZ()+0.5F+z;
                        location.getWorld().spawnParticle(Particle.FLAME, locX, location.getY(), locZ, 0, 0, 0, 0, 1);
                    }
                }
                if (phi >= Math.PI * 2) this.cancel();
            }
        }.runTaskTimer(TestBowPlugin.getInstance(), 0, 1);
    }

}
