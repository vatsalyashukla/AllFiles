package com.mealapp.ordering.app;

import com.mealapp.ordering.domain.addon.AddonType;
import com.mealapp.ordering.domain.meal.Meal;
import com.mealapp.ordering.domain.meal.MealCategory;
import com.mealapp.ordering.domain.meal.MealSize;
import com.mealapp.ordering.domain.order.Order;
import com.mealapp.ordering.domain.order.OrderService;
import com.mealapp.ordering.domain.payment.PaymentStrategy;
import com.mealapp.ordering.domain.pricing.Coupon;
import com.mealapp.ordering.domain.pricing.PricingStrategy;
import com.mealapp.ordering.domain.theme.ThemeManager;
import com.mealapp.ordering.domain.theme.ThemeType;
import com.mealapp.ordering.domain.vendor.Vendor;
import com.mealapp.ordering.domain.vendor.VendorType;
import com.mealapp.ordering.factory.AddOnFactory;
import com.mealapp.ordering.factory.PricingStrategyFactory;
import com.mealapp.ordering.factory.VendorFactory;
import com.mealapp.ordering.implementation.payment.CODPayment;
import com.mealapp.ordering.implementation.payment.OnlinePayment;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Scanner;

public class MealOrderingConsole {

    private final Scanner scanner;
    private final OrderService orderService;
    private final ThemeManager themeManager;
    public static final Logger logger =
            LoggerFactory.getLogger(MealOrderingConsole.class);

    public MealOrderingConsole() {
        this.scanner = new Scanner(System.in);
        this.orderService = new OrderService();
        this.themeManager = ThemeManager.getInstance();
    }

    public void start() {
        displayWelcome();
        
        Vendor vendor = selectVendor();
        MealCategory category = selectMealCategory();
        Meal meal = vendor.createMeal(category);
        
        MealSize size = selectMealSize();
        
        meal = addAddons(meal);
        
        String customNotes = enterCustomNotes();
        
        PricingStrategy pricingStrategy = selectCoupon();

        paymentStrategy(meal);
        
        displayOrderSummary(meal, vendor, size, customNotes);
        
        if (confirmOrder()) {
            double finalPrice = orderService.placeOrder(new Order(meal, vendor, pricingStrategy, customNotes));
           logger.info("Order Placed Successfully");
            logger.info("{} rupees", finalPrice);
        } else {
            logger.info("Order cancelled");
        }
        
        endApplication();
    }

    private void displayWelcome() {

        logger.info("========================================");
        System.out.println();
        logger.info("    Welcome to Moonshine Bakers!");
        logger.info("    Current Theme: {}", themeManager.getName());
        logger.info("========================================");
        System.out.println();
        logger.info("Tip: type 't' anytime to change theme.");
        System.out.println();
    }

    private Vendor selectVendor() {
        logger.info("Select Vendor:");
        logger.info("1. KFC");
        logger.info("2. Starbucks");
        logger.info("3. Blue ToKai");
        logger.info("4. Third Wave Coffee");
        int choice = readChoiceWithTheme("Enter your choice (1-4): ", 1, 4);
        VendorType vendorType=null;
        switch (choice) {
            case 1:vendorType = VendorType.KFC;
            case 2:vendorType =VendorType.STARBUCKS;
            case 3:vendorType =VendorType.BLUE_TOKAI;
            case 4:vendorType =VendorType.THIRD_WAVE_COFFEE;
        }

        Vendor vendor = VendorFactory.createVendor(vendorType);
        logger.info("Selected: {}", vendor.getName());
        System.out.println();
        return vendor;
    }

    private MealCategory selectMealCategory() {
        logger.info("Select Meal Category:");
        logger.info("1. BREAKFAST");
        logger.info("2. LUNCH");
        logger.info("3. DINNER");
        int choice = readChoiceWithTheme("Enter your choice (1-3): ", 1, 3);
        
        MealCategory category = switch (choice) {
            case 1 -> MealCategory.BREAKFAST;
            case 3 -> MealCategory.DINNER;
            default -> MealCategory.LUNCH;
        };
        logger.info("Selected: {}\n", category);
        return category;
    }

    private MealSize selectMealSize() {
        logger.info("Select Meal Size:");
        logger.info("1. SMALL");
        logger.info("2. MEDIUM");
        logger.info("3. LARGE");
        int choice = readChoiceWithTheme("Enter your choice (1-3): ", 1, 3);
        
        MealSize size = switch (choice) {
            case 2 -> MealSize.MEDIUM;
            case 3 -> MealSize.LARGE;
            default -> MealSize.SMALL;
        };
        logger.info("Selected: {}\n", size);
        return size;
    }

    private Meal addAddons(Meal meal) {
        boolean addMore = true;
        
        while (addMore) {
            logger.info("Add Add-ons:");
            logger.info("1. CHEESE");
            logger.info("2. EXTRA_SPICY");
            logger.info("3. VEGGIES");
            int choice = readChoiceWithTheme("Enter your choice (1-3) or 0 to skip: ", 0, 3);
            
            if (choice > 0 && choice <= 3) {
                AddonType addon = switch (choice) {
                    case 1 -> AddonType.CHEESE;
                    case 2 -> AddonType.EXTRA_SPICY;
                    case 3 -> AddonType.VEGGIES;
                    default -> null;
                };
                if (addon != null) {
                    meal = AddOnFactory.addAddon(meal, addon);
                    logger.info("Added: {}\n", addon);
                }
            }
            
            String response = readLineAllowTheme("Add more add-ons? (yes/no): ").trim().toLowerCase();
            addMore = response.equals("yes") || response.equals("y");
            System.out.println();
        }
        
        return meal;
    }

    private String enterCustomNotes() {
        String notes = readLineAllowTheme("Enter custom notes for your order (or press Enter to skip): ").trim();
        if (!notes.isEmpty()) {
            logger.info("Notes saved: {}\n", notes);
        }
        return notes.isEmpty() ? "" : notes;
    }

    private PricingStrategy selectCoupon() {
        String response = readLineAllowTheme("Apply coupon? (yes/no): ").trim().toLowerCase();
        
        if (response.equals("yes") || response.equals("y")) {
            String couponCode = readLineAllowTheme("Enter coupon code: ").trim();
            int discount = readChoiceWithTheme("Enter discount percentage: ", 1, 100);
            
            Coupon coupon = new Coupon(couponCode, discount, true);
            logger.info("Coupon applied: {} ({}% off)\n", couponCode, discount);
            return PricingStrategyFactory.createStrategy(coupon);
        }
        
        logger.info("No coupon applied\n");
        return PricingStrategyFactory.createStrategy(null);
    }
    private void paymentStrategy(Meal meal) {
        logger.info("""
                Which payment option would you like to choose :\s
                1.Online Payment
                2.Cash on delivery""");
        int choice = readChoiceWithTheme("Enter your choice (1-2): ", 1, 2);
        PaymentStrategy paymentStrategy= (choice==1)?new OnlinePayment():new CODPayment();
        paymentStrategy.pay(meal);
    }

    private void displayOrderSummary(Meal meal, Vendor vendor, MealSize size, String notes) {
        logger.info("========================================");
        logger.info("         Order Summary");
        logger.info("========================================");
        logger.info("Vendor      : {}", vendor.getName());
        logger.info("Meal        : {}", meal.getDescription());
        logger.
                info("Meal Size   : {}", size);
        if (!notes.isEmpty()) {
            logger.info("Notes       : {}", notes);
        }
        logger.info("========================================\n");
    }

    private boolean confirmOrder() {
        String response = readLineAllowTheme("Confirm order? (yes/no): ").trim().toLowerCase();
        return response.equals("yes") || response.equals("y");
    }

    private String readLineAllowTheme(String prompt) {
        while (true) {
            logger.info(prompt);
            String input = scanner.nextLine().trim();
            if (isThemeCommand(input)) {
                changeTheme();
                continue;
            }
            return input;
        }
    }

    private int readChoiceWithTheme(String prompt, int min, int max) {
        while (true) {
            String input = readLineAllowTheme(prompt);
            try {
                int value = Integer.parseInt(input);
                if (value >= min && value <= max) {
                    return value;
                }
            } catch (NumberFormatException ignored) {
            }
            logger.info("Please enter a number between {} and {}.", min, max);
        }
    }

    private boolean isThemeCommand(String input) {
        String normalized = input.trim().toLowerCase();
        return normalized.equals("t") || normalized.equals("theme");
    }

    private void changeTheme() {
        logger.info("\nChange Theme:");
        logger.info("1. LIGHT");
        logger.info("2. DARK");
        int choice = readChoiceWithTheme("Choose theme (1-2): ", 1, 2);
        ThemeType selected = (choice == 1) ? ThemeType.LIGHT : ThemeType.DARK;
        themeManager.setTheme(selected);
        logger.info("Theme changed to {}\n", themeManager.getName());
    }

    private void endApplication() {
        logger.info("\n========================================");
        logger.info("   Thank you for ordering from");
        logger.info("        Moonshine Bakers!");
        logger.info("========================================\n");
        scanner.close();
    }
}
