package org.coupon.api.entities;

import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "client")
public class ClientEntity extends PanacheEntityBase {

    @Id
    public String userId;

    @Column(name = "nickname")
    public String nickname;

    @Column(name = "account_number")
    public Long accountNumber;
}
