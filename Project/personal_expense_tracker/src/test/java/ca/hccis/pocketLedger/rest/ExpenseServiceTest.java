package ca.hccis.pocketLedger.rest;

import ca.hccis.pocketLedger.jpa.entity.Expense;
import ca.hccis.pocketLedger.repositories.ExpenseRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.BindingResult;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ExpenseServiceTest {

    @Mock
    private ExpenseRepository repo;

    @InjectMocks
    private ExpenseService service;

    @Test
    void create_validExpenseReturnsCreatedAndSaves() {
        Expense input = new Expense();
        input.setExpenseDate("2026-09-10");
        input.setDescription("Sobeys Groceries");
        input.setCategory("Groceries");
        input.setAmount(120.00);
        input.setPaymentMethod("Debit");
        input.setIsRecurring(false);
        input.setIsEssential(true);

        List<Expense> allList = new ArrayList<>();
        allList.add(input);

        when(repo.save(any(Expense.class))).thenAnswer(invocation -> {
            Expense saved = invocation.getArgument(0);
            saved.setId(1);
            return saved;
        });
        when(repo.findAll()).thenReturn(allList);
        when(repo.findById(1)).thenReturn(Optional.of(input));

        BindingResult bindingResult = new BeanPropertyBindingResult(input, "expense");
        ResponseEntity<?> response = service.create(input, bindingResult);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        Expense body = (Expense) response.getBody();
        assertEquals(1, body.getId());
        assertEquals("Sobeys Groceries", body.getDescription());
        verify(repo).save(any(Expense.class));
    }

    @Test
    void create_futureExpenseDateReturnsBadRequest() {
        Expense input = new Expense();
        input.setExpenseDate("2099-12-31");
        input.setDescription("Future Expense");
        input.setCategory("Other");
        input.setAmount(50.00);
        input.setPaymentMethod("Cash");

        BindingResult bindingResult = new BeanPropertyBindingResult(input, "expense");
        ResponseEntity<?> response = service.create(input, bindingResult);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }
}
