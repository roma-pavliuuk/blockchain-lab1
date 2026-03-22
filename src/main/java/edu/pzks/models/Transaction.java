package edu.pzks.models;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "transactions")
@Getter
@Setter
@NoArgsConstructor
@ToString
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "taid")
    private Long taid;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cnu_coin_id", nullable = false)
    private Member member;

    @Column(name = "ta_date", nullable = false)
    private LocalDateTime taDate;

    @Column(name = "from_addr", nullable = false, length = 64)
    private String fromAddr;

    @Column(name = "to_addr", nullable = false, length = 64)
    private String toAddr;

    @Column(name = "ta_sum", nullable = false)
    private double taSum;

    @Column(name = "ta_hash", length = 64)
    private String taHash;

    @Column(name = "nonce", length = 64)
    private String nonce = "0";

    @Column(name = "ta_approved", nullable = false)
    private boolean taApproved = false;

    @Column(name = "t_assign", columnDefinition = "TEXT")
    private String tAssign;

    public Transaction(Member member, String fromAddr, String toAddr,
                       double taSum, String taHash, String tAssign) {
        this.member   = member;
        this.taDate   = LocalDateTime.now();
        this.fromAddr = fromAddr;
        this.toAddr   = toAddr;
        this.taSum    = taSum;
        this.taHash   = taHash;
        this.tAssign  = tAssign;
    }
}
