package fr.akiramc.uhc.help.command;

import fr.akiramc.bukkit.command.annotations.Command;
import fr.akiramc.bukkit.command.annotations.Param;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.uhc.GameAPI;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.game.state.GameState;
import fr.akiramc.uhc.help.EngineHelp;
import fr.akiramc.uhc.help.Help;
import fr.akiramc.uhc.help.HelpHandler;
import fr.akiramc.uhc.profile.info.GameProfile;
import lombok.RequiredArgsConstructor;
import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

@RequiredArgsConstructor
public class AskHelpCommand {
    private final GameEngine gameEngine;

    @Command(names = "helpop")
    public void helpOp(Player sender, @Param(name = "message", wildcard = true) String message) {
        HelpHandler helpHandler = GameAPI.getHelpHandler();

        GameProfile profile = GameAPI.getProfileHandler().getProfile(sender);
        if (!helpHandler.canReport(sender)) {
            sender.sendMessage(CC.error("Veuillez attendre 30 secondes entre chaque demande d'aide."));
            return;
        }

        Help help = new EngineHelp(profile, message);
        String helpId = helpHandler.addHelp(help);
        sender.sendMessage(CC.prefix("Votre demande d'§aaide §fa été envoyé avec §asuccès§f."));

        for (Player player : Bukkit.getOnlinePlayers()) {
            GameProfile playerProfile = GameAPI.getProfileHandler().getProfile(player);
            if (playerProfile.hasHostAccess()) {
                StringBuilder newMessageWithAllColors = new StringBuilder();
                for (char c : message.toCharArray()) {
                    newMessageWithAllColors.append("§e").append(c);
                }

                if (playerProfile.isAlive() && GameAPI.getGameHandler().getGameState() == GameState.PLAYING) {
                    continue;
                }

                String senderName = sender.getName();
                TextComponent mainText = new TextComponent(CC.prefix("§a" + senderName + " §fa demandé de l'aide. §7\"§e" +
                        newMessageWithAllColors + "§7\""));
                TextComponent click = new TextComponent(" §a[§a✔ §a§lRépondre§a]");
                click.setClickEvent(new ClickEvent(ClickEvent.Action.SUGGEST_COMMAND, "/answer " + helpId + " "));
                mainText.addExtra(click);

                player.spigot().sendMessage(mainText);
            }
        }
    }

    @Command(names = "answer")
    public void answer(Player sender, @Param(name = "helpId") String helpId, @Param(name = "message", wildcard = true) String message) {
        HelpHandler helpHandler = GameAPI.getHelpHandler();

        GameProfile profile = GameAPI.getProfileHandler().getProfile(sender);
        if (!profile.hasHostAccess()) {
            sender.sendMessage(CC.error("Vous n'avez pas la permission de répondre à une demande d'aide."));
            return;
        }

        Help help = helpHandler.getHelp(helpId);
        if (help == null) {
            sender.sendMessage(CC.error("Cette demande d'aide n'existe pas."));
            return;
        }

        sender.sendMessage(CC.prefix("Vous avez §arépondu §fà la demande d'aide."));
        GameProfile helpProfile = help.getProfile();
        Player helpPlayer = helpProfile.getPlayer();
        if (helpPlayer != null) {
            helpPlayer.sendMessage(CC.prefix("§e" + sender.getName() + " §fvous a répondu §8» §f" + message + "§f"));
        }
    }
}