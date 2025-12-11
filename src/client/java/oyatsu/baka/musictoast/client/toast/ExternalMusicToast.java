package oyatsu.baka.musictoast.client.toast;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.toast.ToastManager;
import net.minecraft.client.util.ColorLerper;
import net.minecraft.text.Text;
import net.minecraft.util.DyeColor;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
public class ExternalMusicToast implements IMusicToast {
    private static final Identifier TEXTURE = Identifier.ofVanilla("toast/now_playing");
    private static final Identifier MUSIC_NOTES_ICON = Identifier.ofVanilla("icon/music_notes");
    private static final int TEXT_COLOR = DyeColor.LIGHT_GRAY.getSignColor();
    private static final long VISIBILITY_DURATION = 5000L;

    private final Text songTitle;
    private final int width;

    private int musicNoteColorChanges;
    private long lastMusicNoteColorChangeTime;
    private int musicNotesIconColor = -1;
    private Visibility currentVisibility = Visibility.SHOW;
    private boolean forceHidden = false;

    public ExternalMusicToast(String titleText) {
        this.songTitle = Text.literal(titleText);
        TextRenderer tr = net.minecraft.client.MinecraftClient.getInstance().textRenderer;
        this.width = 30 + tr.getWidth(this.songTitle) + 7;
    }

    @Override
    public void forceHide() {
        this.forceHidden = true;
    }

    @Override
    public int getWidth() {
        return this.width;
    }

    @Override
    public int getHeight() {
        return 30;
    }

    @Override
    public float getXPos(int scaledWindowWidth, float visibleWidthPortion) {
        return (float)this.getWidth() * visibleWidthPortion - (float)this.getWidth();
    }

    @Override
    public float getYPos(int topIndex) {
        return 0.0F;
    }

    @Override
    public Visibility getVisibility() {
        return this.currentVisibility;
    }

    @Override
    public void update(ToastManager manager, long time) {
        long currentTime = System.currentTimeMillis();
        if (currentTime > this.lastMusicNoteColorChangeTime + 25L) {
            this.musicNoteColorChanges++;
            this.lastMusicNoteColorChangeTime = currentTime;
            this.musicNotesIconColor = ColorLerper.lerpColor(ColorLerper.Type.MUSIC_NOTE, (float)this.musicNoteColorChanges);
        }

        double multiplier = manager.getNotificationDisplayTimeMultiplier();
        if (this.forceHidden || time > (long)(VISIBILITY_DURATION * multiplier)) {
            this.currentVisibility = Visibility.HIDE;
        }
    }

    @Override
    public void draw(DrawContext context, TextRenderer textRenderer, long startTime) {
        context.drawGuiTexture(RenderPipelines.GUI_TEXTURED, TEXTURE, 0, 0, this.getWidth(), this.getHeight());
        context.drawGuiTexture(RenderPipelines.GUI_TEXTURED, MUSIC_NOTES_ICON, 7, 7, 16, 16, this.musicNotesIconColor);
        context.drawTextWithShadow(textRenderer, this.songTitle, 30, 15 - 9 / 2, TEXT_COLOR);
    }
}