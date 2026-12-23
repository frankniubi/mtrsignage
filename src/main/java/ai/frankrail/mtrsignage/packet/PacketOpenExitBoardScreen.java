package ai.frankrail.mtrsignage.packet;

import ai.frankrail.mtrsignage.client.MtrSignageClient;
import org.mtr.mapping.holder.BlockPos;
import org.mtr.mapping.registry.PacketHandler;
import org.mtr.mapping.tool.PacketBufferReceiver;
import org.mtr.mapping.tool.PacketBufferSender;

public final class PacketOpenExitBoardScreen extends PacketHandler {

	private final BlockPos blockPos;

	public PacketOpenExitBoardScreen(PacketBufferReceiver packetBufferReceiver) {
		blockPos = BlockPos.fromLong(packetBufferReceiver.readLong());
	}

	public PacketOpenExitBoardScreen(BlockPos blockPos) {
		this.blockPos = blockPos;
	}

	@Override
	public void write(PacketBufferSender packetBufferSender) {
		packetBufferSender.writeLong(blockPos.asLong());
	}

	@Override
	public void runClient() {
		MtrSignageClient.openExitBoardScreen(blockPos);
	}
}
