package com.splitwise.expense_sharing_app.service;

import com.splitwise.expense_sharing_app.dto.BalanceDetail;
import com.splitwise.expense_sharing_app.dto.BalanceResponse;
import com.splitwise.expense_sharing_app.dto.SimplifiedTransaction;
import com.splitwise.expense_sharing_app.model.Balance;
import com.splitwise.expense_sharing_app.model.User;
import com.splitwise.expense_sharing_app.repository.BalanceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BalanceService {

    private final BalanceRepository balanceRepository;
    private final UserService userService;

    @Transactional
    public void updateBalance(String fromUserId, String toUserId, Double amount) {
        User fromUser = userService.getUserById(fromUserId);
        User toUser = userService.getUserById(toUserId);

        // Check if balance already exists
        Optional<Balance> existingBalance = balanceRepository
                .findByFromUser_UserIdAndToUser_UserId(fromUserId, toUserId);

        if (existingBalance.isPresent()) {
            Balance balance = existingBalance.get();
            balance.setAmount(balance.getAmount() + amount);
            balanceRepository.save(balance);
        } else {
            // Check reverse balance
            Optional<Balance> reverseBalance = balanceRepository
                    .findByFromUser_UserIdAndToUser_UserId(toUserId, fromUserId);

            if (reverseBalance.isPresent()) {
                Balance balance = reverseBalance.get();
                double newAmount = balance.getAmount() - amount;

                if (newAmount > 0.01) {
                    balance.setAmount(newAmount);
                    balanceRepository.save(balance);
                } else if (newAmount < -0.01) {
                    // Flip the balance
                    balanceRepository.delete(balance);
                    Balance newBalance = Balance.builder()
                            .fromUser(fromUser)
                            .toUser(toUser)
                            .amount(Math.abs(newAmount))
                            .build();
                    balanceRepository.save(newBalance);
                } else {
                    // Balance is settled
                    balanceRepository.delete(balance);
                }
            } else {
                // Create new balance
                Balance balance = Balance.builder()
                        .fromUser(fromUser)
                        .toUser(toUser)
                        .amount(amount)
                        .build();
                balanceRepository.save(balance);
            }
        }
    }

    public BalanceResponse getUserBalance(String userId) {
        User user = userService.getUserById(userId);

        // Get balances where user owes others
        List<Balance> owesBalances = balanceRepository.findByFromUser_UserId(userId);
        List<BalanceDetail> owes = owesBalances.stream()
                .map(b -> BalanceDetail.builder()
                        .userId(b.getToUser().getUserId())
                        .userName(b.getToUser().getName())
                        .amount(b.getAmount())
                        .build())
                .collect(Collectors.toList());

        // Get balances where others owe user
        List<Balance> owedByBalances = balanceRepository.findByToUser_UserId(userId);
        List<BalanceDetail> owedBy = owedByBalances.stream()
                .map(b -> BalanceDetail.builder()
                        .userId(b.getFromUser().getUserId())
                        .userName(b.getFromUser().getName())
                        .amount(b.getAmount())
                        .build())
                .collect(Collectors.toList());

        double totalOwes = owes.stream().mapToDouble(BalanceDetail::getAmount).sum();
        double totalOwedBy = owedBy.stream().mapToDouble(BalanceDetail::getAmount).sum();

        return BalanceResponse.builder()
                .userId(userId)
                .userName(user.getName())
                .owes(owes)
                .owedBy(owedBy)
                .totalOwes(totalOwes)
                .totalOwedBy(totalOwedBy)
                .build();
    }

    public List<SimplifiedTransaction> simplifyDebts() {
        List<Balance> allBalances = balanceRepository.findAll();

        // Calculate net balance for each user
        Map<String, Double> netBalances = new HashMap<>();
        Map<String, String> userNames = new HashMap<>();

        for (Balance balance : allBalances) {
            String fromUserId = balance.getFromUser().getUserId();
            String toUserId = balance.getToUser().getUserId();
            double amount = balance.getAmount();

            netBalances.put(fromUserId, netBalances.getOrDefault(fromUserId, 0.0) - amount);
            netBalances.put(toUserId, netBalances.getOrDefault(toUserId, 0.0) + amount);

            userNames.put(fromUserId, balance.getFromUser().getName());
            userNames.put(toUserId, balance.getToUser().getName());
        }

        // Separate creditors and debtors
        PriorityQueue<Map.Entry<String, Double>> creditors = new PriorityQueue<>(
                (a, b) -> Double.compare(b.getValue(), a.getValue())
        );
        PriorityQueue<Map.Entry<String, Double>> debtors = new PriorityQueue<>(
                Comparator.comparingDouble(Map.Entry::getValue)
        );

        for (Map.Entry<String, Double> entry : netBalances.entrySet()) {
            if (entry.getValue() > 0.01) {
                creditors.add(entry);
            } else if (entry.getValue() < -0.01) {
                debtors.add(entry);
            }
        }

        // Simplify transactions
        List<SimplifiedTransaction> transactions = new ArrayList<>();

        while (!creditors.isEmpty() && !debtors.isEmpty()) {
            Map.Entry<String, Double> creditor = creditors.poll();
            Map.Entry<String, Double> debtor = debtors.poll();

            double settleAmount = Math.min(creditor.getValue(), Math.abs(debtor.getValue()));

            transactions.add(SimplifiedTransaction.builder()
                    .fromUserId(debtor.getKey())
                    .fromUserName(userNames.get(debtor.getKey()))
                    .toUserId(creditor.getKey())
                    .toUserName(userNames.get(creditor.getKey()))
                    .amount(settleAmount)
                    .build());

            double newCreditorBalance = creditor.getValue() - settleAmount;
            double newDebtorBalance = debtor.getValue() + settleAmount;

            if (newCreditorBalance > 0.01) {
                creditors.add(Map.entry(creditor.getKey(), newCreditorBalance));
            }
            if (newDebtorBalance < -0.01) {
                debtors.add(Map.entry(debtor.getKey(), newDebtorBalance));
            }
        }

        return transactions;
    }
}
