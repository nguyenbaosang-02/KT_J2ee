package com.example.BTT4.Models;

import jakarta.persistence.*;
import lombok.*;
import java.util.Date;

@Entity
@Table(name = "orders")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor // Đảm bảo có @Setter ở đây
public class Order {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    private Date orderDate;
    private Long totalAmount;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;
}