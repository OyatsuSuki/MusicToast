package oyatsu.baka.musictoast.client.toast;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.toast.ToastManager;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;

import java.util.List;

@Environment(EnvType.CLIENT)
public class CustomAdvancementToast implements IMusicToast {
    private static final Identifier TEXTURE = Identifier.ofVanilla("toast/advancement");
    private static final long DEFAULT_DURATION_MS = 5000L;

    private static final List<Item> MUSIC_DISCS = List.of(
            Items.MUSIC_DISC_13, Items.MUSIC_DISC_CAT, Items.MUSIC_DISC_BLOCKS, Items.MUSIC_DISC_CHIRP,
            Items.MUSIC_DISC_FAR, Items.MUSIC_DISC_MALL, Items.MUSIC_DISC_MELLOHI, Items.MUSIC_DISC_STAL,
            Items.MUSIC_DISC_STRAD, Items.MUSIC_DISC_WARD, Items.MUSIC_DISC_11, Items.MUSIC_DISC_WAIT,
            Items.MUSIC_DISC_OTHERSIDE, Items.MUSIC_DISC_5, Items.MUSIC_DISC_PIGSTEP, Items.MUSIC_DISC_RELIC,
            Items.MUSIC_DISC_CREATOR, Items.MUSIC_DISC_PRECIPICE
    );
    private static int currentDiscIndex = 0;

    private final Text title;
    private final Text description;
    private final ItemStack icon;
    private final int width;
    private Visibility visibility = Visibility.HIDE;
    private boolean forceHidden = false;

    public CustomAdvancementToast(Text title, Text description) {
        this.title = title;
        this.description = description;
        this.icon = new ItemStack(MUSIC_DISCS.get(currentDiscIndex));
        currentDiscIndex = (currentDiscIndex + 1) % MUSIC_DISCS.size();

        TextRenderer tr = MinecraftClient.getInstance().textRenderer;
        int titleWidth = tr.getWidth(title);
        int descWidth = tr.getWidth(description);
        int maxTextWidth = Math.max(titleWidth, descWidth);

        this.width = Math.max(160, 30 + maxTextWidth + 10);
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
        return 32;
    }

    @Override
    public Visibility getVisibility() {
        return this.visibility;
    }

    @Override
    public void update(ToastManager manager, long time) {
        double multiplier = manager.getNotificationDisplayTimeMultiplier();
        if (this.forceHidden || time >= (long)(DEFAULT_DURATION_MS * multiplier)) {
            this.visibility = Visibility.HIDE;
        } else {
            this.visibility = Visibility.SHOW;
        }
    }

    @Override
    public void draw(DrawContext context, TextRenderer textRenderer, long startTime) {
        context.drawGuiTexture(RenderPipelines.GUI_TEXTURED, TEXTURE, 0, 0, this.getWidth(), this.getHeight());

        int titleColor = -256;
        int k = 255;
        if (startTime < 1500L) {
            k = MathHelper.floor(MathHelper.clamp((float)(1500L - startTime) / 300.0F, 0.0F, 1.0F) * 255.0F);
        } else {
            k = MathHelper.floor(MathHelper.clamp((float)(startTime - 1500L) / 300.0F, 0.0F, 1.0F) * 252.0F);
        }

        context.drawText(textRenderer, this.title, 30, 6, titleColor | (k << 24), false);
        context.drawText(textRenderer, this.description, 30, 17, -1, false);
        context.drawItemWithoutEntity(this.icon, 8, 8);
    }
}