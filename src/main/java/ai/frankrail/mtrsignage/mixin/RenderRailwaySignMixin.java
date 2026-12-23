package ai.frankrail.mtrsignage.mixin;

import ai.frankrail.mtrsignage.client.PlatformIdRenderer;
import ai.frankrail.mtrsignage.sign.SlotSigns;
import org.mtr.libraries.it.unimi.dsi.fastutil.longs.LongAVLTreeSet;
import org.mtr.mapping.holder.BlockPos;
import org.mtr.mapping.holder.Direction;
import org.mtr.mapping.mapper.GraphicsHolder;
import org.mtr.mod.render.RenderRailwaySign;
import org.mtr.mod.render.StoredMatrixTransformations;
import org.mtr.mod.resource.SignResource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import javax.annotation.Nullable;

@Mixin(value = RenderRailwaySign.class, remap = false)
public abstract class RenderRailwaySignMixin {

	/**
	 * Per-slot line / platform slots are drawn by MTR's own line / platform code, fed with the slot's ids instead of the
	 * sign-wide selection. The platform id slot draws only the platform roundel.
	 */
	@Inject(method = "drawSign", at = @At("HEAD"), cancellable = true)
	private static void mtrsignage$drawSlotSign(GraphicsHolder graphicsHolder, @Nullable StoredMatrixTransformations storedMatrixTransformations, BlockPos pos, String signId, @Nullable String customText, float x, float y, float size, float maxWidthLeft, float maxWidthRight, LongAVLTreeSet selectedIds, Direction facing, int backgroundColor, RenderRailwaySign.DrawTexture drawTexture, CallbackInfo ci) {
		if (!SlotSigns.isSlotSign(signId)) {
			return;
		}
		ci.cancel();

		if (SlotSigns.isPlatformId(signId)) {
			if (storedMatrixTransformations == null) {
				// config screen preview: just the icon
				final SignResource sign = RenderRailwaySign.getSign(signId);
				if (sign != null) {
					final float signSize = (sign.getSmall() ? 0.75F : 1) * size;
					drawTexture.drawTexture(sign.getTexture(), x + (size - signSize) / 2, y + (size - signSize) / 2, signSize, false);
				}
			} else {
				PlatformIdRenderer.draw(storedMatrixTransformations, pos, SlotSigns.parseIds(customText), x, y, size, maxWidthRight, facing, backgroundColor);
			}
			return;
		}

		RenderRailwaySign.drawSign(graphicsHolder, storedMatrixTransformations, pos, SlotSigns.vanillaSignId(signId), null, x, y, size, maxWidthLeft, maxWidthRight, SlotSigns.parseIds(customText), facing, backgroundColor, drawTexture);
	}
}
