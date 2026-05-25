package com.mealapp.ordering.factory;

import com.mealapp.ordering.domain.vendor.Vendor;
import com.mealapp.ordering.domain.vendor.VendorType;
import com.mealapp.ordering.implementation.vendor.BlueToKaiVendor;
import com.mealapp.ordering.implementation.vendor.KfcVendor;
import com.mealapp.ordering.implementation.vendor.StarbucksVendor;
import com.mealapp.ordering.implementation.vendor.ThirdWaveCoffeeVendor;

public class VendorFactory {

    private VendorFactory() {}

    public static Vendor createVendor(VendorType type) {
        switch (type) {
            case KFC:
                return new KfcVendor();
            case STARBUCKS:
                return new StarbucksVendor();
            case THIRD_WAVE_COFFEE:
                return new ThirdWaveCoffeeVendor();
            case BLUE_TOKAI:
                return new BlueToKaiVendor();
            default:
                throw new IllegalArgumentException("Unsupported vendor: " + type);
        }
    }
}
