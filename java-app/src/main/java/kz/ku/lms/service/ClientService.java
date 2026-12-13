package kz.ku.lms.service;

import kz.ku.lms.model.ForumPost;
import kz.ku.lms.repository.IForumPostRepository;

import java.util.List;
import java.util.Scanner;

/**
 * Business logic and console menu.
 * It works ONLY with the interface IForumPostRepository, so the same code
 * works with PostgreSQL and with MongoDB (polymorphism).
 */
public class ClientService {

    private final IForumPostRepository repository;   // the interface, not a concrete class
    private final String databaseName;
    private final Scanner input;

    // The repository is given from outside (dependency injection through the constructor)
    public ClientService(IForumPostRepository repository, String databaseName, Scanner input) {
        this.repository = repository;
        this.databaseName = databaseName;
        this.input = input;
    }

    public void run() {
        while (true) {
            System.out.println();
            System.out.println("=== Discussion Forum Posts (" + databaseName + ") ===");
            System.out.println("1. List all posts");
            System.out.println("2. Find post by id");
            System.out.println("3. Add new post");
            System.out.println("4. Update post");
            System.out.println("5. Delete post");
            System.out.println("0. Back to database selection");
            System.out.print("Choose an option: ");

            String choice = input.nextLine().trim();
            switch (choice) {
                case "1" -> listAll();
                case "2" -> findById();
                case "3" -> addPost();
                case "4" -> updatePost();
                case "5" -> deletePost();
                case "0" -> { return; }
                default -> System.out.println("Unknown option, try again.");
            }
        }
    }

    // ---------- menu actions ----------

    private void listAll() {
        List<ForumPost> posts = repository.findAll();
        if (posts.isEmpty()) {
            System.out.println("No posts yet.");
        } else {
            posts.forEach(System.out::println);
        }
    }

    private void findById() {
        int id = readInt("Enter post id: ");
        ForumPost post = repository.findById(id);
        System.out.println(post != null ? post : "Post not found.");
    }

    private void addPost() {
        String title = readRequired("Title: ");
        String author = readRequired("Author: ");
        String content = readRequired("Content: ");
        String course = readRequired("Course: ");

        ForumPost saved = repository.save(new ForumPost(title, author, content, course));
        System.out.println(saved != null ? "Saved: " + saved : "Failed to save the post.");
    }

    private void updatePost() {
        int id = readInt("Enter id of the post to update: ");
        ForumPost post = repository.findById(id);
        if (post == null) {
            System.out.println("Post not found.");
            return;
        }
        System.out.println("Current: " + post);
        System.out.println("Press Enter to keep the current value.");

        post.setTitle(readOptional("New title: ", post.getTitle()));
        post.setAuthor(readOptional("New author: ", post.getAuthor()));
        post.setContent(readOptional("New content: ", post.getContent()));
        post.setCourse(readOptional("New course: ", post.getCourse()));

        System.out.println(repository.update(post) ? "Post updated." : "Failed to update the post.");
    }

    private void deletePost() {
        int id = readInt("Enter id of the post to delete: ");
        System.out.println(repository.deleteById(id) ? "Post deleted." : "Post not found.");
    }

    // ---------- input helpers (validation) ----------

    // Reads a whole number; asks again until the input is valid
    private int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = input.nextLine().trim();
            try {
                int value = Integer.parseInt(line);
                if (value > 0) return value;
            } catch (NumberFormatException ignored) { }
            System.out.println("Please enter a positive number.");
        }
    }

    // Reads text that must not be empty
    private String readRequired(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = input.nextLine().trim();
            if (!line.isEmpty()) return line;
            System.out.println("This field is required.");
        }
    }

    // Reads text; an empty line keeps the old value
    private String readOptional(String prompt, String oldValue) {
        System.out.print(prompt);
        String line = input.nextLine().trim();
        return line.isEmpty() ? oldValue : line;
    }
}