package ca.hccis.pocketLedger.controllers;

import ca.hccis.pocketLedger.dao.PersonalExpenseTrackerDAO;
import ca.hccis.pocketLedger.jpa.entity.Expense;
import ca.hccis.pocketLedger.util.CisUtilityFile;
import jakarta.servlet.http.HttpSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.ArrayList;

/**
 * Controller to administer reports of the project.
 *
 * @author BJM
 * @since 20251009
 */
@Controller
@RequestMapping("/report")
public class ReportController {

    private static final Logger logger = LoggerFactory.getLogger(ReportController.class);

    /**
     * Send the user to list of reports view.
     *
     * @param model
     * @param session
     * @return To the appropriate view
     * @author BJM
     * @since 20251009
     */
    @RequestMapping("")
    public String home(Model model, HttpSession session) {
        logger.info("Running the reports controller base method");
        return "report/list";
    }

    /**
     * Sprint 2 Route: Directs the user to your custom expense report form view.
     * Combined URL Path: http://localhost:8080/report/pocketLedger/criteria
     *
     * @author Jake Henderson
     */
    @RequestMapping("/pocketLedger/criteria")
    public String showPocketLedgerReportForm(Model model) {
        logger.info("Serving pocket ledger criteria form path through active scanned controller.");

        PersonalExpenseTrackerDAO pocketDAO = new PersonalExpenseTrackerDAO();
        ArrayList<String> dynamicCategories = pocketDAO.selectDistinctCategories();

        model.addAttribute("categoriesList", dynamicCategories);
        return "report/pocketLedgerReportCriteria";
    }

    /**
     * Sprint 2 Action: Processes criteria, handles arithmetic accumulations,
     * and dumps a backup copy using the professor's native file utility.
     * Combined URL Path: http://localhost:8080/report/pocketLedger/generate
     */
    @RequestMapping("/pocketLedger/generate")
    public String generatePocketLedgerReport(
            Model model,
            @RequestParam("categorySelection") String category,
            @RequestParam(value = "dateSelection", required = false) String dateFilter) {

        logger.info("Executing row-level JDBC criteria extraction for category: " + category);
        PersonalExpenseTrackerDAO pocketDAO = new PersonalExpenseTrackerDAO();

        ArrayList resultsList = pocketDAO.selectByReportCriteria(category, dateFilter);

        double spendingTotalAccumulator = 0.0;
        if (resultsList != null) {
            for (Object item : resultsList) {
                Expense rowItem = (Expense) item;
                spendingTotalAccumulator += rowItem.getAmount();
            }
        }

        if (resultsList != null && !resultsList.isEmpty()) {
            String sanitizedBaseName = "ExpenseReport_" + category.replaceAll(" ", "");
            CisUtilityFile.writeReportToFile(sanitizedBaseName, resultsList);
        }

        ArrayList<String> dynamicCategories = pocketDAO.selectDistinctCategories();

        model.addAttribute("categoriesList", dynamicCategories);
        model.addAttribute("selectedCategory", category);
        model.addAttribute("matchedExpenses", resultsList);
        model.addAttribute("totalAccumulatedCost", spendingTotalAccumulator);

        if (resultsList == null || resultsList.isEmpty()) {
            model.addAttribute("message", "No matching historical expense transactions found for those parameters.");
        }

        return "report/pocketLedgerReportCriteria";
    }
}

