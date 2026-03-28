package com.nyko.lands.auth.user;

import com.nyko.lands.auth.menu.CaptchaMenu;
import com.nyko.lands.core.Constant;
import com.nyko.lands.core.sparta;
import com.nyko.lands.core.account.Account;
import com.nyko.lands.core.account.context.objects.auth.state.AuthState;
import com.nyko.lands.core.account.context.objects.tag.Tag;
import com.nyko.lands.core.arcade.route.join.Join;
import com.nyko.lands.core.bukkit.api.sidebar.Sidebar;
import com.nyko.lands.core.bukkit.manager.list.TagManager;
import com.nyko.lands.core.bukkit.user.UserModel;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.entity.Player;

import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Getter
@Setter
public class User extends UserModel {

    private boolean captcha = true, locked = true;

    private int totalAttempts = 3;
    private long startTime;

    public User(UUID id) {
        super(id, Join.PLAYER);

        this.startTime = System.currentTimeMillis();

        setTag(Tag.MASKED);
    }

    @Override
    public void handle() {
        Account account = getAccount();

        Player player = account.player();

        // Configurar sidebar
        Sidebar sidebar = new Sidebar(player, Constant.SERVER_TITLE);

        sidebar.setAnimated(false);

        sidebar.clear();
        sidebar.blankRow();

        boolean pendent = account.isAuthState(AuthState.PENDENT);

        sidebar.addRow("info", "§7" + (pendent ? "Este é o início de sua" : "Bem-vindo de volta,"));
        sidebar.addRow("info2", pendent ? "§7jornada no " + Constant.SERVER_NAME + "." : "§f" + account.getName());

        sidebar.blankRow();
        sidebar.addRow("info3", "§a" + (pendent ? "Crie uma conta para" : "Faça login para ter"));
        sidebar.addRow("info4", "§a" + (pendent ? "jogar no servidor" : "acesso ao servidor") + ".");

        sidebar.blankRow();
        sidebar.addWebsiteRow();

        sidebar.display();
        TagManager.updateTag(account);

        setSidebar(sidebar);

        // Abrir menu de verificação
        sparta.getPlatform().runSync(() -> new CaptchaMenu(account.player()).handle(), 10);

        account.send("§eResolva a verificação de segurança para acessar o servidor.");
    }

    public long getEndTime() {
        return startTime + TimeUnit.SECONDS.toMillis(20);
    }

    public void resetTime() {
        this.startTime = System.currentTimeMillis();
    }
}
