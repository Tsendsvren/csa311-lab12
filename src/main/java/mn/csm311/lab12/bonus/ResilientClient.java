package mn.csm311.lab12.bonus;

import mn.csm311.lab12.task4.NonRetryableException;
import mn.csm311.lab12.task4.RetryExecutor;
import mn.csm311.lab12.task5.CircuitBreakerOpenException;
import mn.csm311.lab12.task5.SimpleCircuitBreaker;

import java.util.function.Supplier;

/**
 * НЭМЭЛТ ДААЛГАВАР: RetryExecutor + SimpleCircuitBreaker хослуулсан
 * тэсвэртэй клиент.
 *
 * Гүйцэтгэлийн логик:
 *  1. CircuitBreaker OPEN байвал шууд fallback буцаана.
 *  2. CircuitBreaker-ийг дамжуулан операцыг retry-тайгаар ажиллуулна.
 *  3. Бүх оролдлого бүтэлгүйтвэл (эсвэл CB дахин нээгдвэл) fallback буцаана.
 *
 * Энэ нь "thundering herd" болон cascading failure-аас хамгаалдаг.
 */
public class ResilientClient<T> {

    private final RetryExecutor retryExecutor;
    private final SimpleCircuitBreaker circuitBreaker;
    private final T fallback;

    public ResilientClient(RetryExecutor retryExecutor,
                        SimpleCircuitBreaker circuitBreaker,
                        T fallback) {
        this.retryExecutor = retryExecutor;
        this.circuitBreaker = circuitBreaker;
        this.fallback = fallback;
    }

    /**
     * Операцыг CircuitBreaker + RetryExecutor-ийн хамгаалалтаар ажиллуулна.
     * Бүх оролдлого бүтэлгүйтвэл эсвэл circuit нээлттэй байвал fallback буцаана.
     *
     * @param op  ажиллуулах операц
     * @return    операцын үр дүн эсвэл fallback утга
     */
    public T execute(Supplier<T> op) {
        try {
            return retryExecutor.execute(() -> circuitBreaker.execute(op));
        } catch (CircuitBreakerOpenException | NonRetryableException e) {
            // Circuit нээлттэй эсвэл retry хийх боломжгүй алдаа → fallback
            return fallback;
        } catch (RuntimeException e) {
            // Бүх retry дуусч, алдаа үлдвэл → fallback
            return fallback;
        }
    }

    /**
     * Одоогийн Circuit Breaker-ийн төлвийг буцаана (мониторингд хэрэгтэй).
     */
    public SimpleCircuitBreaker.State circuitState() {
        return circuitBreaker.state();
    }
}
