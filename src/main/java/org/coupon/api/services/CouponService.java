package org.coupon.api.services;


import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.coupon.api.dto.Coupon;
import org.coupon.api.entities.CouponEntity;
import org.coupon.api.entities.CouponUsageEntity;
import org.coupon.api.geolocation.GeolocationService;

import java.util.Objects;

@ApplicationScoped
public class CouponService {

    @Inject RedisService redisService;

    @Inject
    private GeolocationService geolocationService;

    public Coupon getCoupon(String couponId) {
        if (couponId == null) return null;

        Coupon cachedCupon = redisService.getCoupon(couponId);
        Long currUsage = redisService.getUsage(couponId);

        if (cachedCupon != null) {
            return new Coupon(
                    cachedCupon.couponId(),
                    cachedCupon.creationDate(),
                    cachedCupon.usageLimit(),
                    currUsage != null ? currUsage : cachedCupon.currentUsage(),
                    cachedCupon.country()
            );
        }

        CouponEntity couponEntity = CouponEntity.findById(couponId);
        if (couponEntity != null) {
            cachedCupon = new Coupon(
                    couponEntity.couponId,
                    couponEntity.creationDate,
                    couponEntity.usageLimit,
                    currUsage != null ? currUsage : couponEntity.currentUsage,
                    couponEntity.country
            );
            redisService.saveCouponToCache(cachedCupon);
        }
        return cachedCupon;
    }

    @Transactional
    public String registerCoupon(Coupon coupon) {
        if (this.getCoupon(coupon.couponId()) != null) {
            return null;
        }

        CouponEntity entity = new CouponEntity();
        entity.couponId = coupon.couponId();
        entity.creationDate = coupon.creationDate();
        entity.currentUsage = coupon.currentUsage();
        entity.usageLimit = coupon.usageLimit();
        entity.country = coupon.country();
        entity.persist();

        return coupon.couponId();
    }

    public String redeemCoupon(String clientId, Coupon coupon) {
        long currentUsage = redisService.redeemCupon(coupon);
        if (currentUsage > coupon.usageLimit()) return null;
        if (clientId != null)
            redisService.saveCouponUsedByUserToCache(clientId, coupon.couponId());

        return coupon.couponId();
    }

    public Boolean isLocationCompliant(Coupon coupon, String ipAddress) {
        return Objects.equals(coupon.country(), geolocationService.getCountryCode(ipAddress));
    }

    public boolean isCouponUsedByUser(String clientId, String couponId) {
        if (couponId == null) return false;

        if (redisService.isCouponUsedByUser(clientId, couponId)) return true;

        boolean isUsed = CouponUsageEntity.find("client.userId = ?1 and coupon.couponId = ?2", clientId, couponId)
                .firstResultOptional()
                .isPresent();
        if (!isUsed) {
            return false;
        }
        redisService.saveCouponUsedByUserToCache(clientId, couponId);

        return true;
    }
}