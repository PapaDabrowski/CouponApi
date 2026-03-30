package org.coupon.api.services;


import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import org.coupon.api.dto.Client;
import org.coupon.api.entities.ClientEntity;

import java.util.UUID;

@ApplicationScoped
public class ClientService {

    public Client getClient(String clientNickname) {
        if (clientNickname == null) return null;

        ClientEntity clientEntity = ClientEntity.findById(clientNickname);
        if (clientEntity != null) {
            return new Client(
                    clientEntity.userId,
                    clientEntity.nickname,
                    clientEntity.accountNumber
            );
        }
        return null;
    }

    @Transactional
    public String registerClient(Client client) {
        if (client.nickname() == null) {
            return null;
        }

        ClientEntity entity = new ClientEntity();
        entity.userId = UUID.randomUUID().toString();
        entity.nickname = client.nickname();
        entity.accountNumber = client.accountNumber();
        entity.persist();

        return entity.userId;
    }
}