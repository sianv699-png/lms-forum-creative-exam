package kz.ku.lms.repository;

import kz.ku.lms.model.ForumPost;

import java.util.List;

/**
 * Repository interface: describes WHAT can be done with forum posts,
 * not HOW. Each database has its own implementation of this interface.
 */
public interface IForumPostRepository {
    ForumPost save(ForumPost post);      // Create: returns the post with its new id
    ForumPost findById(int id);          // Read one: returns null if not found
    List<ForumPost> findAll();           // Read all
    boolean update(ForumPost post);      // Update: true if a post was updated
    boolean deleteById(int id);          // Delete: true if a post was deleted
}