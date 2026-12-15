package vakiliner.chatmoderator.core;

import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.Collections;
import java.util.Date;
import java.util.Map;
import java.util.UUID;
import com.google.common.collect.Maps;
import com.google.gson.Gson;
import vakiliner.chatcomponentapi.base.ChatOfflinePlayer;
import vakiliner.chatmoderator.api.GsonMutedPlayer;
import vakiliner.chatmoderator.api.GsonMutes;
import vakiliner.chatmoderator.base.ChatModerator;
import vakiliner.chatmoderator.core.MutedPlayer.ModeratorType;
import vakiliner.chatmoderator.util.ScheduledExecuteTask;

public class MuteManager {
	private final Map<UUID, MutedPlayer> map = Maps.newHashMap();
	public final ScheduledExecuteTask<?> saveTask = new ScheduledExecuteTask<>(ChatModerator.SCHEDULED_FILE_SAVE_SERVICE, () -> {
		MuteManager.this.save();
		return null;
	}, 15);
	public Path filepath;

	public MutedPlayer get(UUID uuid) {
		return this.map.get(uuid);
	}

	public MutedPlayer get(UUID uuid, Date filterExpared) {
		if (filterExpared == null) return this.get(uuid);
		MutedPlayer mute = this.get(uuid);
		if (mute != null && !mute.isExpired(filterExpared)) {
			return mute;
		}
		return null;
	}

	public MutedPlayer getMutedPlayer(String name) {
		for (MutedPlayer mute : this.map.values()) {
			if (mute.getName().equalsIgnoreCase(name)) return mute;
		}
		return null;
	}

	public MutedPlayer getMutedPlayerExact(String name) {
		for (MutedPlayer mute : this.map.values()) {
			if (mute.getName().equals(name)) return mute;
		}
		return null;
	}

	public Map<UUID, MutedPlayer> map() {
		return Collections.unmodifiableMap(this.map);
	}

	public boolean mute(ChatOfflinePlayer player, String moderator, ModeratorType moderatorType, Integer duration, String reason) {
		Date now = new Date();
		synchronized (this.map) {
			MutedPlayer mute = this.map.get(player.getUniqueId());
			if (mute != null && !mute.isExpired(now)) return false;
			this.map.put(player.getUniqueId(), new MutedPlayer(player, moderator, moderatorType, now, duration, reason));
		}
		this.saveTask.submit();
		return true;
	}

	@Deprecated
	public boolean unmute(String name) {
		MutedPlayer mute = this.getMutedPlayer(name);
		return mute != null && this.unmute(mute.getUniqueId());
	}

	public boolean unmute(UUID uuid) {
		MutedPlayer mute;
		synchronized (this.map) {
			mute = this.map.remove(uuid);
		}
		if (mute != null) this.saveTask.submit();
		return mute != null && !mute.isExpired();
	}

	public synchronized void setup(Path path) throws IOException {
		this.reload(path, true);
		this.filepath = path;
	}

	public synchronized void stop() throws IOException {
		try {
			this.saveTask.waitCancel().join();
		} catch (Throwable ignore) {
		}
		Path filepath = this.filepath;
		if (filepath != null) {
			this.save(filepath);
			this.filepath = null;
		}
		this.map.clear();
	}

	public void reload() throws IOException {
		this.reload(false);
	}

	public void reload(File file) throws IOException {
		this.reload(file, false);
	}

	public void reload(Path path) throws IOException {
		this.reload(path, false);
	}

	public void reload(boolean saveIfNotExists) throws IOException {
		this.reload(this.filepath, saveIfNotExists);
	}

	public void reload(File file, boolean saveIfNotExists) throws IOException {
		this.reload(file, file.toPath(), saveIfNotExists);
	}

	public void reload(Path path, boolean saveIfNotExists) throws IOException {
		this.reload(path.toFile(), path, saveIfNotExists);
	}

	private void reload(File file, Path path, boolean saveIfNotExists) throws IOException {
		if (file.exists()) {
			GsonMutes mutes = new Gson().fromJson(new InputStreamReader(Files.newInputStream(path), StandardCharsets.UTF_8), GsonMutes.class);
			synchronized (this.map) {
				this.map.clear();
				for (GsonMutedPlayer mute : mutes) {
					this.map.put(mute.uuid, mute.toMutedPlayer());
				}
			}
		} else if (!file.getParentFile().exists()) {
			throw new NoSuchFileException(file.toString());
		} else if (saveIfNotExists) {
			synchronized (this.map) {
				this.map.clear();
			}
			this.save(path);
		}
	}

	public void save() throws IOException {
		this.save(this.filepath);
	}

	public void save(File file) throws IOException {
		this.save(file.toPath());
	}

	public void save(Path path) throws IOException {
		GsonMutes mutes = new GsonMutes();
		synchronized (this.map) {
			for (MutedPlayer mute : this.map.values()) {
				mutes.add(GsonMutedPlayer.fromMutedPlayer(mute));
			}
		}
		Files.write(path, new Gson().toJson(mutes).getBytes(StandardCharsets.UTF_8));
	}
}
