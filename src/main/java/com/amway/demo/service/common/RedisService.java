package com.amway.demo.service.common;

import static java.util.Objects.isNull;
import static java.util.Objects.nonNull;

import java.util.concurrent.TimeUnit;
import lombok.RequiredArgsConstructor;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RedisService {

    private final RedissonClient redissonClient;

    public boolean tryLock(String key, long leaseTime, TimeUnit unit) {

        RLock lock = redissonClient.getLock(key);

        if (isNull(lock)) {
            return false;
        }

        try {
            return lock.tryLock(-1, leaseTime, unit);
        } catch (InterruptedException e) {
            return false;
        }
    }

    public void unlock(String key) {

        RLock lock = redissonClient.getLock(key);

        if (nonNull(lock) && lock.isLocked() && lock.isHeldByCurrentThread()) {
            lock.unlock();
        }
    }
}
