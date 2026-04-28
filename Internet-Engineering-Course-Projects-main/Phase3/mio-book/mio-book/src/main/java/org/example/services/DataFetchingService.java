package services;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;

@Service
public class DataFetchingService {
    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final MioBook mioBook;

    public DataFetchingService(MioBook mioBook) {
        this.mioBook = mioBook;
    }

    public void fetchAndAddUsers() {
        String url = "http://194.60.230.196:8000/users";
        List<Map<String, Object>> users = restTemplate.getForObject(url, List.class);
        for (Map<String, Object> user : users) {
            mioBook.add_user(user, true);
        }
    }

    public void fetchAndAddAuthors() {
        String url = "http://194.60.230.196:8000/authors";
        List<Map<String, Object>> authors = restTemplate.getForObject(url, List.class);
        for (Map<String, Object> author : authors) {
            mioBook.add_author(author, true);
        }
    }

    public void fetchAndAddBooks() {
        String url = "http://194.60.230.196:8000/books";
        List<Map<String, Object>> books = restTemplate.getForObject(url, List.class);
        for (Map<String, Object> book : books) {
            mioBook.add_book(book, true);
        }
    }

    public void fetchAndAddReviews() {
        String url = "http://194.60.230.196:8000/reviews";
        List<Map<String, Object>> reviews = restTemplate.getForObject(url, List.class);
        for (Map<String, Object> review : reviews) {
            mioBook.add_review(review, true);
        }
    }
}