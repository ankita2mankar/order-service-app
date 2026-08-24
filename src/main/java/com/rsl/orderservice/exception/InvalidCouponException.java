package com.rsl.orderservice.exception;

/**
 * Thrown when an order is placed with a coupon code that does not exist.
 *
 * <p>This is a checked-at-the-boundary, unchecked exception: it is thrown
 * as soon as an unrecognized coupon code is detected (before any side
 * effects such as inventory reservation take place), so that callers can
 * catch it and handle the invalid input gracefully instead of the failure
 * surfacing as an opaque {@link NullPointerException} deeper in the call
 * stack.</p>
 */
public class InvalidCouponException extends RuntimeException {

    private final String couponCode;

    public InvalidCouponException(String couponCode) {
        super("Invalid or unrecognized coupon code: " + couponCode);
        this.couponCode = couponCode;
    }

    /** The coupon code that failed validation. */
    public String getCouponCode() {
        return couponCode;
    }
}
