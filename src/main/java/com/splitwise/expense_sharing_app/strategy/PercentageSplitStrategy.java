package com.splitwise.expense_sharing_app.strategy;

import com.splitwise.expense_sharing_app.exception.InvalidSplitException;
import com.splitwise.expense_sharing_app.model.User;
import org.springframework.stereotype.Component;
import java.util.*;

@Component("PERCENTAGE")
public class PercentageSplitStrategy implements SplitStrategy {
    @Override
    public Map<User, Double> calculateSplits(
            Double totalAmount,
            List<User> participants,
            Map<String, Double> splitData) {

        if (splitData == null || splitData.isEmpty()) {
            throw new InvalidSplitException("Split data required for PERCENTAGE split");
        }

        Map<User, Double> splits = new HashMap<>();
        double totalPercentage = 0;

        for (User user : participants) {
            Double percentage = splitData.get(user.getUserId());
            if (percentage == null) {
                throw new InvalidSplitException("Percentage not specified for user: " + user.getName());
            }
            double amount = (percentage / 100.0) * totalAmount;
            splits.put(user, amount);
            totalPercentage += percentage;
        }

        if (Math.abs(totalPercentage - 100.0) > 0.01) {
            throw new InvalidSplitException(
                    String.format("Percentages must sum to 100, got %.2f", totalPercentage)
            );
        }

        return splits;
    }
}
