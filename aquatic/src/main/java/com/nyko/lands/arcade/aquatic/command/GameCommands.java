package com.nyko.lands.arcade.aquatic.command;

import com.nyko.lands.arcade.aquatic.arcade.arena.Arena;
import com.nyko.lands.arcade.aquatic.arcade.item.ItemList;
import com.nyko.lands.arcade.aquatic.user.User;
import com.nyko.lands.core.account.context.objects.rank.type.RankType;
import com.nyko.lands.core.api.item.Item;
import com.nyko.lands.core.arcade.room.phase.RoomPhase;
import com.nyko.lands.core.bukkit.command.structure.BukkitCommandContext;
import com.nyko.lands.core.command.CommandInheritor;
import com.nyko.lands.core.command.annotation.Command;
import com.nyko.lands.core.util.list.bukkit.BukkitUtil;
import org.bukkit.entity.Player;

public class GameCommands implements CommandInheritor {

    @Command(name = "start", rank = RankType.MOD)
    public void start(BukkitCommandContext context) {
        Player player = context.getPlayer();

        User user = (User) User.of(player.getUniqueId());

        Arena arena = user.getArena();

        if (arena.isPhase(RoomPhase.PLAYING)) {
            player.sendMessage("§cA partida já iniciou!");
            return;
        }

        arena.setPhase(RoomPhase.PLAYING);
    }

    @Command(name = "test")
    public void test(BukkitCommandContext context) {
        Player player = context.getPlayer();

        Item item = ItemList.getRandomItem();

        if (BukkitUtil.isInventoryFull(player))
            player.sendMessage("§cO seu inventário está cheio! Não há como receber itens extras.");
        else {
            player.getInventory().addItem(item);

            player.sendMessage("§aItem concedido!");
        }
    }
}
