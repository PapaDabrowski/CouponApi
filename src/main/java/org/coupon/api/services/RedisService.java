package org.coupon.api.services;

import io.quarkus.redis.datasource.RedisDataSource;
import io.quarkus.redis.datasource.keys.KeyCommands;
import io.quarkus.redis.datasource.set.SetCommands;
import io.quarkus.redis.datasource.value.ValueCommands;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.coupon.api.dto.Coupon;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

@ApplicationScoped
public class RedisService {

    private static final String COUPON_PREFIX = "coupon:data:";
    private static final String COUPON_COUNTER_PREFIX = "coupon:usage:";
    private static final String USER_USED_COUPONS = "user:used_coupons:";

    private static final String PENDING_USER_USED_COUPONS = "user:pending:used_coupons:";
    private static final String PENDING_COUPONS = "coupon:pending:";

    private static final String PENDING_USER_SYNC_WORKER = "user:pending:sync:worker";
    private static final String PENDING_COUPON_SYNC_WORKER = "coupon:pending:sync:worker";


    private final ValueCommands<String, Coupon> couponCache;
    private final ValueCommands<String, Long> counterCache;
    private final SetCommands<String, String> setCache;
    private final KeyCommands<String> keyCommands;

    @Inject
    public RedisService(RedisDataSource redisDataSource) {
        this.counterCache = redisDataSource.value(Long.class);
        this.couponCache = redisDataSource.value(Coupon.class);
        this.setCache = redisDataSource.set(String.class);
        this.keyCommands = redisDataSource.key();
    }

    public Coupon getCoupon(String couponId) {
        if (couponId != null)
            return couponCache.get(COUPON_PREFIX + couponId);
        return null;
    }

    public void saveCouponToCache(Coupon coupon) {
        couponCache.setex(COUPON_PREFIX + coupon.couponId(), 60, coupon);
    }

    public void saveCouponUsedByUserToCache(String clientId, String couponId) {
        setCache.sadd(USER_USED_COUPONS + clientId, couponId);
        setCache.sadd(PENDING_USER_USED_COUPONS + clientId, couponId);
    }

    public Set<String> getAndClearPendingSyncUsers() {
        if (!setCache.smembers(PENDING_USER_SYNC_WORKER).isEmpty()) {
            return setCache.smembers(PENDING_USER_SYNC_WORKER);
        }

        try {
            if (keyCommands.exists(PENDING_USER_USED_COUPONS)) {
                keyCommands.rename(PENDING_USER_USED_COUPONS, PENDING_USER_SYNC_WORKER);
                return setCache.smembers(PENDING_USER_SYNC_WORKER);
            }
        } catch (Exception e) {
            return Collections.emptySet();
        }

        return Collections.emptySet();
    }

    public void clearUserSyncWorker() {
        keyCommands.del(PENDING_USER_SYNC_WORKER);
    }

    public Set<String> getAndClearPendingSyncCoupons() {
        if (!setCache.smembers(PENDING_COUPON_SYNC_WORKER).isEmpty()) {
            return setCache.smembers(PENDING_COUPON_SYNC_WORKER);
        }

        try {
            if (keyCommands.exists(PENDING_COUPONS)) {
                keyCommands.rename(PENDING_COUPONS, PENDING_COUPON_SYNC_WORKER);
                return setCache.smembers(PENDING_COUPON_SYNC_WORKER);
            }
        } catch (Exception e) {
            return Collections.emptySet();
        }
        return Collections.emptySet();
    }

    public void clearCouponSyncWorker() {
        keyCommands.del(PENDING_COUPON_SYNC_WORKER);
    }

    public long redeemCupon(Coupon coupon) {
        setCache.sadd(PENDING_COUPONS, coupon.couponId());
        Long usage = getUsage(coupon.couponId());
        if (usage == null) usage = coupon.currentUsage();
        if (usage < coupon.usageLimit()) {
            return counterCache.incr(COUPON_COUNTER_PREFIX + coupon.couponId());
        }

        return coupon.usageLimit() + 1;
    }

    public boolean isCouponUsedByUser(String clientId, String couponId) {
        return setCache.sismember(USER_USED_COUPONS + clientId, couponId);
    }

    public Long getUsage(String couponId) {
        return counterCache.get(COUPON_COUNTER_PREFIX + couponId.toLowerCase());
    }

    public Set<String> getUserCouponsFromCache(String clientId) {
        Set<String> coupons = setCache.smembers(USER_USED_COUPONS + clientId);
        return coupons != null ? coupons : new HashSet<>();
    }
}
