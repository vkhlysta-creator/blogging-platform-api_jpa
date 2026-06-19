package de.volodymyr.learning.repository;

import de.volodymyr.learning.models.BlogPost;
import jakarta.persistence.*;

import java.util.List;

public class PostgreSQLRepository implements BlogRepository{
    private static final EntityManagerFactory emf = Persistence.createEntityManagerFactory("repository-unit");

    @Override
    public void save(BlogPost post){
        EntityManager em = emf.createEntityManager();
        try {
            if (post != null) {
                em.getTransaction().begin();
                if (post.getPostId() == null)
                    em.persist(post);
                else
                    em.merge(post);
                em.getTransaction().commit();
            }
        } catch (Exception e) {
            if (em.getTransaction().isActive())
                em.getTransaction().rollback();
            throw new RuntimeException(e);
        }finally {
            em.close();
        }

    }

    @Override
    public BlogPost find(Long id) {
        try (EntityManager em = emf.createEntityManager()){
            return em.find(BlogPost.class, id);
        }
    }

    @Override
    public List<BlogPost> findAll() {
        try (EntityManager em = emf.createEntityManager()){
            TypedQuery<BlogPost> queryCategory = em.createQuery("""
                   SELECT DISTINCT p
                   FROM BlogPost p
                   LEFT JOIN FETCH p.category
                   """, BlogPost.class);
            List<BlogPost> posts = queryCategory.getResultList();
            TypedQuery<BlogPost> queryTags = em.createQuery("""
                    SELECT DISTINCT p
                    FROM BlogPost p
                    LEFT JOIN FETCH p.tags
                    """, BlogPost.class);
            queryTags.getResultList();
            return posts;

        }
    }

    @Override
    public BlogPost delete(Long id) {
        EntityManager em = emf.createEntityManager();
        try {
            BlogPost found = em.find(BlogPost.class, id);
            if (found != null){
                em.getTransaction().begin();
                em.remove(found);
                em.getTransaction().commit();
            }
            return found;
        } catch (Exception e) {
            if (em.getTransaction().isActive())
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
