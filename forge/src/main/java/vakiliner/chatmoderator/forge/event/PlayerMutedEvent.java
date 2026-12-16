package vakiliner.chatmoderator.forge.event;

import static java.util.Objects.requireNonNull;
import net.minecraftforge.eventbus.api.Event;
import vakiliner.chatmoderator.core.MutedPlayer;

public class PlayerMutedEvent extends Event {
	private final MutedPlayer mute;

	public PlayerMutedEvent(MutedPlayer mute) {
		this.mute = requireNonNull(mute);
	}

	public MutedPlayer getMute() {
		return this.mute;
	}
}
