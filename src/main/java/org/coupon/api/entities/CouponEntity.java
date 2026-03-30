package org.coupon.api.entities;

import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import jakarta.persistence.*;

@Entity
@Table(name = "coupon")
public class CouponEntity extends PanacheEntityBase {

    @Id
    public String couponId;

    @Column(name = "creation_date")
    public String creationDate;

    @Column(name = "current_usage")
    public Long currentUsage;

    @Column(name = "usage_limit")
    public Long usageLimit;

    @Column(name = "country_code")
    public String country;
}
