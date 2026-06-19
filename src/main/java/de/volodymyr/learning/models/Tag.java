package de.volodymyr.learning.models;

import jakarta.persistence.*;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "tags")
public class Tag {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "tag_id")
    private Long tagId;

    @Column(name = "tag_name")
    private String tagName;

    @ManyToMany(mappedBy = "tags")
    private Set<BlogPost> blogPosts = new HashSet<>();

    public Tag(){}
    public Tag(String TagName){
        this.tagName = TagName;
    }
    public Set<BlogPost> getBlogPosts() {
        return blogPosts;
    }
    public Long getTagId() {
        return tagId;
    }
    public String getTagName() {
        return tagName;
    }
    public void setTagId(Long tagId) {
        this.tagId = tagId;
    }
    public void setTagName(String tagName) {
        this.tagName = tagName;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;

        if (!(o instanceof Tag that)) return false;

        return getTagId() != null && getTagId().equals(that.getTagId());
    }

    @Override
    public int hashCode() {
        return  33;
    }
}
