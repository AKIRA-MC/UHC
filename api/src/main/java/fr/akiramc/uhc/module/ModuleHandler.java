package fr.akiramc.uhc.module;

import fr.akiramc.uhc.module.event.ModuleEvent;
import fr.akiramc.uhc.module.pack.ModulePack;
import fr.akiramc.uhc.module.role.Role;
import fr.akiramc.uhc.module.timer.ModuleTimer;
import org.bukkit.entity.Player;

import java.util.List;

public interface ModuleHandler {
    void registerModule(Module module);

    Module getCurrentModule();

    Object getOtherCommands();

    List<ModuleTimer> getTimers();

    void registerTimer(ModuleTimer timer);

    void registerOtherCommands(Object object);

    <T extends ModuleTimer> T getTimer(Class<T> timer);

    List<ModuleEvent> getEvents();

    void registerEvent(ModuleEvent event);

    <T extends ModuleEvent> T getEvent(Class<T> event);

    void sendRoleDescription(Player player, Role role);

    void registerPack(ModulePack pack);

    ModulePack getPack();
}
