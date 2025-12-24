package com.splitwise.expense_sharing_app.dto;

import lombok.*;
import java.util.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BalanceResponse {
    private String userId;
    private String userName;
    private List<BalanceDetail> owes;
    private List<BalanceDetail> owedBy;
    private Double totalOwes;
    private Double totalOwedBy;
}
