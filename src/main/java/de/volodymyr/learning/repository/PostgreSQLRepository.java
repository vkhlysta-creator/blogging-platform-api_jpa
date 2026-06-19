package de.volodymyr.learning.repository;

import de.volodymyr.learning.models.BlogPost;
import jakarta.persistence.*;

import java.util.List;

public class PostgreSQLRepository implements BlogRepository {
    private static final EntityManagerFactory emf = Persistence.createEntityManagerFactory("repository-unit");

    @Override
    public BlogPost save(BlogPost post) {
        EntityManager em = emf.createEntityManager();
        try {
            if (post == null) {
                return null;
            }
            em.getTransaction().begin();
            BlogPost result;
            if (post.getPostId() == null) {
                em.persist(post);
                result = post;
            }
            else {
                result = em.merge(post);
            }
            em.getTransaction().commit();
            return result;
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {em.getTransaction().rollback();}
            throw new RuntimeException(e);
        } finally {
            em.close();
        }

    }

    @Override
    public BlogPost find(Long id) {
        try (EntityManager em = emf.createEntityManager()) {
            return em.find(BlogPost.class, id);
        }
    }

    @Override
    public List<BlogPost> findAll() {
        try (EntityManager em = emf.createEntityManager()) {
            TypedQuery<BlogPost> queryCategory = em.createQuery("""
                    SELECT DISTINCT p
                    FROM BlogPost p
                    LEFT JOIN FETCH p.category
                    """, BlogPost.class);
            List<BlogPost> posts = queryCategory.getResultList();
            if (posts.isEmpty()) {
                return posts;
            }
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
            if (found != null) {
                em.getTransaction().begin();
                em.remove(found);
                em.getTransaction().commit();
            }
            return found;
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {em.getTransaction().rollback();}
            throw new RuntimeException(e);
        } finally {
            em.close();
        }
    }

    @Override
    public List<BlogPost> wildSearch(String query) {
        try (EntityManager em = emf.createEntityManager()) {
            TypedQuery<BlogPost> queryCategory = em.createQuery("""
                    SELECT DISTINCT p
                    FROM BlogPost p
                    LEFT JOIN FETCH p.category
                    WHERE p.title ILIKE :query OR p.content ILIKE :query OR p.category.categoryName ILIKE :query
                    """, BlogPost.class);
            queryCategory.setParameter("query", "%" + query + "%");
            List<BlogPost> posts = queryCategory.getResultList();
            if (posts.isEmpty()) {
                return posts;
            }
            TypedQuery<BlogPost> queryTags = em.createQuery("""
                    SELECT DISTINCT p
                    FROM BlogPost p
                    LEFT JOIN FETCH p.tags
                    WHERE p IN :posts
                    """, BlogPost.class);
            queryTags.setParameter("posts", posts);
            queryTags.getResultList();
            return posts;

        }
    }
}
