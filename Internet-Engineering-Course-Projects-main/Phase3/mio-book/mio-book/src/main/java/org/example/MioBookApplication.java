
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.scheduling.annotation.EnableScheduling;
import services.DataFetchingService;

@SpringBootApplication
@ComponentScan(basePackages = {
		"controllers",
		"services",
		"config",
		"models"
})
@EnableScheduling
public class MioBookApplication {

	public static void main(String[] args) {
		SpringApplication.run(MioBookApplication.class, args);
	}
	/*
	@Bean
	public CommandLineRunner run(DataFetchingService dataFetchingService) {
		return args -> {
			dataFetchingService.fetchAndAddUsers();
			dataFetchingService.fetchAndAddAuthors();
			dataFetchingService.fetchAndAddBooks();
			dataFetchingService.fetchAndAddReviews();
		};
	}
	*/

}
