package com.yunexal.proxy;

import com.google.inject.Inject;
import com.velocitypowered.api.command.CommandMeta;
import com.velocitypowered.api.command.SimpleCommand;
import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.proxy.ProxyInitializeEvent;
import com.velocitypowered.api.plugin.Plugin;
import com.velocitypowered.api.proxy.Player;
import com.velocitypowered.api.proxy.ProxyServer;
import com.velocitypowered.api.proxy.server.RegisteredServer;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextColor;
import org.slf4j.Logger;

import java.util.Optional;

/**
 * Velocity proxy helper registering /hub and /lobby shortcuts to hub1.
 */
@Plugin(
        id = "yunexalvelocity",
        name = "YunexalVelocity",
        version = "1.0.0",
        description = "Quick /hub and /lobby routing for Yunexal Network"
)
public final class YunexalVelocity {

    private static final String HUB_SERVER = "hub1";
    private static final TextColor CYAN = TextColor.color(0x00F0FF);
    private static final TextColor GREEN = TextColor.color(0x3FB950);
    private static final TextColor RED = TextColor.color(0xF85149);

    private final ProxyServer server;
    private final Logger logger;

    @Inject
    public YunexalVelocity(ProxyServer server, Logger logger) {
        this.server = server;
        this.logger = logger;
    }

    @Subscribe
    public void onProxyInitialize(ProxyInitializeEvent event) {
        CommandMeta meta = server.getCommandManager()
                .metaBuilder("hub")
                .aliases("lobby")
                .plugin(this)
                .build();
        server.getCommandManager().register(meta, new HubCommand());
        logger.info("YunexalVelocity активовано: зареєстровано /hub та /lobby -> {}", HUB_SERVER);
    }

    private final class HubCommand implements SimpleCommand {
        @Override
        public void execute(Invocation invocation) {
            if (!(invocation.source() instanceof Player player)) {
                invocation.source().sendMessage(Component.text("Команда доступна лише для гравців.", RED));
                return;
            }

            boolean alreadyInHub = player.getCurrentServer()
                    .map(conn -> conn.getServerInfo().getName().equalsIgnoreCase(HUB_SERVER))
                    .orElse(false);

            if (alreadyInHub) {
                player.sendMessage(Component.text("Ви вже перебуваєте в хабі.", CYAN));
                return;
            }

            Optional<RegisteredServer> hub = server.getServer(HUB_SERVER);
            if (hub.isEmpty()) {
                player.sendMessage(Component.text("Сервер хабу наразі недоступний.", RED));
                return;
            }

            player.sendMessage(Component.text("Переміщення до хабу...", GREEN));
            player.createConnectionRequest(hub.get()).fireAndForget();
        }
    }
}
