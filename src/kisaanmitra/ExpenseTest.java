import kisanmitra.Expense;

public class ExpenseTest {

    public static void main(String[] args) {

        Expense expense = new Expense(
            0,
            1,
            "Fertilizer",
            1500
        );

        expense.saveExpense();

        System.out.println("Total Expenses: "
            + Expense.getTotalExpenses(1));
    }
}