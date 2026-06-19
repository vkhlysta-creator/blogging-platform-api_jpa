package de.volodymyr.learning.repository;

import de.volodymyr.learning.models.BlogPost;

import java.util.List;


public interface BlogRepository {
    BlogPost save(BlogPost post);

    BlogPost delete(Long id);

    List<BlogPost> findAll();

    BlogPost find(Long id);

    List<BlogPost> wildSearch(String query);
}


