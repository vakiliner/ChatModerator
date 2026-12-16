package vakiliner.chatmoderator.bukkit.event;

import static java.util.Objects.requireNonNull;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import vakiliner.chatmoderator.core.MutedPlayer;

public class PlayerMutedEvent extends Event {
	private static final HandlerList handlers = new HandlerList();
	private final MutedPlayer mute;

	public PlayerMutedEvent(MutedPlayer mute) {
		this.mute = requireNonNull(mute);
	}

	public PlayerMutedEvent(MutedPlayer mute, boolean isAsync) {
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
