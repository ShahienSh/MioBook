package services;

import jakarta.transaction.Transactional;
import models.*;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;



import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import repositories.*;


@Service
public class MioBook {
    private  UserRepository userRepository;
    private  AuthorRepository authorRepository;
    private  BookRepository bookRepository;
    private  GenreRepository genreRepository;
    private  WalletRepository walletRepository;
    // نگه‌داری داده‌ها تو HashMap برای بقیه موجودیت‌ها (مثل کد اصلی)
    private Map<String, List<Borrow> > borrows = new HashMap<>();
    private Map<String, List<Review> > comments = new HashMap<>();
    private  Map<String, Cart> carts = new HashMap<>();
    private  Map<String, Order> orders = new HashMap<>();
    private User logged_in_user = null;
    private Map<String, OwnerBook> owners = new HashMap<>();
    private long borrow_id = 0;
    private long order_id = 0;
    private long review_id = 0;

    @Autowired
    public MioBook(UserRepository userRepository, AuthorRepository authorRepository,
                   BookRepository bookRepository, GenreRepository genreRepository,
                   WalletRepository walletRepository) {
        this.userRepository = userRepository;
        this.authorRepository = authorRepository;
        this.bookRepository = bookRepository;
        this.genreRepository = genreRepository;
        this.walletRepository = walletRepository;
    }



    public String  getLogged_in_user() {
        if (logged_in_user!=null) return logged_in_user.getUsername();
        return "null";
    }

    public Map<String, Object> show_logged_in_user(){
        Map<String, Object> response = new HashMap<>();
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
    @Transactional
    public Map<String, Object> add_user(Map<String, Object> com) {
        Map<String, Object> response = new HashMap<>();
        response.clear();
        response.put("success", true);
        response.put("message", "User added successfully.");

        if (logged_in_user != null) {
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
        if (userRepository.findByUsername(username) != null) {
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
        if (userRepository.findByEmail(email) != null) {
            response.put("success", false);
            response.put("message", "Email is already taken!");
            return response;
        }

        if (!Pattern.matches("^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$", email)) {
            response.put("success", false);
            response.put("message", "Email is not in a standard format!");
            return response;
        }

        Map<String, String> addressData = (Map<String, String>) com.get("address");
        if (addressData.get("country") == null || addressData.get("city") == null) {
            response.put("success", false);
            response.put("message", "Address should contain country and city details!");
            return response;
        }

        Address address = new Address(addressData.get("country"), addressData.get("city"));
        User user;
        if ("admin".equals(role)) {
            user = new Admin(username, password, email, address);
        } else {
            user = new Customer(username, password, email, address);
            // Ensure Wallet is persisted for Customer
            Customer customer = (Customer) user;
            Wallet wallet = customer.getWallet();
            if (wallet == null) {
                wallet = new Wallet(customer, 0);
                customer.setWallet(wallet);
                wallet.setCustomer(customer);
            }
            walletRepository.save(wallet); // Explicitly save Wallet
        }
        userRepository.save(user);
        logged_in_user = user;
        return response;
    }
    public Map<String, Object> login(Map<String, Object> com) {
        Map<String, Object> response = new HashMap<>();
        response.clear();
        response.put("success", true);
        response.put("message", "Login successful.");

        if (logged_in_user != null) {
            response.put("success", false);
            response.put("message", "Another user is already logged in!");
            return response;
        }

        String username = (String) com.get("username");
        String password = (String) com.get("password");

        User user = userRepository.findByUsername(username);
        if (user == null) {
            response.put("success", false);
            response.put("message", "No user found with this username!");
            return response;
        }

        if (!user.getPassword().equals(password)) {
            response.put("success", false);
            response.put("message", "Password is incorrect!");
            return response;
        }

        logged_in_user = user;
        response.put("data", user.show_user_details());
        return response;
    }
    public Map<String, Object> logout() {
        Map<String, Object> response = new HashMap<>();
        response.clear();
        response.put("success", true);
        response.put("message", "Logout successful.");

        if (logged_in_user == null) {
            response.put("success", false);
            response.put("message", "No user is logged in!");
            return response;
        }

        logged_in_user = null;
        return response;
    }
    public Map<String, Object> show_user_details(Map<String, Object> com) {
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "User details retrieved successfully.");

        String username = (String) com.get("username");
        User user = userRepository.findByUsername(username);
        if (user == null) {
            response.put("success", false);
            response.put("message", "User doesn't exist!");
            return response;
        }

        response.put("data", user.show_user_details());
        return response;
    }
    @Transactional
    public Map<String, Object> add_credit(Map<String, Object> com) {
        Map<String, Object> response = new HashMap<>();
        response.clear();
        response.put("success", true);
        response.put("message", "Credit added successfully.");

        if (logged_in_user == null) {
            response.put("success", false);
            response.put("message", "You must login first!");
            return response;
        }

        if (!(logged_in_user instanceof Customer)) {
            response.put("success", false);
            response.put("message", "Only customers can add credit!");
            return response;
        }

        Integer credit = (Integer) com.get("credit");
        if (credit == null || credit <= 0) {
            response.put("success", false);
            response.put("message", "Credit must be a positive number!");
            return response;
        }
        Wallet wallet = ((Customer) logged_in_user).getWallet();

        //logged_in_user.addCredit(credit);
        wallet.addCredit(credit);
        userRepository.save(logged_in_user);
        response.put("data", Map.of("balance", wallet.getBalance()));
        return response;
    }

    //AuthorController
    public Map<String, Object> add_author(Map<String, Object> com) {
        Map<String, Object> response = new HashMap<>();
        response.clear();
        response.put("success", true);
        response.put("message", "Author added successfully.");

        if (logged_in_user==null){
            response.put("success", false);
            response.put("message", "You have to login first!");
            return response;
        }

        String username = (String) com.get("username");
        if (!(logged_in_user instanceof Admin)) {
            response.put("success", false);
            response.put("message", "User should be admin!");
            return response;
        }

        String name = (String) com.get("name");
        if (authorRepository.findByName(name) != null) {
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

        Author author = new Author(name, penName, nationality, born, died, image, logged_in_user);
        authorRepository.save(author);
        return response;
    }
    public Map<String, Object> show_authors(Map<String, Object> com) {
        Map<String, Object> response = new HashMap<>();
        response.clear();
        response.put("success", true);
        response.put("message", "Authors retrieved successfully.");

        List<Map<String, Object>> authorList = new ArrayList<>();
        for (Author author : authorRepository.findAll()) {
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
    @Transactional
    public Map<String, Object> add_book(Map<String, Object> com) {
        Map<String, Object> response = new HashMap<>();
        response.clear();
        response.put("success", true);
        response.put("message", "Book added successfully.");

        if (logged_in_user==null){
            response.put("success", false);
            response.put("message", "You have to login first!");
            return response;
        }

        if (!(logged_in_user instanceof Admin)) {
            response.put("success", false);
            response.put("message", "Only admins can add books!");
            return response;
        }

        String title = (String) com.get("title");
        if (bookRepository.findByTitle(title) != null) {
            response.put("success", false);
            response.put("message", "Book title is already taken!");
            return response;
        }
        String authorName = (String) com.get("author");
        Author author = authorRepository.findByName(authorName);
        if (author==null) {
            response.put("success", false);
            response.put("message", "There is no author with the name given!");
            return response;
        }
        List<String> genreNames = (List<String>) com.get("genres");
        if (genreNames == null || genreNames.isEmpty()) {
            response.put("success", false);
            response.put("message", "At least one genre should be written!");
            return response;
        }
        List<Genre> genres = new ArrayList<>();
        for (String genreName : genreNames) {
            Genre genre = genreRepository.findByName(genreName);
            if (genre == null) {
                genre = new Genre(genreName);
                genreRepository.save(genre);
            }
            genres.add(genre);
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

        Book book = new Book(title, author, logged_in_user, publisher, year, genres, price, synopsis, content, image);
        bookRepository.save(book);
        return response;
    }
    //CartController
    public Map<String, Object> add_cart(Map<String, Object> com) {
        Map<String, Object> response = new HashMap<>();
        response.clear();
        response.put("success", true);
        response.put("message", "Added book to cart.");

        if (logged_in_user==null){
            response.put("success", false);
            response.put("message", "You have to login first!");
            return response;
        }


        if (!(logged_in_user instanceof Customer)) {
            response.put("success", false);
            response.put("message", "User should be customer!");
            return response;
        }

        String title = (String) com.get("title");
        Book book = bookRepository.findByTitle(title);
        if (book == null) {
            response.put("success", false);
            response.put("message", "Book doesn't exist!");
            return response;
        }

        Cart cart = carts.get(logged_in_user.getUsername());
        if (cart.getBooks().size()==10){
            response.put("success", false);
            response.put("message", "Carts should contain at most 10 books!");
            return response;
        }

        OwnerBook owner = owners.get(logged_in_user.getUsername());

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

        carts.get(logged_in_user.getUsername()).add_cart(book);
        return response;
    }
    public Map<String, Object> remove_cart(Map<String, Object> com) {
        Map<String, Object> response = new HashMap<>();
        response.clear();
        response.put("success", true);
        response.put("message", "Removed book from cart.");

        if (logged_in_user==null){
            response.put("success", false);
            response.put("message", "You have to login first!");
            return response;
        }

        if (!(logged_in_user instanceof Customer)) {
            response.put("success", false);
            response.put("message", "User should be customer!");
            return response;
        }

        String username = logged_in_user.getUsername();

        if (!carts.containsKey(username)){
            response.put("success", false);
            response.put("message", "This user doesn't have any active cart!");
            return response;
        }

        String title = (String) com.get("title");
        Book book = bookRepository.findByTitle(title);
        if (book == null) {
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

        if (cart.getAddress(book)==-1){
            response.put("success", false);
            response.put("message", "The selected cart doesn't have this specific book!");
            return response;
        }

        carts.get(username).remove_cart(book);
        return response;
    }
    public Map<String, Object> borrow_book(Map<String, Object> com) {
        Map<String, Object> response = new HashMap<>();
        response.clear();
        response.put("success", true);
        response.put("message", "Added borrowed book to cart.");

        if (logged_in_user == null) {
            response.put("success", false);
            response.put("message", "You have to login first!");
            return response;
        }

        String username = logged_in_user.getUsername();

        if (!(logged_in_user instanceof Customer)) {
            response.put("success", false);
            response.put("message", "User should be customer!");
            return response;
        }

        // Initialize cart if it doesn't exist
        if (!carts.containsKey(username)) {
            carts.put(username, new Cart(logged_in_user));
        }

        String title = (String) com.get("title");
        Book book = bookRepository.findByTitle(title);
        if (book == null) {
            response.put("success", false);
            response.put("message", "Book doesn't exist!");
            return response;
        }

        int days = (int) com.get("days");
        if (days > 9 || days < 1) {
            response.put("success", false);
            response.put("message", "Day value should be some integer between 1, 9!");
            return response;
        }

        if (!borrows.containsKey(username)) {
            borrows.put(username, new ArrayList<>());
        }

        Borrow borrow = new Borrow(logged_in_user, book, days);
        Cart cart = carts.get(username);

        if (cart.getBooks().size() == 10) {
            response.put("success", false);
            response.put("message", "Carts should contain at most 10 books!");
            return response;
        }

        OwnerBook owner = owners.get(username);
        if (owner != null && owner.isExist(book)) {
            response.put("success", false);
            response.put("message", "You can't add a book, you have already!");
            return response;
        }

        if (cart.getAddress(book) != -1) {
            response.put("success", false);
            response.put("message", "You have already this book in your cart!");
            return response;
        }

        borrows.get(username).add(borrow);
        cart.add_cart(borrow);
        return response;
    }
    //OrderController
    public Map<String, Object> purchase_cart(Map<String, Object> com) {
        Map<String, Object> response = new HashMap<>();
        response.clear();
        response.put("success", true);
        response.put("message", "Purchase completed successfully.");

        if (logged_in_user==null){
            response.put("success", false);
            response.put("message", "You have to login first!");
            return response;
        }



        if (!(logged_in_user instanceof  Customer)) {
            response.put("success", false);
            response.put("message", "User should be customer!");
            return response;
        }

        String username = logged_in_user.getUsername();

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

        Wallet wallet = ((Customer) logged_in_user).getWallet();

        //if (logged_in_user.getBalance() < cart.total_price()) {
        if (wallet.getBalance()<cart.total_price()){
            response.put("success", false);
            response.put("message", "Not enough money in your pocket!");
            return response;
        }

        //logged_in_user.addCredit(-1 * cart.total_price());
        wallet.addCredit(-1 * cart.total_price());

        if (!orders.containsKey(username)) {
            orders.put(username, new Order(logged_in_user));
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

    //BookController
    public Map<String, Object> add_review(Map<String, Object> com){
        Map<String, Object> response = new HashMap<>();
        response.clear();
        response.put("success", true);
        response.put("message", "Review added successfully.");

        if (logged_in_user==null){
            response.put("success", false);
            response.put("message", "You have to login first!");
            return response;
        }


        String username = (String) logged_in_user.getUsername();
        if (!(logged_in_user instanceof  Customer)) {
            response.put("success", false);
            response.put("message", "User should be customer!");
            return response;
        }

        String title = (String) com.get("title");
        Book book = bookRepository.findByTitle(title);
        if (book == null) {
            response.put("success", false);
            response.put("message", "Book doesn't exist!");
            return response;
        }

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


        Review review = new Review(logged_in_user, book, rate, comment);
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

    //AuthorController
    public Map<String, Object> show_author_details(Map<String, Object> com){
        Map<String, Object> response = new HashMap<>();
        response.clear();
        response.put("success", true);
        response.put("message", "Author details retrieved successfully");

        String name = (String) com.get("name");
        Author author = authorRepository.findByName(name);
        if (author == null) {
            response.put("success", false);
            response.put("message", "Author doesn't exist!");
            return response;
        }
        Map<String, Object> data = author.show_author_details();

        response.put("data", data);
        return response;

    }

    //BookController
    @Transactional
    public Map<String, Object> show_book_details(Map<String, Object> com){
        Map<String, Object> response = new HashMap<>();
        response.clear();
        response.put("success", true);
        response.put("message", "Book details retrieved successfully.");

        String title = (String) com.get("title");
        Book book = bookRepository.findByTitle(title);
        if (book == null) {
            response.put("success", false);
            response.put("message", "Book doesn't exist!");
            return response;
        }

        double averageRating = (double) show_book_averageRate(book).get("getAverageRating");

        Map<String, Object> data= book.show_book_details(averageRating);
        response.put("data", data);
        return response;

    }

    //BookController
    @Transactional
    public Map<String, Object> show_book_content(Map<String, Object> com){
        Map<String, Object> response = new HashMap<>();
        response.clear();
        response.put("success", true);
        response.put("message", "Book content retrieved successfully.");

        if (logged_in_user==null){
            response.put("success", false);
            response.put("message", "You have to login first!");
            return response;
        }

        String username = (String) logged_in_user.getUsername();

        String title = (String) com.get("title");
        Book book = bookRepository.findByTitle(title);
        if (book == null) {
            response.put("success", false);
            response.put("message", "Book doesn't exist!");
            return response;
        }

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
    @Transactional
    public Map<String, Object> show_book_reviews(Map<String, Object> com) {
        Map<String, Object> response = new HashMap<>();
        response.clear();
        response.put("success", true);
        response.put("message", "Book reviews retrieved successfully.");

        String title = (String) com.get("title");
        Book book = bookRepository.findByTitle(title);
        if (book == null) {
            response.put("success", false);
            response.put("message", "Book doesn't exist!");
            return response;
        }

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
        Map<String, Object> response = new HashMap<>();
        response.clear();
        response.put("success", true);
        response.put("message", "Buy cart retrieved successfully.");

        if (logged_in_user==null){
            response.put("success", false);
            response.put("message", "You have to login first!");
            return response;
        }

        String username = (String) logged_in_user.getUsername();
        if (!(logged_in_user instanceof  Customer)) {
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
        Map<String, Object> response = new HashMap<>();
        response.clear();
        response.put("success", true);
        response.put("message", "Purchase history retrieved successfully.");

        if (logged_in_user==null){
            response.put("success", false);
            response.put("message", "You have to login first!");
            return response;
        }

        String username = (String) logged_in_user.getUsername();
        if (!(logged_in_user instanceof Customer)) {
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
        response.clear();
        response.put("success", true);
        response.put("message", "Purchased books retrieved successfully.");

        if (logged_in_user==null){
            response.put("success", false);
            response.put("message", "You have to login first!");
            return response;
        }

        String username = (String) logged_in_user.getUsername();

        if (!(logged_in_user instanceof Customer)) {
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
        for (Book book : bookRepository.findAll()) {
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
        for (Book book : bookRepository.findAll()) {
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
        for (Book book : bookRepository.findAll()) {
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
        for (Book book : bookRepository.findAll()) {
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
    @Transactional
    public Map<String, Object> search_books(Map<String, Object> com) {
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Books retrieved successfully.");

        List<Book> matchedBooks = bookRepository.findAll();
        if (com.containsKey("title")) {
            String title = (String) com.get("title");
            matchedBooks = matchedBooks.stream()
                    .filter(book -> book.getTitle().toLowerCase().contains(title.toLowerCase()))
                    .collect(Collectors.toList());
        }

        if (com.containsKey("name")) {
            String authorName = (String) com.get("name");
            matchedBooks = matchedBooks.stream()
                    .filter(book -> book.getAuthor().getName().toLowerCase().contains(authorName.toLowerCase()))
                    .collect(Collectors.toList());
        }

        if (com.containsKey("genre")) {
            String genre = (String) com.get("genre");
            if (!genre.isEmpty()) {
                matchedBooks = matchedBooks.stream()
                        .filter(book -> book.getGenres().stream().anyMatch(g -> g.getName().equalsIgnoreCase(genre)))
                        .collect(Collectors.toList());
            }
        }


        if (com.containsKey("from") || com.containsKey("to")) {
            String fromStr = (String) com.get("from");
            String toStr = (String) com.get("to");
            int from = fromStr.isEmpty() ? 0 : Integer.parseInt(fromStr);
            int to = toStr.isEmpty() ? Integer.MAX_VALUE : Integer.parseInt(toStr);
            matchedBooks = matchedBooks.stream()
                    .filter(book -> book.getYear() >= from && book.getYear() <= to)
                    .collect(Collectors.toList());}

        List<Map<String, Object>> formattedBooks = matchedBooks.stream()
                .map(this::formatBook)
                .collect(Collectors.toList());

        if (com.containsKey("sort_by")) {
            String sortBy = (String) com.get("sort_by");
            String sortOrder = com.containsKey("sort_order") ? (String) com.get("sort_order") : "asc";

            if (sortBy.equals("rating")) {
                formattedBooks.sort((b1, b2) -> {
                    double rating1 = (double) show_book_averageRate(bookRepository.findByTitle((String) b1.get("title"))).get("getAverageRating");
                    double rating2 = (double) show_book_averageRate(bookRepository.findByTitle((String) b2.get("title"))).get("getAverageRating");
                    return sortOrder.equals("asc") ? Double.compare(rating1, rating2) : Double.compare(rating2, rating1);
                });
            } else if (sortBy.equals("reviews")) {
                formattedBooks.sort((b1, b2) -> {
                    int reviews1 = bookRepository.findByTitle((String) b1.get("title")).getReviews();
                    int reviews2 = bookRepository.findByTitle((String) b2.get("title")).getReviews();
                    return sortOrder.equals("asc") ? Integer.compare(reviews1, reviews2) : Integer.compare(reviews2, reviews1);
                });
            } else if (sortBy.equals("time")) {
                formattedBooks.sort((b1, b2) -> {
                    LocalDateTime time1 = bookRepository.findByTitle((String) b1.get("title")).getTimestamp();
                    LocalDateTime time2 = bookRepository.findByTitle((String) b2.get("title")).getTimestamp();
                    return sortOrder.equals("asc") ? time1.compareTo(time2) : time2.compareTo(time1);
                });
            } else if (sortBy.equals("price")) {
                formattedBooks.sort((b1, b2) -> {
                    int price1 = bookRepository.findByTitle((String) b1.get("title")).getPrice();
                    int price2 = bookRepository.findByTitle((String) b2.get("title")).getPrice();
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



    private Map<String, Object> formatBook(Book book) {
        Map<String, Object> bookDetails = new HashMap<>();
        bookDetails.put("title", book.getTitle());
        bookDetails.put("author", book.getAuthor().getName());
        bookDetails.put("publisher", book.getPublisher());
        bookDetails.put("genres", book.getGenres().stream().map(Genre::getName).collect(Collectors.toList()));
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