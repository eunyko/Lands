package com.nyko.lands.arcade.pvp.user.factory.list;

import com.nyko.lands.arcade.pvp.arcade.arena.Arena;
import com.nyko.lands.arcade.pvp.user.User;
import com.nyko.lands.core.sparta;
import com.nyko.lands.core.arcade.route.join.Join;
import com.nyko.lands.core.member.list.pvp.PvPMember;
import com.nyko.lands.core.member.list.pvp.stats.list.LavaStats;
import org.bukkit.entity.Player;

public class LavaUser extends User {

    public LavaUser(PvPMember member, Arena arena, Join join) {
        super(member, arena, join);
    }

    public void conclude(LavaStats.LavaLevel level) {
        Player player = getAccount().player();

        PvPMember member = getMember();

        LavaStats stats = member.getLavaStats();

        int xp = sparta.RANDOM.ints(15, 35).findFirst().orElse(15),
                coins = sparta.RANDOM.ints(70, 150).findFirst().orElse(70);

        stats.incrementLevel(level);
        member.updateStats(member.getPvPStats());

        member.addEloXp(xp);
        member.addCoins(coins);

        player.sendMessage(new String[]{
                "§aO nível " + level.getColoredName() + "§a foi concluído.",
                "§b+" + xp + " XP's",
                "§6+" + coins + " Coins"});

        getArena().spawn(player);
    }
}
