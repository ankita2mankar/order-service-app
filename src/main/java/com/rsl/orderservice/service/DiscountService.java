package com.rsl.orderservice.service;

import com.rsl.orderservice.exception.InvalidCouponException;
import com.rsl.orderservice.model.Coupon;
import com.rsl.orderservice.model.Customer;
import com.rsl.orderservice.repository.CouponRepository;
import com.rsl.orderservice.util.AppLogger;

import java.util.logging.Logger;

/**
 * Decides the discount percentage that applies to an order, based on
 * membership status and an optional coupon code.
 */
public class DiscountService {

    private static final Logger log = AppLogger.get(DiscountService.class);

    /** Loyalty discount for members, in whole percent. */
    private static final int MEMBER_PERCENT = 5;

    private final CouponRepository couponRepository;
    private final PricingService pricingService;

    public DiscountService(CouponRepository couponRepository, PricingService pricingService) {
        this.couponRepository = couponRepository;
        this.pricingService = pricingService;
    }

    /**
     * Validate that a coupon code (if provided) refers to a real coupon.
     *
     * <p>This is intended to be called <em>before</em> any order side
     * effects (e.g. inventory reservation) take place, so that an invalid
     * coupon code rejects the order early instead of partway through
     * processing.</p>
     *
     * @param couponCode the coupon code entered, or null/blank if none
     * @throws InvalidCouponException if the coupon code is unrecognized
     */
    public void validateCoupon(String couponCode) {
        if (couponCode != null && !couponCode.isBlank()) {
            Coupon coupon = couponRepository.findByCode(couponCode);
            if (coupon == null) {
                throw new InvalidCouponException(couponCode);
            }
        }
    }

    /**
     * Work out the total discount, in cents, for an order subtotal.
     *
     * <p>Rules:</p>
     * <ul>
     *   <li>Members get {@value #MEMBER_PERCENT}% off.</li>
     *   <li>A valid coupon code adds its own percentage on top.</li>
     * </ul>
     *
     * <p>Callers that go through {@link OrderService#placeOrder} will have
     * already had the coupon code checked by {@link #validateCoupon}, so an
     * unrecognized code should never reach this method in that flow. The
     * null-check below is a defense-in-depth fallback for any caller that
     * invokes this method directly without validating first: rather than
     * throwing, an unresolved coupon is simply ignored (treated as no
     * coupon applied).</p>
     *
     * @param subtotalCents the order subtotal, in cents
     * @param customer      the customer placing the order
     * @param couponCode    the coupon code entered, or null if none
     * @return the discount to subtract, in cents
     */
    public int discountCents(int subtotalCents, Customer customer, String couponCode) {
        int percent = 0;

        if (customer.isMember()) {
            percent += MEMBER_PERCENT;
        }

        if (couponCode != null && !couponCode.isBlank()) {
            Coupon coupon = couponRepository.findByCode(couponCode);
            if (coupon != null) {
                log.info("Applying coupon '" + couponCode + "' -> " + coupon.getPercentOff() + "%");
                percent += coupon.getPercentOff();
            } else {
                log.warning("Ignoring unknown coupon code '" + couponCode + "'");
            }
        }

        return pricingService.percentageDiscountCents(subtotalCents, percent);
    }
}
