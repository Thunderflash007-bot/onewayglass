package de.tth.giveglass;

import de.tth.giveglass.commands.GiveGlassCommand;
import de.tth.giveglass.commands.GiveGlassTabCompleter;
import de.tth.giveglass.listeners.BlockBreakListener;
import de.tth.giveglass.listeners.BlockPlaceListener;
import de.tth.giveglass.manager.GlassManager;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;

public final class GiveGlassPlugin extends JavaPlugin {

    private GlassManager glassManager;

    @Override
    public void onEnable() {
        this.glassManager = new GlassManager(this);

        PluginCommand giveGlassCommand = getCommand("giveglass");
        if (giveGlassCommand == null) {
            getLogger().warning("Command 'giveglass' is not defined in plugin.yml.");
            return;
        }

        giveGlassCommand.setExecutor(new GiveGlassCommand(glassManager));
        giveGlassCommand.setTabCompleter(new GiveGlassTabCompleter());

        getServer().getPluginManager().registerEvents(new BlockPlaceListener(glassManager), this);
        getServer().getPluginManager().registerEvents(new BlockBreakListener(glassManager), this);
    }

    @Override
    public void onDisable() {
        if (glassManager != null) {
            glassManager.cleanupAllDisplays();
        }
    }
}
