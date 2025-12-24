package com.splitwise.expense_sharing_app.controller;

import com.splitwise.expense_sharing_app.dto.BalanceResponse;
import com.splitwise.expense_sharing_app.dto.SimplifiedTransaction;
import com.splitwise.expense_sharing_app.service.BalanceService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/balances")
@RequiredArgsConstructor
public class BalanceController {

    private final BalanceService balanceService;

    @GetMapping("/user/{userId}")
    public ResponseEntity<BalanceResponse> getUserBalance(@PathVariable String userId) {
        BalanceResponse balance = balanceService.getUserBalance(userId);
        return ResponseEntity.ok(balance);
    }

    @GetMapping("/simplify")
    public ResponseEntity<List<SimplifiedTransaction>> simplifyDebts() {
        List<SimplifiedTransaction> transactions = balanceService.simplifyDebts();
        return ResponseEntity.ok(transactions);
    }
}
