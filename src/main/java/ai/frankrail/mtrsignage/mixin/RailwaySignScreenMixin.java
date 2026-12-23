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
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Picking one of our slots opens the line / platform list for that slot alone; the choice is written back into the
 * slot's text when the sign screen comes back.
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
	private ObjectArraySet<DashboardListItem> routesForList;
	@Shadow
	@Final
	private TextFieldWidgetExtension textFieldCustomText;

	@Unique
	private int mtrsignage$pendingIndex = -1;
	@Unique
	private LongAVLTreeSet mtrsignage$pendingIds = new LongAVLTreeSet();

	@Inject(method = "setNewSignId", at = @At("TAIL"))
	private void mtrsignage$openSlotSelector(String newSignId, CallbackInfo ci) {
		if (!SlotSigns.isSlotSign(newSignId) || editingIndex < 0 || editingIndex >= signIds.length) {
			return;
		}
		mtrsignage$pendingIndex = editingIndex;
		mtrsignage$pendingIds = SlotSigns.parseIds(customTexts[editingIndex]);
		final ObjectImmutableList<DashboardListItem> list = SlotSigns.isLine(newSignId) ? new ObjectImmutableList<>(routesForList) : platformsForList;
		MinecraftClient.getInstance().openScreen(new Screen(new DashboardListSelectorScreen(list, mtrsignage$pendingIds, false, false, (ScreenExtension) (Object) this)));
	}

	@Inject(method = "init2", at = @At("TAIL"))
	private void mtrsignage$storeSlotSelection(CallbackInfo ci) {
		final int index = mtrsignage$pendingIndex;
		mtrsignage$pendingIndex = -1;
		if (index >= 0 && index < customTexts.length && SlotSigns.isSlotSign(signIds[index])) {
			customTexts[index] = SlotSigns.formatIds(mtrsignage$pendingIds);
		}
	}

	@Inject(method = "updateCustomTextField", at = @At("TAIL"))
	private void mtrsignage$hideTextField(CallbackInfo ci) {
		if (editingIndex >= 0 && editingIndex < signIds.length && SlotSigns.isSlotSign(signIds[editingIndex])) {
			textFieldCustomText.visible = false;
		}
	}
}
