package vakiliner.chatmoderator.fabric.event;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import vakiliner.chatmoderator.core.MutedPlayer;

public final class PlayerMuteEvents {
	public static final Event<MuteEvent> MUTED = EventFactory.createArrayBacked(MuteEvent.class, (callbacks) -> (mute) -> {
		for (MuteEvent callback : callbacks) {
			callback.onMuted(mute);
		}
	});
	public static final Event<UnmuteEvent> UNMUTED = EventFactory.createArrayBacked(UnmuteEvent.class, (callbacks) -> (mute) -> {
		for (UnmuteEvent callback : callbacks) {
			callback.onUnmuted(mute);
		}
	});

	public static interface MuteEvent {
		void onMuted(MutedPlayer mute);
	}

	public static interface UnmuteEvent {
		void onUnmuted(MutedPlayer mute);
	}
}
