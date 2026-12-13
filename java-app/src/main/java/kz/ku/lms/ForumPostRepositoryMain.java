package kz.ku.lms;

import kz.ku.lms.repository.ForumPostMongodbImplementation;
import kz.ku.lms.repository.ForumPostPostgresqlImplementation;
import kz.ku.lms.repository.IForumPostRepository;
import kz.ku.lms.service.ClientService;

import java.util.Scanner;

/**
 * Entry point. The user chooses the database; the matching repository implementation
 * is created HERE and given to ClientService. ClientService itself never changes.
 */
public class ForumPostRepositoryMain {

    public static void main(String[] args) {
        Scanner input = new Scanner(System.in);

        while (true) {
            System.out.println();
            System.out.println("=== LMS Discussion Forum — choose a database ===");
            System.out.println("1. PostgreSQL");
            System.out.println("2. MongoDB (Atlas)");
            System.out.println("0. Exit");
            System.out.print("Choose: ");
            String choice = input.nextLine().trim();

            IForumPostRepository repository;   // variable of the INTERFACE type
            String databaseName;

            switch (choice) {
                case "1" -> {
                    repository = new ForumPostPostgresqlImplementation();
                    databaseName = "PostgreSQL";
                }
                case "2" -> {
                    repository = new ForumPostMongodbImplementation();
                    databaseName = "MongoDB";
                }
                case "0" -> {
                    System.out.println("Goodbye!");
                    return;
                }
                default -> {
                    System.out.println("Unknown option.");
                    continue;
                }
            }

            // The SAME business logic for both databases
            ClientService service = new ClientService(repository, databaseName, input);
            service.run();
        }
    }
}