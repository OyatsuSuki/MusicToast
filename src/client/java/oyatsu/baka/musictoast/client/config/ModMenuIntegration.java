package oyatsu.baka.musictoast.client.config;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import me.shedaniel.clothconfig2.api.AbstractConfigListEntry;
import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public class ModMenuIntegration implements ModMenuApi {

    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return parent -> {
            ConfigBuilder builder = ConfigBuilder.create()
                    .setParentScreen(parent)
                    .setTitle(Text.translatable("config.musictoast.title"));

            ConfigCategory general = builder.getOrCreateCategory(Text.translatable("config.musictoast.category.general"));
            ConfigEntryBuilder entryBuilder = builder.entryBuilder();

            // 监听模式
            general.addEntry(entryBuilder.startEnumSelector(
                            Text.translatable("config.musictoast.mode"),
                            MusictoastConfig.MonitoringMode.class,
                            MusictoastConfig.INSTANCE.mode
                    )
                    .setDefaultValue(MusictoastConfig.MonitoringMode.VISIBLE_ONLY)
                    .setTooltip(Text.translatable("config.musictoast.mode.tooltip"))
                    // [修改] 手动设置枚举名称转换器，因为我们移除了接口
                    .setEnumNameProvider(e -> ((MusictoastConfig.MonitoringMode) e).getText())
                    .setSaveConsumer(newValue -> MusictoastConfig.INSTANCE.mode = newValue)
                    .build());

            // 通知样式
            general.addEntry(entryBuilder.startEnumSelector(
                            Text.translatable("config.musictoast.style"),
                            MusictoastConfig.NotificationStyle.class,
                            MusictoastConfig.INSTANCE.notificationStyle
                    )
                    .setDefaultValue(MusictoastConfig.NotificationStyle.TOAST)
                    .setTooltip(Text.translatable("config.musictoast.style.tooltip"))
                    // [修改] 手动设置枚举名称转换器
                    .setEnumNameProvider(e -> ((MusictoastConfig.NotificationStyle) e).getText())
                    .setSaveConsumer(newValue -> MusictoastConfig.INSTANCE.notificationStyle = newValue)
                    .build());

            // ... 后续代码保持不变，直接复制之前的即可 ...
            // 为了完整性，我把剩下的也贴上

            List<AbstractConfigListEntry> actionBarEntries = new ArrayList<>();
            actionBarEntries.add(entryBuilder.startColorField(
                            Text.translatable("config.musictoast.color.title"),
                            MusictoastConfig.INSTANCE.actionBarTitleColor
                    )
                    .setDefaultValue(0xFFAA00)
                    .setTooltip(Text.translatable("config.musictoast.color.tooltip"))
                    .setSaveConsumer(newValue -> MusictoastConfig.INSTANCE.actionBarTitleColor = newValue)
                    .build());
            actionBarEntries.add(entryBuilder.startColorField(
                            Text.translatable("config.musictoast.color.artist"),
                            MusictoastConfig.INSTANCE.actionBarArtistColor
                    )
                    .setDefaultValue(0xAAAAAA)
                    .setTooltip(Text.translatable("config.musictoast.color.tooltip"))
                    .setSaveConsumer(newValue -> MusictoastConfig.INSTANCE.actionBarArtistColor = newValue)
                    .build());
            general.addEntry(entryBuilder.startSubCategory(
                            Text.translatable("config.musictoast.category.actionbar_settings"),
                            actionBarEntries
                    )
                    .setExpanded(false)
                    .setTooltip(Text.translatable("config.musictoast.category.actionbar_settings.tooltip"))
                    .build());

            general.addEntry(entryBuilder.startBooleanToggle(
                            Text.translatable("config.musictoast.overlap"),
                            MusictoastConfig.INSTANCE.allowOverlap
                    )
                    .setDefaultValue(false)
                    .setTooltip(Text.translatable("config.musictoast.overlap.tooltip"))
                    .setSaveConsumer(newValue -> MusictoastConfig.INSTANCE.allowOverlap = newValue)
                    .build());

            general.addEntry(entryBuilder.startStrField(
                            Text.translatable("config.musictoast.separator"),
                            MusictoastConfig.INSTANCE.titleSeparator
                    )
                    .setDefaultValue(" - ")
                    .setTooltip(Text.translatable("config.musictoast.separator.tooltip"))
                    .setSaveConsumer(newValue -> MusictoastConfig.INSTANCE.titleSeparator = newValue)
                    .build());

            general.addEntry(entryBuilder.startStrList(Text.translatable("config.musictoast.ignore"), MusictoastConfig.INSTANCE.ignoreStrings)
                    .setDefaultValue(MusictoastConfig.INSTANCE.ignoreStrings)
                    .setTooltip(Text.translatable("config.musictoast.ignore.tooltip"))
                    .setExpanded(false)
                    .setSaveConsumer(newValue -> MusictoastConfig.INSTANCE.ignoreStrings = newValue)
                    .build());

            general.addEntry(entryBuilder.startStrList(Text.translatable("config.musictoast.ignore_regex"), MusictoastConfig.INSTANCE.ignorePatterns)
                    .setDefaultValue(MusictoastConfig.INSTANCE.ignorePatterns)
                    .setTooltip(Text.translatable("config.musictoast.ignore_regex.tooltip"))
                    .setExpanded(false)
                    .setSaveConsumer(newValue -> MusictoastConfig.INSTANCE.ignorePatterns = newValue)
                    .build());

            general.addEntry(entryBuilder.startBooleanToggle(
                            Text.translatable("config.musictoast.debug"),
                            MusictoastConfig.INSTANCE.debug
                    )
                    .setDefaultValue(false)
                    .setTooltip(Text.translatable("config.musictoast.debug.tooltip"))
                    .setSaveConsumer(newValue -> MusictoastConfig.INSTANCE.debug = newValue)
                    .build());

            general.addEntry(entryBuilder.startStrList(Text.translatable("config.musictoast.processes"), MusictoastConfig.INSTANCE.processNames)
                    .setDefaultValue(MusictoastConfig.INSTANCE.processNames)
                    .setTooltip(Text.translatable("config.musictoast.processes.tooltip"))
                    .setExpanded(true)
                    .setSaveConsumer(newValue -> MusictoastConfig.INSTANCE.processNames = newValue)
                    .build());

            builder.setSavingRunnable(MusictoastConfig::save);

            return builder.build();
        };
    }
}