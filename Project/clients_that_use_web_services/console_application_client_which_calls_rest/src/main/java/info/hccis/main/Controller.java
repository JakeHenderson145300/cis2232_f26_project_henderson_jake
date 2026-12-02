package info.hccis.main;

import com.google.gson.Gson;
import info.hccis.model.jpa.Expense;
import info.hccis.student.util.CisUtility;
import info.hccis.student.util.UtilityRest;
import org.json.JSONArray;

import java.util.HashMap;
import java.util.Scanner;

public class Controller {

    final public static String MENU = "\nMain Menu \nA) Add\n"
            + "U) Update\n"
            + "V) View\n"
            + "D) Delete\n"
            + "X) eXit";
    final static Scanner input = new Scanner(System.in);
    private static final String URL_STRING = "http://localhost:8080/api/ExpenseService/v1/expenses";

    public static void main(String[] args) {
        boolean endProgram = false;
        do {
            System.out.println(MENU);
            String choice = input.nextLine();
            Expense expense;
            String url;
            switch (choice.toUpperCase()) {
                case "A":
                    expense = create();
                    url = URL_STRING;
                    System.out.println("Url=" + url);
                    Expense expenseTemp = (Expense) UtilityRest.addUsingRest(url, expense);
                    if (expenseTemp != null) {
                        System.out.println("Added new entity:" + expenseTemp.toString());
                    }
                    break;
                case "U":
                    expense = update();
                    if (expense != null) {
                        url = URL_STRING;
                        System.out.println("Url=" + url);
                        expense = UtilityRest.updateUsingRest(url + "/" + expense.getId(), expense);
                        if (expense != null) {
                            expense.display();
                        }
                    }
                    break;
                case "D":
                    System.out.println("Enter id to delete");
                    int id = Integer.parseInt(input.nextLine());
                    UtilityRest.deleteUsingRest(URL_STRING, id);
                    break;
                case "V":
                    view(false);
                    break;
                case "X":
                    endProgram = true;
                    break;
                default:
                    System.out.println("INVALID OPTION");
            }
        } while (!endProgram);
    }

    public static Expense create() {
        Expense expense = new Expense();
        expense.getInformation();
        return expense;
    }

    public static Expense update() {
        System.out.println("Here are the expenses");
        HashMap<Integer, Expense> map = view(true);
        int idToUpdate = CisUtility.getInputInt("Which id?");

        Expense expense = map.get(idToUpdate);
        if (expense == null) {
            System.out.println("Expense ID not found.");
            return null;
        }
        expense.getInformation();
        return expense;
    }

    public static HashMap<Integer, Expense> view(boolean condensed) {
        String jsonReturned = UtilityRest.getJsonFromRest(URL_STRING);
        HashMap<Integer, Expense> expensesMap = new HashMap<>();
        if (jsonReturned != null && !jsonReturned.isEmpty()) {
            JSONArray jsonArray = new JSONArray(jsonReturned);
            System.out.println("Here are the rows");
            Gson gson = new Gson();
            for (int currentIndex = 0; currentIndex < jsonArray.length(); currentIndex++) {
                Expense current = gson.fromJson(jsonArray.getJSONObject(currentIndex).toString(), Expense.class);
                expensesMap.put(current.getId(), current);
                if (condensed) {
                    System.out.println(current.getId() + " - " + current.getDescription()
                            + " ($" + String.format("%.2f", current.getAmount()) + ") on " + current.getExpenseDate());
                } else {
                    System.out.println(current.toString());
                }
            }
        }
        return expensesMap;
    }
}
