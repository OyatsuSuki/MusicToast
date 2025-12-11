package oyatsu.baka.musictoast.client.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.text.Text;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class MusictoastConfig {
    private static final File CONFIG_FILE = FabricLoader.getInstance().getConfigDir().resolve("musictoast.json").toFile();
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    public static MusictoastConfig INSTANCE = new MusictoastConfig();

    // [修改] 移除了 implements SelectionListEntry.Translatable
    public enum MonitoringMode {
        VISIBLE_ONLY("config.musictoast.mode.visible"),
        ALL_WINDOWS("config.musictoast.mode.background"),
        DISABLED("config.musictoast.mode.disabled");

        private final String translationKey;

        MonitoringMode(String translationKey) {
            this.translationKey = translationKey;
        }

        // 保留此方法供内部逻辑使用
        public Text getText() {
            return Text.translatable(translationKey);
        }
    }

    // [修改] 移除了 implements SelectionListEntry.Translatable
    public enum NotificationStyle {
        TOAST("config.musictoast.style.toast"),
        SYSTEM("config.musictoast.style.system"),
        ADVANCEMENT("config.musictoast.style.advancement"),
        ACTION_BAR("config.musictoast.style.actionbar");

        private final String translationKey;

        NotificationStyle(String translationKey) {
            this.translationKey = translationKey;
        }

        public Text getText() {
            return Text.translatable(translationKey);
        }
    }

    public MonitoringMode mode = MonitoringMode.VISIBLE_ONLY;
    public String titleSeparator = " - ";
    public NotificationStyle notificationStyle = NotificationStyle.TOAST;
    public boolean allowOverlap = false;
    public boolean debug = false;

    public List<String> ignoreStrings = new ArrayList<>(Arrays.asList(
            " - Google Chrome", " - Microsoft Edge", " - Mozilla Firefox", " - Opera",
            " - Brave", " - Vivaldi", " - Tor Browser", " - 哔哩哔哩", " - YouTube"
    ));

    public List<String> ignorePatterns = new ArrayList<>();

    public int actionBarTitleColor = 0xFFAA00;
    public int actionBarArtistColor = 0xAAAAAA;

    public List<String> processNames = new ArrayList<>(Arrays.asList(
            "cloudmusic.exe", "QQMusic.exe", "Spotify.exe", "YesPlayMusic.exe", "foobar2000.exe"
    ));

    public static void load() {
        if (CONFIG_FILE.exists()) {
            try (FileReader reader = new FileReader(CONFIG_FILE)) {
                INSTANCE = GSON.fromJson(reader, MusictoastConfig.class);
            } catch (IOException e) { e.printStackTrace(); }
        } else { save(); }

        if (INSTANCE.mode == null) INSTANCE.mode = MonitoringMode.VISIBLE_ONLY;
        if (INSTANCE.titleSeparator == null) INSTANCE.titleSeparator = " - ";
        if (INSTANCE.notificationStyle == null) INSTANCE.notificationStyle = NotificationStyle.TOAST;
        if (INSTANCE.ignoreStrings == null) INSTANCE.ignoreStrings = new ArrayList<>();
        if (INSTANCE.ignorePatterns == null) INSTANCE.ignorePatterns = new ArrayList<>();
    }

    public static void save() {
        try (FileWriter writer = new FileWriter(CONFIG_FILE)) { GSON.toJson(INSTANCE, writer); }
        catch (IOException e) { e.printStackTrace(); }
    }
}