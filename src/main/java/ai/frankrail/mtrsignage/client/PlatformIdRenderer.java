package ai.frankrail.mtrsignage.client;

import org.mtr.core.data.NameColorDataBase;
import org.mtr.core.data.Station;
import org.mtr.libraries.it.unimi.dsi.fastutil.longs.LongAVLTreeSet;
import org.mtr.libraries.it.unimi.dsi.fastutil.longs.LongArrayList;
import org.mtr.mapping.holder.BlockPos;
import org.mtr.mapping.holder.Direction;
import org.mtr.mapping.mapper.GraphicsHolder;
import org.mtr.mod.InitClient;
import org.mtr.mod.block.BlockRailwaySign;
import org.mtr.mod.client.DynamicTextureCache;
import org.mtr.mod.client.IDrawing;
import org.mtr.mod.data.IGui;
import org.mtr.mod.render.MainRenderer;
import org.mtr.mod.render.QueuedRenderLayer;
import org.mtr.mod.render.StoredMatrixTransformations;

import java.util.stream.Collectors;

/**
 * The platform roundel alone: MTR's direction arrow texture generated square, so there is no room for the destination
 * text and only the route-coloured circle with the platform number is left.
 */
public final class PlatformIdRenderer implements IGui {

	private PlatformIdRenderer() {
	}

	public static void draw(StoredMatrixTransformations storedMatrixTransformations, BlockPos pos, LongAVLTreeSet platformIds, float x, float y, float size, float maxWidthRight, Direction facing, int backgroundColor) {
		final Station station = InitClient.findStation(pos);
		if (station == null || platformIds.isEmpty()) {
			return;
		}

		final LongArrayList sorted = station.savedRails.stream().sorted().mapToLong(NameColorDataBase::getId).filter(platformIds::contains).boxed().collect(Collectors.toCollection(LongArrayList::new));
		if (sorted.isEmpty()) {
			return;
		}

		final float margin = size * (1 - BlockRailwaySign.SMALL_SIGN_PERCENTAGE) / 2;
		final float tile = size - margin * 2;
		final float gap = margin / 2;
		final float available = (maxWidthRight + 1) * size - margin * 2;
		final float needed = sorted.size() * tile + (sorted.size() - 1) * gap;
		// shrink every roundel evenly rather than squeezing circles into ovals
		final float scale = Math.min(1, available / needed);
		final float image = size * scale;
		final float step = (tile + gap) * scale;
		final float top = y + (size - image) / 2;

		for (int i = 0; i < sorted.size(); i++) {
			// the generated circle sits at the image's left edge, padded top and bottom by the margin
			final float left = x + margin + i * step;
			final DynamicTextureCache.DynamicResource resource = DynamicTextureCache.instance.getDirectionArrow(sorted.getLong(i), false, false, HorizontalAlignment.LEFT, false, margin / size, 1, backgroundColor, ARGB_WHITE, backgroundColor);
			MainRenderer.scheduleRender(resource.identifier, true, QueuedRenderLayer.LIGHT_TRANSLUCENT, (graphicsHolderNew, offset) -> {
				storedMatrixTransformations.transform(graphicsHolderNew, offset);
				IDrawing.drawTexture(graphicsHolderNew, left, top, 0, left + image, top + image, 0, 0, 0, 1, 1, facing, -1, GraphicsHolder.getDefaultLight());
				graphicsHolderNew.pop();
			});
		}
	}
}
