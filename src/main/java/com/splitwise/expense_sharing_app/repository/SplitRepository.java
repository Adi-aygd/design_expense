package com.splitwise.expense_sharing_app.repository;

import com.splitwise.expense_sharing_app.model.Split;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SplitRepository extends JpaRepository<Split, String> {
}
