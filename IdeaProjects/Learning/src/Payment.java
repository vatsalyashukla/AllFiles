import java.util.HashMap;

public record Payment(double amount, String type) {
    public double calculateFee() {
        if (type.equals("CARD")) return amount * 0.02;
        if (type.equals("UPI")) return amount * 0.01;
        return 0;


    }
}

