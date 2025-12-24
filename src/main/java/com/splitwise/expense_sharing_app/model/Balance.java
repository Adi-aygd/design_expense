package com.splitwise.expense_sharing_app.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "balances")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Balance {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String balanceId;

    @ManyToOne
    @JoinColumn(name = "from_user_id", nullable = false)
    private User fromUser; // Person who owes

    @ManyToOne
    @JoinColumn(name = "to_user_id", nullable = false)
    private User toUser; // Person to be paid

    @Column(nullable = false)
    private Double amount;
}
