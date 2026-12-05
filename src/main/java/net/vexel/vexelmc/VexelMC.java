package net.vexel.vexelmc;

import net.kyori.adventure.text.Component;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.PluginCommand;
import org.bukkit.command.TabCompleter;
import org.bukkit.plugin.java.JavaPlugin;

public final class VexelMC extends JavaPlugin {

    private DataManager data;
    private AntiSpamListener antiSpam;
    private SpawnCommands spawn;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        this.data = new DataManager(this);
        this.antiSpam = new AntiSpamListener(this);
        this.spawn = new SpawnCommands(this);

        register("ta", new TitleCommand(this));
        register("offpl", new PluginToggleCommand(this, true));
        register("onpl", new PluginToggleCommand(this, false));
        register("setspwan", spawn);
        register("spwan", spawn);
        register("antispam", new AntiSpamCommand(this));
        register("vexel", new VexelCommand(this));

        getServer().getPluginManager().registerEvents(new PluginsListener(this), this);
        getServer().getPluginManager().registerEvents(antiSpam, this);
        getServer().getPluginManager().registerEvents(spawn, this);

        getLogger().info("VexelMC enabled.");
    }

    @Override
    public void onDisable() {
        if (spawn != null) {
            spawn.cancelAll();
        }
    }

    private void register(String name, CommandExecutor executor) {
        PluginCommand command = getCommand(name);
        if (command == null) {
            getLogger().severe("Command '" + name + "' is missing from plugin.yml");
            return;
        }
        command.setExecutor(executor);
        if (executor instanceof TabCompleter completer) {
            command.setTabCompleter(completer);
        }
    }

    public DataManager data() {
        return data;
    }

    public void reloadAll() {
        reloadConfig();
        data.load();
        antiSpam.reload();
    }

    /** Builds a message from config "messages.<path>" with optional {placeholder} replacements. */
    public Component msg(String path, String... replacements) {
        String text = getConfig().getString("messages." + path, "");
        for (int i = 0; i + 1 < replacements.length; i += 2) {
            text = text.replace(replacements[i], replacements[i + 1]);
        }
        return Text.color(text);
    }

    public void send(CommandSender to, String path, String... replacements) {
        String raw = getConfig().getString("messages." + path, "");
        if (raw.isEmpty()) {
            return;
        }
        to.sendMessage(msg(path, replacements));
    }
}
