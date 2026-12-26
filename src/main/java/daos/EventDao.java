package daos;

import config.JPAUtil;
import entities.EventEntity;
import entities.TypeEnum;

import javax.persistence.EntityManager;
import javax.persistence.EntityTransaction;
import javax.persistence.Query;
import java.util.List;

public class EventDao {

    EntityManager em;

    public EventDao (EntityManager em){
        this.em=em;
    }
    public void save(EventEntity event) {
        EntityManager emi = getEntityManager();
        EntityTransaction transaction = null;
        try {
            transaction = em.getTransaction();
            transaction.begin();
            em.persist(event);
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            e.printStackTrace();
        }
    }

    public void update(EventEntity event) {
        EntityManager emi = getEntityManager();
        EntityTransaction transaction = null;
        try {
            transaction = em.getTransaction();
            transaction.begin();
            em.merge(event);
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            e.printStackTrace();
        }
    }

    public EventEntity findById(Long id) {
        EntityManager emi = getEntityManager();        try {
            return em.find(EventEntity.class, id);
        } finally {
            em.close();
        }
    }

    public List<EventEntity> findAllByType(TypeEnum type) {
        EntityManager emi = getEntityManager();
        Query query = em.createQuery("SELECT e FROM EventEntity e where e.eventType=:type order by e.eventDate DESC", EventEntity.class);
        query.setParameter("type", type);
        return query.getResultList();
    }

    public void deleteById(Long id) {
        EntityManager emi = getEntityManager();

        EntityTransaction transaction = null;
        try {
            transaction = em.getTransaction();
            transaction.begin();
            EventEntity event = em.find(EventEntity.class, id);
            em.remove(event);
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            e.printStackTrace();
        }
    }

    EntityManager getEntityManager(){
        if(em == null){
            return JPAUtil.getEntityManager();
        }
        return em;
    }

    // Add other CRUD methods as needed
}