package org.coupon.api.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.*;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record Client(
        @JsonProperty("clientId")
        String clientId,

        @NotNull(message = "Provided nickname is invalid or empty")
        @Size(min = 2, max = 15)
        @JsonProperty("nickname")
        String nickname,

        @NotNull(message = "Provided accountNumber is invalid or empty")
        @Positive
        @Max(Long.MAX_VALUE)
        @JsonProperty("account_number")
        Long accountNumber
) {}
