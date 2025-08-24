package org.example.backend.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "seller")
public class Seller {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Integer id;

    @NotNull
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Size(max = 15)
    @NotNull
    @Column(name = "mobile_number", nullable = false, length = 15)
    private String mobileNumber;

    @Size(max = 15)
    @NotNull
    @Column(name = "bank_account_number", nullable = false, length = 15)
    private String bankAccountNumber;

    @Size(max = 20)
    @NotNull
    @Column(name = "bank_name", nullable = false, length = 20)
    private String bankName;

    @Size(max = 20)
    @NotNull
    @Column(name = "national_id", nullable = false, length = 20)
    private String nationalId;

}