package fr.akiramc.uhc;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.shared.API;
import fr.akiramc.shared.server.ServerHandler;
import fr.akiramc.uhc.actionbar.EngineActionBarHandler;
import fr.akiramc.uhc.configuration.EngineConfigurationHandler;
import fr.akiramc.uhc.effect.glint.GlintEffectHandler;
import fr.akiramc.uhc.effect.glow.GlowEffectHandler;
import fr.akiramc.uhc.game.EngineGameHandler;
import fr.akiramc.uhc.help.EngineHelpHandler;
import fr.akiramc.uhc.item.EngineItemHandler;
import fr.akiramc.uhc.minigame.MatchHandler;
import fr.akiramc.uhc.module.EngineModuleHandler;
import fr.akiramc.uhc.nametag.EngineEffectNameTagHandler;
import fr.akiramc.uhc.npc.EngineNPCHandler;
import fr.akiramc.uhc.ore.OreHiderHandler;
import fr.akiramc.uhc.poll.EnginePollHandler;
import fr.akiramc.uhc.profile.EngineProfileHandler;
import fr.akiramc.uhc.sidebar.GameSidebarHandler;
import fr.akiramc.uhc.world.EngineWorldHandler;
import fr.akiramc.uhc.world.overrider.GameEnginePrivateOverrider;
import fr.akiramc.uhc.world.tablist.GameEngineTabOverrider;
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
    private EngineConfigurationHandler configurationHandler;
    private EngineActionBarHandler actionBarHandler;
    private EngineItemHandler itemHandler;
    private EngineHelpHandler helpHandler;
    private EngineNPCHandler attackNPCHandler;
    private EngineEffectNameTagHandler effectNameTagHandler;
    private EnginePollHandler pollHandler;

    private OreHiderHandler oreHiderHandler;
    private MatchHandler matchHandler;
    private GameSidebarHandler gameSidebarHandler;
    private GlowEffectHandler glowEffectHandler;
    private GlintEffectHandler glintEffectHandler;

    @Override
    public void onEnable() {
        GameAPI.setImplementation(instance = this);

        this.gameHandler = new EngineGameHandler(this);
        this.profileHandler = new EngineProfileHandler(this);
        this.worldHandler = new EngineWorldHandler(this);
        this.moduleHandler = new EngineModuleHandler(this);
        this.configurationHandler = new EngineConfigurationHandler(this);
        this.actionBarHandler = new EngineActionBarHandler(this);
        this.itemHandler = new EngineItemHandler(this);
        this.helpHandler = new EngineHelpHandler(this);
        this.attackNPCHandler = new EngineNPCHandler(this);
        this.effectNameTagHandler = new EngineEffectNameTagHandler(this);
        this.pollHandler = new EnginePollHandler(this);

        this.oreHiderHandler = new OreHiderHandler(this);
        this.matchHandler = new MatchHandler(this);
        this.gameSidebarHandler = new GameSidebarHandler(this);
        this.glowEffectHandler = new GlowEffectHandler(this);
        this.glintEffectHandler = new GlintEffectHandler(this);

        BukkitAPI.setTabListOverrider(new GameEngineTabOverrider(this, profileHandler));
        BukkitAPI.setPrivateOverrider(new GameEnginePrivateOverrider(this, gameHandler));
    }

    @Override
    public void onDisable() {
        ServerHandler serverHandler = API.getServerHandler();

        serverHandler.removeServer(Bukkit.getIp(), Bukkit.getPort());
        serverHandler.setStopped(true);
    }

    @Override
    public JavaPlugin getPlugin() {
        return this;
    }
}
