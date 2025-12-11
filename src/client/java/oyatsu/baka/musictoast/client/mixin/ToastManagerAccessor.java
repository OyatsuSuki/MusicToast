package oyatsu.baka.musictoast.client.mixin;

import net.minecraft.client.toast.ToastManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import java.util.List;

@Mixin(ToastManager.class)
public interface ToastManagerAccessor {
    @Accessor("visibleEntries")
    List<?> getVisibleEntries();
}