package com.splitwise.expense_sharing_app.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "splits")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Split {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String splitId;

    @ManyToOne
    @JoinColumn(name = "expense_id", nullable = false)
    @JsonIgnore
    private Expense expense;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false)
    private Double amount;
}
