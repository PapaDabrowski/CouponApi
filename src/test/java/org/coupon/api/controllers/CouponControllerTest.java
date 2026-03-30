package org.coupon.api.controllers;


import io.quarkus.test.InjectMock;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.coupon.api.dto.Coupon;
import org.coupon.api.services.CouponService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;

@QuarkusTest
public class CouponControllerTest {

    @InjectMock
    CouponService couponService;

    DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Test
    public void testGetCoupon() {
        String couponId = "testGetCoupon";

        Coupon coupon = new Coupon(
                couponId.toLowerCase(),
                dtf.format(LocalDateTime.now()),
                100L,
                0L,
                "PL"
        );

        Mockito.when(couponService.getCoupon(anyString())).thenReturn(coupon);

        given().when().get("v1/coupon/testGetCoupon")
                .then().statusCode(200)
                .body("couponId", is(couponId.toLowerCase()))
                .body("usage_limit", is(100))
                .body("country_code", is("PL"))
                .body("current_usage", is(0))
                .body("creation_date", notNullValue());
    }

    @Test
    public void testGetCouponNotFound() {
        Mockito.when(couponService.getCoupon("non_existent")).thenReturn(null);

        given()
                .when()
                .get("/v1/coupon/non_existent")
                .then()
                .statusCode(404)
                .body(is("Coupon not found"));
    }

    @Test
    public void testCreateCouponSuccess() {
        Coupon coupon = new Coupon(
                "testCreateDuplicateCouponFails",
                null,
                10L,
                0L,
                "PL"
        );

        Mockito.when(couponService.registerCoupon(any())).thenReturn(coupon.couponId());

        given()
                .contentType(ContentType.JSON)
                .body(coupon)
                .post("/v1/coupon")
                .then()
                .statusCode(200);
    }

    @Test
    public void testCreateCouponWithoutRequiredFieldsCouponId() {
        Coupon coupon = new Coupon(
                null,
                null,
                100L,
                0L,
                "PL"
        );

        given()
                .contentType(ContentType.JSON)
                .body(coupon)
                .when()
                .post("/v1/coupon")
                .then()
                .statusCode(400);
    }

    @Test
    public void testCreateCouponWithoutRequiredFieldsUsageLimitEqualsZero() {
        Coupon coupon = new Coupon(
                "testCreateCouponWithoutRequiredFieldsUsageLimitEqualsZero",
                null,
                0L,
                0L,
                "PL"
        );

        given()
                .contentType(ContentType.JSON)
                .body(coupon)
                .when()
                .post("/v1/coupon")
                .then()
                .statusCode(400);
    }

    @Test
    public void testCreateDuplicateCouponFails() {
        Coupon coupon = new Coupon(
                "testCreateDuplicateCouponFails",
                null,
                10L,
                0L,
                "PL"
        );

        Mockito.when(couponService.getCoupon("testCreateDuplicateCouponFails")).thenReturn(null);

        given()
                .contentType(ContentType.JSON)
                .body(coupon)
                .post("/v1/coupon")
                .then()
                .statusCode(409)
                .body(is("Coupon already exists"));
    }

    @Test
    public void testRedeemCouponWithoutUser() {
        String couponId = "testRedeemCouponWithoutUser";

        Coupon coupon = new Coupon(
                couponId.toLowerCase(),
                null,
                1L,
                0L,
                "PL"
        );

        Mockito.when(couponService.getCoupon(couponId.toLowerCase())).thenReturn(coupon);
        Mockito.when(couponService.isLocationCompliant(coupon, "212.77.100.101")).thenReturn(true);
        Mockito.when(couponService.redeemCoupon(null , coupon)).thenReturn(coupon.couponId());

        given()
                .pathParam("couponId", "testRedeemCouponWithoutUser")
                .when().post("/v1/coupon/{couponId}/redeem")
                .then()
                .statusCode(200);
    }

    @Test
    public void testRedeemNonExistentCoupon() {
        given()
                .pathParam("couponId", "testRedeemNonExistentCoupon")
                .when().post("/v1/coupon/{couponId}/redeem")
                .then()
                .statusCode(404)
                .body(is("Coupon not found"));
    }

    @Test
    public void testRedeemCouponWrongCountryCode() {
            String couponId = "testRedeemCouponWrongCountryCode";

            Coupon coupon = new Coupon(
                    couponId.toLowerCase(),
                    null,
                    1L,
                    0L,
                    "DE"
            );

            Mockito.when(couponService.getCoupon(couponId.toLowerCase())).thenReturn(coupon);
            Mockito.when(couponService.isLocationCompliant(coupon, "PL")).thenReturn(false);

            given()
                    .pathParam("couponId", couponId)
                    .post("/v1/coupon/{couponId}/redeem")
                    .then()
                    .statusCode(409)
                    .body(is("Coupon is not available in your country"));
    }

    @Test
    public void testRedeemCouponUsedByUser() {
        String couponId = "testRedeemCouponUsedByUser";
        String user = "testUser";

        Coupon coupon = new Coupon(
                couponId.toLowerCase(),
                null,
                1L,
                0L,
                "PL"
        );

        Mockito.when(couponService.getCoupon(couponId.toLowerCase())).thenReturn(coupon);
        Mockito.when(couponService.isLocationCompliant(coupon, "212.77.100.101")).thenReturn(true);
        Mockito.when(couponService.isCouponUsedByUser(user, couponId.toLowerCase())).thenReturn(true);

        given()
                .pathParam("couponId", couponId)
                .post("/v1/coupon/{couponId}/redeem/" + user)
                .then()
                .statusCode(409)
                .body(is("Client has used coupon already"));
    }

    @Test
    public void testRedeemCouponExpired() {
        String couponId = "testRedeemCouponUsedByUser";
        String user = "testUser";

        Coupon coupon = new Coupon(
                couponId.toLowerCase(),
                null,
                1L,
                0L,
                "PL"
        );

        Mockito.when(couponService.getCoupon(couponId.toLowerCase())).thenReturn(coupon);
        Mockito.when(couponService.isLocationCompliant(coupon, "212.77.100.101")).thenReturn(true);
        Mockito.when(couponService.isCouponUsedByUser(user, couponId.toLowerCase())).thenReturn(false);
        Mockito.when(couponService.redeemCoupon(user, coupon)).thenReturn(null);

        given()
                .pathParam("couponId", couponId)
                .post("/v1/coupon/{couponId}/redeem/" + user)
                .then()
                .statusCode(409)
                .body(is("Coupon code is expired"));
    }
}
