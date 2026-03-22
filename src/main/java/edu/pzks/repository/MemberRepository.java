package edu.pzks.repository;

import edu.pzks.models.Member;
import jakarta.persistence.EntityManager;
import java.util.List;

public class MemberRepository extends BaseRepository<Member, String> {

    public MemberRepository(EntityManager em) {
        super(em, Member.class);
    }

    public List<Member> findMiners() {
        return em.createQuery(
                "SELECT m FROM Member m WHERE m.isMiner = true", Member.class)
                .getResultList();
    }
}
