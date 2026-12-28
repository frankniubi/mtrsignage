package ai.frankrail.mtrsignage.mixin;

import ai.frankrail.mtrsignage.client.ExitStackRenderer;
import ai.frankrail.mtrsignage.client.PlatformIdRenderer;
import ai.frankrail.mtrsignage.sign.SlotSigns;
import org.mtr.libraries.it.unimi.dsi.fastutil.longs.LongAVLTreeSet;
import org.mtr.mapping.holder.BlockPos;
import org.mtr.mapping.holder.Direction;
import org.mtr.mapping.mapper.GraphicsHolder;
import org.mtr.mod.block.BlockRailwaySign;
import org.mtr.mod.client.IDrawing;
import org.mtr.mod.data.IGui;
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
	 * Per-slot line / platform / exit slots are drawn by MTR's own code, fed with the slot's ids instead of the sign-wide
	 * selection. The platform id slot draws only the platform roundels, the exit stack one row for each exit.
	 */
	@Inject(method = "drawSign", at = @At("HEAD"), cancellable = true)
	private static void mtrsignage$drawSlotSign(GraphicsHolder graphicsHolder, @Nullable StoredMatrixTransformations storedMatrixTransformations, BlockPos pos, String signId, @Nullable String customText, float x, float y, float size, float maxWidthLeft, float maxWidthRight, LongAVLTreeSet selectedIds, Direction facing, int backgroundColor, RenderRailwaySign.DrawTexture drawTexture, CallbackInfo ci) {
		if (!SlotSigns.isSlotSign(signId)) {
			return;
		}
		ci.cancel();

		if (storedMatrixTransformations == null) {
			// config screen: the icon and what the slot is for
			final SignResource sign = RenderRailwaySign.getSign(signId);
			if (sign != null) {
				final float margin = size * (1 - BlockRailwaySign.SMALL_SIGN_PERCENTAGE) / 2;
				final boolean flipped = sign.getFlipCustomText();
				drawTexture.drawTexture(sign.getTexture(), x + margin, y + margin, size - margin * 2, false);
				IDrawing.drawStringWithFont(graphicsHolder, sign.getCustomText().getString(), flipped ? IGui.HorizontalAlignment.RIGHT : IGui.HorizontalAlignment.LEFT, IGui.VerticalAlignment.TOP, flipped ? x : x + size, y + margin, Math.max(0, (flipped ? maxWidthLeft : maxWidthRight) * size - margin), size - margin * 2, 0.01F, IGui.ARGB_WHITE, false, GraphicsHolder.getDefaultLight(), null);
			}
			return;
		}

		if (SlotSigns.isPlatformId(signId)) {
			PlatformIdRenderer.draw(storedMatrixTransformations, pos, SlotSigns.parseIds(customText), x, y, size, maxWidthRight, facing, backgroundColor);
			return;
		}

		if (SlotSigns.isExitStack(signId)) {
			ExitStackRenderer.draw(storedMatrixTransformations, pos, SlotSigns.parseIds(customText), SlotSigns.EXIT_STACK_FLIPPED.equals(signId), x, y, size, maxWidthLeft, maxWidthRight, facing, backgroundColor);
			return;
		}

		RenderRailwaySign.drawSign(graphicsHolder, storedMatrixTransformations, pos, SlotSigns.vanillaSignId(signId), null, x, y, size, maxWidthLeft, maxWidthRight, SlotSigns.parseIds(customText), facing, backgroundColor, drawTexture);
	}
}
