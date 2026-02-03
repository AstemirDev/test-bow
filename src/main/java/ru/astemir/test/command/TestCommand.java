package ru.astemir.test.command;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.PluginCommand;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import ru.astemir.test.entity.task.AngelTask;
import ru.astemir.test.item.ItemRegistry;

public class TestCommand implements CommandExecutor {

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String @NotNull [] args) {
        if (sender instanceof Player player){
            AngelTask.run(player.getLocation().add(0,-1,0), player.getUniqueId(), ItemRegistry.TEST_BOW.getNewItemStack());
        }
        return false;
    }

    public static void register(){
        PluginCommand command = Bukkit.getPluginCommand("test_anim");
        if (command != null){
            command.setExecutor(new TestCommand());
        }
    }
}
