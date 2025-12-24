package com.splitwise.expense_sharing_app.repository;

import com.splitwise.expense_sharing_app.model.Expense;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ExpenseRepository extends JpaRepository<Expense, String> {
    List<Expense> findByGroupId(String groupId);
    List<Expense> findByPaidBy_UserId(String userId);
}
