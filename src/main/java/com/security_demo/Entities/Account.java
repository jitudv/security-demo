package com.security_demo.Entities;

import jakarta.persistence.*;
import lombok.*;

import java.io.*;
import java.math.*;
import java.time.*;
import java.util.*;

@Entity
@Table(name = "account")
@Setter
@Getter
public class Account implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "account_seq")
    @SequenceGenerator(
        name = "account_seq",
        sequenceName = "account_sequence",
        allocationSize = 1,
        initialValue = 100
    )
    private Long id;

    @Column(unique = true, nullable = false, length = 7)
    private String accountNumber;

    @OneToOne(mappedBy = "account")
    private  UserEntity user;

    @Column(nullable = false, precision = 19, scale = 4)
    private BigDecimal  balance = BigDecimal.ZERO;

    @Column(nullable = false, length = 20)
    private String status = "ACTIVE";

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(nullable = false)
    private LocalDateTime updatedAt = LocalDateTime.now();

    public Account() {
        this.accountNumber = generateRandomAccountNumber();
    }

    private String generateRandomAccountNumber() {
        Random random = new Random();
        int number = 1000000 + random.nextInt(9000000);
        return String.valueOf(number);
    }
}
