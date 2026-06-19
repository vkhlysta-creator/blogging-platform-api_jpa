package de.volodymyr.learning.models;


import jakarta.persistence.*;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "categories")
public  class Category {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "category_id")
    private Long categoryId;

    @Column(name = "category_name")
    private String categoryName;

    @OneToMany(mappedBy = "category")
    private Set<BlogPost> blogPosts = new HashSet<>();

    public Category(){}
    public Category(String categoryName){
        this.categoryName = categoryName;
    }

    public Long getCategoryId() {
        return categoryId;
    }

    public Set<BlogPost> getBlogPosts() {
        return blogPosts;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;

        if (!(o instanceof Category that)) return false;

        return getCategoryId() != null && getCategoryId().equals(that.getCategoryId());
    }

    @Override
    public int hashCode() {
        return 32;
    }
}
