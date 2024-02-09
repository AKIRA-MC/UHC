package fr.akiramc.uhc.module;

import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.command.EngineCommandHandler;
import fr.akiramc.shared.API;
import fr.akiramc.shared.protocol.ProtocolHandler;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.configuration.mongo.adapters.RoleTypeAdapter;
import fr.akiramc.uhc.module.camp.Camp;
import fr.akiramc.uhc.module.command.ModuleCommand;
import fr.akiramc.uhc.module.command.type.CampTypeAdapter;
import fr.akiramc.uhc.module.event.ModuleEvent;
import fr.akiramc.uhc.module.listener.PowerListener;
import fr.akiramc.uhc.module.overrider.GameCommandOverrider;
import fr.akiramc.uhc.module.power.Power;
import fr.akiramc.uhc.module.power.defaults.CommandPower;
import fr.akiramc.uhc.module.power.defaults.ItemPower;
import fr.akiramc.uhc.module.role.QuickRoleInfo;
import fr.akiramc.uhc.module.role.Role;
import fr.akiramc.uhc.module.timer.ModuleTimer;
import lombok.Getter;
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.chat.ComponentBuilder;
import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.PluginManager;

import java.util.ArrayList;
import java.util.List;

import static fr.akiramc.uhc.utils.GlobalUtils.formatLine;

@Getter
public class EngineModuleHandler implements ModuleHandler {
    private final GameEngine gameEngine;

    private final List<ModuleTimer> timers = new ArrayList<>();
    private final List<ModuleEvent> events = new ArrayList<>();

    private Object otherCommands;
    private Module currentModule;

    public EngineModuleHandler(GameEngine gameEngine) {
        this.gameEngine = gameEngine;
    }

    @Override
    public void registerModule(Module module) {
        if (currentModule != null) {
            throw new UnsupportedOperationException("Module already registered");
        }

        this.currentModule = module;

        PluginManager pluginManager = gameEngine.getServer().getPluginManager();
        pluginManager.registerEvents(new PowerListener(gameEngine, gameEngine.getGameHandler(), gameEngine.getProfileHandler()), gameEngine);

        ProtocolHandler protocolHandler = API.getProtocolHandler();
        protocolHandler.registerTypeAdapter(QuickRoleInfo.class, new RoleTypeAdapter(gameEngine));

        EngineCommandHandler commandHandler = BukkitEngine.getInstance().getCommandHandler();

        commandHandler.registerSubCommandOverrider(new GameCommandOverrider(gameEngine));

        // disable plugin if no module is loaded
        Bukkit.getScheduler().runTaskLater(gameEngine, () -> {
            try {
                String commandPrefix = module.getCommandPrefix();
                commandHandler.getNonFixedCommands().put("module", commandPrefix);

                if (otherCommands != null) {
                    commandHandler.getNonFixedObjects().put("module", otherCommands);
                    commandHandler.registerCommands(otherCommands);
                }

                ModuleCommand moduleCommand = new ModuleCommand(gameEngine);
                commandHandler.registerCommandWithSubCommands(moduleCommand);
                commandHandler.registerCommands(moduleCommand);

                commandHandler.registerType(new CampTypeAdapter(gameEngine, module), Camp.class);
            } catch (NullPointerException ignored) {
                API.getLogger().severe("Il semblerait qu'aucun module n'est chargé. Veuillez vérifier que le module " +
                        "se charge après le plugin UHC.");
                gameEngine.getServer().shutdown();
            }
        }, 5L);

        // update saved configurations
        gameEngine.getConfigurationHandler().loadSavedConfiguration();
    }

    @Override
    public void registerTimer(ModuleTimer timer) {
        if (currentModule == null) {
            throw new UnsupportedOperationException("No module registered");
        }

        if (timers.contains(timer)) {
            throw new UnsupportedOperationException("Timer already registered");
        }

        timers.add(timer);
    }

    @Override
    public void registerOtherCommands(Object object) {
        this.otherCommands = object;
    }

    @Override
    public <T extends ModuleTimer> T getTimer(Class<T> timer) {
        for (ModuleTimer t : this.timers) {
            if (t.getClass().equals(timer)) {
                return timer.cast(t);
            }
        }
        return null;
    }

    @Override
    public void registerEvent(ModuleEvent event) {
        if (currentModule == null) {
            throw new UnsupportedOperationException("No module registered");
        }

        if (events.contains(event)) {
            throw new UnsupportedOperationException("Event already registered");
        }

        events.add(event);
    }

    @Override
    public <T extends ModuleEvent> T getEvent(Class<T> event) {
        for (ModuleEvent e : this.events) {
            if (e.getClass().equals(event)) {
                return event.cast(e);
            }
        }
        return null;
    }

    public void sendRoleDescription(Player player, Role role) {
        player.sendMessage(" §8§m+----------------------------------------+");
        player.sendMessage(" ");
        player.sendMessage(" §8» §f§lInformations");
        player.sendMessage("     §8§l┃ §7Rôle : " + role.getCamp().getColor() + role.getName());
        String objective = "§fGagner avec le camp des " + role.getCamp().getColor() + role.getCamp().getName();
        player.sendMessage("     §8§l┃ §7Objectif : " + formatLine(objective, 40, 30, 8));
        player.sendMessage(" ");
        player.sendMessage(" §8» §f§lVotre rôle");
        role.getAdditionalParticularities().forEach((title, content) -> player.sendMessage("     §8§l┃ §7" + title + " : §f" + content));
        if (role.getPassives() != null) {
            player.sendMessage("     §8§l┃ §7Passifs : §f" + formatLine(role.getPassives(), 40, 30, 8));
        }

        if (!role.getPowers().isEmpty()) {
            player.sendMessage(" ");
            player.sendMessage(" §8» §f§lCapacités");

            for (Power power : role.getPowers()) {
                if (!power.isRoleDescriptionDisplay() || power.getDescription().isEmpty()) {
                    continue;
                }

                player.spigot().sendMessage(new TextComponent("     §8§l┃ §7"),
                        getPowerHoverComponent(power), new TextComponent(" §8(§e« §fSurvole§8)"));

                if (power.getLinkedPowers().isEmpty()) {
                    continue;
                }

                List<TextComponent> components = new ArrayList<>();
                components.add(new TextComponent("      §8 -§7"));
                for (Power linkedPower : power.getLinkedPowers()) {
                    if (linkedPower.getDescription().isEmpty()) {
                        continue;
                    }

                    components.add(new TextComponent(" §8[§7"));
                    components.add(getPowerHoverComponent(linkedPower));
                    components.add(new TextComponent("§8]"));

                    if (power.getLinkedPowers().indexOf(linkedPower) == 2 && power.getLinkedPowers().size() >= 4) {
                        components.add(new TextComponent("\n      §8 -§7"));
                    }
                }
                player.spigot().sendMessage(components.toArray(new TextComponent[0]));
            }

        }

        if (!role.getParticularities().isEmpty()) {
            player.sendMessage(" ");
            player.sendMessage(" §8» §f§lParticularités");
            role.getParticularities().forEach(content -> player.sendMessage("     §8§l┃ §f" + formatLine(content, 37, 37, 8)));

            role.getOtherParticularities().forEach((name, lines) -> {
                TextComponent textComponent = new TextComponent("     §8§l┃ §f" + name + " §8(§e« §fSurvole§8)");
                StringBuilder description = new StringBuilder();
                boolean addMargin = false;
                for (String s : lines) {
                    if (addMargin) {
                        description.append("\n");
                    } else {
                        addMargin = true;
                    }

                    description.append(formatLine(s, 50, 50, 0));
                }
                textComponent.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new ComponentBuilder(description.toString()).create()));
                player.spigot().sendMessage(textComponent);
            });
        }

        player.sendMessage(" ");
        player.sendMessage(" §8§m+----------------------------------------+");
    }

    public TextComponent getPowerHoverComponent(Power power) {
        String name = power.getPowerName();
        String title = "§7" + name;
        TextComponent textComponent = new TextComponent(title);

        String moduleCommandPrefix = currentModule.getCommandPrefix();
        String type = power instanceof CommandPower commandPower ? "/" + moduleCommandPrefix + " " +
                commandPower.getArgument() : (power instanceof ItemPower ? "Item" : null);
        StringBuilder description = new StringBuilder("§6§l" + name + (type != null ? " §8» §7" + type : "") + "\n \n");

        boolean addMargin = false;
        for (String s : power.getDescription()) {
            if (addMargin) {
                description.append("\n");
            } else {
                addMargin = true;
            }

            description.append(formatLine(s, 50, 50, 0));
        }
        textComponent.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new BaseComponent[]{
                new TextComponent(description.toString())
        }));

        return textComponent;
    }
}
