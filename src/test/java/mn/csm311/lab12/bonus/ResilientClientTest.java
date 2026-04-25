package mn.csm311.lab12.bonus;

import mn.csm311.lab12.task4.NonRetryableException;
import mn.csm311.lab12.task4.RetryExecutor;
import mn.csm311.lab12.task5.SimpleCircuitBreaker;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Fault-injection тест: ResilientClient (RetryExecutor + SimpleCircuitBreaker).
 *
 * Хиймэл цаг (FakeClock) болон дуудлага бүртгэгч sleeper (RecordingSleeper)
 * ашигласнаар бодитоор унтахгүйгээр deterministic тестүүд хийнэ.
 */
class ResilientClientTest {

    // --- Туслах хэрэгслүүд ---

    static class FakeClock implements SimpleCircuitBreaker.Clock {
        long t = 0;
        @Override public long now() { return t; }
        void advance(long ms) { t += ms; }
    }

    static class RecordingSleeper implements RetryExecutor.Sleeper {
        final List<Long> delays = new ArrayList<>();
        @Override public void sleep(long millis) { delays.add(millis); }
    }

    // --- Тестийн өгөгдлүүд ---

    FakeClock clock;
    RecordingSleeper sleeper;
    RetryExecutor retry;
    SimpleCircuitBreaker cb;
    ResilientClient<String> client;

    @BeforeEach
    void setUp() {
        clock   = new FakeClock();
        sleeper = new RecordingSleeper();
        // 3 оролдлого, 50ms base delay
        retry   = new RetryExecutor(3, 50, sleeper);
        // 3 дараалсан алдаа → OPEN, 1000ms timeout
        cb      = new SimpleCircuitBreaker(3, 1000, clock);
        client  = new ResilientClient<>(retry, cb, "FALLBACK");
    }

    // 1. Амжилттай дуудлага — fallback биш, бодит утга буцаана
    @Test
    void returnsResultOnSuccess() {
        String result = client.execute(() -> "ok");
        assertEquals("ok", result);
        assertEquals(SimpleCircuitBreaker.State.CLOSED, client.circuitState());
    }

    // 2. Түр зуурын алдаа → retry → амжилт
    @Test
    void retriesTransientFailuresThenSucceeds() {
        AtomicInteger calls = new AtomicInteger();
        String result = client.execute(() -> {
            if (calls.incrementAndGet() < 3) throw new RuntimeException("transient");
            return "recovered";
        });
        assertEquals("recovered", result);
        assertEquals(3, calls.get());
        assertEquals(2, sleeper.delays.size(), "2 удаа хүлээнэ (3 оролдлогын хооронд)");
    }

    // 3. Бүх retry бүтэлгүйтвэл → fallback буцаана
    @Test
    void returnsFallbackWhenAllRetriesExhausted() {
        String result = client.execute(() -> { throw new RuntimeException("always fails"); });
        assertEquals("FALLBACK", result);
        assertEquals(2, sleeper.delays.size(), "3 оролдлого → 2 хүлээлт");
    }

    // 4. Хангалттай алдааны дараа CircuitBreaker нээгдэнэ → fallback шууд
    @Test
    void returnsFallbackWhenCircuitOpens() {
        // CB threshold = 3, retry = 3 → нэг execute-д 3 дуудлага хийнэ
        // Эхний execute: 3 retry бүтэлгүйтнэ → CB threshold хүрч нээгдэнэ
        client.execute(() -> { throw new RuntimeException("fail"); });
        assertEquals(SimpleCircuitBreaker.State.OPEN, client.circuitState());

        // Дараагийн execute: CB нээлттэй → шууд fallback
        AtomicInteger secondCalls = new AtomicInteger();
        String result = client.execute(() -> {
            secondCalls.incrementAndGet();
            return "should-not-reach";
        });
        assertEquals("FALLBACK", result);
        assertEquals(0, secondCalls.get(), "Circuit нээлттэй үед op дуудагдахгүй");
    }

    // 5. CB timeout-ын дараа HALF_OPEN → амжилттай дуудлага → CLOSED
    @Test
    void recoversAfterCircuitTimeout() {
        // Circuit нээх
        client.execute(() -> { throw new RuntimeException("fail"); });
        assertEquals(SimpleCircuitBreaker.State.OPEN, client.circuitState());

        // Timeout өнгөрүүлэх
        clock.advance(1001);
        assertEquals(SimpleCircuitBreaker.State.HALF_OPEN, client.circuitState());

        // Амжилттай дуудлага → CLOSED
        String result = client.execute(() -> "service-back");
        assertEquals("service-back", result);
        assertEquals(SimpleCircuitBreaker.State.CLOSED, client.circuitState());
    }

    // 6. NonRetryableException → retry хийхгүй, fallback шууд буцаана
    @Test
    void returnsFallbackOnNonRetryableException() {
        AtomicInteger calls = new AtomicInteger();
        String result = client.execute(() -> {
            calls.incrementAndGet();
            throw new NonRetryableException("400 bad request");
        });
        assertEquals("FALLBACK", result);
        assertEquals(1, calls.get(), "Retry хийхгүй — нэг л дуудлага");
        assertTrue(sleeper.delays.isEmpty(), "Хүлээлт байхгүй");
    }
}
