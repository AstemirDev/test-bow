package ru.astemir.test;

import org.bukkit.NamespacedKey;
import org.bukkit.event.HandlerList;
import org.bukkit.plugin.java.JavaPlugin;
import ru.astemir.test.command.TestCommand;
import ru.astemir.test.item.ItemRegistry;

public class TestBowPlugin extends JavaPlugin {

    private static final String NAMESPACE_ID = "testbow";
    private static TestBowPlugin instance;

    @Override
    public void onEnable() {
        instance = this;
        TestCommand.register();
        ItemRegistry.INSTANCE.init(this);
    }

    @Override
    public void onDisable() {
        HandlerList.unregisterAll(this);
    }


    public static TestBowPlugin getInstance() {
        return instance;
    }

    public static NamespacedKey keyed(String id){
        return NamespacedKey.fromString(NAMESPACE_ID+":"+id);
    }
}
