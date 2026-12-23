package ai.frankrail.mtrsignage.block;

import ai.frankrail.mtrsignage.MtrSignage;
import ai.frankrail.mtrsignage.packet.PacketOpenExitBoardScreen;
import org.mtr.mapping.holder.*;
import org.mtr.mapping.mapper.BlockEntityExtension;
import org.mtr.mapping.mapper.BlockExtension;
import org.mtr.mapping.mapper.BlockWithEntity;
import org.mtr.mapping.mapper.DirectionHelper;
import org.mtr.mapping.tool.HolderBase;
import org.mtr.mod.block.IBlock;

import javax.annotation.Nonnull;
import java.util.List;
import java.util.ArrayList;
import java.util.Collections;

/**
 * Exit information board. The block is the board's bottom-left cell (seen from the front); the board itself is drawn
 * {@code width} blocks to the right and {@code height} blocks up, flat against the wall behind the block.
 */
public class BlockExitBoard extends BlockExtension implements DirectionHelper, BlockWithEntity {

	public static final int MAX_WIDTH = 12;
	public static final int MAX_HEIGHT = 8;

	public BlockExitBoard() {
		super(org.mtr.mod.Blocks.createDefaultBlockSettings(true, blockState -> 15));
	}

	@Nonnull
	@Override
	public ActionResult onUse2(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
		return IBlock.checkHoldingBrush(world, player, () -> MtrSignage.REGISTRY.sendPacketToClient(ServerPlayerEntity.cast(player), new PacketOpenExitBoardScreen(pos)));
	}

	@Override
	public BlockState getPlacementState2(ItemPlacementContext ctx) {
		return getDefaultState2().with(new Property<>(FACING.data), ctx.getPlayerFacing().data);
	}

	@Nonnull
	@Override
	public VoxelShape getOutlineShape2(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
		return IBlock.getVoxelShapeByDirection(0, 0, 0, 16, 16, 1, IBlock.getStatePropertySafe(state, FACING));
	}

	@Override
	public void addBlockProperties(List<HolderBase<?>> properties) {
		properties.add(FACING);
	}

	@Nonnull
	@Override
	public BlockEntityExtension createBlockEntity(BlockPos blockPos, BlockState blockState) {
		return new BlockEntity(blockPos, blockState);
	}

	public static class BlockEntity extends BlockEntityExtension {

		private int boardWidth = 4;
		private int boardHeight = 2;
		private boolean showHeader = true;
		public static final int MAX_EXITS = 4096;
		public static final int MAX_TEXT_LENGTH = 256;
		public static final String DEFAULT_HEADER = "出口|Exit";
		private String headerText = DEFAULT_HEADER;
		private boolean allExits = false;
		private final List<String> selectedExits = new ArrayList<>();
		private static final String KEY_WIDTH = "board_width";
		private static final String KEY_HEIGHT = "board_height";
		private static final String KEY_SHOW_HEADER = "show_header";

		public BlockEntity(BlockPos pos, BlockState state) {
			super(MtrSignage.EXIT_BOARD_ENTITY.get(), pos, state);
		}

		@Override
		public void readCompoundTag(CompoundTag compoundTag) {
			boardWidth = compoundTag.contains(KEY_WIDTH) ? clamp(compoundTag.getInt(KEY_WIDTH), MAX_WIDTH) : 4;
			boardHeight = compoundTag.contains(KEY_HEIGHT) ? clamp(compoundTag.getInt(KEY_HEIGHT), MAX_HEIGHT) : 2;
			showHeader = !compoundTag.contains(KEY_SHOW_HEADER) || compoundTag.getBoolean(KEY_SHOW_HEADER);
			headerText = compoundTag.contains("header_text") ? limitText(compoundTag.getString("header_text")) : DEFAULT_HEADER;
			allExits = compoundTag.contains("all_exits") && compoundTag.getBoolean("all_exits");
			selectedExits.clear();
			final int count = Math.max(0, Math.min(MAX_EXITS, compoundTag.getInt("selected_exit_count")));
			for (int i = 0; i < count; i++) {
				selectedExits.add(limitText(compoundTag.getString("selected_exit_" + i)));
			}
		}

		@Override
		public void writeCompoundTag(CompoundTag compoundTag) {
			compoundTag.putInt(KEY_WIDTH, boardWidth);
			compoundTag.putInt(KEY_HEIGHT, boardHeight);
			compoundTag.putBoolean(KEY_SHOW_HEADER, showHeader);
			compoundTag.putString("header_text", headerText);
			compoundTag.putBoolean("all_exits", allExits);
			compoundTag.putInt("selected_exit_count", selectedExits.size());
			for (int i = 0; i < selectedExits.size(); i++) {
				compoundTag.putString("selected_exit_" + i, selectedExits.get(i));
			}
		}

		public void setData(int boardWidth, int boardHeight, boolean showHeader, String headerText, boolean allExits, List<String> selectedExits) {
			this.boardWidth = clamp(boardWidth, MAX_WIDTH);
			this.boardHeight = clamp(boardHeight, MAX_HEIGHT);
			this.showHeader = showHeader;
			this.headerText = limitText(headerText);
			this.allExits = allExits;
			this.selectedExits.clear();
			selectedExits.stream().limit(MAX_EXITS).map(BlockEntity::limitText).distinct().forEach(this.selectedExits::add);
			markDirty2();
		}

		private static String limitText(String text) {
			return text.substring(0, Math.min(MAX_TEXT_LENGTH, text.length()));
		}

		public String getHeaderText() {
			return headerText.trim().isEmpty() ? DEFAULT_HEADER : headerText;
		}

		public boolean getAllExits() {
			return allExits;
		}

		public List<String> getSelectedExits() {
			return Collections.unmodifiableList(selectedExits);
		}

		public int getBoardWidth() {
			return boardWidth;
		}

		public int getBoardHeight() {
			return boardHeight;
		}

		public boolean getShowHeader() {
			return showHeader;
		}

		@Override
		public double getRenderDistance2() {
			return 128;
		}

		private static int clamp(int value, int max) {
			return Math.max(1, Math.min(max, value));
		}
	}
}
