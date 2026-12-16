package vakiliner.chatmoderator.forge.event;

import static java.util.Objects.requireNonNull;
import net.minecraftforge.eventbus.api.Event;
import vakiliner.chatmoderator.core.MutedPlayer;

public class PlayerUnmutedEvent extends Event {
	private final MutedPlayer mute;

	public PlayerUnmutedEvent(MutedPlayer mute) {
		this.mute = requireNonNull(mute);
	}

	public MutedPlayer getMute() {
		return this.mute;
	}
}
