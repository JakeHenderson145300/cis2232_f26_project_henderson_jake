package ca.hccis.pocketLedger.entity;

import java.math.BigDecimal;

/**
 * Form backing and display model for PocketLedger's CAD Currency Converter (Assignment 4).
 *
 * @author JH
 * @since 20261206
 */
public class CurrencyConverterEntity {

    private String direction = "TO_CAD";       // "TO_CAD" (Foreign -> CAD) or "FROM_CAD" (CAD -> Foreign)
    private String foreignCurrency = "USD";    // Selected non-CAD currency
    private BigDecimal amount = new BigDecimal("100.00");
    private String date;                       // Optional YYYY-MM-DD (blank = latest)

    // Calculated outputs from Frankfurter API
    private String rateDate;
    private String baseCode;
    private String quoteCode;
    private BigDecimal exchangeRate;
    private BigDecimal convertedAmount;
    private BigDecimal cadAmount;
    private BigDecimal budgetPercent;
    private String errorMessage;

    public String getDirection() {
        return direction;
    }

    public void setDirection(String direction) {
        this.direction = direction;
    }

    public String getForeignCurrency() {
        return foreignCurrency;
    }

    public void setForeignCurrency(String foreignCurrency) {
        this.foreignCurrency = foreignCurrency;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getRateDate() {
        return rateDate;
    }

    public void setRateDate(String rateDate) {
        this.rateDate = rateDate;
    }

    public String getBaseCode() {
        return baseCode;
    }

    public void setBaseCode(String baseCode) {
        this.baseCode = baseCode;
    }

    public String getQuoteCode() {
        return quoteCode;
    }

    public void setQuoteCode(String quoteCode) {
        this.quoteCode = quoteCode;
    }

    public BigDecimal getExchangeRate() {
        return exchangeRate;
    }

    public void setExchangeRate(BigDecimal exchangeRate) {
        this.exchangeRate = exchangeRate;
    }

    public BigDecimal getConvertedAmount() {
        return convertedAmount;
    }

    public void setConvertedAmount(BigDecimal convertedAmount) {
        this.convertedAmount = convertedAmount;
    }

    public BigDecimal getCadAmount() {
        return cadAmount;
    }

    public void setCadAmount(BigDecimal cadAmount) {
        this.cadAmount = cadAmount;
    }

    public BigDecimal getBudgetPercent() {
        return budgetPercent;
    }

    public void setBudgetPercent(BigDecimal budgetPercent) {
        this.budgetPercent = budgetPercent;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }
}
