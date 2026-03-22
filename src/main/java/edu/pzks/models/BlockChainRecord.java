package edu.pzks.models;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

/**
 * Таблиця блокчейну — зберігає накопичений хеш-образ після кожної транзакції.
 */
@Entity
@Table(name = "blockchain")
@Getter
@Setter
@NoArgsConstructor
@ToString(exclude = "transaction")
public class BlockChainRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "row_id")
    private Long rowId;

    /** Майнер, який підтвердив блок */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "miner_id")
    private Member miner;

    @Column(name = "date_time", nullable = false)
    private LocalDateTime dateTime;

    /** Накопичений хеш блокчейну */
    @Column(name = "blockchain_hash", length = 64)
    private String blockchainHash;

    /** Nonce для поточного хешу */
    @Column(name = "nonce", length = 64)
    private String nonce = "0";

    /** ЕЦП майнера */
    @Column(name = "block_sign", columnDefinition = "TEXT")
    private String blockSign;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "taid", nullable = false)
    private Transaction transaction;

    public BlockChainRecord(Transaction transaction, String blockchainHash) {
        this.transaction    = transaction;
        this.dateTime       = LocalDateTime.now();
        this.blockchainHash = blockchainHash;
    }
}
