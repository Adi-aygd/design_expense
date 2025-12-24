package com.splitwise.expense_sharing_app.dto;

import jakarta.validation.constraints.*;
import lombok.*;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateGroupRequest {
    @NotBlank(message = "Group name is required")
    private String name;

    @NotEmpty(message = "Member list cannot be empty")
    private List<String> memberUserIds;

    @NotBlank(message = "Created by user ID is required")
    private String createdBy;
}
