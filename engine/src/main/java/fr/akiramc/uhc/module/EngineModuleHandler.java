package fr.akiramc.uhc.module;

import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.module.event.ModuleEvent;
import fr.akiramc.uhc.module.role.Role;
import fr.akiramc.uhc.module.power.Power;
import fr.akiramc.uhc.module.power.defaults.CommandPower;
import fr.akiramc.uhc.module.power.defaults.ItemPower;
import fr.akiramc.uhc.module.timer.ModuleTimer;
import lombok.Getter;
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.chat.ComponentBuilder;
import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.Sound;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

import static fr.akiramc.uhc.utils.GlobalUtils.formatLine;

@Getter
public class EngineModuleHandler implements ModuleHandler {
    private final GameEngine plugin;

    private Object otherCommands;
    private Module currentModule;
    private final List<ModuleTimer> timers = new ArrayList<>();
    private final List<ModuleEvent> events = new ArrayList<>();

    public EngineModuleHandler(GameEngine plugin) {
        this.plugin = plugin;
    }

    @Override
    public void registerModule(Module module) {
        if (currentModule != null) {
            throw new UnsupportedOperationException("Module already registered");
        }

        this.currentModule = module;
        plugin.getGameSidebarHandler().updateTitle();

        // update saved configurations
        plugin.getSavedConfigurationHandler().loadSavedConfiguration();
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
        player.playSound(player.getLocation(), Sound.ENDERDRAGON_GROWL, 1, 1);

        player.sendMessage(" §7§m+----------------------------------------+");
        player.sendMessage(" ");
        player.sendMessage(" §e ▪ §fInformations");
        player.sendMessage("     §8§l┃ §7Rôle : " + role.getCamp().getColor() + role.getName());
        String objective = "§fGagner avec le camp des " + role.getCamp().getColor() + role.getCamp().getName();
        player.sendMessage("     §8§l┃ §7Objectif : " + formatLine(objective, 40, 30, 8));
        player.sendMessage(" ");
        player.sendMessage(" §e ▪ §fVotre rôle");
        role.getAdditionalParticularities().forEach((title, content) -> player.sendMessage("     §8§l┃ §7" + title + " : §f" + content));
        if (role.getPassives() != null) {
            player.sendMessage("     §8§l┃ §7Passifs : §f" + formatLine(role.getPassives(), 40, 30, 8));
        }

        if (!role.getPowers().isEmpty()) {
            player.sendMessage(" ");
            player.sendMessage(" §e ▪ §fCapacités");

            for (Power power : role.getPowers()) {
                if (!power.isRoleDescriptionDisplay() || power.getDescription().isEmpty()) {
                    continue;
                }

                player.spigot().sendMessage(new TextComponent("     §8§l┃ §7"), getPowerHoverComponent(power), new TextComponent(" §8(§e« §fSurvole§8)"));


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
            player.sendMessage(" §e ▪ §fParticularités");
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
        player.sendMessage(" §7§m+----------------------------------------+");
    }

    public TextComponent getPowerHoverComponent(Power power) {
        String name = (power.getShortName() != null ? power.getShortName() : power.getPowerName());
        String title = "§7" + name;
        TextComponent textComponent = new TextComponent(title);

        String moduleCommandPrefix = currentModule.getCommandPrefix();
        String type = power instanceof CommandPower commandPower ? "/" + moduleCommandPrefix + " " + commandPower.getArgument() : (power instanceof ItemPower ? "Item" : null);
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
