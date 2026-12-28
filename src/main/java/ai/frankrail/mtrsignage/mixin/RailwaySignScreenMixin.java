package ai.frankrail.mtrsignage.mixin;

import ai.frankrail.mtrsignage.sign.SlotSigns;
import org.mtr.libraries.it.unimi.dsi.fastutil.longs.LongAVLTreeSet;
import org.mtr.libraries.it.unimi.dsi.fastutil.objects.ObjectArraySet;
import org.mtr.libraries.it.unimi.dsi.fastutil.objects.ObjectImmutableList;
import org.mtr.mapping.holder.MinecraftClient;
import org.mtr.mapping.holder.Screen;
import org.mtr.mapping.mapper.ScreenExtension;
import org.mtr.mapping.mapper.TextFieldWidgetExtension;
import org.mtr.mod.screen.DashboardListItem;
import org.mtr.mod.screen.DashboardListSelectorScreen;
import org.mtr.mod.screen.RailwaySignScreen;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Picking one of our slots opens the line / platform / exit list for that slot alone; the choice is written into the
 * slot's text when the list closes.
 */
@Mixin(value = RailwaySignScreen.class, remap = false)
public abstract class RailwaySignScreenMixin {

	@Shadow
	private int editingIndex;
	@Shadow
	@Final
	private String[] signIds;
	@Shadow
	@Final
	private String[] customTexts;
	@Shadow
	@Final
	private ObjectImmutableList<DashboardListItem> platformsForList;
	@Shadow
	@Final
	private ObjectImmutableList<DashboardListItem> exitsForList;
	@Shadow
	@Final
	private ObjectArraySet<DashboardListItem> routesForList;
	@Shadow
	@Final
	private TextFieldWidgetExtension textFieldCustomText;

	@Inject(method = "setNewSignId", at = @At("TAIL"))
	private void mtrsignage$openSlotSelector(String newSignId, CallbackInfo ci) {
		if (!SlotSigns.isSlotSign(newSignId) || editingIndex < 0 || editingIndex >= signIds.length) {
			return;
		}
		final int index = editingIndex;
		final LongAVLTreeSet ids = SlotSigns.parseIds(customTexts[index]);
		final ObjectImmutableList<DashboardListItem> list = SlotSigns.isLine(newSignId) ? new ObjectImmutableList<>(routesForList) : SlotSigns.isExit(newSignId) ? exitsForList : platformsForList;
		// Minecraft 1.20 does not initialise the sign screen again when it comes back, so the choice is stored here
		final Runnable onClose = () -> customTexts[index] = SlotSigns.formatIds(ids);
		MinecraftClient.getInstance().openScreen(new Screen(new DashboardListSelectorScreen(onClose, list, ids, false, false, (ScreenExtension) (Object) this)));
	}

	@Inject(method = "updateCustomTextField", at = @At("TAIL"))
	private void mtrsignage$hideTextField(CallbackInfo ci) {
		if (editingIndex >= 0 && editingIndex < signIds.length && SlotSigns.isSlotSign(signIds[editingIndex])) {
			textFieldCustomText.visible = false;
		}
	}
}
