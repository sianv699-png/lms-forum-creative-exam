package kz.ku.lms.repository;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Sorts;
import com.mongodb.client.model.Updates;
import com.mongodb.client.result.DeleteResult;
import com.mongodb.client.result.UpdateResult;
import kz.ku.lms.config.DatabaseConfig;
import kz.ku.lms.model.ForumPost;
import org.bson.Document;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * MongoDB implementation of the repository.
 * Each post is a document in the collection forum_posts; the field _id holds the numeric id.
 */
public class ForumPostMongodbImplementation implements IForumPostRepository {

    // One client for the whole program: opening a connection to Atlas is slow, so we reuse it
    private final MongoClient mongoClient;
    private final MongoCollection<Document> collection;

    public ForumPostMongodbImplementation() {
        mongoClient = MongoClients.create(DatabaseConfig.MONGO_URI);
        collection = mongoClient
                .getDatabase(DatabaseConfig.MONGO_DB)
                .getCollection(DatabaseConfig.MONGO_COLLECTION);
    }

    // ---------- conversion helpers ----------

    // ForumPost (Java object) -> Document (MongoDB)
    private Document toDocument(ForumPost post) {
        return new Document("_id", post.getId())
                .append("title", post.getTitle())
                .append("author", post.getAuthor())
                .append("content", post.getContent())
                .append("course", post.getCourse())
                .append("createdAt", Date.from(post.getCreatedAt().atZone(ZoneId.systemDefault()).toInstant()));
    }

    // Document (MongoDB) -> ForumPost (Java object)
    private ForumPost toForumPost(Document doc) {
        Date date = doc.getDate("createdAt");
        LocalDateTime createdAt = (date == null) ? null
                : date.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime();
        return new ForumPost(
                doc.getInteger("_id"),
                doc.getString("title"),
                doc.getString("author"),
                doc.getString("content"),
                doc.getString("course"),
                createdAt
        );
    }

    // MongoDB has no SERIAL, so the next id = the largest existing id + 1
    private int nextId() {
        Document last = collection.find().sort(Sorts.descending("_id")).first();
        return (last == null) ? 1 : last.getInteger("_id") + 1;
    }

    // ---------- CRUD ----------

    @Override
    public ForumPost save(ForumPost post) {
        try {
            post.setId(nextId());
            collection.insertOne(toDocument(post));
            return post;
        } catch (Exception e) {
            System.out.println("MongoDB error (save): " + e.getMessage());
        }
        return null;
    }

    @Override
    public ForumPost findById(int id) {
        try {
            Document doc = collection.find(Filters.eq("_id", id)).first();
            return (doc == null) ? null : toForumPost(doc);
        } catch (Exception e) {
            System.out.println("MongoDB error (findById): " + e.getMessage());
        }
        return null;
    }

    @Override
    public List<ForumPost> findAll() {
        List<ForumPost> posts = new ArrayList<>();
        try {
            for (Document doc : collection.find().sort(Sorts.ascending("_id"))) {
                posts.add(toForumPost(doc));
            }
        } catch (Exception e) {
            System.out.println("MongoDB error (findAll): " + e.getMessage());
        }
        return posts;
    }

    @Override
    public boolean update(ForumPost post) {
        try {
            UpdateResult result = collection.updateOne(
                    Filters.eq("_id", post.getId()),
                    Updates.combine(
                            Updates.set("title", post.getTitle()),
                            Updates.set("author", post.getAuthor()),
                            Updates.set("content", post.getContent()),
                            Updates.set("course", post.getCourse())
                    )
            );
            return result.getMatchedCount() > 0;   // was a post with this id found?
        } catch (Exception e) {
            System.out.println("MongoDB error (update): " + e.getMessage());
        }
        return false;
    }

    @Override
    public boolean deleteById(int id) {
        try {
            DeleteResult result = collection.deleteOne(Filters.eq("_id", id));
            return result.getDeletedCount() > 0;
        } catch (Exception e) {
            System.out.println("MongoDB error (deleteById): " + e.getMessage());
        }
        return false;
    }
}