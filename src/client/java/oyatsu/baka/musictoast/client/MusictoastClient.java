package oyatsu.baka.musictoast.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.toast.SystemToast;
import net.minecraft.client.toast.ToastManager;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Util;
import oyatsu.baka.musictoast.client.config.MusictoastConfig;
import oyatsu.baka.musictoast.client.config.MusictoastConfig.MonitoringMode;
import oyatsu.baka.musictoast.client.config.MusictoastConfig.NotificationStyle;
import oyatsu.baka.musictoast.client.toast.CustomAdvancementToast;
import oyatsu.baka.musictoast.client.toast.ExternalMusicToast;
import oyatsu.baka.musictoast.client.toast.IMusicToast;
import oyatsu.baka.musictoast.client.util.WindowUtils;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.Map;
import java.util.Queue;
import java.util.regex.PatternSyntaxException;

public class MusictoastClient implements ClientModInitializer {
    private final Map<String, String> lastProcessSongs = new HashMap<>();

    private final Map<String, String> tempProcessTitles = new HashMap<>();
    private final Map<String, Integer> processStabilityCounts = new HashMap<>();

    private boolean isInitialized = false;
    private int tickCounter = 0;

    private final Queue<String> pendingToastQueue = new LinkedList<>();
    private IMusicToast currentToast = null;

    @Override
    public void onInitializeClient() {
        if (Util.getOperatingSystem() != Util.OperatingSystem.WINDOWS) return;

        MusictoastConfig.load();

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (MusictoastConfig.INSTANCE.mode == MonitoringMode.DISABLED) {
                resetState();
                return;
            }

            if (tickCounter++ % 10 == 0) {
                checkMusicStatus();
            }
            processQueue(client);
        });
    }

    private void resetState() {
        if (currentToast != null) {
            currentToast.forceHide();
            currentToast = null;
        }
        pendingToastQueue.clear();
        lastProcessSongs.clear();
        tempProcessTitles.clear();
        processStabilityCounts.clear();
        isInitialized = false;
    }

    private void checkMusicStatus() {
        Map<String, String> currentStatus = WindowUtils.getAllMusicStatus(
                MusictoastConfig.INSTANCE.processNames,
                MusictoastConfig.INSTANCE.mode,
                MusictoastConfig.INSTANCE.titleSeparator
        );

        if (!isInitialized) {
            for (Map.Entry<String, String> entry : currentStatus.entrySet()) {
                String clean = cleanTitle(entry.getValue());
                lastProcessSongs.put(entry.getKey(), clean);
            }
            isInitialized = true;
            return;
        }

        for (Map.Entry<String, String> entry : currentStatus.entrySet()) {
            String processName = entry.getKey();
            String rawTitle = entry.getValue();
            String cleanTitle = cleanTitle(rawTitle);

            String lastTemp = tempProcessTitles.get(processName);
            int stability = processStabilityCounts.getOrDefault(processName, 0);

            if (!cleanTitle.equals(lastTemp)) {
                tempProcessTitles.put(processName, cleanTitle);
                processStabilityCounts.put(processName, 0);
                continue;
            } else {
                stability++;
                processStabilityCounts.put(processName, stability);
            }

            if (stability < 2) continue;

            String lastSong = lastProcessSongs.get(processName);

            if (!cleanTitle.equals(lastSong)) {
                pendingToastQueue.add(cleanTitle);
                lastProcessSongs.put(processName, cleanTitle);

                if (MusictoastConfig.INSTANCE.debug) {
                    System.out.println("[MusicToast] " + processName + " -> " + cleanTitle);
                }
            }
        }
    }

    private String cleanTitle(String rawTitle) {
        String clean = rawTitle;
        for (String ignore : MusictoastConfig.INSTANCE.ignoreStrings) {
            clean = clean.replace(ignore, "");
        }
        for (String pattern : MusictoastConfig.INSTANCE.ignorePatterns) {
            try {
                clean = clean.replaceAll(pattern, "");
            } catch (PatternSyntaxException e) {
                if (MusictoastConfig.INSTANCE.debug) {
                    System.out.println("[MusicToast Error] Invalid Regex: " + pattern);
                }
            }
        }
        return clean.trim();
    }

    private void processQueue(MinecraftClient client) {
        if (pendingToastQueue.isEmpty()) return;

        if (!MusictoastConfig.INSTANCE.allowOverlap) {
            if (client.options.getSoundVolume(SoundCategory.MUSIC) > 0.001f) {
                pendingToastQueue.clear();
                return;
            }
        }

        if (MusictoastConfig.INSTANCE.notificationStyle == NotificationStyle.TOAST) {
            if (!isVanillaMusicToastEnabled(client.options)) {
                pendingToastQueue.clear();
                return;
            }
        }

        String title = pendingToastQueue.poll();
        if (title == null) return;

        NotificationStyle style = MusictoastConfig.INSTANCE.notificationStyle;

        switch (style) {
            case TOAST:
                showToast(client, title);
                break;
            case SYSTEM:
                showSystemToast(client, title);
                break;
            case ADVANCEMENT:
                showAdvancementToast(client, title);
                break;
            case ACTION_BAR:
                showActionBar(client, title);
                break;
        }
    }

    private boolean isVanillaMusicToastEnabled(GameOptions options) {
        try {
            Class<?> optionsClass = options.getClass();

            try {
                Method getMusicToast = optionsClass.getMethod("getMusicToast");
                Object option = getMusicToast.invoke(options);
                Method getValue = option.getClass().getMethod("getValue");
                Object modeEnum = getValue.invoke(option);
                Method canShow = modeEnum.getClass().getMethod("canShowAsToast");
                return (boolean) canShow.invoke(modeEnum);

            } catch (NoSuchMethodException e1) {
                try {
                    Method getShowToast = optionsClass.getMethod("getShowNowPlayingToast");
                    Object option = getShowToast.invoke(options);
                    Method getValue = option.getClass().getMethod("getValue");
                    return (boolean) getValue.invoke(option);
                } catch (NoSuchMethodException e2) {
                    if (MusictoastConfig.INSTANCE.debug) {
                        System.out.println("[MusicToast Error] No compatible option found!");
                    }
                    return true;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            return true;
        }
    }

    private void showToast(MinecraftClient client, String title) {
        ToastManager toastManager = client.getToastManager();
        if (currentToast != null) {
            currentToast.forceHide();
            currentToast = null;
        }
        ExternalMusicToast newToast = new ExternalMusicToast(title);
        toastManager.add(newToast);
        this.currentToast = newToast;
    }

    private void showSystemToast(MinecraftClient client, String title) {
        if (currentToast != null) {
            currentToast.forceHide();
            currentToast = null;
        }
        client.getToastManager().add(SystemToast.create(
                client,
                SystemToast.Type.NARRATOR_TOGGLE,
                Text.translatable("record.nowPlaying", ""),
                Text.literal(title)
        ));
    }

    private void showAdvancementToast(MinecraftClient client, String title) {
        ToastManager toastManager = client.getToastManager();
        if (currentToast != null) {
            currentToast.forceHide();
            currentToast = null;
        }
        CustomAdvancementToast newToast = new CustomAdvancementToast(
                Text.translatable("record.nowPlaying", ""),
                Text.literal(title)
        );
        toastManager.add(newToast);
        this.currentToast = newToast;
    }

    private void showActionBar(MinecraftClient client, String rawTitle) {
        String separator = MusictoastConfig.INSTANCE.titleSeparator;
        int sepIndex = rawTitle.indexOf(separator);
        MutableText text;

        if (sepIndex != -1) {
            String titlePart = rawTitle.substring(0, sepIndex);
            String artistPart = rawTitle.substring(sepIndex + separator.length());
            text = Text.literal(titlePart).styled(s -> s.withColor(MusictoastConfig.INSTANCE.actionBarTitleColor))
                    .append(Text.literal(separator).formatted(Formatting.GRAY))
                    .append(Text.literal(artistPart).styled(s -> s.withColor(MusictoastConfig.INSTANCE.actionBarArtistColor)));
        } else {
            text = Text.literal(rawTitle).styled(s -> s.withColor(MusictoastConfig.INSTANCE.actionBarTitleColor));
        }

        client.inGameHud.setOverlayMessage(text, false);
    }
}