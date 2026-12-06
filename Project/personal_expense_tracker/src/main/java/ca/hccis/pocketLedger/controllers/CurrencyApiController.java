package ca.hccis.pocketLedger.controllers;

import ca.hccis.pocketLedger.entity.CurrencyConverterEntity;
import ca.hccis.pocketLedger.util.CisUtilityNetwork;
import org.json.JSONArray;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Controller to administer calls to the Frankfurter Exchange Rate API anchored to CAD (Assignment 4).
 *
 * @author JH
 * @since 20261206
 */
@Controller
@RequestMapping("/currency")
public class CurrencyApiController {

    private static final Logger logger = LoggerFactory.getLogger(CurrencyApiController.class);
    private static final BigDecimal MONTHLY_BUDGET_CAD = new BigDecimal("2000.00");
    private static final String API_HOST = "https://" + "api." + "frankfurter.dev";
    private static Map<String, String> cachedCurrencies = new LinkedHashMap<>();

    /**
     * Loads available non-CAD fiat currencies from Frankfurter /v2/currencies (cached after first load).
     *
     * @return Map of ISO code -> display label (e.g., "USD - United States Dollar ($)")
     */
    private Map<String, String> loadCurrencies() {
        if (!cachedCurrencies.isEmpty()) {
            return cachedCurrencies;
        }
        Map<String, String> currencyMap = new LinkedHashMap<>();
        try {
            String currenciesUrl = API_HOST + "/v2/currencies";
            String json = CisUtilityNetwork.connectToApi(currenciesUrl);
            if (json != null && json.trim().startsWith("[")) {
                JSONArray array = new JSONArray(json);
                for (int i = 0; i < array.length(); i++) {
                    JSONObject obj = array.getJSONObject(i);
                    String code = obj.optString("iso_code");
                    String name = obj.optString("name");
                    String symbol = obj.optString("symbol");
                    String type = obj.optString("type");
                    if (!code.isEmpty() && !"CAD".equalsIgnoreCase(code)
                            && ("currency".equalsIgnoreCase(type) || type.isEmpty())) {
                        currencyMap.put(code, code + " - " + name + (symbol.isEmpty() ? "" : " (" + symbol + ")"));
                    }
                }
            }
        } catch (Exception e) {
            logger.warn("Could not load /v2/currencies from Frankfurter API: {}", e.getMessage());
        }
        if (!currencyMap.isEmpty()) {
            cachedCurrencies = currencyMap;
        }
        return currencyMap;
    }

    /**
     * Displays the CAD Currency Converter page.
     *
     * @param model Spring MVC Model
     * @return View path
     */
    @RequestMapping("")
    public String home(Model model) {
        model.addAttribute("currencyConverterEntity", new CurrencyConverterEntity());
        model.addAttribute("currencies", loadCurrencies());
        model.addAttribute("maxDate", LocalDate.now().toString());
        return "externalapi/currency";
    }

    /**
     * Calls Frankfurter /v2/rate/{base}/{quote} to convert between CAD and the selected foreign currency,
     * and calculates the CAD impact against PocketLedger's $2,000.00 monthly budget.
     *
     * @param model                   Spring MVC Model
     * @param currencyConverterEntity Form backing object
     * @return View path with conversion results
     */
    @RequestMapping("/submit")
    public String submitExternalApiCall(
            Model model,
            @ModelAttribute("currencyConverterEntity") CurrencyConverterEntity currencyConverterEntity) {

        model.addAttribute("currencies", loadCurrencies());
        model.addAttribute("maxDate", LocalDate.now().toString());

        if (currencyConverterEntity.getAmount() == null
                || currencyConverterEntity.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            currencyConverterEntity.setErrorMessage("Please enter an amount greater than $0.00.");
            model.addAttribute("currencyConverterEntity", currencyConverterEntity);
            return "externalapi/currency";
        }

        try {
            String foreignCode = currencyConverterEntity.getForeignCurrency().toUpperCase();
            boolean fromCad = "FROM_CAD".equalsIgnoreCase(currencyConverterEntity.getDirection());

            String baseCode = fromCad ? "CAD" : foreignCode;
            String quoteCode = fromCad ? foreignCode : "CAD";

            String apiUrl = API_HOST + "/v2/rate/"
                    + URLEncoder.encode(baseCode, StandardCharsets.UTF_8) + "/"
                    + URLEncoder.encode(quoteCode, StandardCharsets.UTF_8);

            if (currencyConverterEntity.getDate() != null && !currencyConverterEntity.getDate().isBlank()) {
                String dateEncoded = URLEncoder.encode(currencyConverterEntity.getDate().trim(), StandardCharsets.UTF_8);
                apiUrl = apiUrl + "?date=" + dateEncoded;
            }

            String result = CisUtilityNetwork.connectToApi(apiUrl);
            if (result == null || !result.trim().startsWith("{")) {
                currencyConverterEntity.setErrorMessage("Unable to retrieve exchange rate from Frankfurter API (check date or currency).");
                model.addAttribute("currencyConverterEntity", currencyConverterEntity);
                return "externalapi/currency";
            }

            JSONObject jsonObj = new JSONObject(result);
            BigDecimal rate = jsonObj.getBigDecimal("rate");
            String rateDate = jsonObj.optString("date");

            BigDecimal converted = currencyConverterEntity.getAmount()
                    .multiply(rate)
                    .setScale(2, RoundingMode.HALF_UP);

            BigDecimal cadAmount = fromCad
                    ? currencyConverterEntity.getAmount().setScale(2, RoundingMode.HALF_UP)
                    : converted;

            BigDecimal budgetPercent = cadAmount
                    .divide(MONTHLY_BUDGET_CAD, 4, RoundingMode.HALF_UP)
                    .multiply(new BigDecimal("100"))
                    .setScale(2, RoundingMode.HALF_UP);

            currencyConverterEntity.setRateDate(rateDate);
            currencyConverterEntity.setBaseCode(baseCode);
            currencyConverterEntity.setQuoteCode(quoteCode);
            currencyConverterEntity.setExchangeRate(rate);
            currencyConverterEntity.setConvertedAmount(converted);
            currencyConverterEntity.setCadAmount(cadAmount);
            currencyConverterEntity.setBudgetPercent(budgetPercent);
        } catch (Exception e) {
            logger.error("Error processing Frankfurter API response: {}", e.getMessage());
            currencyConverterEntity.setErrorMessage("Error processing exchange rate: " + e.getMessage());
        }

        model.addAttribute("currencyConverterEntity", currencyConverterEntity);
        return "externalapi/currency";
    }
}

