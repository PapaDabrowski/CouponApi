package org.coupon.api.scheduler;

import io.quarkus.scheduler.Scheduled;
import io.vertx.core.impl.logging.Logger;
import io.vertx.core.impl.logging.LoggerFactory;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.coupon.api.entities.ClientEntity;
import org.coupon.api.entities.CouponEntity;
import org.coupon.api.entities.CouponUsageEntity;
import org.coupon.api.services.RedisService;

import java.util.List;
import java.util.Set;

@ApplicationScoped
public class SyncScheduler {

    @Inject
    RedisService redisService;

    @Scheduled(every = "3m", identity = "coupon-sync-job")
    @Transactional
    public void execute() {
        Set<String> pendingUsers = redisService.getAndClearPendingSyncUsers();
        if (!pendingUsers.isEmpty()) {
            for (String userId : pendingUsers) {
                syncUser(userId);
            }
            redisService.clearUserSyncWorker();
        }

        Set<String> pendingCoupons = redisService.getAndClearPendingSyncCoupons();
        if (!pendingCoupons.isEmpty()) {
            List<CouponEntity> couponsToUpdate = CouponEntity.find("couponId IN ?1", pendingCoupons).list();

            for (CouponEntity coupon : couponsToUpdate) {
                Long usage = redisService.getUsage(coupon.couponId);
                if (usage != null) {
                    coupon.currentUsage = usage;
                }
            }
        }
        redisService.clearCouponSyncWorker();
    }

    private void syncUser(String userId) {
        ClientEntity client = ClientEntity.find("userId", userId).firstResult();
        if (client == null) return;

        Set<String> redisCoupons = redisService.getUserCouponsFromCache(userId);
        if (redisCoupons.isEmpty()) return;

        List<CouponEntity> couponsInDb = CouponEntity.find("couponId IN ?1", redisCoupons).list();

        for (CouponEntity coupon : couponsInDb) {
            boolean alreadyExists = CouponUsageEntity.count("client = ?1 and coupon = ?2", client, coupon) > 0;

            if (!alreadyExists) {
                CouponUsageEntity usage = new CouponUsageEntity();
                usage.client = client;
                usage.coupon = coupon;
                usage.persist();
            }
        }
    }
}