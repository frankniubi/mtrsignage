package ai.frankrail.mtrsignage.client;

import ai.frankrail.mtrsignage.block.BlockExitBoard;
import ai.frankrail.mtrsignage.data.ExitBoardContent;
import java.util.ArrayList;
import java.util.List;
import org.mtr.core.data.Station;
import org.mtr.mapping.holder.*;
import org.mtr.mapping.mapper.BlockEntityRenderer;
import org.mtr.mapping.mapper.GraphicsHolder;
import org.mtr.mod.InitClient;
import org.mtr.mod.block.BlockRailwaySign;
import org.mtr.mod.block.IBlock;
import org.mtr.mod.client.DynamicTextureCache;
import org.mtr.mod.client.IDrawing;
import org.mtr.mod.data.IGui;
import org.mtr.mod.render.MainRenderer;
import org.mtr.mod.render.QueuedRenderLayer;
import org.mtr.mod.render.StoredMatrixTransformations;
import org.mtr.mod.screen.EditStationScreen;

/**
 * MTR-style black board with letter group headings, numbered child tiles and their complete destination names.
 */
public class RenderExitBoard extends BlockEntityRenderer<BlockExitBoard.BlockEntity> implements IGui {

	private static final Identifier WHITE = new Identifier("mtr", "textures/block/white.png");
	private static final Identifier EXIT_ICON = new Identifier("mtr", "textures/block/sign/exit_1.png");
	private static final float BORDER = 0.025F;
	private static final float CONTENT_INSET = BORDER + 0.025F;

	public RenderExitBoard(Argument dispatcher) {
		super(dispatcher);
	}

	@Override
	public void render(BlockExitBoard.BlockEntity entity, float tickDelta, GraphicsHolder graphicsHolder, int light, int overlay) {
		final World world = entity.getWorld2();
		if (world == null) {
			return;
		}
		final BlockPos pos = entity.getPos2();
		final BlockState state = world.getBlockState(pos);
		if (!(state.getBlock().data instanceof BlockExitBoard)) {
			return;
		}

		final Direction facing = IBlock.getStatePropertySafe(state, BlockExitBoard.FACING);
		final int boardWidth = entity.getBoardWidth();
		final int boardHeight = entity.getBoardHeight();

		// drawing frame: origin at the board's top-left corner, x to the viewer's right, y down, in blocks
		final StoredMatrixTransformations transformations = new StoredMatrixTransformations(0.5 + pos.getX(), 1 + pos.getY(), 0.5 + pos.getZ());
		transformations.add(graphicsHolderNew -> {
			graphicsHolderNew.rotateYDegrees(-facing.asRotation());
			graphicsHolderNew.rotateZDegrees(180);
			graphicsHolderNew.translate(-0.5, -(boardHeight - 1), 0.4375 - SMALL_OFFSET * 2);
		});

		MainRenderer.scheduleRender(WHITE, false, QueuedRenderLayer.LIGHT, (graphicsHolderNew, offset) -> {
			transformations.transform(graphicsHolderNew, offset);
			IDrawing.drawTexture(graphicsHolderNew, 0, 0, SMALL_OFFSET, boardWidth, boardHeight, SMALL_OFFSET, facing, ARGB_BLACK, GraphicsHolder.getDefaultLight());
			// Reverse the vertex winding for a full-size opaque silver back, outside the anchor model.
			IDrawing.drawTexture(graphicsHolderNew, boardWidth, 0, 0.0625F + SMALL_OFFSET * 3, 0, boardHeight, 0.0625F + SMALL_OFFSET * 3, facing.getOpposite(), 0xFFC0C0C0, GraphicsHolder.getDefaultLight());
			// Thin silver frame, in front of the black plate; content is inset so it cannot overlap the frame.
			final float borderZ = -SMALL_OFFSET;
			IDrawing.drawTexture(graphicsHolderNew, 0, 0, borderZ, boardWidth, BORDER, borderZ, facing, 0xFFC0C0C0, GraphicsHolder.getDefaultLight());
			IDrawing.drawTexture(graphicsHolderNew, 0, boardHeight - BORDER, borderZ, boardWidth, boardHeight, borderZ, facing, 0xFFC0C0C0, GraphicsHolder.getDefaultLight());
			IDrawing.drawTexture(graphicsHolderNew, 0, BORDER, borderZ, BORDER, boardHeight - BORDER, borderZ, facing, 0xFFC0C0C0, GraphicsHolder.getDefaultLight());
			IDrawing.drawTexture(graphicsHolderNew, boardWidth - BORDER, BORDER, borderZ, boardWidth, boardHeight - BORDER, borderZ, facing, 0xFFC0C0C0, GraphicsHolder.getDefaultLight());
			graphicsHolderNew.pop();
		});

		final float contentWidth = boardWidth - CONTENT_INSET * 2;
		final float contentHeight = boardHeight - CONTENT_INSET * 2;
		final StoredMatrixTransformations contentTransformations = transformations.copy();
		contentTransformations.add(graphicsHolderNew -> graphicsHolderNew.translate(CONTENT_INSET, CONTENT_INSET, 0));
		final Station station = InitClient.findStation(pos);
		final List<ExitBoardContent.Exit> available = new ArrayList<>();
		if (station != null) {
			EditStationScreen.getStationExits(station, false).forEach(exit -> available.add(new ExitBoardContent.Exit(exit.getName(), exit.getDestinations())));
		}
		final List<ExitBoardContent.Group> groups = ExitBoardContent.select(available, entity.getAllExits(), entity.getSelectedExits());
		// Pack whole groups into columns so children stay under their own heading.
		final ExitBoardLayout layout = new ExitBoardLayout(contentWidth, contentHeight, entity.getShowHeader(), groups.stream().mapToInt(group -> group.rows() - 1).toArray());
		final float top = layout.headerHeight;
		if (entity.getShowHeader()) {
			final float margin = top * (1 - BlockRailwaySign.SMALL_SIGN_PERCENTAGE) / 2;
			drawImage(contentTransformations, EXIT_ICON, margin, margin, top - margin * 2, top - margin * 2, facing);
			final float headerWidth = station == null ? contentWidth - top - margin * 2 : (contentWidth - top) * 0.55F - margin * 2;
			drawText(contentTransformations, entity.getHeaderText(), top + margin, 0, headerWidth, top, false, facing);
			if (station != null) {
				drawText(contentTransformations, station.getName(), contentWidth - margin, 0, (contentWidth - top) * 0.45F - margin * 2, top, true, facing);
			}
		}

		final float columnWidth = layout.columnWidth;
		final float rowHeight = layout.rowHeight;
		final float margin = rowHeight * (1 - BlockRailwaySign.SMALL_SIGN_PERCENTAGE) / 2;
		final float tile = rowHeight - margin * 2;
		for (int i = 0; i < groups.size(); i++) {
			final ExitBoardContent.Group group = groups.get(i);
			final float x = layout.columnOf[i] * columnWidth;
			float y = top + layout.rowOf[i] * rowHeight;
			if (!group.heading.isEmpty()) {
				drawExitTile(contentTransformations, group.heading, x + margin, y + margin, tile, facing);
				y += rowHeight;
			}
			for (ExitBoardContent.Exit exit : group.exits) {
				final float indent = group.heading.isEmpty() ? 0 : rowHeight * 0.25F;
				drawExitTile(contentTransformations, exit.name, x + indent + margin, y + margin, tile, facing);
				// The tile already contains C1/C2. Text is the actual destination, not a duplicate small code.
				for (int j = 0; j < exit.destinations.size(); j++) {
					drawText(contentTransformations, exit.destinations.get(j), x + indent + rowHeight + margin, y + j * rowHeight, columnWidth - indent - rowHeight - margin * 3, rowHeight, false, facing);
				}
				y += Math.max(1, exit.destinations.size()) * rowHeight;
			}
		}
	}

	private static void drawExitTile(StoredMatrixTransformations transformations, String name, float x, float y, float tile, Direction facing) {
		final DynamicTextureCache.DynamicResource letter = DynamicTextureCache.instance.getExitSignLetter(name.substring(0, 1), name.substring(1), ARGB_BLACK);
		drawImage(transformations, letter.identifier, x, y, tile, tile, facing);
	}

	@Override
	public boolean rendersOutsideBoundingBox2(BlockExitBoard.BlockEntity blockEntity) {
		return true;
	}

	@Override
	public int getRenderDistance2() {
		return 128;
	}

	private static void drawImage(StoredMatrixTransformations transformations, Identifier identifier, float x, float y, float width, float height, Direction facing) {
		MainRenderer.scheduleRender(identifier, true, QueuedRenderLayer.LIGHT_TRANSLUCENT, (graphicsHolderNew, offset) -> {
			transformations.transform(graphicsHolderNew, offset);
			IDrawing.drawTexture(graphicsHolderNew, x, y, width, height, facing, GraphicsHolder.getDefaultLight());
			graphicsHolderNew.pop();
		});
	}

	/**
	 * One sign-text row (MTR's {@code getSignText}), {@code x} being the left edge, or the right edge when right-aligned.
	 */
	private static void drawText(StoredMatrixTransformations transformations, String text, float x, float y, float maxWidth, float rowHeight, boolean alignRight, Direction facing) {
		if (text.isEmpty() || maxWidth <= 0) {
			return;
		}
		final DynamicTextureCache.DynamicResource resource = DynamicTextureCache.instance.getSignText(text, alignRight ? HorizontalAlignment.RIGHT : HorizontalAlignment.LEFT, (1 - BlockRailwaySign.SMALL_SIGN_PERCENTAGE) / 2, ARGB_BLACK, ARGB_WHITE);
		if (resource.height <= 0) {
			return;
		}
		final float width = Math.min(rowHeight * resource.width / resource.height, maxWidth);
		final float left = alignRight ? x - width : x;
		MainRenderer.scheduleRender(resource.identifier, true, QueuedRenderLayer.LIGHT_TRANSLUCENT, (graphicsHolderNew, offset) -> {
			transformations.transform(graphicsHolderNew, offset);
			IDrawing.drawTexture(graphicsHolderNew, left, y, 0, left + width, y + rowHeight, 0, 0, 0, 1, 1, facing, -1, GraphicsHolder.getDefaultLight());
			graphicsHolderNew.pop();
		});
	}
}
