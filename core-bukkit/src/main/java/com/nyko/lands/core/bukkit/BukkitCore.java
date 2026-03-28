package com.nyko.lands.core.bukkit;

import com.nyko.lands.core.Constant;
import com.nyko.lands.core.sparta;
import com.nyko.lands.core.account.Account;
import com.nyko.lands.core.backend.database.redis.listener.RedisListener;
import com.nyko.lands.core.bukkit.api.permission.regex.RegexPermissions;
import com.nyko.lands.core.bukkit.command.structure.BukkitCommandHandler;
import com.nyko.lands.core.bukkit.listener.handler.ListenerHandler;
import com.nyko.lands.core.bukkit.manager.Manager;
import com.nyko.lands.core.bukkit.manager.list.TaskManager;
import com.nyko.lands.core.bukkit.server.BukkitServer;
import com.nyko.lands.core.bukkit.service.filter.BukkitLogFilter;
import com.nyko.lands.core.bukkit.service.packet.PacketHook;
import com.nyko.lands.core.bukkit.service.redis.BukkitRedis;
import com.nyko.lands.core.server.type.ServerType;
import com.nyko.lands.core.util.list.bukkit.BukkitUtil;
import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;
import org.spigotmc.SpigotConstant;

import java.util.concurrent.CompletableFuture;

public class BukkitCore extends JavaPlugin {

    @Getter
    private static BukkitCore instance;

    @Getter
    private static Manager manager;

    @Getter
    private RegexPermissions permissions;

    private final String[] COMMANDS_TO_DISABLE = new String[]{
            "minecraft:",
            "icanhasbukkit", "?", "about", "help", "ban", "ban-ip", "banlist", "clear", "deop",
            "op", "difficulty", "effect", "enchant", "kick", "list", "me", "say", "gamerule",
            "scoreboard", "seed", "spawnpoint", "spreadplayers", "summon", "tell", "tellraw", "testfor",
            "testforblocks", "weather", "xp", "reload", "rl", "worldborder", "achievement",
            "blockdata", "clone", "defaultgamemode", "entitydata", "execute", "fill", "gamemode",
            "pardon", "pardon-ip", "replaceitem", "setidletimeout", "testforblock", "title",
            "trigger", "viaver", "ps", "holograms", "hd", "holo", "hologram", "restart", "filter",
            "packetlog", "?", "minecraft:gamerule", "minecraft:gm", "minecraft:gr",
            "minecraft:kill", "minecraft:pl", "minecraft:plugin", "minecraft:plugins", "minecraft:save-all",
            "give", "minecraft:give", "minecraft:list", "minecraft:save-off", "minecraft:save-on", "minecraft:setblock", "minecraft:setworldspawn",
            "minecraft:time", "ver", "version", "minecraft:stop",
            "minecraft:ver", "minecraft:version", "minecraft:playsound", "playsound", "particle", "minecraft:particle",
            "packet", "packet_filter", "pl", "plugin", "plugins", "list", "minecraft:list",
            "protocol", "protocollib:packet", "protocollib:packet_filter", "protocollib:protocol",
            "viaversion:viaversion", "viaversion", "viaversion:vvbukkit", "vvbukkit", "save-on", "save-off", "setblock",
            "setworldspawn", "kill", "minecraft:tp", "swm"
    };

    @Override
    public void onLoad() {
        getLogger().info("Iniciando Bukkit...");

        instance = this;
        sparta.setJavaPlugin(this);

        new BukkitLogFilter().registerFilter();

        /* Configurando Spigot Customizado */
        SpigotConstant.SERVER_TITLE = Constant.SERVER_TITLE;
        SpigotConstant.SERVER_SUPPORT_URL = Constant.SERVER_DISCORD;

        sparta.load(new BukkitPlatform(this), new BukkitServer(), getLogger());
    }

    @Override
    public void onEnable() {
        manager = new Manager();

        sparta.getServerData().start(Bukkit.getMaxPlayers());

        CompletableFuture.runAsync(() -> new RedisListener(new BukkitRedis(), Constant.REDIS_CHANNELS).load());

        // Desativando comandos do Minecraft
        sparta.getPlatform().runSync(() -> BukkitUtil.removeCommand(this, COMMANDS_TO_DISABLE), 3L);

        new BukkitCommandHandler(this).handle(Constant.SOURCE_DIR + ".core.bukkit.command");
        new ListenerHandler(this).handle(Constant.SOURCE_DIR + ".core.bukkit");

        TaskManager.handle(this, Constant.SOURCE_DIR + ".core.bukkit.service.task.list");

        new PacketHook(this).handle();

        this.permissions = new RegexPermissions();

        getLogger().info("Bukkit iniciado com sucesso.");
    }

    @Override
    public void onDisable() {
        this.permissions.onDisable();

        // Redirecionar os jogadores para o Lobby
        if (!sparta.getServerType().equals(ServerType.HUB))
            sparta.getAccountController().list().forEach(Account::redirectToHub);

        if (sparta.getServerType().isArcade())
            manager.getArcade().unload();

        TaskManager.unloadTasks();

        sparta.unload();
    }
}
