package com.nyko.lands.core.bukkit.service.redis.listener;

import com.nyko.lands.core.Constant;
import com.nyko.lands.core.sparta;
import com.nyko.lands.core.account.Account;
import com.nyko.lands.core.account.context.objects.rank.Rank;
import com.nyko.lands.core.account.context.objects.tag.Tag;
import com.nyko.lands.core.api.skin.Skin;
import com.nyko.lands.core.api.skin.library.SkinLibrary;
import com.nyko.lands.core.arcade.ArcadeHolder;
import com.nyko.lands.core.arcade.category.ArcadeCategory;
import com.nyko.lands.core.arcade.room.Room;
import com.nyko.lands.core.arcade.room.event.ArenaSearchedEvent;
import com.nyko.lands.core.arcade.room.map.Map;
import com.nyko.lands.core.arcade.room.slot.Slot;
import com.nyko.lands.core.arcade.room.type.Type;
import com.nyko.lands.core.arcade.route.ArcadeRouteContext;
import com.nyko.lands.core.backend.database.redis.message.types.account.*;
import com.nyko.lands.core.backend.database.redis.message.types.route.RoomInfoMessage;
import com.nyko.lands.core.backend.database.redis.message.types.route.RoomRequestMessage;
import com.nyko.lands.core.backend.database.redis.message.types.route.arcade.ArenaPartyWarpMessage;
import com.nyko.lands.core.backend.database.redis.message.types.route.arcade.ArenaSearchMessage;
import com.nyko.lands.core.backend.database.redis.message.types.route.arcade.ArenaStatsMessage;
import com.nyko.lands.core.bukkit.BukkitCore;
import com.nyko.lands.core.bukkit.api.option.ServerOptions;
import com.nyko.lands.core.bukkit.api.protocol.ProtocolHandler;
import com.nyko.lands.core.bukkit.api.vanish.Vanish;
import com.nyko.lands.core.bukkit.event.type.account.*;
import com.nyko.lands.core.bukkit.event.type.player.PlayerArenaWarpEvent;
import com.nyko.lands.core.bukkit.event.type.server.ServerRedisMessageEvent;
import com.nyko.lands.core.bukkit.manager.list.TagManager;
import com.nyko.lands.core.bukkit.menu.account.friend.*;
import com.nyko.lands.core.bukkit.menu.account.history.HistoryMenu;
import com.nyko.lands.core.bukkit.menu.server.party.PartyMenu;
import com.nyko.lands.core.server.Server;
import com.nyko.lands.core.util.list.ReflectionUtil;
import com.google.gson.JsonObject;
import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

import java.lang.reflect.Field;
import java.util.List;
import java.util.UUID;
import java.util.logging.Level;

public class RedisListener implements Listener {

    @EventHandler
    public void onServerRedisMessage(ServerRedisMessageEvent event) {
        String channel = event.getChannel();

        JsonObject json = event.getJson();

        if (json == null) {
            sparta.getLogger().severe("Não foi possível recolher os dados do canal " + channel + ".");
            return;
        }

        switch (channel.toLowerCase()) {
            case Constant.REDIS_ACCOUNT_UPDATE_CHANNEL: {
                AccountUpdateMessage message = sparta.GSON.fromJson(json, AccountUpdateMessage.class);

                if (message == null) return;

                Account account = message.getAccount();

                if (account == null) return;

                try {
                    Field field = ReflectionUtil.getField(Account.class, message.getField());

                    Object old = field.get(account), value = sparta.GSON.fromJson(message.getValue(), field.getGenericType());

                    field.set(account, value);

                    new AccountRefreshEvent(account, field, old, value).call();
                } catch (Exception e) {
                    account.send("§cNão foi possível atualizar as suas informações!");

                    sparta.getLogger().log(Level.WARNING, "Não foi possível atualizar as informações de " + account.getName(), e);
                }
                break;
            }

            case Constant.REDIS_ARENA_SEARCH_CHANNEL: {
                ArenaSearchMessage message = sparta.GSON.fromJson(json, ArenaSearchMessage.class);

                if (message == null) return;

                ArcadeRouteContext route = message.getRoute();

                if (!route.isValid()) {
                    sparta.getLogger().warning("[AS] Não foi possível buscar a arena para " + message.getSender() + ". Rota inválida!");
                    return;
                }

                ArcadeCategory category = route.getArcade();

                Account account = sparta.getAccountData().of(message.getSender());

                if (account == null) {
                    sparta.getLogger().warning("[AS] Não foi possível buscar a arena para " + message.getSender() + ". Jogador não encontrado!");
                    return;
                }

                List<Server> serverList = sparta.getServerData().getServerList(server -> server.getType().equals(category.getServer()));

                Server server = serverList.stream().findFirst().orElse(null);

                if (server == null) {
                    account.sendGlobal(String.format(Constant.SERVER_NOT_FOUND_MESSAGE, category.getServer().getName()));
                    return;
                }

                if (!server.getType().equals(sparta.getServerType())) return;

                ArcadeHolder arcade = BukkitCore.getManager().getArcade().read(route.getArcade());

                if (arcade == null) {
                    sparta.getLogger().warning("[AS] Não foi possível buscar a arena para " + account.getNickname() + ". Jogo não encontrado!");

                    new ArenaStatsMessage(message.getSender(), ArenaStatsMessage.RequestStatus.NOT_FOUND).send();
                    return;
                }

                Room arena = arcade.findBestArena(account.getId(), route);

                new ArenaStatsMessage(message.getSender(), ArenaStatsMessage.RequestStatus.SEARCHING).send();

                if (arena == null) {
                    sparta.getLogger().warning("[AS] Não foi possível buscar a arena para " + account.getNickname() + ". Arena não encontrada!");

                    new ArenaStatsMessage(message.getSender(), ArenaStatsMessage.RequestStatus.NOT_FOUND).send();
                    return;
                }

                ArenaStatsMessage stats = new ArenaStatsMessage(message.getSender(), ArenaStatsMessage.RequestStatus.SENDING);

                stats.setIdentifier(arena.getIdentifier());
                stats.send();

                new ArenaSearchedEvent(account, arena, route).callEvent();

                break;
            }

            case Constant.REDIS_ARENA_PARTY_LIST_CHANNEL: {
                AccountPartyListMessage message = sparta.GSON.fromJson(json, AccountPartyListMessage.class);

                if (message == null) return;

                Player player = Bukkit.getPlayer(message.getSender());

                if (player != null)
                    new PartyMenu(player).handle();
                break;
            }

            case Constant.REDIS_ARENA_PARTY_WARP_CHANNEL: {
                ArenaPartyWarpMessage message = sparta.GSON.fromJson(json, ArenaPartyWarpMessage.class);

                if (message == null) return;

                Account receiver = message.getReceiver();

                ArcadeRouteContext route = message.getRoute();

                if (!receiver.inServer(route.getArcade().getServer())) {
                    sparta.getLogger().warning("Servidor não é igual.");
                    return;
                }

                ArcadeHolder arcade = BukkitCore.getManager().getArcade().read(route.getArcade());

                if (arcade == null) {
                    sparta.getLogger().warning("Não foi possível encontrar o jogo solicitado.");
                    return;
                }

                Room arena = arcade.findBestArena(receiver.getId(), route);

                if (arena == null) {
                    sparta.getLogger().info("Não foi possível encontrar a arena desejada.");
                    return;
                }

                new PlayerArenaWarpEvent(receiver.player(), arena).call();
                break;
            }

            case Constant.REDIS_ACCOUNT_VANISH_CHANNEL: {
                AccountVanishMessage message = sparta.GSON.fromJson(json, AccountVanishMessage.class);

                if (message == null) return;

                Player player = Bukkit.getPlayer(message.getId());

                if (player != null)
                    sparta.getPlatform().runSync(() -> Vanish.handle(player));

                break;
            }

            case Constant.REDIS_ACCOUNT_RANK_UPDATE_CHANNEL: {
                UUID id = UUID.fromString(json.get("id").getAsString());

                Rank rank = sparta.GSON.fromJson(json.get("rank").getAsString(), Rank.class);

                Account account = sparta.getAccountData().of(id);

                if (account == null) return;

                new AccountRankUpdateEvent(account, rank).call();
                break;
            }

            case Constant.REDIS_ACCOUNT_FRIEND_MENU_CHANNEL: {
                AccountFriendMessage message = sparta.GSON.fromJson(json, AccountFriendMessage.class);

                if (message == null) return;

                Player sender = Bukkit.getPlayer(message.getSender());

                if (sender == null) return;

                AccountFriendMessage.FriendMenuType type = message.getType();

                switch (type) {
                    case INFO: {
                        new FriendInfoMenu(sender, message.getFriend(), null).handle();
                        break;
                    }
                    case LIST: {
                        new FriendMenu(sender, null).handle();
                        break;
                    }
                }

                break;
            }

            case Constant.REDIS_ACCOUNT_CLAN_CHANGE_CHANNEL: {
                AccountClanChangeMessage message = sparta.GSON.fromJson(json, AccountClanChangeMessage.class);

                if (message == null) return;

                Account account = message.getAccount();

                if (account == null || !account.isOnline()) return;

                new AccountClanChangeEvent(account).call();
                break;
            }

            case Constant.REDIS_ACCOUNT_PUNISHMENTS_CHANNEL: {
                AccountPunishmentsMessage message = sparta.GSON.fromJson(json, AccountPunishmentsMessage.class);

                if (message == null) return;

                Player viewer = Bukkit.getPlayer(message.getViewer());

                if (viewer == null) return;

                Account target = sparta.getAccountData().of(message.getTarget());

                if (target == null) {
                    viewer.sendMessage("§cNão foi possível encontrar os dados do alvo.");
                    return;
                }

                new HistoryMenu(viewer, target, message.getCategory()).handle();
                break;
            }

            case Constant.REDIS_ACCOUNT_NICK_CHANGE_CHANNEL: {
                AccountNickChangeMessage message = sparta.GSON.fromJson(json, AccountNickChangeMessage.class);

                if (message == null) return;

                Account account = message.getAccount();

                Player player = account.player();
                if (player == null) return;

                String nickname = message.getNickname();

                boolean itsNotReset = !account.getName().equalsIgnoreCase(nickname);

                Skin skin = itsNotReset ? SkinLibrary.random() : account.getDefaultProfileSkin();

                account.setSkin(skin);

                /* Enviando Protocolos */
                if (ServerOptions.CHANGE_SKIN_AND_TAG_IN_FAKE)
                    ProtocolHandler.changePlayerSkin(player, skin, false);

                if (ServerOptions.CHANGE_SKIN_AND_TAG_IN_FAKE)
                    account.setTag(itsNotReset ? Tag.MEMBER : account.getDefaultTag());

                ProtocolHandler.changePlayerName(player, nickname);

                sparta.getPlatform().runSync(() -> TagManager.updateTag(account), 10);

                account.send(itsNotReset ? "§aAlteração concluída! O seu nome foi alterado." : "§eVocê voltou para o seu nome original.");
                account.sound(Sound.NOTE_PLING);

                break;
            }

            case Constant.REDIS_ACCOUNT_SKIN_RESET_CHANNEL: {
                AccountSkinResetMessage message = sparta.GSON.fromJson(json, AccountSkinResetMessage.class);

                if (message == null) return;

                Account account = message.getAccount();

                if (account == null) return;

                account.setDefaultProfileSkin();

                break;
            }

            // Gerar nova sala no Arcade
            case Constant.REDIS_ROOM_REQUEST_CHANNEL: {
                RoomRequestMessage message = sparta.GSON.fromJson(json, RoomRequestMessage.class);

                if (message == null) return;

                ArcadeCategory arcade = message.getArcade();

                // Servidor de jogos não é o mesmo que foi solicitado
                if (!arcade.getServer().equals(sparta.getServerType())) return;

                ArcadeHolder game = BukkitCore.getManager().getArcade().read(arcade);

                if (game == null) {
                    new RoomInfoMessage(message.getRequester(), RoomInfoMessage.InfoType.GAME_NOT_FOUND, null, null, null, null, 0).send();
                    return;
                }

                Slot slot = message.getSlot();

                Map map = game.getMap(message.getMapId());

                if (map == null) {
                    new RoomInfoMessage(message.getRequester(), RoomInfoMessage.InfoType.UNKNOWN_ERROR, null, null, null, null, 0).send();
                    return;
                }

                Type mode = message.getType();

                Room room = game.setupRoom(map, slot, mode);

                if (room == null) {
                    new RoomInfoMessage(message.getRequester(), RoomInfoMessage.InfoType.UNKNOWN_ERROR, null, null, null, null, 0).send();
                    return;
                }

                new RoomInfoMessage(message.getRequester(), RoomInfoMessage.InfoType.DONE, room.getIdentifier(), arcade, slot, mode, map.getId()).send();

                sparta.getPlatform().runSync(() -> {
                    if (room.getWorld() == null) {
                        new RoomInfoMessage(message.getRequester(), RoomInfoMessage.InfoType.UNKNOWN_ERROR, null, null, null, null, 0).send();
                        return;
                    }

                    room.getProperties().putAll(message.getProperties());

                    // Configurando sala
                    room.loadConfigurations();

                    new RoomInfoMessage(message.getRequester(), RoomInfoMessage.InfoType.SENDING_TO, room.getIdentifier(), arcade, slot, mode, map.getId()).send();

                }, 20L);

                break;
            }
        }
    }
}
