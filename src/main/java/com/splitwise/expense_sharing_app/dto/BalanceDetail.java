package com.splitwise.expense_sharing_app.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BalanceDetail {
    private String userId;
    private String userName;
    private Double amount;
}
