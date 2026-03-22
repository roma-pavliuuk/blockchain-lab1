package edu.pzks.models;

import jakarta.persistence.*;
import lombok.*;


@Entity
@Table(name = "cnu_coin_members")
@Getter
@Setter
@NoArgsConstructor
@ToString(exclude = "publicKey")
public class Member {

    @Id
    @Column(name = "cnu_coin_id", length = 64, nullable = false)
    private String cnuCoinId;          // MD5-хеш публічного ключа

    @Column(name = "public_key", nullable = false, columnDefinition = "TEXT")
    private String publicKey;          // Публічний ключ RSA (hex)

    @Column(name = "is_miner", nullable = false)
    private boolean isMiner = false;   // Чи є учасник майнером

    @OneToOne(mappedBy = "member", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private PrivateRecord privateRecord;

    @OneToOne(mappedBy = "member", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Wallet wallet;

    public Member(String cnuCoinId, String publicKey, boolean isMiner) {
        this.cnuCoinId = cnuCoinId;
        this.publicKey = publicKey;
        this.isMiner   = isMiner;
    }
}
