package com.nyko.lands.core.bukkit.command.single;

import com.nyko.lands.core.account.Account;
import com.nyko.lands.core.api.viewer.MenuViewer;
import com.nyko.lands.core.bukkit.command.structure.BukkitCommandContext;
import com.nyko.lands.core.bukkit.menu.server.arcade.viewer.ViewerMenu;
import com.nyko.lands.core.command.CommandInheritor;
import com.nyko.lands.core.command.annotation.Command;

public class MenuViewerCommand implements CommandInheritor {

    @Command(name = "mvw")
    public void menuViewer(BukkitCommandContext context) {
        Account account = context.getAccount();

        String[] args = context.getArgs();

        if (args.length == 0) {
            account.send("§cUso: /" + context.getLabel() + " (id).");
            return;
        }

//        if (args[0].equalsIgnoreCase("test")) {
//            MenuViewer viewer = new MenuViewer(account.getNickname(),
//                    Constant.DUELS_SIMULATOR_BASE64,
//                    "Simulator 1v1",
//                    18.5);
//
//            TextComponent text = new TextComponent("§aInventário gerado! ID: §f" + viewer.getId());
//            text.setClickEvent(new ClickEvent(ClickEvent.Action.SUGGEST_COMMAND, "/mvw " + viewer.getId()));
//
//            account.send(text);
//            return;
//        }

        MenuViewer viewer = MenuViewer.of(args[0]);

        if (viewer == null) {
            account.send("§cO ID informado não foi encontrado.");
            return;
        }

        new ViewerMenu(context.getPlayer(), viewer).handle();
    }
}
