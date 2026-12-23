package ai.frankrail.mtrsignage.mixin;

import ai.frankrail.mtrsignage.sign.SlotSigns;
import org.mtr.mod.block.RailwaySignTextData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * MTR keeps a slot's per-slot text only for free-text signs. Our slots keep their own ids in that text, so they count as
 * free text for storage, sync and the config packet (on both sides).
 */
@Mixin(value = RailwaySignTextData.class, remap = false)
public abstract class RailwaySignTextDataMixin {

	@Inject(method = "isFreeText", at = @At("HEAD"), cancellable = true)
	private static void mtrsignage$keepSlotIds(String signId, CallbackInfoReturnable<Boolean> cir) {
		if (SlotSigns.isSlotSign(signId)) {
			cir.setReturnValue(true);
		}
	}
}
