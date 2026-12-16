package vakiliner.chatmoderator.core.automod;

import static java.util.Objects.requireNonNull;
import java.util.Optional;
import vakiliner.chatmoderator.api.GsonAutoModerationRule;
import vakiliner.chatmoderator.base.ChatPlayer;
import vakiliner.chatmoderator.core.AutoModeration;

public abstract class BaseAutoModerationRule {
	protected final AutoModeration automod;
	protected String name;
	protected boolean enabled = false;
	protected final EventType eventType;
	protected final BaseActions actions;

	public BaseAutoModerationRule(AutoModeration automod, String name, EventType eventType) {
		if (!this.isSupportEventType(this.eventType = requireNonNull(eventType))) {
			throw new IllegalArgumentException("Event type not support");
		}
		this.automod = requireNonNull(automod);
		this.name = requireNonNull(name);
		this.actions = this.eventType.createActions();
	}

	public BaseAutoModerationRule(AutoModeration automod, GsonAutoModerationRule rule) {
		if (!this.isSupportEventType(this.eventType = requireNonNull(EventType.getByInt(rule.event_type)))) {
			throw new IllegalArgumentException("Event type not support");
		}
		this.automod = requireNonNull(automod);
		this.name = requireNonNull(rule.name);
		this.enabled = Optional.ofNullable(rule.enabled).orElse(false);
		this.actions = this.eventType.createActions(rule.actions);
	}

	public String getName() {
		return this.name;
	}

	public EventType getEventType() {
		return this.eventType;
	}

	protected abstract boolean isSupportEventType(EventType eventType);

	public abstract TriggerType<?> getTriggerType();

	public boolean isEnabled() {
		return this.enabled;
	}

	public BaseActions getActions() {
		return this.actions;
	}

	public void setName(String name) {
		this.name = requireNonNull(name);
	}

	public void setEnabled(boolean enabled) {
		this.enabled = enabled;
	}

	public abstract MatchResult checkText(ChatPlayer player, String rawMessage);

	public GsonAutoModerationRule toGson() {
		GsonAutoModerationRule data = new GsonAutoModerationRule();
		data.name = this.name;
		data.event_type = this.eventType.asInt();
		data.trigger_type = this.getTriggerType().asInt();
		data.enabled = this.enabled;
		data.actions = this.actions.toGson();
		return data;
	}
}
