package fr.akiramc.uhc.module;

import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.command.EngineCommandHandler;
import fr.akiramc.bukkit.scoreboard.animation.FancyIp;
import fr.akiramc.shared.API;
import fr.akiramc.shared.mode.impl.uhc.UHCMode;
import fr.akiramc.shared.mode.impl.uhc.WorldType;
import fr.akiramc.shared.protocol.ProtocolHandler;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.configuration.mongo.adapters.RoleTypeAdapter;
import fr.akiramc.uhc.game.configuration.GameConfiguration;
import fr.akiramc.uhc.game.team.Team;
import fr.akiramc.uhc.item.list.lobby.PackItem;
import fr.akiramc.uhc.module.camp.Camp;
import fr.akiramc.uhc.module.command.ModuleCommand;
import fr.akiramc.uhc.module.command.type.CampTypeAdapter;
import fr.akiramc.uhc.module.event.ModuleEvent;
import fr.akiramc.uhc.module.listener.PowerListener;
import fr.akiramc.uhc.module.overrider.GameCommandOverrider;
import fr.akiramc.uhc.module.pack.ModulePack;
import fr.akiramc.uhc.module.power.Power;
import fr.akiramc.uhc.module.power.defaults.CommandPower;
import fr.akiramc.uhc.module.role.QuickRoleInfo;
import fr.akiramc.uhc.module.role.Role;
import fr.akiramc.uhc.module.timer.ModuleTimer;
import fr.akiramc.uhc.profile.info.GameProfile;
import lombok.Getter;
import net.md_5.bungee.api.chat.*;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.plugin.PluginManager;

import java.util.*;
import java.util.stream.Collectors;

import static fr.akiramc.uhc.utils.GlobalUtils.formatLine;

@Getter
public class EngineModuleHandler implements ModuleHandler {
    private final GameEngine gameEngine;

    private final List<ModuleTimer> timers = new ArrayList<>();
    private final List<ModuleEvent> events = new ArrayList<>();

    private ModulePack pack;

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

        // update saved configurations
        gameEngine.getGameHandler().getGameConfiguration().getEnabledRoles().addAll(module.getRoles().stream()
                .filter(QuickRoleInfo::isEnabled).toList());
        gameEngine.getConfigurationHandler().loadSavedConfigurations(module);

        Bukkit.getScheduler().runTaskLater(gameEngine, () -> {
            String commandPrefix = module.getCommandPrefix();

            if (commandPrefix != null) {
                EngineCommandHandler commandHandler = BukkitEngine.getInstance().getCommandHandler();
                commandHandler.registerSubCommandOverrider(new GameCommandOverrider(gameEngine));

                commandHandler.getNonFixedCommands().put("module", commandPrefix);
                commandHandler.getNonFixedMainCommand().put("module", module.getName());
                commandHandler.registerType(new CampTypeAdapter(gameEngine, module), Camp.class);

                if (otherCommands != null) {
                    commandHandler.getNonFixedObjects().put("module", otherCommands);
                    commandHandler.registerCommands(otherCommands);
                }

                ModuleCommand moduleCommand = new ModuleCommand(gameEngine);
                commandHandler.registerCommandWithSubCommands(moduleCommand);
                commandHandler.registerCommands(moduleCommand);
            }
        }, 3 * 20);

        GameConfiguration gameConfiguration = gameEngine.getGameHandler().getGameConfiguration();
        gameConfiguration.setName(module.getDisplayName());

        UHCMode mode = API.getModeHandler().getMode(module.getModeId());
        if (mode != null) {
            gameConfiguration.getNether().setNether(mode.getWorldTypes().contains(WorldType.NETHER));
        }

        FancyIp.MAIN_COLOR = module.getMainColor() == module.getSecondaryColor() ? ChatColor.YELLOW : module.getMainColor();
        FancyIp.INTERMEDIATE_COLOR = module.getSecondaryColor() == module.getMainColor() ? ChatColor.GOLD : module.getSecondaryColor();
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
        GameProfile profile = gameEngine.getProfileHandler().getProfile(player);
        String mainColor = currentModule.getMainColor().toString();
        String secondaryColor = currentModule.getSecondaryColor().toString();

        Camp camp = profile.getTeam() != null && profile.getTeam().getCamp() != null ? profile.getTeam().getCamp() : role.getCamp();

        player.sendMessage("§f§m+-------" + secondaryColor + "§m-------" + mainColor + "§m--------------" + secondaryColor + "§m-------§f§m-------+");
        player.sendMessage();
        player.sendMessage(" " + mainColor + "§l┃ §f§lInformations");
        player.sendMessage();

        TextComponent roleComponent = new TextComponent("  §8▪ §7Votre rôle: " + camp.getColor() + "§l" + role.getName());
        TextComponent linkComponent = new TextComponent(" §8[" + secondaryColor + "☰ §7Lien§8]");
        linkComponent.setClickEvent(new ClickEvent(ClickEvent.Action.OPEN_URL, role.getDocURL()));
        roleComponent.addExtra(linkComponent);
        player.spigot().sendMessage(roleComponent);

        String objective;
        if (camp.isDisplayAsSolo()) {
            objective = "§fVous devez gagner en §céliminant§f tous les joueurs de la partie";
        } else {
            objective = "§fVous devez gagner avec le camp des " + camp.getColor() + camp.getName() + "§f.";
        }
        player.sendMessage("  §8▪ §7Objectif: " + objective);
        role.getAdditionalParticularities().forEach((title, content) -> player.sendMessage("  §8▪ §7" + title + ": §f" + content));
        boolean valid = role.getPassives() != null || !role.getParticularities().isEmpty() || !role.getOtherParticularities().isEmpty()
                || !role.getParticularitiesLinks().isEmpty();
        if (valid) {
            player.sendMessage();
            player.sendMessage(" " + mainColor + "§l┃ §f§lParticularités");
            player.sendMessage();
            if (role.getPassives() != null) {
                player.sendMessage("  §8▪ §7Passifs: §f" + role.getPassives());
                player.sendMessage();
            }

            if (!role.getParticularities().isEmpty()) {
                Set<Map.Entry<String, List<String>>> sortedEntry = role.getParticularities().entrySet().stream()
                        .sorted(Map.Entry.comparingByKey()).collect(Collectors.toCollection(LinkedHashSet::new));
                for (Map.Entry<String, List<String>> entry : sortedEntry) {
                    boolean first = true;
                    for (String value : entry.getValue()) {
                        String str = first ? "  §8▪ §7" + entry.getKey() + ": §f" + value : "   §f" + value;
                        first = false;
                        player.sendMessage(str);
                    }
                    player.sendMessage();
                }
            }

            if (!role.getOtherParticularities().isEmpty()) {
                List<String> sortedNames = new ArrayList<>(role.getOtherParticularities().keySet());
                sortedNames.sort((o1, o2) -> o1.substring(2).compareToIgnoreCase(o2.substring(2)));

                for (String name : sortedNames) {
                    List<String> lines = role.getOtherParticularities().get(name);
                    TextComponent textComponent = new TextComponent("  §8▪ §8[" + secondaryColor + "☰ " + name + "§8]");
                    StringBuilder description = new StringBuilder();
                    description.append(name).append("\n\n");
                    boolean addMargin = false;
                    for (String s : lines) {
                        if (addMargin) {
                            description.append("\n");
                        } else {
                            addMargin = true;
                        }

                        description.append(formatLine(s, 44, 44, 4));
                    }
                    textComponent.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new ComponentBuilder(description.toString()).create()));
                    player.spigot().sendMessage(textComponent);
                }
                player.sendMessage();
            }

            if (!role.getParticularitiesLinks().isEmpty()) {
                for (Map.Entry<String, String> entry : role.getParticularitiesLinks().entrySet()) {
                    String name = entry.getKey();
                    String description = entry.getValue();
                    TextComponent textComponent = new TextComponent("  §8▪ §8[" + secondaryColor + "☰ " +
                            mainColor + "§l" + name + "§8] " + "§8(" + secondaryColor + "Lien§8)");
                    textComponent.setClickEvent(new ClickEvent(ClickEvent.Action.OPEN_URL, description));
                    player.spigot().sendMessage(textComponent);
                }
                player.sendMessage();
            }
        }

        List<Power> validPowers = role.getPowers().stream()
                .filter(power -> power.isRoleDescriptionDisplay() && !power.getDescription().isEmpty())
                .toList();
        if (!validPowers.isEmpty()) {
            player.sendMessage(" " + mainColor + "§l┃ §f§lPouvoirs");
            player.sendMessage();

            for (Power power : validPowers) {
                player.spigot().sendMessage(new TextComponent("  §8▪ "), getPowerHoverComponent(power));

                if (power.getLinkedPowers().isEmpty()) {
                    continue;
                }

                List<TextComponent> components = new ArrayList<>();
                for (Power linkedPower : power.getLinkedPowers()) {
                    if (linkedPower.getDescription().isEmpty()) {
                        continue;
                    }

                    components.add(new TextComponent("   §8● "));
                    components.add(getPowerHoverComponent(linkedPower));
                    components.add(new TextComponent("\n"));
                }
                player.spigot().sendMessage(components.toArray(new TextComponent[0]));
            }
            player.sendMessage();
        }

        player.sendMessage("§f§m+-------" + secondaryColor + "§m-------" + mainColor + "§m--------------" + secondaryColor + "§m-------§f§m-------+");
    }

    @Override
    public void registerPack(ModulePack pack) {
        if (this.pack == null) {
            gameEngine.getItemHandler().registerItem(new PackItem(gameEngine));
        }
        this.pack = pack;
    }

    public TextComponent getPowerHoverComponent(Power power) {
        String secondaryColor = currentModule.getSecondaryColor().toString();

        String name = power.getDefaultPowerName();
        String title = "§8[" + secondaryColor + "☰ " + power.getDefaultColor() + "§l" + name + "§8]";
        TextComponent textComponent = new TextComponent(title);

        String moduleCommandPrefix = currentModule.getCommandPrefix();
        String type = power instanceof CommandPower commandPower ? "§8(§7/" + moduleCommandPrefix + " " +
                commandPower.getArgument() + "§8)" : "";
        StringBuilder description = new StringBuilder("§8» " + power.getColor() + "§l" + name + " §8« " + type + "\n \n");

        boolean addMargin = false;
        for (String s : power.getDescription()) {
            if (addMargin) {
                description.append("\n");
            } else {
                addMargin = true;
            }

            description.append(formatLine(s, 45, 45, 4));
        }
        description.append("\n");
        textComponent.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new BaseComponent[]{
                new TextComponent(description.toString())
        }));

        return textComponent;
    }
}
