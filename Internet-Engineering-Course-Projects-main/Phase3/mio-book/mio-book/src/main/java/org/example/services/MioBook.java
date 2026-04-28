package services;

import models.*;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.regex.Pattern;



@Service
public class MioBook {
    private Map<String, Object> response = new HashMap<>();

    private Map<String, User> users = new HashMap<>();
    private Map<String, Author> authors = new HashMap<>();
    private Map<String, Book> books = new HashMap<>();
    private Map<String, Cart> carts = new HashMap<>();
    private Map<String, Order> orders = new HashMap<>();
    private Map<String, OwnerBook> owners = new HashMap<>();
    private Map<String, List<Borrow> > borrows = new HashMap<>();
    private Map<String, List<Review> > comments = new HashMap<>();
    private User logged_in_user = null;

    public MioBook(){
        this.response = new HashMap<>();
        this.users = new HashMap<>();
        this.authors = new HashMap<>();
        this.books = new HashMap<>();
        this.carts = new HashMap<>();
        this.orders = new HashMap<>();
        this.owners = new HashMap<>();
        this.borrows = new HashMap<>();
        this.comments = new HashMap<>();
        this.logged_in_user = null;
    }

    public String getUsers() {
        String x="";
        for (User u : users.values()) {
            x = x + u.getUsername();
            x = x+ '\n';
        }
        return x;
    }



    public String  getLogged_in_user() {
        if (logged_in_user!=null) return logged_in_user.getUsername();
        return "null";
    }

    public Map<String, Object> show_logged_in_user(){
        response.clear();
        response.put("success", true);
        response.put("message", "User is authenticated.");

        if (logged_in_user==null){
            response.put("success", false);
            response.put("message", "User is not authenticated!");
        }
        else {
            response.put("data", logged_in_user.getUsername());
        }
        return response;
    }

    public Map<String, Object> show_book_averageRate(Book book){
        double averageRating = 0;
        double sum=0, number=0;
        for (Map.Entry<String, List<Review>> entry : comments.entrySet()) {
            List<Review> reviews = entry.getValue();
            for (Review review : reviews) {
                if (review.getBook()==book){
                    sum = sum + (double) review.getRate();
                    number = number + 1;
                }
            }
        }
        if (number>0) averageRating = sum/number;
        Map<String, Object> average = new HashMap<>();
        average.put("getAverageRating", averageRating);
        average.put("getNumberOfReviews", number);
        return average;
    }

    @Scheduled(fixedRate = 60 * 60 * 1000)
    public void checkAndRemoveExpiredBorrows() {
        LocalDateTime now = LocalDateTime.now();

        for (Map.Entry<String, List<Borrow>> entry : borrows.entrySet()) {
            String username = entry.getKey();
            List<Borrow> userBorrows = entry.getValue();

            for (Borrow borrow : userBorrows) {
                if (now.isAfter(borrow.getEnd())) {
                    owners.get(username).removeBook(borrow.getBook());
                    entry.getValue().remove(borrow);
                }
            }
        }
    }

    //UserController
    public Map<String, Object> add_user(Map<String, Object> com) {
        response.clear();
        response.put("success", true);
        response.put("message", "User added successfully.");

        if (logged_in_user != null){
            response.put("success", false);
            response.put("message", "You have to logout first!");
            return response;
        }

        String role = (String) com.get("role");
        if (!"admin".equals(role) && !"customer".equals(role)) {
            response.put("success", false);
            response.put("message", "We only support customer and admin users!");
            return response;
        }

        String username = (String) com.get("username");
        if (users.containsKey(username)) {
            response.put("success", false);
            response.put("message", "Username is already taken!");
            return response;
        }

        if (!Pattern.matches("^[a-zA-Z0-9_-]+$", username)) {
            response.put("success", false);
            response.put("message", "Username should only contain numbers, _, - and English letters!");
            return response;
        }

        String password = (String) com.get("password");
        if (password.length() < 4) {
            response.put("success", false);
            response.put("message", "Password is too short!");
            return response;
        }

        String email = (String) com.get("email");
        for (User u : users.values()) {
            if (u.getEmail().equals(email)) {
                response.put("success", false);
                response.put("message", "Email is already taken!");
                return response;
            }
        }

        if (!Pattern.matches("^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$", email)) {
            response.put("success", false);
            response.put("message", "Email is not in a standard format!");
            return response;
        }

        Map<String, String> address = (Map<String, String>) com.get("address");
        if (address.get("country") == null || address.get("city") == null) {
            response.put("success", false);
            response.put("message", "Address should contain country and city details!");
            return response;
        }

        User user = new User(role, username, password, email, address);
        users.put(username, user);
        owners.put(username, new OwnerBook(user));
        carts.put(username, new Cart(user));
        orders.put(username, new Order(user));
        comments.put(username, new ArrayList<>());
        borrows.put(username, new ArrayList<>());

        logged_in_user = user;
        return response;
    }
    public Map<String, Object> add_user(Map<String, Object> com, boolean authomatic) {
        response.clear();
        response.put("success", true);
        response.put("message", "User added successfully.");

        String role = (String) com.get("role");
        if (!"admin".equals(role) && !"customer".equals(role)) {
            response.put("success", false);
            response.put("message", "We only support customer and admin users!");
            return response;
        }

        String username = (String) com.get("username");
        if (users.containsKey(username)) {
            response.put("success", false);
            response.put("message", "Username is already taken!");
            return response;
        }

        if (!Pattern.matches("^[a-zA-Z0-9_-]+$", username)) {
            response.put("success", false);
            response.put("message", "Username should only contain numbers, _, - and English letters!");
            return response;
        }

        String password = (String) com.get("password");
        if (password.length() < 4) {
            response.put("success", false);
            response.put("message", "Password is too short!");
            return response;
        }

        String email = (String) com.get("email");
        for (User u : users.values()) {
            if (u.getEmail().equals(email)) {
                response.put("success", false);
                response.put("message", "Email is already taken!");
                return response;
            }
        }

        if (!Pattern.matches("^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$", email)) {
            response.put("success", false);
            response.put("message", "Email is not in a standard format!");
            return response;
        }

        Map<String, String> address = (Map<String, String>) com.get("address");
        if (address.get("country") == null || address.get("city") == null) {
            response.put("success", false);
            response.put("message", "Address should contain country and city details!");
            return response;
        }

        User user = new User(role, username, password, email, address);
        users.put(username, user);
        owners.put(username, new OwnerBook(user));
        carts.put(username, new Cart(user));
        orders.put(username, new Order(user));
        comments.put(username, new ArrayList<>());
        borrows.put(username, new ArrayList<>());
        return response;
    }

    //AuthorController
    public Map<String, Object> add_author(Map<String, Object> com) {
        response.clear();
        response.put("success", true);
        response.put("message", "Author added successfully.");

        if (logged_in_user==null){
            response.put("success", false);
            response.put("message", "You have to login first!");
            return response;
        }

        String username = (String) com.get("username");
        if (!users.containsKey(username) || !users.get(username).getRole().equals("admin")) {
            response.put("success", false);
            response.put("message", "User should be admin!");
            return response;
        }

        String name = (String) com.get("name");
        if (authors.containsKey(name)) {
            response.put("success", false);
            response.put("message", "Author name is already taken!");
            return response;
        }

        String penName = (String) com.get("penName");
        String nationality = (String) com.get("nationality");

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        LocalDate born = LocalDate.parse((String) com.get("born"), formatter);
        LocalDate died = null;
        if (com.get("died") != null) {
            died = LocalDate.parse((String) com.get("died"), formatter);
        }
        String image = "http://localhost:5173/src/assets/images/book-image.png";
        if (com.containsKey("image")){
            image = (String) com.get("image");
        }

        Author author = new Author(name, penName, nationality, born, died, image);
        authors.put(name, author);
        return response;
    }
    public Map<String, Object> add_author(Map<String, Object> com, boolean authomatic) {
        response.clear();
        response.put("success", true);
        response.put("message", "Author added successfully.");

        String username = (String) com.get("username");
        if (!users.containsKey(username) || !users.get(username).getRole().equals("admin")) {
            response.put("success", false);
            response.put("message", "User should be admin!");
            return response;
        }
        User user = users.get(username);


        String name = (String) com.get("name");
        if (authors.containsKey(name)) {
            response.put("success", false);
            response.put("message", "Author name is already taken!");
            return response;
        }

        String penName = (String) com.get("penName");
        String nationality = (String) com.get("nationality");

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        LocalDate born = LocalDate.parse((String) com.get("born"), formatter);
        LocalDate died = null;
        if (com.get("died") != null) {
            died = LocalDate.parse((String) com.get("died"), formatter);
        }
        String image = "http://localhost:5173/src/assets/images/book-image.png";
        if (com.containsKey("image")){
            image = (String) com.get("image");
        }

        Author author = new Author(name, penName, nationality, born, died, image);
        authors.put(name, author);
        return response;
    }

    public Map<String, Object> show_authors(Map<String, Object> com) {
        response.clear();
        response.put("success", true);
        response.put("message", "Authors retrieved successfully.");

        List<Map<String, Object>> authorList = new ArrayList<>();
        for (Author author : authors.values()) {
            authorList.add(author.show_author_details());
        }

        // Pagination
        int page = com.containsKey("page") ? Integer.parseInt((String) com.get("page")) : 1;
        int limit = com.containsKey("limit") ? Integer.parseInt((String) com.get("limit")) : 10;

        int totalItems = authorList.size();
        int totalPages = (int) Math.ceil((double) totalItems / limit);
        int start = (page - 1) * limit;
        int end = Math.min(start + limit, totalItems);

        List<Map<String, Object>> paginatedAuthors = authorList.subList(start, end);

        Map<String, Object> data = new HashMap<>();
        data.put("authors", paginatedAuthors);
        data.put("totalItems", totalItems);
        data.put("totalPages", totalPages);
        data.put("currentPage", page);
        data.put("itemsPerPage", limit);

        response.put("data", data);
        return response;
    }


    //BookController

    public Map<String, Object> add_book(Map<String, Object> com) {
        response.clear();
        response.put("success", true);
        response.put("message", "Book added successfully.");

        if (logged_in_user==null){
            response.put("success", false);
            response.put("message", "You have to login first!");
            return response;
        }

        String username = (String) com.get("username");
        if (!users.containsKey(username) || !users.get(username).getRole().equals("admin")) {
            response.put("success", false);
            response.put("message", "User should be admin!");
            return response;
        }
        User user = users.get(username);

        String title = (String) com.get("title");
        if (books.containsKey(title)) {
            response.put("success", false);
            response.put("message", "Book title is already taken!");
            return response;
        }
        String authorName = (String) com.get("author");
        if (!authors.containsKey(authorName)) {
            response.put("success", false);
            response.put("message", "There is no author with the name given!");
            return response;
        }
        List<String> genres = (List<String>) com.get("genres");
        if (genres == null || genres.isEmpty()) {
            response.put("success", false);
            response.put("message", "At least one genre should be written!");
            return response;
        }
        String publisher = (String) com.get("publisher");
        int year = (int) com.get("year");
        int price = (int) com.get("price"); //cents
        String synopsis = (String) com.get("synopsis");
        String content = (String) com.get("content");
        String image = "http://localhost:5173/src/assets/images/book-image.png";
        if (com.containsKey("image")){
            image = (String) com.get("image");
        }

        Author author = authors.get(authorName);
        Book book = new Book(title, author, publisher, year, genres, price, synopsis, content, image);
        books.put(title, book);
        return response;
    }
    public Map<String, Object> add_book(Map<String, Object> com, boolean authomatic) {
        response.clear();
        response.put("success", true);
        response.put("message", "Book added successfully.");

        String username = (String) com.get("username");
        if (!users.containsKey(username) || !users.get(username).getRole().equals("admin")) {
            response.put("success", false);
            response.put("message", "User should be admin!");
            return response;
        }
        User user = users.get(username);

        String title = (String) com.get("title");
        if (books.containsKey(title)) {
            response.put("success", false);
            response.put("message", "Book title is already taken!");
            return response;
        }
        String authorName = (String) com.get("author");
        if (!authors.containsKey(authorName)) {
            response.put("success", false);
            response.put("message", "There is no author with the name given!");
            return response;
        }
        List<String> genres = (List<String>) com.get("genres");
        if (genres == null || genres.isEmpty()) {
            response.put("success", false);
            response.put("message", "At least one genre should be written!");
            return response;
        }
        String publisher = (String) com.get("publisher");
        int year = (int) com.get("year");
        int price = (int) com.get("price"); //cents
        String synopsis = (String) com.get("synopsis");
        String content = (String) com.get("content");
        Author author = authors.get(authorName);

        String image = "http://localhost:5173/src/assets/images/book-image.png";
        if (com.containsKey("image")){
            image = (String) com.get("image");
        }

        Book book = new Book(title, author, publisher, year, genres, price, synopsis, content, image);
        books.put(title, book);
        return response;
    }

    //CartController
    public Map<String, Object> add_cart(Map<String, Object> com) {
        response.clear();
        response.put("success", true);
        response.put("message", "Added book to cart.");

        if (logged_in_user==null){
            response.put("success", false);
            response.put("message", "You have to login first!");
            return response;
        }

        String username = (String) com.get("username");
        if (users.get(username).getRole().equals("admin")) {
            response.put("success", false);
            response.put("message", "User should be customer!");
            return response;
        }
        User user = users.get(username);

        String title = (String) com.get("title");
        if (!books.containsKey(title)) {
            response.put("success", false);
            response.put("message", "Book doesn't exist!");
            return response;
        }
        Book book = books.get(title);

        Cart cart = carts.get(username);
        if (cart.getBooks().size()==10){
            response.put("success", false);
            response.put("message", "Carts should contain at most 10 books!");
            return response;
        }

        OwnerBook owner = owners.get(username);

        if (owner.isExist(book)){
            response.put("success", false);
            response.put("message", "You can't add a book, you have already!");
            return response;
        }
        if (cart.getAddress(book)!=-1){
            response.put("success", false);
            response.put("message", "You have already this book in your cart!");
            return response;
        }

        carts.get(username).add_cart(book);
        return response;
    }

    //CartController
    public Map<String, Object> remove_cart(Map<String, Object> com) {
        response.clear();
        response.put("success", true);
        response.put("message", "Removed book from cart.");

        if (logged_in_user==null){
            response.put("success", false);
            response.put("message", "You have to login first!");
            return response;
        }

        String username = (String) com.get("username");

        User user = users.get(username);
        if (user.getRole().equals("admin")) {
            response.put("success", false);
            response.put("message", "User should be customer!");
            return response;
        }

        if (!carts.containsKey(username)){
            response.put("success", false);
            response.put("message", "This user doesn't have any active cart!");
            return response;
        }

        String title = (String) com.get("title");
        if (!books.containsKey(title)) {
            response.put("success", false);
            response.put("message", "Book doesn't exist!");
            return response;
        }
        Cart cart = carts.get(username);

        if (cart.getBooks().isEmpty()){
            response.put("success", false);
            response.put("message", "This cart is empty!");
            return response;
        }

        Book book = books.get(title);
        if (cart.getAddress(book)==-1){
            response.put("success", false);
            response.put("message", "The selected cart doesn't have this specific book!");
            return response;
        }

        carts.get(username).remove_cart(book);
        return response;
    }

    //UserController
    public Map<String, Object> add_credit(Map<String, Object> com) {
        response.clear();
        response.put("success", true);
        response.put("message", "Credit added successfully.");

        if (logged_in_user==null){
            response.put("success", false);
            response.put("message", "You have to login first!");
            return response;
        }

        String username = (String) com.get("username");
        User user = users.get(username);
        if (user.getRole().equals("admin")) {
            response.put("success", false);
            response.put("message", "User should be customer!");
            return response;
        }

        int credit = (int) com.get("credit");
        if (credit<=0){
            response.put("success", false);
            response.put("message", "Credit should be greater that 0!");
            return response;
        }
        if (credit<1000){
            response.put("success", false);
            response.put("message", "Credit should be at least 1000 cents!");
            return response;
        }

        users.get(username).add_credit(credit);
        return response;
    }

    //OrderController
    public Map<String, Object> purchase_cart(Map<String, Object> com) {
        response.clear();
        response.put("success", true);
        response.put("message", "Purchase completed successfully.");

        if (logged_in_user==null){
            response.put("success", false);
            response.put("message", "You have to login first!");
            return response;
        }

        String username = (String) com.get("username");
        User user = users.get(username);

        if (user.getRole().equals("admin")) {
            response.put("success", false);
            response.put("message", "User should be customer!");
            return response;
        }

        if (!carts.containsKey(username)) {
            response.put("success", false);
            response.put("message", "This user doesn't have any active cart!");
            return response;
        }

        Cart cart = carts.get(username);

        if (cart.getBooks().isEmpty()) {
            response.put("success", false);
            response.put("message", "Cart is empty!");
            return response;
        }

        if (user.getBalance() < cart.total_price()) {
            response.put("success", false);
            response.put("message", "Not enough money in your pocket!");
            return response;
        }

        user.add_credit(-1 * cart.total_price());

        if (!orders.containsKey(username)) {
            orders.put(username, new Order(user));
        }

        Order order = orders.get(username);
        order.add_order(cart);

        Map<String, Object> data = new HashMap<>();
        data.put("bookCount", cart.getBooks().size());
        data.put("totalCost", cart.total_price());
        data.put("date", LocalDateTime.now());

        OwnerBook owner = owners.get(username);
        owner.addCart(cart);
        carts.get(username).reset_cart();

        response.put("data", data);
        return response;
    }

    //CartController
    public Map<String, Object> borrow_book(Map<String, Object> com){
        response.clear();
        response.put("success", true);
        response.put("message", "Added borrowed book to cart.");

        if (logged_in_user==null){
            response.put("success", false);
            response.put("message", "You have to login first!");
            return response;
        }

        String username = (String) com.get("username");

        User user = users.get(username);
        if (user.getRole().equals("admin")) {
            response.put("success", false);
            response.put("message", "User should be customer!");
            return response;
        }


        String title = (String) com.get("title");
        if (!books.containsKey(title)) {
            response.put("success", false);
            response.put("message", "Book doesn't exist!");
            return response;
        }

        Book book = books.get(title);

        int days = (int) com.get("days");
        if (days>9 || days<1){
            response.put("success", false);
            response.put("message", "Day value should be some integer between 1, 9!");
            return response;
        }

        if (!borrows.containsKey(username)){
            borrows.put(username, new ArrayList<>());
        }

        Borrow borrow = new Borrow(user, book, days);
        Cart cart = carts.get(username);
        if (cart.getBooks().size()==10){
            response.put("success", false);
            response.put("message", "Carts should contain at most 10 books!");
            return response;
        }
        OwnerBook owner= owners.get(username);
        if (owner.isExist(book)){
            response.put("success", false);
            response.put("message", "You can't add a book, you have already!");
            return response;
        }
        if (cart.getAddress(book)!=-1){
            response.put("success", false);
            response.put("message", "You have already this book in your cart!");
            return response;
        }


        borrows.get(username).add(borrow);
        cart.add_cart(borrow);
        return response;
    }

    //BookController
    public Map<String, Object> add_review(Map<String, Object> com){
        response.clear();
        response.put("success", true);
        response.put("message", "Review added successfully.");

        if (logged_in_user==null){
            response.put("success", false);
            response.put("message", "You have to login first!");
            return response;
        }


        String username = (String) com.get("username");
        User user = users.get(username);
        if (user.getRole().equals("admin")) {
            response.put("success", false);
            response.put("message", "User should be customer!");
            return response;
        }

        String title = (String) com.get("title");
        if (!books.containsKey(title)) {
            response.put("success", false);
            response.put("message", "Book doesn't exist!");
            return response;
        }
        Book book = books.get(title);



        int rate= (int) com.get("rate");
        if (rate>5 || rate<1){
            response.put("success", false);
            response.put("message", "Rating should be some natural number between 1, 5!");
            return response;
        }

        String comment = (String) com.get("comment");

        OwnerBook owner = owners.get(username);

        if (!owner.isExist(book)){
            response.put("success", false);
            response.put("message", "You can't comment on a book, you don't have!");
            return response;
        }


        Review review = new Review(user, book, rate, comment);
        if (!comments.containsKey(username)){
            comments.put(username, new ArrayList<>());
        }

        int address=-1;
        for (int i=0; i< comments.get(username).size(); i++){
            if (comments.get(username).get(i).getBook()==book){
                address = i;
            }
        }

        if (address!=-1){
            comments.get(username).remove(address);
        }
        comments.get(username).add(review);
        book.upReview();
        return response;
    }
    public Map<String, Object> add_review(Map<String, Object> com, boolean authomatic){
        response.clear();
        response.put("success", true);
        response.put("message", "Review added successfully.");


        String username = (String) com.get("username");
        if (!users.containsKey(username)) {
            response.put("success", false);
            response.put("message", "User doesn't exist!");
            return response;
        }
        User user = users.get(username);
        if (user.getRole().equals("admin")) {
            response.put("success", false);
            response.put("message", "User should be customer!");
            return response;
        }
        String title = (String) com.get("title");
        if (!books.containsKey(title)) {
            response.put("success", false);
            response.put("message", "Book doesn't exist!");
            return response;
        }
        Book book = books.get(title);



        int rate= (int) com.get("rate");
        if (rate>5 || rate<1){
            response.put("success", false);
            response.put("message", "Rating should be some natural number between 1, 5!");
            return response;
        }

        String comment = (String) com.get("comment");

        OwnerBook owner = owners.get(username);

        if (!owner.isExist(book) && !authomatic){
            response.put("success", false);
            response.put("message", "You can't comment on a book, you don't have!");
            return response;
        }


        Review review = new Review(user, book, rate, comment);
        if (!comments.containsKey(username)){
            comments.put(username, new ArrayList<>());
        }

        int address=-1;
        for (int i=0; i< comments.get(username).size(); i++){
            if (comments.get(username).get(i).getBook()==book){
                address = i;
            }
        }

        if (address!=-1){
            comments.get(username).remove(address);
        }
        comments.get(username).add(review);
        return response;
    }

    //UserController
    public Map<String, Object> show_user_details(Map<String, Object> com){
        response.clear();
        response.put("success", true);
        response.put("message", "User details retrieved successfully.");

        String username = (String) com.get("username");
        if (!users.containsKey(username)) {
            response.put("success", false);
            response.put("message", "User doesn't exist!");
            return response;
        }
        User user = users.get(username);
        Map<String, Object> data = user.show_user_details();
        if (user.getRole().equals("admin")){
            data.remove("balance");
        }

        response.put("data", data);
        return response;

    }

    //AuthorController
    public Map<String, Object> show_author_details(Map<String, Object> com){
        response.clear();
        response.put("success", true);
        response.put("message", "Author details retrieved successfully");

        String name = (String) com.get("name");
        if (!authors.containsKey(name)) {
            response.put("success", false);
            response.put("message", "Author doesn't exist!");
            return response;
        }
        Author author = authors.get(name);
        Map<String, Object> data = author.show_author_details();

        response.put("data", data);
        return response;

    }

    //BookController
    public Map<String, Object> show_book_details(Map<String, Object> com){
        response.clear();
        response.put("success", true);
        response.put("message", "Book details retrieved successfully.");

        String title = (String) com.get("title");
        if (!books.containsKey(title)) {
            response.put("success", false);
            response.put("message", "Book doesn't exist!");
            return response;
        }
        Book book = books.get(title);

        double averageRating = (double) show_book_averageRate(book).get("getAverageRating");

        Map<String, Object> data= book.show_book_details(averageRating);
        response.put("data", data);
        return response;

    }

    //BookController
    public Map<String, Object> show_book_content(Map<String, Object> com){
        response.clear();
        response.put("success", true);
        response.put("message", "Book content retrieved successfully.");

        if (logged_in_user==null){
            response.put("success", false);
            response.put("message", "You have to login first!");
            return response;
        }

        String username = (String) com.get("username");
        User user = users.get(username);

        String title = (String) com.get("title");
        if (!books.containsKey(title)) {
            response.put("success", false);
            response.put("message", "Book doesn't exist!");
            return response;
        }
        Book book = books.get(title);

        OwnerBook owner = owners.get(username);
        if (!owner.isExist(book)){
            response.put("success", false);
            response.put("message", "You don't have access to this specific book!");
            return response;
        }

        Map<String, Object> data = book.show_book_content();
        response.put("data", data);
        return response;

    }

    //BookController
    public Map<String, Object> show_book_reviews(Map<String, Object> com) {
        response.clear();
        response.put("success", true);
        response.put("message", "Book reviews retrieved successfully.");

        String title = (String) com.get("title");
        if (!books.containsKey(title)) {
            response.put("success", false);
            response.put("message", "Book doesn't exist!");
            return response;
        }

        Book book = books.get(title);
        Map<String, Object> data = new HashMap<>();
        data.put("title", title);

        ArrayList<Map<String, Object>> data_review = new ArrayList<>();
        for (Map.Entry<String, List<Review>> entry : comments.entrySet()) {
            List<Review> reviews = entry.getValue();
            for (Review review : reviews) {
                if (review.getBook() == book) {
                    data_review.add(review.show_book_review());
                }
            }
        }


        double averageRating = (double) show_book_averageRate(book).get("getAverageRating");
        data.put("averageRating", averageRating);


        int page = com.containsKey("page") ? Integer.parseInt((String) com.get("page")) : 1;
        int limit = com.containsKey("limit") ? Integer.parseInt((String) com.get("limit")) : 10;

        int totalItems = data_review.size();
        int totalPages = (int) Math.ceil((double) totalItems / limit);
        int start = (page - 1) * limit;
        int end = Math.min(start + limit, totalItems);

        List<Map<String, Object>> paginatedReviews = data_review.subList(start, end);

        data.put("reviews", paginatedReviews);
        data.put("totalItems", totalItems);
        data.put("totalPages", totalPages);
        data.put("currentPage", page);
        data.put("itemsPerPage", limit);

        response.put("data", data);
        return response;
    }

    //CartController
    public Map<String, Object> show_cart(Map<String, Object> com) {
        response.clear();
        response.put("success", true);
        response.put("message", "Buy cart retrieved successfully.");

        if (logged_in_user==null){
            response.put("success", false);
            response.put("message", "You have to login first!");
            return response;
        }

        String username = (String) com.get("username");
        User user = users.get(username);
        if (user.getRole().equals("admin")) {
            response.put("success", false);
            response.put("message", "User should be customer!");
            return response;
        }

        Cart cart = carts.get(username);
        Map<String, Object> data = new HashMap<>();
        data.put("username", username);
        data.put("totalCost", cart.total_price());

        List<Map<String, Object>> items = cart.show_cart();
        data.put("items", items);
        response.put("data", data);
        return response;
    }

    //OrderController
    public Map<String, Object> show_purchase_history(Map<String, Object> com) {
        response.clear();
        response.put("success", true);
        response.put("message", "Purchase history retrieved successfully.");

        if (logged_in_user==null){
            response.put("success", false);
            response.put("message", "You have to login first!");
            return response;
        }

        String username = (String) com.get("username");
        User user = users.get(username);
        if (user.getRole().equals("admin")) {
            response.put("success", false);
            response.put("message", "User should be customer!");
            return response;
        }

        if (!orders.containsKey(username) || orders.get(username) == null || orders.get(username).show_purchase_history().isEmpty()) {
            response.put("success", false);
            response.put("message", "No purchase history found!(empty)");
            return response;
        }



        Map<String, Object> data= new HashMap<>();
        data.put("username", username);
        data.put("purchaseHistory", orders.get(username).show_purchase_history());

        response.put("data", data);
        return response;
    }

    //UserController
    public Map<String, Object> show_purchased_books(Map<String, Object> com) {
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Purchased books retrieved successfully.");

        if (logged_in_user==null){
            response.put("success", false);
            response.put("message", "You have to login first!");
            return response;
        }

        String username = (String) com.get("username");
    
        User user = users.get(username);
    

        if (user.getRole().equals("admin")) {
            response.put("success", false);
            response.put("message", "Admins cannot purchase books!");
            return response;
        }

        if (!orders.containsKey(username) || orders.get(username) == null || orders.get(username).show_purchase_history().isEmpty()) {
            response.put("success", false);
            response.put("message", "No purchase history found!(empty)");
            return response;
        }
    
        Order order = orders.get(username);
        List<Map<String, Object>> purchasedBooks = new ArrayList<>();
    

        for (Map<String, Object> purchase : order.show_purchase_history()) {
            List<Book> books = (List<Book>) purchase.get("items");
    
            for (Book book : books) {
                boolean isBorrowed = false;

                if (borrows.containsKey(username)) {
                    for (Borrow borrow : borrows.get(username)) {
                        if (borrow.getBook().equals(book) && LocalDateTime.now().isBefore(borrow.getEnd())) {
                            isBorrowed = true;
                            break;
                        }
                    }
                }
    

                Map<String, Object> bookDetails = new HashMap<>();
                bookDetails.put("title", book.getTitle());
                bookDetails.put("author", book.getAuthor().getName());
                bookDetails.put("publisher", book.getPublisher());
                bookDetails.put("category", book.getGenres());
                bookDetails.put("year", book.getYear());
                bookDetails.put("price", book.getPrice());
                bookDetails.put("isBorrowed", isBorrowed);
                bookDetails.put("image", book.getImageCover());
                purchasedBooks.add(bookDetails);
            }
        }
    

        Map<String, Object> data = new HashMap<>();
        data.put("username", username);
        data.put("books", purchasedBooks);
        response.put("data", data);
    
        return response;
    }

    public Map<String, Object> search_books_by_title(Map<String, Object> com) {
        Map<String, Object> response = new HashMap<>();
        String title = (String) com.get("title");
    
        List<Map<String, Object>> matchedBooks = new ArrayList<>();
        for (Book book : books.values()) {
            if (book.getTitle().toLowerCase().contains(title.toLowerCase())) {
                matchedBooks.add(formatBook(book));
            }
        }
    
        response.put("success", true);
        response.put("message", "Books containing '" + title + "' in their title:");
        response.put("data", Map.of("search", title, "books", matchedBooks));
    
        return response;
    }
    public Map<String, Object> search_books_by_author(Map<String, Object> com) {
        Map<String, Object> response = new HashMap<>();
        String authorName = (String) com.get("name");
    
        List<Map<String, Object>> matchedBooks = new ArrayList<>();
        for (Book book : books.values()) {
            if (book.getAuthor().getName().toLowerCase().contains(authorName.toLowerCase())) {
                matchedBooks.add(formatBook(book));
            }
        }
    
        response.put("success", true);
        response.put("message", "Books by '" + authorName + "':");
        response.put("data", Map.of("search", authorName, "books", matchedBooks));
    
        return response;
    }
    public Map<String, Object> search_books_by_genre(Map<String, Object> com) {
        Map<String, Object> response = new HashMap<>();
        String genre = (String) com.get("genre");
    
        List<Map<String, Object>> matchedBooks = new ArrayList<>();
        for (Book book : books.values()) {
            if (book.getGenres().contains(genre)) {
                matchedBooks.add(formatBook(book));
            }
        }
    
        response.put("success", true);
        response.put("message", "Books in the '" + genre + "' genre:");
        response.put("data", Map.of("search", genre, "books", matchedBooks));
    
        return response;
    }
    public Map<String, Object> search_books_by_year(Map<String, Object> com) {
        Map<String, Object> response = new HashMap<>();
        int from = Integer.parseInt((String) com.get("from"));
        int to = Integer.parseInt((String) com.get("to"));

        if (from > to) {
            response.put("success", false);
            response.put("message", "Invalid year range: 'from' must be less than or equal to 'to'.");
            return response;
        }
    
        List<Map<String, Object>> matchedBooks = new ArrayList<>();
        for (Book book : books.values()) {
            int bookYear = book.getYear();
            if (bookYear >= from && bookYear <= to) {
                matchedBooks.add(formatBook(book));
            }
        }
    
        response.put("success", true);
        response.put("message", "Books published from " + from + " to " + to + ":");
        response.put("data", Map.of("search", from + "-" + to, "books", matchedBooks));
    
        return response;
    }
    public Map<String, Object> search_books(Map<String, Object> com) {
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Books retrieved successfully.");

        List<Book> matchedBooks = new ArrayList<>(books.values());

        if (com.containsKey("title")) {
            String title = (String) com.get("title");
            matchedBooks.removeIf(book -> !book.getTitle().toLowerCase().contains(title.toLowerCase()));
        }

        if (com.containsKey("name")) {
            String authorName = (String) com.get("name");
            matchedBooks.removeIf(book -> !book.getAuthor().getName().toLowerCase().contains(authorName.toLowerCase()));
        }

        if (com.containsKey("genre")) {
            if (!com.get("genre").toString().isEmpty()) {
                String genre = (String) com.get("genre");
                matchedBooks.removeIf(book -> !book.getGenres().contains(genre.toLowerCase()));
            }
        }


        if (com.containsKey("from") || com.containsKey("to")) {
            String fromStr = (String) com.get("from");
            String toStr = (String) com.get("to");
            int from = fromStr.isEmpty() ? 0 : Integer.parseInt(fromStr);
            int to = toStr.isEmpty() ? Integer.MAX_VALUE : Integer.parseInt(toStr);
            matchedBooks.removeIf(book -> book.getYear() < from || book.getYear() > to);
        }

        List<Map<String, Object>> formattedBooks = new ArrayList<>();
        for (Book book : matchedBooks) {
            formattedBooks.add(formatBook(book));
        }

        if (com.containsKey("sort_by")) {
            String sortBy = (String) com.get("sort_by");
            String sortOrder = com.containsKey("sort_order") ? (String) com.get("sort_order") : "asc";

            if (sortBy.equals("rating")) {
                formattedBooks.sort((b1, b2) -> {
                    double rating1 = (double) show_book_averageRate(books.get(b1.get("title"))).get("getAverageRating");
                    double rating2 = (double) show_book_averageRate(books.get(b2.get("title"))).get("getAverageRating");
                    return sortOrder.equals("asc") ? Double.compare(rating1, rating2) : Double.compare(rating2, rating1);
                });
            } else if (sortBy.equals("reviews")) {
                formattedBooks.sort((b1, b2) -> {
                    int reviews1 = (int) show_book_averageRate(books.get(b1.get("title"))).get("getNumberOfReviews");
                    int reviews2 = (int) show_book_averageRate(books.get(b2.get("title"))).get("getNumberOfReviews");
                    return sortOrder.equals("asc") ? Integer.compare(reviews1, reviews2) : Integer.compare(reviews2, reviews1);
                });}
            else if (sortBy.equals("time")) {
                formattedBooks.sort((b1, b2) -> {
                    LocalDateTime time1 = books.get(b1.get("title")).getTimestamp();
                    LocalDateTime time2 = books.get(b2.get("title")).getTimestamp();
                    return sortOrder.equals("asc") ? time1.compareTo(time2) : time2.compareTo(time1);
                });
            }

            else if (sortBy.equals("price")) {
                    formattedBooks.sort((b1, b2) -> {
                        int price1 = books.get(b1.get("title")).getPrice();
                        int price2 = books.get(b2.get("title")).getPrice();
                        return sortOrder.equals("asc") ? Integer.compare(price1, price2) : Integer.compare(price2, price1);
                    });
                }
        }

        int page = 1;
        int limit = 10;

        if (com.containsKey("page")){
            String pageStr = (String) com.get("page");
            page = Integer.parseInt(pageStr);
        }

        if (com.containsKey("limit")){
            String limitStr = (String) com.get("limit");
            limit = Integer.parseInt(limitStr);
        }



        int totalItems = formattedBooks.size();
        int totalPages = (int) Math.ceil((double) totalItems / limit);
        int start = (page - 1) * limit;
        int end = Math.min(start + limit, totalItems);

        List<Map<String, Object>> paginatedBooks = formattedBooks.subList(start, end);

        Map<String, Object> data = new HashMap<>();
        data.put("books", paginatedBooks);
        data.put("totalItems", totalItems);
        data.put("totalPages", totalPages);
        data.put("currentPage", page);
        data.put("itemsPerPage", limit);

        response.put("data", data);
        return response;
    }




    //UserController
    public Map<String, Object> login(Map<String, Object> com){
        response.clear();
        response.put("success", true);
        response.put("message", "You've logged in successfully.");
        if (logged_in_user != null){
            response.put("success", false);
            response.put("message", "You have to logout first!");
            return response;
        }
        String username = (String) com.get("username");
        String password = (String) com.get("password");
        if (!users.containsKey(username) || !Objects.equals(users.get(username).getPassword(), password)) {
            response.put("success", false);
            response.put("message", "Invalid username/password!");
            return response;
        }

        logged_in_user = users.get(username);
        return response;
    }
    public Map<String, Object> logout(){
        response.clear();
        response.put("success", true);
        response.put("message", "You've logged out successfully.");

        if (logged_in_user==null){
            response.put("success", false);
            response.put("message", "You've already logged out!");
            return response;
        }

        logged_in_user = null;
        return response;
    }




    private Map<String, Object> formatBook(Book book) {
        Map<String, Object> bookDetails = new HashMap<>();
        bookDetails.put("title", book.getTitle());
        bookDetails.put("author", book.getAuthor().getName());
        bookDetails.put("publisher", book.getPublisher());
        bookDetails.put("genres", book.getGenres());
        bookDetails.put("year", book.getYear());
        bookDetails.put("price", book.getPrice());
        bookDetails.put("synopsis", book.getSynopsis());
        bookDetails.put("image", book.getImageCover());
        bookDetails.put("average", show_book_averageRate(book).get("getAverageRating"));
        bookDetails.put("buys", book.getBuys());
        bookDetails.put("reviews", book.getReviews());
        return bookDetails;
    }
    
}