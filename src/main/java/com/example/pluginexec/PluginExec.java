package com.example.pluginexec;

import org.bukkit.plugin.java.JavaPlugin;

public final class PluginExec extends JavaPlugin {

    @Override
    public void onEnable() {
        getCommand("exec").setExecutor(new ExecCommand(this));
        getLogger().info("PluginExec 已加载，可以使用 /exec <命令>");
    }
}
