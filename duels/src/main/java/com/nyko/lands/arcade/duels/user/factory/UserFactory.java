package com.nyko.lands.arcade.duels.user.factory;

import com.nyko.lands.arcade.duels.arcade.Arcade;
import com.nyko.lands.core.Constant;
import com.nyko.lands.core.sparta;
import com.nyko.lands.core.arcade.route.join.Join;
import com.nyko.lands.core.member.list.duels.DuelMember;
import com.nyko.lands.core.util.list.loader.ClassLoader;
import com.nyko.lands.arcade.duels.Duels;
import com.nyko.lands.arcade.duels.arcade.arena.Arena;
import com.nyko.lands.arcade.duels.user.User;

import java.lang.reflect.Constructor;
import java.util.List;
import java.util.logging.Level;
import java.util.stream.Collectors;

public class UserFactory {

    private static final List<Class<? extends User>> userList =
            ClassLoader.getClassesForPackage(Duels.getInstance(), Constant.SOURCE_DIR + ".arcade.duels.user.factory.list")
                    .stream()
                    .filter(user -> user != null && User.class.isAssignableFrom(user))
                    .map(user -> (Class<? extends User>) user) // Faz o cast para Class<? extends User>
                    .collect(Collectors.toList());

    public static Class<? extends User> getUser(Arcade arcade) {
        return userList.stream()
                .filter(user -> user.getSimpleName().toLowerCase().startsWith(arcade.getName().toLowerCase()))
                .findFirst()
                .orElse(null);
    }

    public static void create(Arcade arcade, DuelMember member, Arena arena, Join join) {
        Class<? extends User> userClass = getUser(arcade);

        if (userClass == null) {
            instantiateDefaultUser(member, arena, join);
            return;
        }

        try {
            Constructor<? extends User> constructor = userClass.getConstructor(DuelMember.class, Arena.class, Join.class);

            constructor.newInstance(member, arena, join);
        } catch (NoSuchMethodException e) {
            sparta.getLogger().log(Level.SEVERE, "Construtor não encontrado para a classe de usuário: " + userClass.getName(), e);
            instantiateDefaultUser(member, arena, join);
        } catch (Exception e) {
            sparta.getLogger().log(Level.SEVERE, "Falha ao inicializar o usuário de " + member.getId() + " para a classe " + userClass.getName(), e);
            instantiateDefaultUser(member, arena, join);
        }
    }

    private static void instantiateDefaultUser(DuelMember member, Arena arena, Join join) {
        new User(member, arena, join);
    }
}
