package com.example.miobook;

import models.Customer;
import models.User;
import models.Wallet;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.transaction.annotation.Transactional;
import repositories.UserRepository;
import repositories.WalletRepository;
import services.DataFetchingService;

@SpringBootApplication
@ComponentScan(basePackages = {"controllers", "services", "config", "models", "repositories"})
@EnableJpaRepositories(basePackages = "repositories")
@EntityScan(basePackages = "models")
@EnableScheduling
public class MioBookApplication {
	private static final Logger logger = LoggerFactory.getLogger(MioBookApplication.class);

	private final DataFetchingService dataFetchingService;
	private final UserRepository userRepository;
	private final WalletRepository walletRepository;

	public MioBookApplication(DataFetchingService dataFetchingService, UserRepository userRepository, WalletRepository walletRepository) {
		this.dataFetchingService = dataFetchingService;
		this.userRepository = userRepository;
		this.walletRepository = walletRepository;
	}

	public static void main(String[] args) {
		SpringApplication.run(MioBookApplication.class, args);
	}

	@Bean
	public CommandLineRunner run() {
		return args -> {
			logger.info("Application started, running fixCustomerWallets");
			fixCustomerWallets();

			logger.info("Fetching users");
			try {
				dataFetchingService.fetchAndAddUsers();
			} catch (Exception e) {
				logger.error("Failed to fetch users: {}", e.getMessage());
			}
			logger.info("Fetching authors");
			try {
				dataFetchingService.fetchAndAddAuthors();
			} catch (Exception e) {
				logger.error("Failed to fetch authors: {}", e.getMessage());
			}
			logger.info("Fetching books");
			try {
				dataFetchingService.fetchAndAddBooks();
			} catch (Exception e) {
				logger.error("Failed to fetch books: {}", e.getMessage());
			}
		};
	}
	@Transactional
	public void fixCustomerWallets() {
		logger.info("Starting fixCustomerWallets");
		Iterable<User> users = userRepository.findAll();
		int customerCount = 0;
		for (User user : users) {
			if (user instanceof Customer customer) {
				customerCount++;
				Wallet wallet = customer.getWallet();
				if (wallet == null) {
					wallet = new Wallet(customer, 0);
					customer.setWallet(wallet);
					wallet.setCustomer(customer);
					walletRepository.save(wallet);
					userRepository.save(customer);
					logger.info("Created and persisted wallet for customer: {}", customer.getUsername());
				} else if (wallet.getCustomer() == null) {
					wallet.setCustomer(customer);
					walletRepository.save(wallet);
					logger.info("Fixed wallet-customer relationship for customer: {}", customer.getUsername());
				}
			}
		}
		logger.info("Completed fixCustomerWallets, processed {} customers", customerCount);
	}
}