package edu.pzks.models;

import jakarta.persistence.*;
import lombok.*;


@Entity
@Table(name = "private_table")
@Getter
@Setter
@NoArgsConstructor
@ToString(exclude = {"privateKey", "member"})
public class PrivateRecord {

    @Id
    @Column(name = "cnu_coin_id", length = 64)
    private String cnuCoinId;

    @OneToOne(fetch = FetchType.LAZY)
    @MapsId
    @JoinColumn(name = "cnu_coin_id")
    private Member member;

    @Column(name = "private_key", nullable = false, columnDefinition = "TEXT")
    private String privateKey;        // Приватний ключ RSA (hex)

    @Column(name = "public_key", nullable = false, columnDefinition = "TEXT")
    private String publicKey;         // Дублюємо для зручності

    public PrivateRecord(Member member, String privateKey, String publicKey) {
        this.member     = member;
        this.cnuCoinId  = member.getCnuCoinId();
        this.privateKey = privateKey;
        this.publicKey  = publicKey;
    }
}
