package edu.pzks.models;

import jakarta.persistence.*;
import lombok.*;


@Entity
@Table(name = "e_wallet")
@Getter
@Setter
@NoArgsConstructor
@ToString(exclude = "member")
public class Wallet {

    @Id
    @Column(name = "cnu_coin_id", length = 64)
    private String cnuCoinId;

    @OneToOne(fetch = FetchType.LAZY)
    @MapsId
    @JoinColumn(name = "cnu_coin_id")
    private Member member;

    @Column(name = "balance", nullable = false)
    private double balance = 0.0;

    public Wallet(Member member, double balance) {
        this.member    = member;
        this.cnuCoinId = member.getCnuCoinId();
        this.balance   = balance;
    }
}
