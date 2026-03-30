package org.coupon.api.controllers;

import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.coupon.api.dto.Coupon;
import org.coupon.api.services.CouponService;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Path("v1/coupon")
public class CouponController {

    private DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Inject
    private CouponService couponService;

    @GET
    @Path("/{couponId}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getCoupon(
            @Valid @PathParam("couponId") String couponId
    ) {
        Coupon coupon = couponService.getCoupon(couponId.toLowerCase());
        if (coupon == null) {
            return Response
                    .status(Response.Status.NOT_FOUND)
                    .entity("Coupon not found")
                    .build();
        }

        return Response.ok().entity(coupon).build();
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    public Response registerCoupon(
            @Valid Coupon coupon
    ) {
        LocalDateTime now = LocalDateTime.now();
        String id = couponService.registerCoupon(
                new Coupon
                        (
                                coupon.couponId().toLowerCase(),
                                dtf.format(now),
                                coupon.usageLimit(),
                                0L,
                                coupon.country()
                        )
        );

        if (id == null) {
            return Response
                    .status(Response.Status.CONFLICT)
                    .entity("Coupon already exists")
                    .build();
        }

        return Response.ok().build();
    }

    @POST
    @Path("/{couponId}/redeem")
    @Produces(MediaType.APPLICATION_JSON)
    public Response redeemCoupon(
            @Valid @PathParam("couponId") String couponId
    ) {
        return this.redeemCoupon(null, couponId.toLowerCase());
    }

    @POST
    @Path("/{couponId}/redeem/{clientId}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response redeemCouponWithClientId(
            @Valid @PathParam("couponId") String couponId,
            @Valid @PathParam("clientId") String clientId
    ) {
        return this.redeemCoupon(clientId, couponId.toLowerCase());
    }

    private Response redeemCoupon(String clientId, String couponId) {
        Coupon coupon = couponService.getCoupon(couponId);
        if (coupon == null) {
            return Response
                    .status(Response.Status.NOT_FOUND)
                    .entity("Coupon not found")
                    .build();
        }

        if (!couponService.isLocationCompliant(coupon, "212.77.100.101")
        ) {
            return Response.
                    status(Response.Status.CONFLICT)
                    .entity("Coupon is not available in your country")
                    .build();
        }

        if (clientId != null) {
            if (couponService.isCouponUsedByUser(clientId, couponId)) {
                return Response
                        .status(Response.Status.CONFLICT)
                        .entity("Client has used coupon already")
                        .build();
            }
        }

        if (couponService.redeemCoupon(clientId, coupon) == null) {
            return Response
                    .status(Response.Status.CONFLICT)
                    .entity("Coupon code is expired")
                    .build();
        }

        return Response.ok().build();
    }
}
