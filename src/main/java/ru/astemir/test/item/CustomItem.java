package ru.astemir.test.item;

import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Entity;
import org.bukkit.event.entity.EntityShootBowEvent;
import org.bukkit.event.inventory.CraftItemEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.ShapedRecipe;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import ru.astemir.test.TestBowPlugin;

import java.util.function.Consumer;

public class CustomItem {

    private static final NamespacedKey ID = TestBowPlugin.keyed("id");

    private final NamespacedKey id;
    private final ItemStack itemStack;

    public CustomItem(String id, Material material, Consumer<ItemMeta> setupMeta) {
        this.id = TestBowPlugin.keyed(id);
        this.itemStack = makeItem(id, material, setupMeta);
    }

    public void onClick(PlayerInteractEvent event) {}

    public void onShootArrow(EntityShootBowEvent event){}

    public void onCraft(CraftItemEvent event){}

    public boolean isItem(ItemStack itemStack){
        if (itemStack.getType() != this.itemStack.getType()){
            return false;
        }
        ItemMeta itemMeta = itemStack.getItemMeta();
        PersistentDataContainer persistentDataContainer = itemMeta.getPersistentDataContainer();
        return persistentDataContainer.has(ID, PersistentDataType.STRING);
    }

    public NamespacedKey getId() {
        return id;
    }

    public ItemStack getItemStack() {
        return itemStack;
    }

    public ItemStack getNewItemStack() {
        return new ItemStack(this.itemStack);
    }

    private static ItemStack makeItem(String id, Material material, Consumer<ItemMeta> setupMeta){
        ItemStack itemStack = new ItemStack(material);
        ItemMeta meta = itemStack.getItemMeta();
        PersistentDataContainer dataContainer = meta.getPersistentDataContainer();
        dataContainer.set(ID, PersistentDataType.STRING, id);
        setupMeta.accept(meta);
        itemStack.setItemMeta(meta);
        return itemStack;
    }
}
