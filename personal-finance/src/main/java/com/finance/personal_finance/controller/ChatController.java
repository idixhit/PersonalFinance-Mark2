package com.finance.personal_finance.controller;

import com.finance.personal_finance.model.Transaction;
import com.finance.personal_finance.repository.TransactionRepository;
import com.finance.personal_finance.service.AiService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/chat")
@CrossOrigin(origins = "http://localhost:3000")
public class ChatController {

    @Autowired
    private TransactionRepository repo;

    @Autowired
    private AiService aiService;

   @GetMapping("/{email}")
public String chat(@PathVariable String email,
                   @RequestParam String message) {

    List<Transaction> list = repo.findByUserEmail(email);

    // 🔥 TRY AI FIRST (keep this)
    try {
        String aiResponse = aiService.askAI(message, list);
        if (aiResponse != null && !aiResponse.contains("unavailable")) {
            return aiResponse;
        }
    } catch (Exception e) {
        System.out.println("AI failed → fallback");
    }

    message = message.toLowerCase();

    // 🔥 SIMPLE MEMORY (STATIC)
    // remembers last intent
    String lastIntent = "";

    // 👋 GREETING
    if (message.contains("hi") || message.contains("hello")) {
        return "Hello 👋 I'm ClarityBot.\nAsk me about your transactions.";
    }

    // 🙏 THANKS
    if (message.contains("thank")) {
        return "You're welcome 😊";
    }

    // 🔥 LAST TRANSACTION
    if (message.contains("last")) {
        if (!list.isEmpty()) {
            Transaction t = list.get(list.size() - 1);
            return "Last transaction:\n₹" + t.getAmount() +
                    "\nCategory: " + t.getCategory() +
                    "\nDescription: " + t.getDescription();
        }
    }

    // 🔍 AMOUNT + CATEGORY MATCH (FIXED)
    for (Transaction t : list) {
        if (message.contains(String.valueOf((int) t.getAmount()))) {

            if (message.contains("atm") && !"cash".equals(t.getCategory())) {
                continue; // skip wrong match
            }

            return "Transaction found:\n₹" + t.getAmount() +
                    "\nType: " + t.getType() +
                    "\nCategory: " + t.getCategory() +
                    "\n\nThis looks like a " + t.getCategory() + " transaction.";
        }
    }

    // 🏧 ATM TRANSACTIONS (LIST)
    if (message.contains("atm") || message.contains("cash")) {

        StringBuilder res = new StringBuilder("Your ATM transactions:\n");

        list.stream()
                .filter(t -> "cash".equalsIgnoreCase(t.getCategory()))
                .limit(5)
                .forEach(t -> res.append("₹")
                        .append(t.getAmount())
                        .append(" on ")
                        .append(t.getDate())
                        .append("\n"));

        return res.toString();
    }

    // 💳 CREDIT TRANSACTIONS
    if (message.contains("credit") || message.contains("income")) {

        double sum = 0;
        StringBuilder res = new StringBuilder("Your credit transactions:\n");

        for (Transaction t : list) {
            if ("credit".equalsIgnoreCase(t.getType())) {
                sum += t.getAmount();
                res.append("₹").append(t.getAmount())
                        .append(" (").append(t.getCategory()).append(")\n");
            }
        }

        res.append("\nTotal income: ₹").append(sum);
        return res.toString();
    }

    // 💸 DEBIT TRANSACTIONS
    if (message.contains("debit") || message.contains("expense")) {

        double sum = 0;
        StringBuilder res = new StringBuilder("Your debit transactions:\n");

        for (Transaction t : list) {
            if ("debit".equalsIgnoreCase(t.getType())) {
                sum += t.getAmount();
                res.append("₹").append(t.getAmount())
                        .append(" (").append(t.getCategory()).append(")\n");
            }
        }

        res.append("\nTotal expense: ₹").append(sum);
        return res.toString();
    }

    // 🔥 LOSS = EXPENSE
    if (message.contains("loss")) {

        double expense = list.stream()
                .filter(t -> "debit".equalsIgnoreCase(t.getType()))
                .mapToDouble(Transaction::getAmount)
                .sum();

        return "Your total loss (expenses) is ₹" + expense;
    }

    // 📊 SUMMARY
    if (message.contains("summary") || message.contains("report")) {

        double income = list.stream()
                .filter(t -> "credit".equalsIgnoreCase(t.getType()))
                .mapToDouble(Transaction::getAmount)
                .sum();

        double expense = list.stream()
                .filter(t -> "debit".equalsIgnoreCase(t.getType()))
                .mapToDouble(Transaction::getAmount)
                .sum();

        return "Financial Summary:\n"
                + "Income: ₹" + income + "\n"
                + "Expense: ₹" + expense + "\n"
                + "Savings: ₹" + (income - expense);
    }

    // 🔁 HANDLE "SHOW" (FOLLOW-UP)
    if (message.equals("show")) {
        return "Please specify what to show:\n- ATM\n- Credit\n- Debit\n- Expenses";
    }

// 🍔 FOOD / DINING EXPENSES
if (message.contains("food") || message.contains("restaurant") || message.contains("dining")) {

    double sum = 0;

    for (Transaction t : list) {
        if ("shopping".equalsIgnoreCase(t.getCategory()) &&
            t.getDescription().toLowerCase().contains("food")) {

            sum += t.getAmount();
        }
    }

    return "Your food-related expenses are ₹" + sum +
           ".\nThese include dining or restaurant transactions.";
}


// ✈️ TRAVEL EXPENSES
if (message.contains("travel") || message.contains("transport")) {

    double sum = 0;

    for (Transaction t : list) {
        if (t.getDescription().toLowerCase().contains("uber") ||
            t.getDescription().toLowerCase().contains("ola") ||
            t.getDescription().toLowerCase().contains("fuel") ||
            t.getDescription().toLowerCase().contains("bus")) {

            sum += t.getAmount();
        }
    }

    return "Your travel expenses are ₹" + sum +
           ".\nIncludes transport like cab, fuel, etc.";
}


// 💡 MONEY SAVING TIPS
if (message.contains("save") || message.contains("saving tips")) {

    return "💡 Tips to save money:\n\n"
            + "1. Track your daily expenses\n"
            + "2. Reduce unnecessary shopping\n"
            + "3. Limit dining/food spending\n"
            + "4. Set a monthly budget\n"
            + "5. Avoid frequent ATM withdrawals\n";
}


// 📊 SPENDING INSIGHT
if (message.contains("where") && message.contains("spending")) {

    double shopping = 0;
    double cash = 0;
    double charges = 0;

    for (Transaction t : list) {
        if ("shopping".equalsIgnoreCase(t.getCategory())) {
            shopping += t.getAmount();
        } else if ("cash".equalsIgnoreCase(t.getCategory())) {
            cash += t.getAmount();
        } else if ("charges".equalsIgnoreCase(t.getCategory())) {
            charges += t.getAmount();
        }
    }

    return "Spending Insights:\n"
            + "Shopping: ₹" + shopping + "\n"
            + "Cash Withdrawals: ₹" + cash + "\n"
            + "Charges: ₹" + charges;
}


// ⚠️ HIGH EXPENSE WARNING
if (message.contains("high") || message.contains("overspending")) {

    double expense = list.stream()
            .filter(t -> "debit".equalsIgnoreCase(t.getType()))
            .mapToDouble(Transaction::getAmount)
            .sum();

    if (expense > 5000) {
        return "⚠️ Your expenses are quite high (₹" + expense + ").\nConsider reducing unnecessary spending.";
    } else {
        return "Your spending is under control 👍 (₹" + expense + ")";
    }
}

    // ❓ DEFAULT
    return "I can help you understand your transactions.\n\nTry:\n"
            + "- show atm transactions\n"
            + "- show credit transactions\n"
            + "- show debit transactions\n"
            + "- what is ₹500\n"
            + "- summary";
}
}