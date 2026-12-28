package ai.frankrail.mtrsignage.client;

import org.mtr.core.data.Station;
import org.mtr.core.data.StationExit;
import org.mtr.libraries.it.unimi.dsi.fastutil.longs.LongAVLTreeSet;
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
import org.mtr.mod.screen.EditStationScreen;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Exits below each other in one slot, each with its own destination, like MTR stacks platforms.
 */
public final class ExitStackRenderer implements IGui {

	private ExitStackRenderer() {
	}

	/**
	 * @param flipped whether the exit letters are at the right with the destinations to the left of them
	 */
	public static void draw(StoredMatrixTransformations storedMatrixTransformations, BlockPos pos, LongAVLTreeSet exitIds, boolean flipped, float x, float y, float size, float maxWidthLeft, float maxWidthRight, Direction facing, int backgroundColor) {
		final Station station = InitClient.findStation(pos);
		if (station == null || exitIds.isEmpty()) {
			return;
		}
		final List<String> exitNames = exitIds.longStream().mapToObj(EditStationScreen::deserializeExit).collect(Collectors.toList());
		final List<StationExit> exits = EditStationScreen.getStationExits(station, true).stream().filter(exit -> exitNames.contains(exit.getName())).collect(Collectors.toList());
		if (exits.isEmpty()) {
			return;
		}

		final float margin = size * (1 - BlockRailwaySign.SMALL_SIGN_PERCENTAGE) / 2;
		// One exit looks like MTR's own; more of them use the sign up to its edges
		final float verticalMargin = margin / exits.size();
		final float rowHeight = (size - verticalMargin * 2) / exits.size();
		final float tile = exits.size() == 1 ? rowHeight : rowHeight * 0.88F;
		final float edge = flipped ? x + size - margin : x + margin;
		final float textStart = flipped ? edge - tile : edge + tile;
		final float textWidth = ((flipped ? maxWidthLeft : maxWidthRight) + 1) * size - margin * 2 - tile;

		for (int i = 0; i < exits.size(); i++) {
			final StationExit exit = exits.get(i);
			final float rowTop = y + verticalMargin + i * rowHeight;
			final float tileTop = rowTop + (rowHeight - tile) / 2;
			drawImage(storedMatrixTransformations, DynamicTextureCache.instance.getExitSignLetter(exit.getName().substring(0, 1), exit.getName().substring(1), backgroundColor), flipped ? edge - tile : edge, tileTop, tile, tile, facing);

			if (!exit.getDestinations().isEmpty()) {
				final DynamicTextureCache.DynamicResource text = DynamicTextureCache.instance.getSignText(exit.getDestinations().get(0), flipped ? HorizontalAlignment.RIGHT : HorizontalAlignment.LEFT, margin / size, backgroundColor, ARGB_WHITE);
				final float width = Math.min(rowHeight * text.width / text.height, textWidth);
				if (width > 0) {
					drawImage(storedMatrixTransformations, text, flipped ? textStart - width : textStart, rowTop, width, rowHeight, facing);
				}
			}
		}
	}

	private static void drawImage(StoredMatrixTransformations storedMatrixTransformations, DynamicTextureCache.DynamicResource resource, float x, float y, float width, float height, Direction facing) {
		MainRenderer.scheduleRender(resource.identifier, true, QueuedRenderLayer.LIGHT_TRANSLUCENT, (graphicsHolder, offset) -> {
			storedMatrixTransformations.transform(graphicsHolder, offset);
			IDrawing.drawTexture(graphicsHolder, x, y, 0, x + width, y + height, 0, 0, 0, 1, 1, facing, -1, GraphicsHolder.getDefaultLight());
			graphicsHolder.pop();
		});
	}
}
