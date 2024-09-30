package fr.akiramc.uhc.help.command;

import fr.akiramc.bukkit.command.annotations.Command;
import fr.akiramc.bukkit.command.annotations.Param;
import fr.akiramc.bukkit.util.chat.CC;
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
        HelpHandler helpHandler = gameEngine.getHelpHandler();

        GameProfile profile = gameEngine.getProfileHandler().getProfile(sender);
        if (!helpHandler.canReport(sender)) {
            sender.sendMessage(CC.prefix("§cTu dois attendre 30 secondes entre chaque demande d'aide.", CC.UHC_PREFIX));
            return;
        }

        Help help = new EngineHelp(profile, message);
        String helpId = helpHandler.addHelp(help);
        sender.sendMessage(CC.prefix("Ta demande d'§aaide §fa été envoyée avec §asuccès§f.", CC.UHC_PREFIX));

        for (Player player : Bukkit.getOnlinePlayers()) {
            GameProfile playerProfile = gameEngine.getProfileHandler().getProfile(player);
            if (playerProfile.hasHostAccess()) {
                StringBuilder newMessageWithAllColors = new StringBuilder();
                for (char c : message.toCharArray()) {
                    newMessageWithAllColors.append("§e").append(c);
                }

                if (playerProfile.isAlive() && gameEngine.getGameHandler().getGameState() == GameState.PLAYING) {
                    continue;
                }

                String senderName = sender.getName();
                TextComponent mainText = new TextComponent("§7▎ §a" + senderName + " §fa demandé de l'aide. §7\"§e" +
                        newMessageWithAllColors + "§7\"");
                TextComponent click = new TextComponent(" §a[§a✔ §a§lRépondre§a]");
                click.setClickEvent(new ClickEvent(ClickEvent.Action.SUGGEST_COMMAND, "/answer " + helpId + " "));
                mainText.addExtra(click);

                player.spigot().sendMessage(mainText);
            }
        }
    }

    @Command(names = "answer")
    public void answer(Player sender, @Param(name = "helpId") String helpId, @Param(name = "message", wildcard = true) String message) {
        HelpHandler helpHandler = gameEngine.getHelpHandler();

        GameProfile profile = gameEngine.getProfileHandler().getProfile(sender);
        if (!profile.hasHostAccess()) {
            sender.sendMessage(CC.prefix("§cTu n'as pas la permission de répondre aux demandes d'aide.", CC.UHC_PREFIX));
            return;
        }

        Help help = helpHandler.getHelp(helpId);
        if (help == null) {
            sender.sendMessage(CC.prefix("§cCette demande d'aide n'existe pas.", CC.UHC_PREFIX));
            return;
        }

        sender.sendMessage(CC.prefix("Tu as §abien répondu§f à la §bdemande d'aide§f.", CC.UHC_PREFIX));
        GameProfile helpProfile = help.getProfile();
        Player helpPlayer = helpProfile.getPlayer();
        if (helpPlayer != null) {
            helpPlayer.sendMessage("§7▎ §6" + sender.getName() + " §fvous a répondu §8» §f" + message + "§f");
        }
    }
}