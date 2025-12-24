package com.splitwise.expense_sharing_app.strategy;

import com.splitwise.expense_sharing_app.exception.InvalidSplitException;
import com.splitwise.expense_sharing_app.model.User;
import org.springframework.stereotype.Component;
import java.util.*;

@Component("EXACT")
public class ExactSplitStrategy implements SplitStrategy {
    @Override
    public Map<User, Double> calculateSplits(
            Double totalAmount,
            List<User> participants,
            Map<String, Double> splitData) {

        if (splitData == null || splitData.isEmpty()) {
            throw new InvalidSplitException("Split data required for EXACT split");
        }

        Map<User, Double> splits = new HashMap<>();
        double sum = 0;

        for (User user : participants) {
            Double amount = splitData.get(user.getUserId());
            if (amount == null) {
                throw new InvalidSplitException("Amount not specified for user: " + user.getName());
            }
            splits.put(user, amount);
            sum += amount;
        }

        if (Math.abs(sum - totalAmount) > 0.01) {
            throw new InvalidSplitException(
                    String.format("Sum of splits (%.2f) doesn't match total amount (%.2f)", sum, totalAmount)
            );
        }

        return splits;
    }
}
