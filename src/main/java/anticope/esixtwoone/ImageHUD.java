package anticope.esixtwoone;

import anticope.esixtwoone.sources.Source;
import anticope.esixtwoone.sources.Source.Size;
import anticope.esixtwoone.sources.Source.SourceType;
import meteordevelopment.meteorclient.MeteorClient;
import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.settings.DoubleSetting;
import meteordevelopment.meteorclient.settings.EnumSetting;
import meteordevelopment.meteorclient.settings.IntSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.settings.StringSetting;
import meteordevelopment.meteorclient.systems.hud.Hud;
import meteordevelopment.meteorclient.systems.hud.HudElement;
import meteordevelopment.meteorclient.systems.hud.HudElementInfo;
import meteordevelopment.meteorclient.systems.hud.HudRenderer;
import meteordevelopment.meteorclient.utils.network.Http;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.util.Identifier;

import static meteordevelopment.meteorclient.utils.Utils.WHITE;

public class ImageHUD extends HudElement {
    public static final HudElementInfo<ImageHUD> INFO = new HudElementInfo<>(Hud.GROUP, "e621-image", "Displays an image from the configured booru source.", ImageHUD::create);
    private static final Identifier TEXID = Identifier.of("e621", "tex");

    private final SettingGroup sgGeneral = settings.getDefaultGroup();

    private final Setting<Double> imgWidth = sgGeneral.add(new DoubleSetting.Builder()
        .name("width")
        .description("The width of the image.")
        .defaultValue(100)
        .min(10)
        .sliderRange(70, 1000)
        .onChanged(o -> updateSize())
        .build()
    );

    private final Setting<Double> imgHeight = sgGeneral.add(new DoubleSetting.Builder()
        .name("height")
        .description("The height of the image.")
        .defaultValue(100)
        .min(10)
        .sliderRange(70, 1000)
        .onChanged(o -> updateSize())
        .build()
    );

    private final Setting<String> tags = sgGeneral.add(new StringSetting.Builder()
        .name("tags")
        .description("Search tags passed to the selected image source.")
        .defaultValue("femboy")
        .onChanged(v -> updateSource())
        .build()
    );

    private final Setting<Size> size = sgGeneral.add(new EnumSetting.Builder<Size>()
        .name("size")
        .description("Returned image size.")
        .defaultValue(Size.preview)
        .onChanged(v -> updateSource())
        .build()
    );

    private final Setting<SourceType> sourceType = sgGeneral.add(new EnumSetting.Builder<SourceType>()
        .name("source")
        .description("Image source.")
        .defaultValue(SourceType.e621)
        .onChanged(v -> updateSource())
        .build()
    );

    private final Setting<Integer> refreshRate = sgGeneral.add(new IntSetting.Builder()
        .name("refresh-rate")
        .description("How often to refresh the image, in ticks.")
        .defaultValue(1200)
        .max(3000)
        .min(20)
        .sliderRange(20, 3000)
        .build()
    );

    private volatile boolean locked;
    private boolean empty = true;
    private int ticks;
    private Source source;

    public ImageHUD() {
        super(INFO);
        updateSource();
        updateSize();
        MeteorClient.EVENT_BUS.subscribe(this);
    }

    @Override
    public void remove() {
        super.remove();
        MeteorClient.EVENT_BUS.unsubscribe(this);
    }

    private static ImageHUD create() {
        return new ImageHUD();
    }

    @EventHandler
    private void onTick(TickEvent.Post event) {
        ticks++;
        if (ticks >= refreshRate.get()) {
            ticks = 0;
            loadImage();
        }
    }

   @Override
	public void render(HudRenderer renderer) {
    if (empty) {
        loadImage();
        return;
    }

    renderer.texture(TEXID, x, y, imgWidth.get(), imgHeight.get(), WHITE);
}

    private void updateSize() {
        setSize(imgWidth.get(), imgHeight.get());
    }

    private void updateSource() {
        source = Source.getSource(sourceType.get());
        if (source != null) source.reset();
        empty = true;
    }

    private void loadImage() {
        if (locked || source == null) return;

        locked = true;
        Thread thread = new Thread(() -> {
            try {
                String url = source.getRandomImage(tags.get(), size.get());
                if (url == null || url.isBlank()) return;

                E621Hud.LOG.info("Loading image from {}", url);
                NativeImage image = NativeImage.read(Http.get(url).sendInputStream());
                MinecraftClient.getInstance().execute(() -> {
                    MinecraftClient.getInstance().getTextureManager().registerTexture(
    TEXID,
    new NativeImageBackedTexture(() -> TEXID.toString(), image)
);
                    empty = false;
                });
            } catch (Exception ex) {
                E621Hud.LOG.error("Failed to render the image.", ex);
            } finally {
                locked = false;
            }
        }, "e621-image-loader");
        thread.setDaemon(true);
        thread.start();
    }
}
