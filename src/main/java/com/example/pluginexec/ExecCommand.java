package com.example.pluginexec;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.scheduler.BukkitRunnable;
import org.jetbrains.annotations.NotNull;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

public class ExecCommand implements CommandExecutor {

    private final PluginExec plugin;

    public ExecCommand(PluginExec plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command,
                             @NotNull String label, @NotNull String[] args) {
        if (!sender.hasPermission("pluginexec.exec")) {
            sender.sendMessage(ChatColor.RED + "你没有权限执行此指令");
            return true;
        }

        if (args.length == 0) {
            sender.sendMessage(ChatColor.YELLOW + "用法: /exec <命令>");
            sender.sendMessage(ChatColor.YELLOW + "示例: /exec ls -la");
            return true;
        }

        String cmd = String.join(" ", args);
        sender.sendMessage(ChatColor.AQUA + "执行: " + cmd);

        // 异步执行，避免卡主线程
        new BukkitRunnable() {
            @Override
            public void run() {
                try {
                    Process process = Runtime.getRuntime().exec(
                            new String[]{"/bin/sh", "-c", cmd});
                    process.waitFor();

                    StringBuilder output = new StringBuilder();
                    try (BufferedReader reader = new BufferedReader(
                            new InputStreamReader(process.getInputStream()))) {
                        String line;
                        while ((line = reader.readLine()) != null) {
                            output.append(line).append("\n");
                        }
                    }

                    StringBuilder error = new StringBuilder();
                    try (BufferedReader reader = new BufferedReader(
                            new InputStreamReader(process.getErrorStream()))) {
                        String line;
                        while ((line = reader.readLine()) != null) {
                            error.append(line).append("\n");
                        }
                    }

                    int exitCode = process.exitValue();

                    // 切回主线程发送消息
                    new BukkitRunnable() {
                        @Override
                        public void run() {
                            if (!output.isEmpty()) {
                                sender.sendMessage(ChatColor.GREEN + output.toString());
                            }
                            if (!error.isEmpty()) {
                                sender.sendMessage(ChatColor.RED + error.toString());
                            }
                            sender.sendMessage(ChatColor.GRAY + "退出码: " + exitCode);
                        }
                    }.runTask(plugin);

                } catch (IOException e) {
                    new BukkitRunnable() {
                        @Override
                        public void run() {
                            sender.sendMessage(ChatColor.RED + "IO 错误: " + e.getMessage());
                        }
                    }.runTask(plugin);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    new BukkitRunnable() {
                        @Override
                        public void run() {
                            sender.sendMessage(ChatColor.RED + "进程被中断");
                        }
                    }.runTask(plugin);
                }
            }
        }.runTaskAsynchronously(plugin);

        return true;
    }
}
