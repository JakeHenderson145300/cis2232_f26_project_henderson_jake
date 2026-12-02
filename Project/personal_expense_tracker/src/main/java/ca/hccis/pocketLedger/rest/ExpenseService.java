package ca.hccis.pocketLedger.rest;

import ca.hccis.pocketLedger.bo.PocketLedgerBO;
import ca.hccis.pocketLedger.jpa.entity.Expense;
import ca.hccis.pocketLedger.repositories.ExpenseRepository;
import ca.hccis.pocketLedger.util.CisUtility;
import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.info.Info;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * REST service class for accessing Expense data.
 *
 * @author Jake
 * @since 20261201
 */
@RestController
@OpenAPIDefinition(info =
@Info(title = "Expense Service", version = "1", description = "Services to work with PocketLedger expense data"))
@RequestMapping("/api/ExpenseService/v1/expenses")
public class ExpenseService {

    private final ExpenseRepository repo;

    @Autowired
    public ExpenseService(ExpenseRepository repo) {
        this.repo = repo;
    }

    /**
     * Helper method to recalculate running remainingBudget values across all expenses.
     */
    private void refreshAndSaveRemainingBudgets() {
        Iterable<Expense> allExpenses = repo.findAll();
        PocketLedgerBO.recalculateAllRemainingBudgets(allExpenses);
        repo.saveAll(allExpenses);
    }

    @Operation(summary = "Service to get all expenses")
    @GetMapping
    public ResponseEntity<List<Expense>> getAll() {
        Iterable<Expense> expensesIterable = repo.findAll();
        List<Expense> expenses = new ArrayList<>();
        expensesIterable.forEach(expenses::add);

        if (expenses.isEmpty()) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.ok(expenses);
    }

    @Operation(summary = "Service to get one expense by ID")
    @GetMapping("/{id}")
    public ResponseEntity<Expense> getById(@PathVariable Integer id) {
        return repo.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.noContent().build());
    }

    @Operation(summary = "Service to delete an expense by ID")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        Optional<Expense> existing = repo.findById(id);
        if (existing.isEmpty()) {
            return ResponseEntity.noContent().build();
        }

        repo.delete(existing.get());
        refreshAndSaveRemainingBudgets();
        return ResponseEntity.ok().build();
    }

    @Operation(summary = "Service to add a new expense")
    @PostMapping
    public ResponseEntity<?> create(@Valid @RequestBody Expense obj, BindingResult bindingResult) {

        // Check business rule: ExpenseDate cannot be in the future
        String today = CisUtility.getCurrentDate("yyyy-MM-dd");
        if (obj.getExpenseDate() != null && !obj.getExpenseDate().isEmpty()
                && obj.getExpenseDate().compareTo(today) > 0) {
            bindingResult.rejectValue("expenseDate", "error.expense", "Expense date cannot be in the future.");
        }

        // Return 400 Bad Request if any validation rule fails
        if (bindingResult.hasErrors()) {
            List<String> errors = new ArrayList<>();
            bindingResult.getAllErrors().forEach(err -> errors.add(err.getDefaultMessage()));
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errors);
        }

        if (obj.getId() != null && obj.getId().equals(0)) {
            obj.setId(null);
        }

        Expense saved = repo.save(obj);
        refreshAndSaveRemainingBudgets();

        // Reload saved record so returned JSON has the updated remainingBudget
        Expense updatedSaved = repo.findById(saved.getId()).orElse(saved);
        return ResponseEntity.status(HttpStatus.CREATED).body(updatedSaved);
    }

    @Operation(summary = "Service to update an existing expense")
    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Integer id, @Valid @RequestBody Expense obj, BindingResult bindingResult) {

        if (bindingResult.hasErrors()) {
            List<String> errors = new ArrayList<>();
            bindingResult.getAllErrors().forEach(err -> errors.add(err.getDefaultMessage()));
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errors);
        }

        obj.setId(id);
        repo.save(obj);
        refreshAndSaveRemainingBudgets();

        Expense updatedSaved = repo.findById(id).orElse(obj);
        return ResponseEntity.ok(updatedSaved);
    }
}

