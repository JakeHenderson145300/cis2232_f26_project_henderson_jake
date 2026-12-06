package ca.hccis.pocketLedger.entity;

import java.math.BigDecimal;

/**
 * Represents a single currency quote parsed from the Frankfurter v2 /rates JSON array.
 *
 * @author JH
 * @since 20261206
 */
public class ExchangeRateQuote {
    private String date;
    private String base;
    private String quote;
    private BigDecimal rate;
    private BigDecimal convertedAmount;

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public String getBase() { return base; }
    public void setBase(String base) { this.base = base; }

    public String getQuote() { return quote; }
    public void setQuote(String quote) { this.quote = quote; }

    public BigDecimal getRate() { return rate; }
    public void setRate(BigDecimal rate) { this.rate = rate; }

    public BigDecimal getConvertedAmount() { return convertedAmount; }
    public void setConvertedAmount(BigDecimal convertedAmount) { this.convertedAmount = convertedAmount; }
}
