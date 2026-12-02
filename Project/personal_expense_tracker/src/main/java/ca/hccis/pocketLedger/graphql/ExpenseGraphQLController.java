package ca.hccis.pocketLedger.graphql;

import ca.hccis.pocketLedger.bo.PocketLedgerBO;
import ca.hccis.pocketLedger.jpa.entity.Expense;
import ca.hccis.pocketLedger.repositories.ExpenseRepository;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Controller
public class ExpenseGraphQLController {

    private final ExpenseRepository repo;

    public ExpenseGraphQLController(ExpenseRepository repo) {
        this.repo = repo;
    }

    private void refreshAndSaveRemainingBudgets() {
        Iterable<Expense> allExpenses = repo.findAll();
        PocketLedgerBO.recalculateAllRemainingBudgets(allExpenses);
        repo.saveAll(allExpenses);
    }

    @QueryMapping
    public List<Expense> expenses() {
        List<Expense> all = new ArrayList<>();
        repo.findAll().forEach(all::add);
        return all;
    }

    @QueryMapping
    public Expense expenseById(@Argument Integer id) {
        Optional<Expense> opt = repo.findById(id);
        return opt.orElse(null);
    }

    @MutationMapping
    public Expense createExpense(@Argument ExpenseInput input) {
        Expense entity = input.toEntity();
        Expense saved = repo.save(entity);
        refreshAndSaveRemainingBudgets();
        return repo.findById(saved.getId()).orElse(saved);
    }

    @MutationMapping
    public Expense updateExpense(@Argument Integer id, @Argument ExpenseInput input) {
        Expense entity = input.toEntity();
        entity.setId(id);
        repo.save(entity);
        refreshAndSaveRemainingBudgets();
        return repo.findById(id).orElse(entity);
    }

    @MutationMapping
    public Boolean deleteExpense(@Argument Integer id) {
        if (!repo.existsById(id)) {
            return false;
        }
        repo.deleteById(id);
        refreshAndSaveRemainingBudgets();
        return true;
    }
}

