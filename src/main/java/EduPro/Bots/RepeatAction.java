package EduPro.Bots;

import java.time.Duration;
import java.util.function.LongSupplier;

/** Throttles repeatable UI navigation/input only. Never use for save or confirm-delete. */
public final class RepeatAction {
  private final long interval;
  private final LongSupplier clock;
  private long last;
  private boolean attempted;

  public RepeatAction(Duration interval) {
    this(interval, System::nanoTime);
  }

  public RepeatAction(Duration interval, LongSupplier clock) {
    if (interval.isNegative()) throw new IllegalArgumentException("Negative repeat interval");
    this.interval = interval.toNanos();
    this.clock = clock;
  }

  public boolean run(Runnable operation) {
    long now = clock.getAsLong();
    if (attempted && now - last < interval) return false;
    attempted = true;
    last = now;
    operation.run();
    return true;
  }
}
