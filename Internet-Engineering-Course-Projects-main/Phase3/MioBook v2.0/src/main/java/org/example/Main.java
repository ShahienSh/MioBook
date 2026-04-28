package org.example;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.example.MioBook;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class Main {
    private static final ObjectMapper objectMapper = new ObjectMapper();
    private static final MioBook mioBook = new MioBook();

    public static void main(String[] args) {
        objectMapper.registerModule(new JavaTimeModule());

        ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);
        scheduler.scheduleAtFixedRate(mioBook::checkAndRemoveExpiredBorrows, 0, 1, TimeUnit.HOURS);

        fetchAndAddUsers();
        fetchAndAddAuthors();
        fetchAndAddBooks();
        fetchAndAddReviews();

        Scanner scanner = new Scanner(System.in);
        while (true) {
            System.out.print("Enter command: ");
            String input = scanner.nextLine();
            if (input.equals("exit")) {
                break;
            }
            try {
                String[] parts = input.split(" ", 2);
                String command = parts[0];
                String jsonInput = parts.length > 1 ? parts[1] : "{}";

                Map<String, Object> response = new HashMap<>();
                switch (command) {
                    case "add_user":
                        Map<String, Object> add_user = objectMapper.readValue(jsonInput, Map.class);
                        response = mioBook.add_user(add_user);
                        break;
                    case "add_author":
                        Map<String, Object> add_author = objectMapper.readValue(jsonInput, Map.class);
                        response = mioBook.add_author(add_author);
                        break;
                    case "add_book":
                        Map<String, Object> add_book = objectMapper.readValue(jsonInput, Map.class);
                        response = mioBook.add_book(add_book);
                        break;
                    case "add_cart":
                        Map<String, Object> add_cart = objectMapper.readValue(jsonInput, Map.class);
                        response = mioBook.add_cart(add_cart);
                        break;
                    case "remove_cart":
                        Map<String, Object> remove_cart = objectMapper.readValue(jsonInput, Map.class);
                        response = mioBook.remove_cart(remove_cart);
                        break;
                    case "add_credit":
                        Map<String, Object> add_credit = objectMapper.readValue(jsonInput, Map.class);
                        response = mioBook.add_credit(add_credit);
                        break;
                    case "purchase_cart":
                        Map<String, Object> purchase_cart = objectMapper.readValue(jsonInput, Map.class);
                        response = mioBook.purchase_cart(purchase_cart);
                        break;
                    case "add_review":
                        Map<String, Object> add_review = objectMapper.readValue(jsonInput, Map.class);
                        response = mioBook.add_review(add_review);
                        break;
                    case "borrow_book":
                        Map<String, Object> borrow_book = objectMapper.readValue(jsonInput, Map.class);
                        response = mioBook.borrow_book(borrow_book);
                        break;
                    case "show_user_details":
                        Map<String, Object> show_user_details = objectMapper.readValue(jsonInput, Map.class);
                        response = mioBook.show_user_details(show_user_details);
                        break;
                    case "show_author_details":
                        Map<String, Object> show_author_details = objectMapper.readValue(jsonInput, Map.class);
                        response = mioBook.show_author_details(show_author_details);
                        break;
                    case "show_book_details":
                        Map<String, Object> show_book_details = objectMapper.readValue(jsonInput, Map.class);
                        response = mioBook.show_book_details(show_book_details);
                        break;
                    case "show_book_content":
                        Map<String, Object> show_book_content = objectMapper.readValue(jsonInput, Map.class);
                        response = mioBook.show_book_content(show_book_content);
                        break;
                    case "show_book_reviews":
                        Map<String, Object> show_book_reviews = objectMapper.readValue(jsonInput, Map.class);
                        response = mioBook.show_book_reviews(show_book_reviews);
                        break;
                    case "show_cart":
                        Map<String, Object> show_cart = objectMapper.readValue(jsonInput, Map.class);
                        response = mioBook.show_cart(show_cart);
                        break;
                    case "show_purchased_books":
                        Map<String, Object> show_purchased_books = objectMapper.readValue(jsonInput, Map.class);
                        response = mioBook.show_purchased_books(show_purchased_books);
                        break;
                    case "show_purchase_history":
                        Map<String, Object> show_purchase_history = objectMapper.readValue(jsonInput, Map.class);
                        response = mioBook.show_purchase_history(show_purchase_history);
                        break;
                    //searches
                    case "search_books_by_title":
                        Map<String, Object> search_books_by_title = objectMapper.readValue(jsonInput, Map.class);
                        response = mioBook.search_books_by_title(search_books_by_title);
                        break;

                    case "search_books_by_author":
                        Map<String, Object> search_books_by_author = objectMapper.readValue(jsonInput, Map.class);
                        response = mioBook.search_books_by_author(search_books_by_author);
                        break;

                    case "search_books_by_genre":
                        Map<String, Object> search_books_by_genre = objectMapper.readValue(jsonInput, Map.class);
                        response = mioBook.search_books_by_genre(search_books_by_genre);
                        break;

                    case "search_books_by_year":
                        Map<String, Object> search_books_by_year = objectMapper.readValue(jsonInput, Map.class);
                        response = mioBook.search_books_by_year(search_books_by_year);
                        break;
                    case "search_books":
                        Map<String, Object> search_books = objectMapper.readValue(jsonInput, Map.class);
                        response = mioBook.search_books(search_books);
                        break;

                    case "login":
                        Map<String, Object> login = objectMapper.readValue(jsonInput, Map.class);
                        response = mioBook.login(login);
                        break;
                    case "logout":
                        Map<String, Object> logout = objectMapper.readValue(jsonInput, Map.class);
                        response = mioBook.logout(logout);
                        break;

                    default:
                        response.put("success", false);
                        response.put("message", "Unknown command");
                        break;
                }
                System.out.println(objectMapper.writeValueAsString(response));
            } catch (Exception e) {
                Map<String, Object> errorResponse = new HashMap<>();
                errorResponse.put("success", false);
                errorResponse.put("message", "Error processing command: " + e.getMessage());
                try {
                    System.out.println(objectMapper.writeValueAsString(errorResponse));
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }
        }
        scanner.close();
        scheduler.shutdown();
    }

    private static void fetchAndAddUsers() {
        try {
            URL url = new URL("http://194.60.230.196:8000/users");
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");

            int responseCode = connection.getResponseCode();
            if (responseCode == HttpURLConnection.HTTP_OK) {
                BufferedReader in = new BufferedReader(new InputStreamReader(connection.getInputStream()));
                String inputLine;
                StringBuilder response = new StringBuilder();

                while ((inputLine = in.readLine()) != null) {
                    response.append(inputLine);
                }
                in.close();

                List<Map<String, Object>> users = objectMapper.readValue(response.toString(), List.class);

                for (Map<String, Object> user : users) {
                    Map<String, Object> addUserResponse = mioBook.add_user(user, true);
                    System.out.println(objectMapper.writeValueAsString(addUserResponse));
                }
            } else {
                System.out.println("Failed to fetch users: HTTP error code " + responseCode);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void fetchAndAddAuthors() {
        try {
            URL url = new URL("http://194.60.230.196:8000/authors");
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");

            int responseCode = connection.getResponseCode();
            if (responseCode == HttpURLConnection.HTTP_OK) {
                BufferedReader in = new BufferedReader(new InputStreamReader(connection.getInputStream()));
                String inputLine;
                StringBuilder response = new StringBuilder();

                while ((inputLine = in.readLine()) != null) {
                    response.append(inputLine);
                }
                in.close();

                List<Map<String, Object>> authors = objectMapper.readValue(response.toString(), List.class);

                for (Map<String, Object> author : authors) {
                    Map<String, Object> addAuthorResponse = mioBook.add_author(author, true);
                    System.out.println(objectMapper.writeValueAsString(addAuthorResponse));
                }
            } else {
                System.out.println("Failed to fetch authors: HTTP error code " + responseCode);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void fetchAndAddBooks() {
        try {
            URL url = new URL("http://194.60.230.196:8000/books");
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");

            int responseCode = connection.getResponseCode();
            if (responseCode == HttpURLConnection.HTTP_OK) {
                BufferedReader in = new BufferedReader(new InputStreamReader(connection.getInputStream()));
                String inputLine;
                StringBuilder response = new StringBuilder();

                while ((inputLine = in.readLine()) != null) {
                    response.append(inputLine);
                }
                in.close();

                List<Map<String, Object>> books = objectMapper.readValue(response.toString(), List.class);

                for (Map<String, Object> book : books) {
                    Map<String, Object> addBookResponse = mioBook.add_book(book, true);
                    System.out.println(objectMapper.writeValueAsString(addBookResponse));
                }
            } else {
                System.out.println("Failed to fetch books: HTTP error code " + responseCode);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void fetchAndAddReviews() {
        try {
            URL url = new URL("http://194.60.230.196:8000/reviews");
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");

            int responseCode = connection.getResponseCode();
            if (responseCode == HttpURLConnection.HTTP_OK) {
                BufferedReader in = new BufferedReader(new InputStreamReader(connection.getInputStream()));
                String inputLine;
                StringBuilder response = new StringBuilder();

                while ((inputLine = in.readLine()) != null) {
                    response.append(inputLine);
                }
                in.close();

                List<Map<String, Object>> reviews = objectMapper.readValue(response.toString(), List.class);

                for (Map<String, Object> review : reviews) {
                    Map<String, Object> addReviewResponse = mioBook.add_review(review, true);
                    System.out.println(objectMapper.writeValueAsString(addReviewResponse));
                }
            } else {
                System.out.println("Failed to fetch reviews: HTTP error code " + responseCode);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}