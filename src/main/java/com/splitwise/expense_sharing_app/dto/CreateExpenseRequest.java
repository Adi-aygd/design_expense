package com.splitwise.expense_sharing_app.dto;

import com.splitwise.expense_sharing_app.enums.SplitType;
import jakarta.validation.constraints.*;
import lombok.*;
import java.util.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateExpenseRequest {
    @NotBlank(message = "Description is required")
    private String description;

    @NotNull(message = "Amount is required")
    @Positive(message = "Amount must be positive")
    private Double amount;

    @NotBlank(message = "Paid by user ID is required")
    private String paidByUserId;

    @NotNull(message = "Split type is required")
    private SplitType splitType;

    @NotEmpty(message = "Participants list cannot be empty")
    private List<String> participantUserIds;

    // For EXACT and PERCENTAGE splits (userId -> value)
    private Map<String, Double> splitData;

    private String groupId;
}
