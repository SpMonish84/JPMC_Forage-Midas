package com.jpmc.midascore.model;

import jakarta.persistence.*;

@Entity
public class TransactionRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "sender_id")
    private User sender;

    @ManyToOne
    @JoinColumn(name = "recipient_id")
    private User recipient;

    private Double amount;
    private Double incentive; // <-- add this field

    public TransactionRecord() {}

    public TransactionRecord(User sender, User recipient, Double amount, Double incentive) {
        this.sender = sender;
        this.recipient = recipient;
        this.amount = amount;
        this.incentive = incentive;
    }

    public Long getId() { return id; }

    public User getSender() { return sender; }

    public User getRecipient() { return recipient; }

    public Double getAmount() { return amount; }

    public Double getIncentive() { return incentive; }
}

