package edu.pzks.repository;

import jakarta.persistence.EntityManager;
import java.util.List;
import java.util.Optional;


public abstract class BaseRepository<T, ID> {

    protected final EntityManager em;
    private final Class<T> type;

    protected BaseRepository(EntityManager em, Class<T> type) {
        this.em   = em;
        this.type = type;
    }

    public void save(T entity) {
        em.persist(entity);
    }

    public void update(T entity) {
        em.merge(entity);
    }

    public Optional<T> findById(ID id) {
        return Optional.ofNullable(em.find(type, id));
    }

    public List<T> findAll() {
        return em.createQuery("FROM " + type.getSimpleName(), type).getResultList();
    }
}
