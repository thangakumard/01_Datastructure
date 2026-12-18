package myInterviews.Microsoft.sep_2026;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.locks.*;

/****
  In-Memory Rate Limiter Implementation
  
  Implement an in-memory RateLimiter class with a method boolean allowRequest(String clientId). 
  It should enforce a limit of maxRequests per windowSizeInSeconds for each client.
*/

public class RateLimiter {
    private final int maxRequests;
    private final long windowSizeMillis;
    private final ConcurrentHashMap<String, Deque<Long>> clientRequests;
    private final ConcurrentHashMap<String, ReentrantLock> clientLocks;

    public RateLimiter(int maxRequests, int windowSizeInSeconds) {
        this.maxRequests = maxRequests;
        this.windowSizeMillis = windowSizeInSeconds * 1000L;
        this.clientRequests = new ConcurrentHashMap<>();
        this.clientLocks = new ConcurrentHashMap<>();
    }

    public boolean allowRequest(String clientId) {
        long now = System.currentTimeMillis();
        ReentrantLock lock = clientLocks.computeIfAbsent(clientId, k -> new ReentrantLock());

        lock.lock();
        try {
            Deque<Long> timestamps = clientRequests.computeIfAbsent(clientId, k -> new ArrayDeque<>());

            while (!timestamps.isEmpty() && now - timestamps.peekFirst() >= windowSizeMillis) {
                timestamps.pollFirst();
            }

            if (timestamps.size() < maxRequests) {
                timestamps.addLast(now);
                return true;
            }
            return false;
        } finally {
            lock.unlock();
        }
    }
}
