package org.coupon.api.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.*;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record Coupon(
        @NotBlank(message = "Coupon Id is invalid or empty")
        @JsonProperty("couponId")
        String couponId,

        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        @JsonProperty("creation_date")
        String creationDate,

        @NotNull(message = "Provided usage limit is invalid or lower than 0")
        @Positive
        @Max(Long.MAX_VALUE)
        @JsonProperty("usage_limit")
        Long usageLimit,

        @JsonProperty("current_usage")
        Long currentUsage,

        @NotBlank(message = "Provided country is invalid or empty")
        @Size(min = 2, max = 2)
        @JsonProperty("country_code")
        @JsonAlias("country")
        String country
) {}
