package com.splitwise.expense_sharing_app.strategy;

import com.splitwise.expense_sharing_app.model.User;
import java.util.*;

public interface SplitStrategy {
    Map<User, Double> calculateSplits(
            Double totalAmount,
            List<User> participants,
            Map<String, Double> splitData
    );
}
