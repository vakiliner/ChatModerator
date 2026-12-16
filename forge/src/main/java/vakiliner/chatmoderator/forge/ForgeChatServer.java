package vakiliner.chatmoderator.forge;

import static java.util.Objects.requireNonNull;
import net.minecraft.server.MinecraftServer;
import vakiliner.chatmoderator.base.ChatPlayerList;
import vakiliner.chatmoderator.base.ChatServer;

public class ForgeChatServer extends vakiliner.chatcomponentapi.forge.ForgeChatServer implements ChatServer {
	private final ForgeChatModerator manager;

	public ForgeChatServer(ForgeChatModerator manager, MinecraftServer server) {
		super(ForgeChatModerator.PARSER, server);
		this.manager = requireNonNull(manager);
	}

	@Override
	public ChatPlayerList getPlayerList() {
		return this.manager.toChatPlayerList(this.server.getPlayerList());
	}
}
