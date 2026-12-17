
package com.example.projectconverter;

import java.util.Locale;

public class CurrencyConversion {


    private double amount;
    private String targetCurrency;
    private double rate;
    private double convertedAmount;


    public CurrencyConversion(double amount,
                              String targetCurrency,
                              double rate) {

        this.amount = amount;
        this.targetCurrency = targetCurrency;
        this.rate = rate;


        this.convertedAmount = amount * rate;
    }


    public double getAmount() {
        return amount;
    }

    public String getTargetCurrency() {
        return targetCurrency;
    }

    public double getRate() {
        return rate;
    }

    public double getConvertedAmount() {
        return convertedAmount;
    }


    public String getFormattedResult() {

        return String.format(
                Locale.US,
                "%.2f USD = %.2f %s",
                amount,
                convertedAmount,
                targetCurrency
        );
    }
}
