package com.splitwise.expense_sharing_app.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SimplifiedTransaction {
    private String fromUserId;
    private String fromUserName;
    private String toUserId;
    private String toUserName;
    private Double amount;
}
