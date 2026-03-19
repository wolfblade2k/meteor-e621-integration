package anticope.esixtwoone;

import com.mojang.logging.LogUtils;
import meteordevelopment.meteorclient.addons.GithubRepo;
import meteordevelopment.meteorclient.addons.MeteorAddon;
import meteordevelopment.meteorclient.systems.hud.Hud;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;

public class E621Hud extends MeteorAddon {
    public static final Logger LOG = LogUtils.getLogger();

    @Override
    public void onInitialize() {
        LOG.info("Initializing E621 HUD addon");

        Hud hud = Hud.get();
        hud.register(ImageHUD.INFO);
    }

    @Override
    public String getPackage() {
        return "anticope.esixtwoone";
    }

    @Override
    public String getWebsite() {
        return "https://github.com/AntiCope/meteor-e621-integration";
    }

    @Override
    public GithubRepo getRepo() {
        return new GithubRepo("AntiCope", "meteor-e621-integration");
    }

    @Override
    public String getCommit() {
        return FabricLoader.getInstance()
            .getModContainer("e621-hud")
            .flatMap(mod -> mod.getMetadata().containsCustomValue("github:sha")
                ? java.util.Optional.ofNullable(mod.getMetadata().getCustomValue("github:sha"))
                : java.util.Optional.empty())
            .map(value -> value.getAsString().trim())
            .filter(commit -> !commit.isEmpty())
            .orElse(null);
    }
}
