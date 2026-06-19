package de.volodymyr.learning.repository;

import de.volodymyr.learning.models.BlogPost;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

import java.util.List;

public class PostgreSQLRepository implements BlogRepository{
    private static final EntityManagerFactory emf = Persistence.createEntityManagerFactory("repository-unit");

    @Override
    public void save(BlogPost post){

    }

    @Override
    public BlogPost find(Long id) {
        try (EntityManager em = emf.createEntityManager()){
            return em.find(BlogPost.class, id);
        }
    }

    @Override
    public List<BlogPost> findAll() {
        return List.of();
    }

    @Override
    public BlogPost delete(Long id) {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();
            BlogPost found = em.find(BlogPost.class, id);
            if (found != null){
                em.remove(found);
                em.getTransaction().commit();
            }
            return found;
        } catch (Exception e) {
            em.getTransaction().rollback();
            throw new RuntimeException(e);
        }finally {
            em.close();
        }
    }

    @Override
    public List<BlogPost> wildSearch(String query) {
        return List.of();
    }
}
