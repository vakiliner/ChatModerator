package vakiliner.chatmoderator.bukkit;

import static java.util.Objects.requireNonNull;
import java.nio.file.Path;
import java.util.Collection;
import java.util.Set;
import java.util.stream.Collectors;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.Server;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.permissions.Permissible;
import org.bukkit.plugin.PluginDescriptionFile;
import com.google.common.collect.Sets;
import vakiliner.chatcomponentapi.ChatComponentAPIBukkitLoader;
import vakiliner.chatcomponentapi.base.ChatCommandSender;
import vakiliner.chatcomponentapi.component.ChatComponent;
import vakiliner.chatcomponentapi.craftbukkit.BukkitChatCommandSender;
import vakiliner.chatcomponentapi.craftbukkit.BukkitParser;
import vakiliner.chatmoderator.base.ChatModerator;
import vakiliner.chatmoderator.base.ChatOfflinePlayer;
import vakiliner.chatmoderator.base.ChatPlayer;
import vakiliner.chatmoderator.base.ChatPlayerList;
import vakiliner.chatmoderator.base.ChatServer;
import vakiliner.chatmoderator.base.Config;
import vakiliner.chatmoderator.bukkit.event.AutoModerationTriggerEvent;
import vakiliner.chatmoderator.bukkit.event.PlayerMutedEvent;
import vakiliner.chatmoderator.bukkit.event.PlayerUnmutedEvent;
import vakiliner.chatmoderator.core.MutedPlayer;
import vakiliner.chatmoderator.core.AutoModeration.CheckResult;
import vakiliner.chatmoderator.core.automod.MessageActions;

public class BukkitChatModerator extends ChatModerator {
	public static final BukkitParser PARSER = ChatComponentAPIBukkitLoader.PARSER;
	public final ConfigImpl config = new ConfigImpl();
	private ChatModeratorPlugin plugin;

	void init(ChatModeratorPlugin plugin) {
		this.plugin = requireNonNull(plugin);
		this.plugin.reloadConfig();
		this.setup();
	}

	void stop(ChatModeratorPlugin plugin) {
		this.stop();
	}

	void reloadConfig(FileConfiguration configuration) {
		this.config.reload(configuration);
		if (this.checkConfigUpdates(ConfigVersionType.BUKKIT)) {
			this.plugin.saveConfig();
		}
	}

	@Override
	public ChatModeratorPlugin getPlugin() {
		return this.plugin;
	}

	protected BukkitListener createListener() {
		return new BukkitListener(this);
	}

	@Override
	protected void log(String message) {
		this.plugin.getLogger().info(message);
	}

	@Override
	public Config getConfig() {
		return this.config;
	}

	@Override
	protected Path getDefaultFolderPath() {
		return this.plugin.getDataFolder().toPath();
	}

	@Override
	public Path getConfigPath() {
		return this.getDefaultFolderPath().resolve("config.yml");
	}

	@Override
	public String getName() {
		PluginDescriptionFile description = this.plugin.getDescription();
		String prefix = description.getPrefix();
		return prefix != null ? prefix : description.getName();
	}

	@Deprecated
	@Override
	public void broadcast(ChatComponent chatComponent, boolean admins) {
		Set<ChatCommandSender> recipients = Sets.newHashSet();
		String permission = admins ? Server.BROADCAST_CHANNEL_ADMINISTRATIVE : Server.BROADCAST_CHANNEL_USERS;
		for (Permissible permissible : Bukkit.getPluginManager().getPermissionSubscriptions(permission)) {
			if (permissible instanceof CommandSender && permissible.hasPermission(permission)) {
				recipients.add(this.toChatCommandSender((CommandSender) permissible));
			}
		}
		recipients.forEach((recipient) -> recipient.sendMessage(chatComponent));
	}

	@Deprecated
	@Override
	public Collection<ChatPlayer> getOnlinePlayers() {
		return Bukkit.getOnlinePlayers().stream().map(this::toChatPlayer).collect(Collectors.toList());
	}

	@Override
	protected boolean automodTrigger(ChatPlayer player, CheckResult checkResult, MessageActions actions) {
		AutoModerationTriggerEvent event = new AutoModerationTriggerEvent(((vakiliner.chatcomponentapi.craftbukkit.BukkitChatPlayer) player).getPlayer(), checkResult, actions, !Bukkit.isPrimaryThread());
		Bukkit.getPluginManager().callEvent(event);
		return !event.isCancelled();
	}

	@Override
	public void onMuted(MutedPlayer player) {
		PlayerMutedEvent event = new PlayerMutedEvent(player, !Bukkit.isPrimaryThread());
		Bukkit.getPluginManager().callEvent(event);
	}

	@Override
	public void onUnmuted(MutedPlayer player) {
		PlayerUnmutedEvent event = new PlayerUnmutedEvent(player, !Bukkit.isPrimaryThread());
		Bukkit.getPluginManager().callEvent(event);
	}

	public ChatOfflinePlayer getOfflinePlayerIfCached(String name) {
		OfflinePlayer player = Bukkit.getPlayerExact(name);
		if (player == null) for (OfflinePlayer target : Bukkit.getOfflinePlayers()) {
			if (target.getName().equalsIgnoreCase(name)) {
				player = target;
				break;
			}
		}
		return this.toChatOfflinePlayer(player);
	}

	public ChatPlayer toChatPlayer(Player player) {
		return player != null ? new BukkitChatPlayer(this, player) : null;
	}

	public ChatOfflinePlayer toChatOfflinePlayer(OfflinePlayer player) {
		if (player instanceof Player) {
			return this.toChatPlayer((Player) player);
		}
		return player != null ? new BukkitChatOfflinePlayer(this, player) : null;
	}

	public ChatCommandSender toChatCommandSender(CommandSender sender) {
		if (sender instanceof Player) {
			return this.toChatPlayer((Player) sender);
		}
		return sender != null ? new BukkitChatCommandSender(PARSER, sender) : null;
	}

	public ChatServer toChatServer(Server server) {
		return server != null ? new BukkitChatServer(this, server) : null;
	}

	public ChatPlayerList toChatPlayerList(Server server) {
		return server != null ? new BukkitChatServer(this, server) : null;
	}
}
