package vakiliner.chatmoderator.util;

import static java.util.Objects.requireNonNull;
import static java.util.concurrent.TimeUnit.SECONDS;
import java.util.concurrent.Callable;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Future;
import java.util.concurrent.ScheduledExecutorService;

public class ScheduledExecuteTask<V> implements Callable<V> {
	private final ScheduledExecutorService executor;
	private final Callable<V> callable;
	private final int timeout;
	private long lastExecutingNanos;
	private Future<V> future;
	private CompletableFuture<V> executingFuture;
	private boolean schedule;

	public ScheduledExecuteTask(ScheduledExecutorService executor, Callable<V> callable, int timeout, long lastExecutingNanos) {
		this.executor = requireNonNull(executor);
		this.callable = requireNonNull(callable);
		this.timeout = timeout;
		this.lastExecutingNanos = lastExecutingNanos;
	}

	public ScheduledExecuteTask(ScheduledExecutorService executor, Callable<V> callable, int timeout) {
		this(executor, callable, timeout, System.nanoTime());
	}

	public void submit() {
		this.submit(this.timeout);
	}

	public synchronized void submit(int timeout) {
		if (this.executor.isShutdown()) throw new IllegalStateException();
		if (this.executingFuture != null) {
			this.schedule = true;
			return;
		}
		if (this.future != null && !this.future.isCancelled()) return;

		long delay = (this.lastExecutingNanos - System.nanoTime()) / 1_000_000_000 + timeout;
		if (delay > 0) {
			this.future = this.executor.schedule(this, delay, SECONDS);
		} else {
			this.future = this.executor.submit(this);
		}
	}

	@Override
	public V call() throws Exception {
		CompletableFuture<V> future = new CompletableFuture<>();

		synchronized (this) {
			this.executingFuture = future;
		}

		try {
			if (Thread.interrupted()) throw new InterruptedException();
			V value = this.callable.call();
			future.complete(value);
			return value;
		} catch (Throwable err) {
			future.completeExceptionally(err);
			throw err;
		} finally {
			synchronized (this) {
				this.lastExecutingNanos = System.nanoTime();
				this.future = null;
				this.executingFuture = null;
				if (this.schedule) {
					this.schedule = false;
					this.future = this.executor.schedule(this, this.timeout, SECONDS);
				}
			}
		}
	}

	public synchronized boolean cancel() {
		if (this.schedule) {
			this.schedule = false;
			return true;
		}
		return this.future != null && this.future.cancel(false);
	}

	public synchronized CompletableFuture<?> waitCancel() {
		this.schedule = false;
		if (this.future == null || this.future.isDone()) return CompletableFuture.completedFuture(null);
		this.future.cancel(true);
		if (this.executingFuture != null) {
			return this.executingFuture;
		}
		return CompletableFuture.completedFuture(null);
	}
}
