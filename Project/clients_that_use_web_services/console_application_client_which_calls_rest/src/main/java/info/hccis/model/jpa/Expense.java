package info.hccis.model.jpa;

import info.hccis.student.util.CisUtility;

public class Expense {

    private Integer id;
    private String expenseDate;
    private String description;
    private String category;
    private Double amount;
    private String paymentMethod;
    private Boolean isRecurring;
    private Boolean isEssential;
    private String notes;
    private double remainingBudget;

    public Expense() {
        this.expenseDate = CisUtility.getCurrentDate("yyyy-MM-dd");
        this.isRecurring = false;
        this.isEssential = false;
        this.remainingBudget = 2000.00;
    }

    public void getInformation() {
        String dateInput = CisUtility.getInputString("Enter Expense Date (yyyy-MM-dd) [leave blank for today]: ");
        if (dateInput != null && !dateInput.trim().isEmpty()) {
            this.expenseDate = dateInput.trim();
        }
        this.description = CisUtility.getInputString("Enter Description: ");
        this.category = CisUtility.getInputString("Enter Category (Groceries, Dining Out, Transportation, Housing/Utilities, School, Personal, Entertainment, Other): ");
        this.amount = CisUtility.getInputDouble("Enter Amount ($): ");
        this.paymentMethod = CisUtility.getInputString("Enter Payment Method (Cash, Debit, Credit Card, e-Transfer, Pre-authorized): ");
        String recurringStr = CisUtility.getInputString("Is Recurring? (y/n): ");
        this.isRecurring = recurringStr != null && recurringStr.trim().equalsIgnoreCase("y");
        String essentialStr = CisUtility.getInputString("Is Essential? (y/n): ");
        this.isEssential = essentialStr != null && essentialStr.trim().equalsIgnoreCase("y");
        this.notes = CisUtility.getInputString("Enter Notes (optional): ");
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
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

    public double getRemainingBudget() {
        return remainingBudget;
    }

    public void setRemainingBudget(double remainingBudget) {
        this.remainingBudget = remainingBudget;
    }

    public void display() {
        System.out.println(this.toString());
    }

    @Override
    public String toString() {
        return "\n============ EXPENSE ============\n" +
                "Expense ID:       " + id + "\n" +
                "Date:             " + expenseDate + "\n" +
                "Description:      " + description + "\n" +
                "Category:         " + category + "\n" +
                "Amount:           $" + String.format("%.2f", amount != null ? amount : 0.0) + "\n" +
                "Payment Method:   " + paymentMethod + "\n" +
                "Recurring:        " + (Boolean.TRUE.equals(isRecurring) ? "Yes" : "No") + "\n" +
                "Essential:        " + (Boolean.TRUE.equals(isEssential) ? "Yes" : "No") + "\n" +
                "Notes:            " + notes + "\n" +
                "Remaining Budget: $" + String.format("%.2f", remainingBudget) + "\n" +
                "=================================";
    }
}
