package fr.akiramc.uhc.game.whitelist;

import fr.akiramc.uhc.game.whitelist.auto.WhitelistThread;
import fr.akiramc.uhc.game.whitelist.auto.hostmc.HostMCGame;
import fr.akiramc.uhc.game.whitelist.auto.info.HostMCInfo;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class EngineWhitelistAutoInfo {
    private final EngineWhitelistHandler whitelistHandler;

    private String code = null;
    private HostMCInfo whitelistInfo;

    private boolean enable = false;

    private final WhitelistThread thread = new WhitelistThread(this);
    private HostMCGame whitelistedGame = null;

    public EngineWhitelistAutoInfo(EngineWhitelistHandler whitelistHandler) {
        this.whitelistHandler = whitelistHandler;
        this.whitelistInfo = new HostMCInfo(whitelistHandler.getGameEngine(), this);
    }

    public void enableWhitelist(String code) {
        this.code = code;
        this.enable = true;
        if (this.thread.isInterrupted()) {
            this.thread.start();
        }
    }

    public boolean isEnable() {
        if (code == null || whitelistInfo == null) {
            return false;
        }

        return enable;
    }


    public void disableWhitelist() {
        this.enable = false;
        this.thread.interrupt();
    }
}
