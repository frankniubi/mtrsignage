package ai.frankrail.mtrsignage;

import ai.frankrail.mtrsignage.block.BlockExitBoard;
import ai.frankrail.mtrsignage.packet.PacketOpenExitBoardScreen;
import ai.frankrail.mtrsignage.packet.PacketUpdateExitBoard;
import net.fabricmc.api.ModInitializer;
import org.mtr.mapping.holder.Block;
import org.mtr.mapping.holder.Identifier;
import org.mtr.mapping.registry.BlockEntityTypeRegistryObject;
import org.mtr.mapping.registry.BlockRegistryObject;
import org.mtr.mapping.registry.Registry;
import org.mtr.mod.CreativeModeTabs;

public final class MtrSignage implements ModInitializer {

	public static final String MOD_ID = "mtrsignage";
	public static final Registry REGISTRY = new Registry();

	public static final BlockRegistryObject EXIT_BOARD = REGISTRY.registerBlockWithBlockItem(id("exit_board"), () -> new Block(new BlockExitBoard()), CreativeModeTabs.RAILWAY_FACILITIES);
	public static final BlockEntityTypeRegistryObject<BlockExitBoard.BlockEntity> EXIT_BOARD_ENTITY = REGISTRY.registerBlockEntityType(id("exit_board"), BlockExitBoard.BlockEntity::new, EXIT_BOARD::get);

	public static Identifier id(String path) {
		return new Identifier(MOD_ID, path);
	}

	@Override
	public void onInitialize() {
		REGISTRY.setupPackets(id("packet"));
		REGISTRY.registerPacket(PacketOpenExitBoardScreen.class, PacketOpenExitBoardScreen::new);
		REGISTRY.registerPacket(PacketUpdateExitBoard.class, PacketUpdateExitBoard::new);
		REGISTRY.init();
	}
}
