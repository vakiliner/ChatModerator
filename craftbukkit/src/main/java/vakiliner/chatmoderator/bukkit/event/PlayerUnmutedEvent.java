package vakiliner.chatmoderator.bukkit.event;

import static java.util.Objects.requireNonNull;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import vakiliner.chatmoderator.core.MutedPlayer;

public class PlayerUnmutedEvent extends Event {
	private static final HandlerList handlers = new HandlerList();
	private final MutedPlayer mute;

	public PlayerUnmutedEvent(MutedPlayer mute) {
		this.mute = requireNonNull(mute);
	}

	public PlayerUnmutedEvent(MutedPlayer mute, boolean isAsync) {
		super(isAsync);
		this.mute = requireNonNull(mute);
	}

	public MutedPlayer getMute() {
		return this.mute;
	}

	@Override
	public HandlerList getHandlers() {
		return handlers;
	}

	public static HandlerList getHandlerList() {
		return handlers;
	}
}
