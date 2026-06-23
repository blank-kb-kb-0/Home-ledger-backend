package com.example.ledger.entity;

import com.fasterxml.jackson.annotation.JsonFormat; // 1. 必须导入这个注解
import lombok.Data;
import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "transactions")
public class Transaction {
    @Id
    private String id;

    private BigDecimal amount;

    private String type;

    private String category;

    // 2. 添加 @JsonFormat 注解，指定格式为 "yyyy-MM-dd HH:mm:ss" (中间是空格)
    // timezone = "GMT+8" 确保时间解析正确，不出现时区偏差
    @Column(name = "transaction_date")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime transactionDate;

    private Boolean isShared;

    private String payer;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        if (this.transactionDate == null) {
            this.transactionDate = LocalDateTime.now();
        }
    }
}