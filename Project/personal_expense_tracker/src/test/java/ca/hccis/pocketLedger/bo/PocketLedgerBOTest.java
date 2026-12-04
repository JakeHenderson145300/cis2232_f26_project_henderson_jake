package ca.hccis.pocketLedger.bo;

import ca.hccis.pocketLedger.jpa.entity.Expense;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

class PocketLedgerBOTest {

    @Test
    void recalculateAllRemainingBudgets_singleMonthRunningBalance() {
        Expense e1 = new Expense();
        e1.setId(1);
        e1.setExpenseDate("2026-09-01");
        e1.setDescription("Groceries");
        e1.setCategory("Groceries");
        e1.setAmount(150.00);
        e1.setPaymentMethod("Debit");

        Expense e2 = new Expense();
        e2.setId(2);
        e2.setExpenseDate("2026-09-05");
        e2.setDescription("Bus Pass");
        e2.setCategory("Transportation");
        e2.setAmount(50.00);
        e2.setPaymentMethod("Cash");

        List<Expense> expenses = new ArrayList<>();
        expenses.add(e1);
        expenses.add(e2);

        PocketLedgerBO.recalculateAllRemainingBudgets(expenses);

        Assertions.assertEquals(1850.00, e1.getRemainingBudget(), 0.01);
        Assertions.assertEquals(1800.00, e2.getRemainingBudget(), 0.01);
    }

    @Test
    void recalculateAllRemainingBudgets_resetsBudgetAcrossDifferentMonths() {
        Expense septExpense = new Expense();
        septExpense.setId(1);
        septExpense.setExpenseDate("2026-09-15");
        septExpense.setDescription("Textbooks");
        septExpense.setCategory("School");
        septExpense.setAmount(300.00);
        septExpense.setPaymentMethod("Debit");

        Expense octExpense = new Expense();
        octExpense.setId(2);
        octExpense.setExpenseDate("2026-10-02");
        octExpense.setDescription("Coffee");
        octExpense.setCategory("Dining Out");
        octExpense.setAmount(10.00);
        octExpense.setPaymentMethod("Cash");

        List<Expense> expenses = new ArrayList<>();
        expenses.add(septExpense);
        expenses.add(octExpense);

        PocketLedgerBO.recalculateAllRemainingBudgets(expenses);

        Assertions.assertEquals(1700.00, septExpense.getRemainingBudget(), 0.01);
        Assertions.assertEquals(1990.00, octExpense.getRemainingBudget(), 0.01);
    }
}
