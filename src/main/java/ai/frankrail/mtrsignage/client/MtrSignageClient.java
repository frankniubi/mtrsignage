package ai.frankrail.mtrsignage.client;

import ai.frankrail.mtrsignage.MtrSignage;
import ai.frankrail.mtrsignage.block.BlockExitBoard;
import net.fabricmc.api.ClientModInitializer;
import org.mtr.mapping.holder.BlockEntity;
import org.mtr.mapping.holder.BlockPos;
import org.mtr.mapping.holder.ClientWorld;
import org.mtr.mapping.holder.MinecraftClient;
import org.mtr.mapping.holder.RenderLayer;
import org.mtr.mapping.holder.Screen;
import org.mtr.mapping.registry.RegistryClient;

public final class MtrSignageClient implements ClientModInitializer {

	public static final RegistryClient REGISTRY_CLIENT = new RegistryClient(MtrSignage.REGISTRY);

	@Override
	public void onInitializeClient() {
		REGISTRY_CLIENT.registerBlockEntityRenderer(MtrSignage.EXIT_BOARD_ENTITY, RenderExitBoard::new);
		REGISTRY_CLIENT.registerBlockRenderType(RenderLayer.getCutout(), MtrSignage.EXIT_BOARD);
		REGISTRY_CLIENT.setupPackets(MtrSignage.id("packet"));
		REGISTRY_CLIENT.init();
	}

	public static void openExitBoardScreen(BlockPos blockPos) {
		final MinecraftClient minecraftClient = MinecraftClient.getInstance();
		final ClientWorld clientWorld = minecraftClient.getWorldMapped();
		if (clientWorld == null) {
			return;
		}
		final BlockEntity entity = clientWorld.getBlockEntity(blockPos);
		if (entity != null && entity.data instanceof BlockExitBoard.BlockEntity) {
			minecraftClient.openScreen(new Screen(new ExitBoardScreen(blockPos, (BlockExitBoard.BlockEntity) entity.data)));
		}
	}
}
