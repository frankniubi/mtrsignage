package ai.frankrail.mtrsignage.packet;

import ai.frankrail.mtrsignage.block.BlockExitBoard;
import org.mtr.mapping.holder.BlockEntity;
import org.mtr.mapping.holder.BlockPos;
import org.mtr.mapping.holder.MinecraftServer;
import org.mtr.mapping.holder.ServerPlayerEntity;
import org.mtr.mapping.registry.PacketHandler;
import org.mtr.mapping.tool.PacketBufferReceiver;
import org.mtr.mapping.tool.PacketBufferSender;
import org.mtr.mod.Init;
import java.util.ArrayList;
import java.util.List;

public final class PacketUpdateExitBoard extends PacketHandler {

	private final BlockPos blockPos;
	private final int boardWidth;
	private final int boardHeight;
	private final boolean showHeader;
	private final String headerText;
	private final boolean allExits;
	private final List<String> selectedExits;

	public PacketUpdateExitBoard(PacketBufferReceiver packetBufferReceiver) {
		blockPos = BlockPos.fromLong(packetBufferReceiver.readLong());
		boardWidth = packetBufferReceiver.readInt();
		boardHeight = packetBufferReceiver.readInt();
		showHeader = packetBufferReceiver.readBoolean();
		headerText = packetBufferReceiver.readString();
		allExits = packetBufferReceiver.readBoolean();
		final int count = packetBufferReceiver.readInt();
		if (count < 0 || count > BlockExitBoard.BlockEntity.MAX_EXITS) {
			throw new IllegalArgumentException("Invalid exit selection count");
		}
		selectedExits = new ArrayList<>();
		for (int i = 0; i < count; i++) {
			selectedExits.add(packetBufferReceiver.readString());
		}
	}

	public PacketUpdateExitBoard(BlockPos blockPos, int boardWidth, int boardHeight, boolean showHeader, String headerText, boolean allExits, List<String> selectedExits) {
		this.blockPos = blockPos;
		this.boardWidth = boardWidth;
		this.boardHeight = boardHeight;
		this.showHeader = showHeader;
		this.headerText = headerText;
		this.allExits = allExits;
		this.selectedExits = new ArrayList<>(selectedExits);
	}

	@Override
	public void write(PacketBufferSender packetBufferSender) {
		packetBufferSender.writeLong(blockPos.asLong());
		packetBufferSender.writeInt(boardWidth);
		packetBufferSender.writeInt(boardHeight);
		packetBufferSender.writeBoolean(showHeader);
		packetBufferSender.writeString(headerText);
		packetBufferSender.writeBoolean(allExits);
		packetBufferSender.writeInt(selectedExits.size());
		selectedExits.forEach(packetBufferSender::writeString);
	}

	@Override
	public void runServer(MinecraftServer minecraftServer, ServerPlayerEntity serverPlayerEntity) {
		if (!Init.isChunkLoaded(serverPlayerEntity.getEntityWorld(), blockPos)) {
			return;
		}
		final BlockEntity entity = serverPlayerEntity.getEntityWorld().getBlockEntity(blockPos);
		if (entity != null && entity.data instanceof BlockExitBoard.BlockEntity) {
			((BlockExitBoard.BlockEntity) entity.data).setData(boardWidth, boardHeight, showHeader, headerText, allExits, selectedExits);
		}
	}
}
