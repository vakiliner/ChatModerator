package vakiliner.chatmoderator.util;

import static java.util.Objects.requireNonNull;
import java.util.concurrent.Callable;
import java.util.concurrent.Future;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class ScheduledFileSave<V> implements Callable<V> {
	private final ScheduledExecutorService executor;
	private final Callable<V> callable;
	private final int timeout;
	private volatile long lastSaveTimestamp;
	private Future<V> future;

	public ScheduledFileSave(ScheduledExecutorService executor, Callable<V> callable, int timeout, long lastSaveTimestamp) {
		this.executor = requireNonNull(executor);
		this.callable = requireNonNull(callable);
		this.timeout = timeout;
		this.lastSaveTimestamp = lastSaveTimestamp;
	}

	public ScheduledFileSave(ScheduledExecutorService executor, Callable<V> callable, int timeout) {
		this(executor, callable, timeout, System.currentTimeMillis());
	}

	public Future<V> submit() {
		return this.submit(this.timeout);
	}

	public synchronized Future<V> submit(int timeout) {
		if (this.isScheduled()) return null;
		long delay = this.lastSaveTimestamp + timeout - System.currentTimeMillis();
		if (delay > 0) {
			return this.future = this.executor.schedule(this, delay, TimeUnit.MILLISECONDS);
		} else {
			return this.future = this.executor.submit(this);
		}
	}

	public V call() throws Exception {
		try {
			return this.callable.call();
		} finally {
			this.lastSaveTimestamp = System.currentTimeMillis();
		}
	}

	public boolean isScheduled() {
		Future<V> future = this.future;
		return future != null && !future.isDone();
	}

	public boolean cancel() {
		Future<V> future = this.future;
		return future != null && future.cancel(false);
	}
}
