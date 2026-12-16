package vakiliner.chatmoderator.forge;

import static java.util.Objects.requireNonNull;
import java.util.Date;
import net.minecraft.entity.player.ServerPlayerEntity;
import vakiliner.chatmoderator.base.ChatPlayer;
import vakiliner.chatmoderator.base.ChatServer;
import vakiliner.chatmoderator.core.MutedPlayer;

public class ForgeChatPlayer extends vakiliner.chatcomponentapi.forge.ForgeChatPlayer implements ChatPlayer {
	private final ForgeChatModerator manager;

	public ForgeChatPlayer(ForgeChatModerator manager, ServerPlayerEntity player) {
		super(ForgeChatModerator.PARSER, player);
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
