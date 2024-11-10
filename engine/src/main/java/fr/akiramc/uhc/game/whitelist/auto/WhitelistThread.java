package fr.akiramc.uhc.game.whitelist.auto;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.game.whitelist.*;
import fr.akiramc.uhc.game.whitelist.auto.hostmc.HostMCGame;
import fr.akiramc.uhc.game.whitelist.auto.info.HostMCInfo;
import fr.akiramc.uhc.profile.info.GameProfile;
import okhttp3.*;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.time.Duration;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

public class WhitelistThread {
    private static final Gson GSON = new GsonBuilder()
            .setPrettyPrinting()
            .serializeNulls()
            .create();

    private final EngineWhitelistAutoInfo whitelistAutoInfo;
    private ScheduledFuture<?> future;

    private final OkHttpClient httpClient = new OkHttpClient.Builder()
            .connectTimeout(Duration.ofSeconds(5))
            .readTimeout(Duration.ofSeconds(5))
            .build();

    public WhitelistThread(EngineWhitelistAutoInfo whitelistAutoInfo) {
        this.whitelistAutoInfo = whitelistAutoInfo;
    }

    public void start() {
        this.future = BukkitAPI.getExecutorService().scheduleAtFixedRate(this::run, 0, 4, TimeUnit.SECONDS);
    }

    private void run() {
        if (!whitelistAutoInfo.isEnable() || whitelistAutoInfo.getWhitelistInfo() == null) {
            future.cancel(true);
            return;
        }

        String code = whitelistAutoInfo.getCode();
        HostMCInfo whitelistInfo = whitelistAutoInfo.getWhitelistInfo();

        Request request = whitelistInfo.getRequest();

        Call call = httpClient.newCall(request);
        call.enqueue(new Callback() {
            @Override
            public void onFailure(@NotNull Call call, @NotNull IOException e) {
                handleError(code, e);
            }

            @Override
            public void onResponse(@NotNull Call call, @NotNull Response response) throws IOException {
                int statusCode = response.code();
                if (statusCode != 200 || response.body() == null) {
                    handleError(code, null);
                    response.close();
                    return;
                }

                EngineWhitelistHandler whitelistHandler = whitelistAutoInfo.getWhitelistHandler();
                String body = response.body().string();

                HostMCGame game = GSON.fromJson(body, HostMCGame.class);
                whitelistAutoInfo.setWhitelistedGame(game);
                whitelistHandler.clearWhitelist(WhitelistPlayer.WhitelistState.MANUAL);
                if (game != null && game.getPlayers() != null) {
                    game.getPlayers().forEach(player -> whitelistHandler.addWhitelisted(player.getName(), WhitelistPlayer.WhitelistState.AUTOMATIC));
                }
                response.close();
            }
        });
    }

    private void handleError(String code, IOException exception) {
        if (exception != null) {
            exception.printStackTrace();
        }
        whitelistAutoInfo.setWhitelistedGame(null);
        whitelistAutoInfo.setEnable(false);
        GameEngine gameEngine = whitelistAutoInfo.getWhitelistHandler().getGameEngine();
        GameProfile gameProfile = gameEngine.getGameHandler().getHostProfile();

        Player player = gameProfile.getPlayer();
        if (player != null) {
            player.sendMessage(CC.prefix("§cUne erreur est survenue lors de la" +
                    " récupération de la partie avec le code §c§l" + code + "§c.", CC.UHC_PREFIX));
        }
        this.interrupt();
    }

    public boolean isInterrupted() {
        return future == null || future.isCancelled();
    }

    public void interrupt() {
        if (future != null && !future.isCancelled()) {
            future.cancel(true);
        }
    }
}
