package vakiliner.chatmoderator.fabric;

import static java.util.Objects.requireNonNull;
import com.mojang.brigadier.CommandDispatcher;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents.ServerStarted;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents.ServerStopped;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents.ServerStopping;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.MinecraftServer;
import vakiliner.chatmoderator.fabric.command.*;

class FabricListener implements ServerStarted, ServerStopping, ServerStopped {
	private final FabricChatModerator manager;

	protected FabricListener(FabricChatModerator manager) {
		this.manager = requireNonNull(manager);
	}

	@Override
	public void onServerStarted(MinecraftServer server) {
		this.manager.server = server;
		this.manager.startServer();
	}

	@Override
	public void onServerStopping(MinecraftServer server) {
		this.manager.stopServer();
	}

	@Override
	public void onServerStopped(MinecraftServer server) {
		this.manager.server = null;
	}

	public void register(CommandDispatcher<CommandSourceStack> dispatcher, boolean dedicated) {
		dispatcher.register(MuteCommand.register(this.manager, dispatcher));
		dispatcher.register(UnmuteCommand.register(this.manager, dispatcher));
		dispatcher.register(MuteListCommand.register(this.manager, dispatcher));
	}
}
