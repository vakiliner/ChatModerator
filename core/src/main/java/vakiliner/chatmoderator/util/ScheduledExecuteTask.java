package vakiliner.chatmoderator.util;

import static java.util.Objects.requireNonNull;
import static java.util.concurrent.TimeUnit.SECONDS;
import java.util.concurrent.Callable;
import java.util.concurrent.Future;
import java.util.concurrent.ScheduledExecutorService;

public class ScheduledExecuteTask<V> implements Callable<V> {
	private final ScheduledExecutorService executor;
	private final Callable<V> callable;
	private final int timeout;
	private long lastExecutingNanos;
	private Future<V> future;
	private State state = State.IDLE;

	public ScheduledExecuteTask(ScheduledExecutorService executor, Callable<V> callable, int timeout, long lastExecutingNanos) {
		this.executor = requireNonNull(executor);
		this.callable = requireNonNull(callable);
		this.timeout = timeout;
		this.lastExecutingNanos = lastExecutingNanos;
	}

	public ScheduledExecuteTask(ScheduledExecutorService executor, Callable<V> callable, int timeout) {
		this(executor, callable, timeout, System.nanoTime());
	}

	public State getState() {
		return this.state;
	}

	public void submit() {
		this.submit(this.timeout);
	}

	public synchronized void submit(int timeout) {
		if (this.executor.isShutdown()) throw new IllegalStateException();
		if (this.state.isExecuting()) {
			this.state = State.EXECUTING_AND_SCHEDULE;
			return;
		}
		if (this.future != null && !this.future.isCancelled()) return;

		long delay = (this.lastExecutingNanos - System.nanoTime()) / 1_000_000 + timeout;
		if (delay > 0) {
			this.future = this.executor.schedule(this, delay, SECONDS);
		} else {
			this.future = this.executor.submit(this);
		}
	}

	@Override
	public V call() throws Exception {
		synchronized (this) {
			assert this.state == State.IDLE;
			this.state = State.EXECUTING;
		}

		try {
			return this.callable.call();
		} finally {
			synchronized (this) {
				this.lastExecutingNanos = System.nanoTime();
				this.future = null;
				assert this.state != State.IDLE;
				try {
					if (this.state == State.EXECUTING_AND_SCHEDULE) {
						this.future = this.executor.schedule(this, this.timeout, SECONDS);
					}
				} finally {
					this.state = State.IDLE;
				}
			}
		}
	}

	public synchronized boolean cancel() {
		switch (this.state) {
			case IDLE: return this.future != null && this.future.cancel(false);
			case EXECUTING_AND_SCHEDULE:
				this.state = State.EXECUTING;
				return true;
			default: return false;
		}
	}

	public static enum State {
		IDLE,
		EXECUTING,
		EXECUTING_AND_SCHEDULE;

		public boolean isExecuting() {
			return this == EXECUTING || this == EXECUTING_AND_SCHEDULE;
		}
	}
}
