package vakiliner.chatmoderator.fabric;

import static java.util.Objects.requireNonNull;
import java.util.Date;
import net.minecraft.server.level.ServerPlayer;
import vakiliner.chatmoderator.base.ChatPlayer;
import vakiliner.chatmoderator.base.ChatServer;
import vakiliner.chatmoderator.core.MutedPlayer;

public class FabricChatPlayer extends vakiliner.chatcomponentapi.fabric.FabricChatPlayer implements ChatPlayer {
	private final FabricChatModerator manager;

	public FabricChatPlayer(FabricChatModerator manager, ServerPlayer player) {
		super(FabricChatModerator.PARSER, player);
		this.manager = requireNonNull(manager);
	}

	@Override
	public ChatServer getServer() {
		return this.manager.toChatServer(this.player.server);
	}

	@Override
	public MutedPlayer getMute(Date filterExpired) {
		return this.manager.mutes.get(this.getUniqueId(), filterExpired);
	}

	@Override
	public boolean isBypassModeration() {
		return this.server.isSingleplayerOwner(this.player.getGameProfile());
	}

	@Override
	public boolean isBypassMutes() {
		return this.isOp();
	}
}
