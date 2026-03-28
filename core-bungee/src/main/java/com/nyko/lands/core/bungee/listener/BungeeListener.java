package com.nyko.lands.core.bungee.listener;

import com.nyko.lands.core.Constant;
import com.nyko.lands.core.sparta;
import com.nyko.lands.core.account.Account;
import com.nyko.lands.core.bungee.event.list.update.UpdateEvent;
import com.nyko.lands.core.server.Server;
import com.nyko.lands.core.server.type.ServerType;
import com.nyko.lands.core.util.list.StringUtil;
import net.md_5.bungee.api.ProxyServer;
import net.md_5.bungee.api.ServerPing;
import net.md_5.bungee.api.chat.TextComponent;
import net.md_5.bungee.api.connection.ProxiedPlayer;
import net.md_5.bungee.api.event.ProxyPingEvent;
import net.md_5.bungee.api.event.ServerConnectEvent;
import net.md_5.bungee.api.plugin.Listener;
import net.md_5.bungee.event.EventHandler;

import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public class BungeeListener implements Listener {

    private final List<String> descriptions = Arrays.asList(
            "§e§lVENHA JOGAR §b§lBEDWARS COMPETITIVO§e§l!",
            "§a§lCONFIRA AS ATUALIZAÇÕES!",
            "§c§lESPECIAL DE VOLTA: §e§lRESGATE PRÊMIOS!"
    );

    @EventHandler
    public void onUpdate(UpdateEvent event) {
        CompletableFuture.runAsync(() -> {
            /* Atualizando contador de jogadores */
            sparta.getServerData().updatePlayerCounter(ProxyServer.getInstance().getOnlineCount());

            /* Verificando contas */
            sparta.getAccountController().list().forEach(Account::checkInfos);
        });
    }

    @EventHandler
    public void motd(ProxyPingEvent event) {
        ServerPing ping = event.getResponse();

        String description = descriptions.get(sparta.RANDOM.nextInt(descriptions.size()));

        Server server = sparta.getServerData().local();

        if (server.getWhitelist().isEnabled())
            description = "§c§lEM MANUTENÇÃO!";

        ping.setDescriptionComponent(new TextComponent(
                // Header
                StringUtil.StringHelper.makeCenteredMotd(Constant.SERVER_TITLE + " §7[1.7-1.21]")
                        // Footer
                        + "\n" + StringUtil.StringHelper.makeCenteredMotd(description)
        ));

        event.setResponse(ping);
    }

    @EventHandler
    public void connect(ServerConnectEvent event) {
        if (event.getReason().equals(ServerConnectEvent.Reason.JOIN_PROXY)) {
            ProxiedPlayer proxied = event.getPlayer();

            Account account = sparta.getAccountController().of(proxied.getUniqueId());

            if (account == null) {
                event.setCancelled(true);

                proxied.disconnect(TextComponent.fromLegacyText(Constant.ACCOUNT_LOAD_FAILED_MESSAGE));
                return;
            }

            ServerType category = proxied.getPendingConnection().isOnlineMode() ? ServerType.HUB : ServerType.AUTH;

            Server server = sparta.getServerData().of(category);

            if (server == null || server.getProxyServer() == null) {
                event.setCancelled(true);

                proxied.disconnect(TextComponent.fromLegacyText(String.format(Constant.SERVER_NOT_FOUND_MESSAGE, category.getName())));
                return;
            }

            event.setTarget(server.getProxyServer());
        }
    }
}
