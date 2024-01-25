package fr.akiramc.uhc;

import fr.akiramc.shared.API;
import fr.akiramc.shared.server.ServerHandler;
import fr.akiramc.uhc.actionbar.EngineActionBarHandler;
import fr.akiramc.uhc.game.EngineGameHandler;
import fr.akiramc.uhc.help.EngineHelpHandler;
import fr.akiramc.uhc.item.EngineItemHandler;
import fr.akiramc.uhc.log.EngineLogHandler;
import fr.akiramc.uhc.minigame.MatchHandler;
import fr.akiramc.uhc.module.EngineModuleHandler;
import fr.akiramc.uhc.nametag.EngineEffectNameTagHandler;
import fr.akiramc.uhc.npc.EngineAttackNPCHandler;
import fr.akiramc.uhc.poll.EnginePollHandler;
import fr.akiramc.uhc.profile.EngineProfileHandler;
import fr.akiramc.uhc.configuration.EngineSavedConfigurationHandler;
import fr.akiramc.uhc.sidebar.GameSidebarHandler;
import fr.akiramc.uhc.world.EngineWorldHandler;
import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

@Getter
public class GameEngine extends JavaPlugin implements GameAPI.Implementation {
    @Getter
    private static GameEngine instance;

    private EngineGameHandler gameHandler;
    private EngineProfileHandler profileHandler;
    private EngineWorldHandler worldHandler;
    private EngineModuleHandler moduleHandler;
    private EngineSavedConfigurationHandler savedConfigurationHandler;
    private EngineActionBarHandler actionBarHandler;
    private EngineItemHandler itemHandler;
    private EngineHelpHandler helpHandler;
    private EngineAttackNPCHandler attackNPCHandler;
    private EngineEffectNameTagHandler effectNameTagHandler;
    private EngineLogHandler logHandler;
    private EnginePollHandler pollHandler;

    private MatchHandler matchHandler;
    private GameSidebarHandler gameSidebarHandler;

    @Override
    public void onEnable() {
        GameAPI.setImplementation(instance = this);

        this.gameHandler = new EngineGameHandler(this);
        this.profileHandler = new EngineProfileHandler(this);
        this.worldHandler = new EngineWorldHandler(this);
        this.moduleHandler = new EngineModuleHandler(this);
        this.savedConfigurationHandler = new EngineSavedConfigurationHandler(this);
        this.actionBarHandler = new EngineActionBarHandler(this);
        this.itemHandler = new EngineItemHandler(this);
        this.helpHandler = new EngineHelpHandler(this);
        this.attackNPCHandler = new EngineAttackNPCHandler(this);
        this.effectNameTagHandler = new EngineEffectNameTagHandler(this);
        this.logHandler = new EngineLogHandler(this);
        this.pollHandler = new EnginePollHandler(this);

        this.matchHandler = new MatchHandler(this);
        this.gameSidebarHandler = new GameSidebarHandler(this);
    }

    @Override
    public void onDisable() {
        ServerHandler serverHandler = API.getServerHandler();

        serverHandler.removeServer(Bukkit.getPort());
        serverHandler.setStopped(true);
    }

    @Override
    public JavaPlugin getPlugin() {
        return this;
    }
}
