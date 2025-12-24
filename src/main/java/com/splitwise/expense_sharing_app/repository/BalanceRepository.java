package com.splitwise.expense_sharing_app.repository;

import com.splitwise.expense_sharing_app.model.Balance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface BalanceRepository extends JpaRepository<Balance, String> {
    List<Balance> findByFromUser_UserId(String userId);
    List<Balance> findByToUser_UserId(String userId);
    Optional<Balance> findByFromUser_UserIdAndToUser_UserId(String fromUserId, String toUserId);
}
