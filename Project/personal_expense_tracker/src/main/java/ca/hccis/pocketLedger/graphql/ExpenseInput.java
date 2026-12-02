package ca.hccis.pocketLedger.graphql;

import ca.hccis.pocketLedger.jpa.entity.Expense;

public class ExpenseInput {
    public String expenseDate;
    public String description;
    public String category;
    public Double amount;
    public String paymentMethod;
    public Boolean isRecurring;
    public Boolean isEssential;
    public String notes;

    public Expense toEntity() {
        Expense e = new Expense();
        e.setExpenseDate(this.expenseDate);
        e.setDescription(this.description);
        e.setCategory(this.category);
        e.setAmount(this.amount);
        e.setPaymentMethod(this.paymentMethod);
        e.setIsRecurring(this.isRecurring != null ? this.isRecurring : false);
        e.setIsEssential(this.isEssential != null ? this.isEssential : false);
        e.setNotes(this.notes);
        // remainingBudget will be computed in PocketLedgerBO before/after save
        return e;
    }

    public String getExpenseDate() {
        return expenseDate;
    }

    public void setExpenseDate(String expenseDate) {
        this.expenseDate = expenseDate;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public Double getAmount() {
        return amount;
    }

    public void setAmount(Double amount) {
        this.amount = amount;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public Boolean getIsRecurring() {
        return isRecurring;
    }

    public void setIsRecurring(Boolean isRecurring) {
        this.isRecurring = isRecurring;
    }

    public Boolean getIsEssential() {
        return isEssential;
    }

    public void setIsEssential(Boolean isEssential) {
        this.isEssential = isEssential;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}

