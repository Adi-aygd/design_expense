package com.splitwise.expense_sharing_app.strategy;

import com.splitwise.expense_sharing_app.model.User;
import org.springframework.stereotype.Component;
import java.util.*;

@Component("EQUAL")
public class EqualSplitStrategy implements SplitStrategy {
    @Override
    public Map<User, Double> calculateSplits(
            Double totalAmount,
            List<User> participants,
            Map<String, Double> splitData) {

        Map<User, Double> splits = new HashMap<>();
        double amountPerPerson = totalAmount / participants.size();

        for (User user : participants) {
            splits.put(user, amountPerPerson);
        }

        return splits;
    }
}
