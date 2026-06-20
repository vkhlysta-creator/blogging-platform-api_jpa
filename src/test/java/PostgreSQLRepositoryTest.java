import de.volodymyr.learning.models.BlogPost;
import de.volodymyr.learning.models.Category;
import de.volodymyr.learning.models.Tag;
import de.volodymyr.learning.repository.PostgreSQLRepository;
import jakarta.persistence.*;
import static org.assertj.core.api.Assertions.*;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.*;

import java.time.LocalDateTime;
import java.util.List;


public class PostgreSQLRepositoryTest {
    private static EntityManagerFactory emf;
    private PostgreSQLRepository repository;

    @BeforeAll
    static void init() {
        emf = Persistence.createEntityManagerFactory("repository-test-unit");
    }

    @AfterAll
    static void tearDown() {
        if (emf != null) {
            emf.close();
        }
    }

    @BeforeEach
    void setUp() {
        repository = new PostgreSQLRepository(emf);
        try (EntityManager em = emf.createEntityManager()) {
            Query queryTruncatePostTags = em.createNativeQuery("TRUNCATE TABLE post_tags RESTART IDENTITY;");
            Query queryTruncateCategories = em.createNativeQuery("TRUNCATE TABLE categories RESTART IDENTITY");
            Query queryTruncatePosts = em.createNativeQuery("TRUNCATE TABLE posts RESTART IDENTITY");
            Query queryTruncateTags = em.createNativeQuery("TRUNCATE TABLE tags RESTART IDENTITY");
            Query queryCategories = em.createNativeQuery("""
                    INSERT INTO categories (category_name) VALUES
                      ('Technology'),
                      ('Science'),
                      ('Health'),
                      ('Finance'),
                      ('Travel');
                    """
            );
            Query queryPosts = em.createNativeQuery(""" 
                    INSERT INTO posts (title, content, created_at, updated_at, category_id) VALUES
                      ('Getting Started with PostgreSQL', 'PostgreSQL is a powerful open-source relational database...', '2026-06-18 10:00:00', '2026-06-18 10:00:00', 1),
                      ('The Future of Quantum Computing', 'Quantum computers leverage superposition and entanglement...', '2026-06-18 10:00:00', '2026-06-18 10:00:00', 2),
                      ('10 Tips for Better Sleep', 'Sleep is essential for physical and mental health...', '2026-06-18 10:00:00', '2026-06-18 10:00:00', 3);
                    """
            );
            Query queryTags = em.createNativeQuery("""
                    INSERT INTO tags (tag_name) VALUES
                      ('beginner'),
                      ('advanced'),
                      ('tutorial'),
                      ('opinion'),
                      ('research'),
                      ('tips'),
                      ('open-source'),
                      ('budgeting')
                    """);
            Query queryLinks = em.createNativeQuery("""
                    INSERT INTO post_tags (post_id, tag_id) VALUES
                      (1, 1),
                      (1, 3),
                      (1, 7),
                      (2, 2),
                      (2, 5),
                      (3, 6),
                      (3, 1);
                    """);
            try {
                em.getTransaction().begin();

                em.createNativeQuery("SET REFERENTIAL_INTEGRITY FALSE;").executeUpdate();
                queryTruncatePostTags.executeUpdate();
                queryTruncatePosts.executeUpdate();
                queryTruncateCategories.executeUpdate();
                queryTruncateTags.executeUpdate();

                em.createNativeQuery("SET REFERENTIAL_INTEGRITY TRUE;").executeUpdate();
                queryCategories.executeUpdate();
                queryPosts.executeUpdate();
                queryTags.executeUpdate();
                queryLinks.executeUpdate();

                em.getTransaction().commit();
            } catch (Exception e) {
                if (em.getTransaction().isActive()){em.getTransaction().rollback();}
                throw new RuntimeException(e);
            }
        }

    }
    @Test
    void shouldReturnPostWithCategoryAndTags() {
        BlogPost found = repository.find(1L);

        assertThat(found).isNotNull();
        assertThat(found.getTitle()).isEqualTo("Getting Started with PostgreSQL");

        assertThat(found.getCategory().getCategoryName()).isEqualTo("Technology");

        assertThat(found.getTags())
                .extracting(Tag::getTagName)
                .containsExactlyInAnyOrder("beginner", "tutorial", "open-source");
    }

    @Test
    void shouldPersistBlogPostWithCascade(){
        Category category = new Category("Technology");
        category.setCategoryId(1L);
        Tag tag1 = new Tag("Java JPA");
        Tag tag2 = new Tag("Java API");



        BlogPost post = new BlogPost("Java and Data", "Java was created...", LocalDateTime.now(), LocalDateTime.now());
        post.setCategory(category);
        post.addTag(tag1);
        post.addTag(tag2);

        BlogPost savedPost = repository.save(post);

        assertThat(savedPost.getPostId()).isNotNull();

        BlogPost fetched = repository.find(savedPost.getPostId());

        assertThat(fetched.getTitle()).isEqualTo("Java and Data");
        assertThat(fetched.getCategory().getCategoryName()).isEqualTo("Technology");
        assertThat(fetched.getTags()).extracting(Tag::getTagName).containsExactlyInAnyOrder("Java JPA", "Java API");
        try(EntityManager em = emf.createEntityManager()) {
            Long count = em.createQuery("Select COUNT(c) FROM Category c", Long.class)
                    .getSingleResult();
            assertThat(count).isEqualTo(5);
        }

    }

    @Test
    void shouldUpdateBlogPostTitleAndChangeTags(){
        BlogPost fetched = repository.find(1L);
        fetched.setTitle("Updated Title");
        fetched.getTags().remove(fetched.getTags().iterator().next());
        fetched.getTags().add(new Tag("new_tag"));
        repository.save(fetched);
        BlogPost updatedPost = repository.find(fetched.getPostId());
        assertThat(updatedPost.getTitle()).isEqualTo("Updated Title");
        assertThat(updatedPost.getTags()).extracting(Tag::getTagName).contains("new_tag");
        try (EntityManager em = emf.createEntityManager()){
            Number countResult = (Number) em.createNativeQuery("SELECT COUNT(tag_id) FROM post_tags")
                    .getSingleResult();
            Long tags = countResult.longValue();

            assertThat(tags).isEqualTo(7L);
        }

    }

    @Test
    void shouldDeleteBlogPostAndItsLinks(){
        BlogPost deletedPost = repository.delete(1L);

        Assertions.assertThat(deletedPost.getPostId()).isEqualTo(1L);

        BlogPost notFoundPost = repository.find(1L);

        Assertions.assertThat(notFoundPost).isNull();

        try (EntityManager em = emf.createEntityManager()){
            Number countResult = (Number) em.createNativeQuery("SELECT COUNT(post_id) FROM post_tags WHERE post_id = :post_id").setParameter("post_id", 1L)
                    .getSingleResult();
            Long tagsNumber = countResult.longValue();

            Category category = em.createQuery("SELECT c FROM Category c WHERE c.categoryName = :categoryName", Category.class).setParameter("categoryName", "Technology").getSingleResult();

            assertThat(tagsNumber).isEqualTo(0);
            assertThat(category).isNotNull();
        }

    }

    @Test
    void shouldReturnAllPostsWithCategoriesAndTags(){
        List<BlogPost> posts = repository.findAll();

        BlogPost post = posts.stream()
                .filter(p -> p.getPostId() == 1L)
                .findFirst()
                .orElseThrow();

        assertThat(post.getCategory().getCategoryName()).isEqualTo("Technology");
        assertThat(posts.size()).isEqualTo(3);
        assertThat(post.getTags()).extracting(Tag::getTagName).containsExactlyInAnyOrder("beginner", "tutorial", "open-source");
    }

    @Test
    void shouldFindPostByWildSearch(){
        List<BlogPost> postgreFound = repository.wildSearch("postgre");
        List<BlogPost> scienceFound = repository.wildSearch("science");
        List<BlogPost> notInDbPost = repository.wildSearch("not here");

        assertThat(postgreFound).extracting(BlogPost::getPostId).contains(1L);
        assertThat(scienceFound).extracting(BlogPost::getPostId).contains(2L);
        assertThat(notInDbPost).isEmpty();
    }



}
