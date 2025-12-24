package com.splitwise.expense_sharing_app.service;

import com.splitwise.expense_sharing_app.dto.CreateExpenseRequest;
import com.splitwise.expense_sharing_app.exception.ResourceNotFoundException;
import com.splitwise.expense_sharing_app.model.Expense;
import com.splitwise.expense_sharing_app.model.Split;
import com.splitwise.expense_sharing_app.model.User;
import com.splitwise.expense_sharing_app.repository.ExpenseRepository;
import com.splitwise.expense_sharing_app.strategy.SplitStrategy;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ExpenseService {

    private final ExpenseRepository expenseRepository;
    private final UserService userService;
    private final BalanceService balanceService;
    private final Map<String, SplitStrategy> splitStrategies;

    @Transactional
    public Expense createExpense(CreateExpenseRequest request) {
        // Get paidBy user
        User paidBy = userService.getUserById(request.getPaidByUserId());

        // Get participants
        List<User> participants = userService.getUsersByIds(request.getParticipantUserIds());

        // Get appropriate split strategy
        SplitStrategy strategy = splitStrategies.get(request.getSplitType().name());
        if (strategy == null) {
            throw new IllegalArgumentException("Invalid split type: " + request.getSplitType());
        }

        // Calculate splits
        Map<User, Double> splitAmounts = strategy.calculateSplits(
                request.getAmount(),
                participants,
                request.getSplitData()
        );

        // Create expense
        Expense expense = Expense.builder()
                .description(request.getDescription())
                .amount(request.getAmount())
                .paidBy(paidBy)
                .splitType(request.getSplitType())
                .groupId(request.getGroupId())
                .splits(new ArrayList<>())
                .build();

        // Save expense first to get ID
        expense = expenseRepository.save(expense);

        // Create splits and update balances
        for (Map.Entry<User, Double> entry : splitAmounts.entrySet()) {
            User user = entry.getKey();
            Double amount = entry.getValue();

            Split split = Split.builder()
                    .expense(expense)
                    .user(user)
                    .amount(amount)
                    .build();

            expense.getSplits().add(split);

            // Update balance if user is not the payer
            if (!user.getUserId().equals(paidBy.getUserId())) {
                balanceService.updateBalance(user.getUserId(), paidBy.getUserId(), amount);
            }
        }

        return expenseRepository.save(expense);
    }

    public Expense getExpenseById(String expenseId) {
        return expenseRepository.findById(expenseId)
                .orElseThrow(() -> new ResourceNotFoundException("Expense not found with id: " + expenseId));
    }

    public List<Expense> getAllExpenses() {
        return expenseRepository.findAll();
    }

    public List<Expense> getExpensesByGroup(String groupId) {
        return expenseRepository.findByGroupId(groupId);
    }

    public List<Expense> getExpensesByUser(String userId) {
        return expenseRepository.findByPaidBy_UserId(userId);
    }
}
