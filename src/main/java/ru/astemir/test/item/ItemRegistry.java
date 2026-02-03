package ru.astemir.test.item;

import com.destroystokyo.paper.event.player.PlayerReadyArrowEvent;
import com.destroystokyo.paper.event.server.ServerTickEndEvent;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityInteractEvent;
import org.bukkit.event.entity.EntityShootBowEvent;
import org.bukkit.event.inventory.CraftItemEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.ShapedRecipe;
import org.bukkit.plugin.Plugin;
import ru.astemir.test.item.impl.ItemTestBow;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

public enum ItemRegistry implements Listener {

    INSTANCE;

    private static final Set<CustomItem> registry = new HashSet<>();

    public static final ItemTestBow TEST_BOW = registerItem(new ItemTestBow("test_bow"));

    public void init(Plugin plugin){
        Bukkit.addRecipe(makeShapedRecipe(TEST_BOW, "0S ", "0 S", "0S ")
                .setIngredient('S', Material.STICK)
                .setIngredient('0', Material.FEATHER));
        Bukkit.getPluginManager().registerEvents(this, plugin);
    }

    @EventHandler
    public void onItemBowUse(EntityShootBowEvent event){
        getCustomItem(event.getBow()).ifPresent(item->item.onShootArrow(event));
    }

    @EventHandler
    public void onClickWithItem(PlayerInteractEvent event){
        getCustomItem(event.getItem()).ifPresent(item->item.onClick(event));
    }

    @EventHandler
    public void onItemCraft(CraftItemEvent event){
        getCustomItem(event.getCurrentItem()).ifPresent(item->item.onCraft(event));
    }

    static <T extends CustomItem> T registerItem(T item){
        registry.add(item);
        return item;
    }

    static Optional<CustomItem> getCustomItem(ItemStack itemStack){
        if (itemStack == null) return Optional.empty();
        for (CustomItem customItem : registry) {
            if (customItem.isItem(itemStack)){
                return Optional.of(customItem);
            }
        }
        return Optional.empty();
    }

    private static ShapedRecipe makeShapedRecipe(CustomItem item, String... lines){
        return new ShapedRecipe(item.getId(), item.getItemStack()).shape(lines);
    }
}
