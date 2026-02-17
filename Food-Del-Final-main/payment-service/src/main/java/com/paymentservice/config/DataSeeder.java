package com.paymentservice.config;
import com.paymentservice.model.PaymentOption;
import com.paymentservice.repository.PaymentOptionRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Component
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);
    private final PaymentOptionRepository paymentOptionRepository;

    public DataSeeder(PaymentOptionRepository paymentOptionRepository) {
        this.paymentOptionRepository = paymentOptionRepository;
    }

    @Override
    public void run(String... args) {
        if (paymentOptionRepository.count() == 0) {
            log.info("Seeding payment options...");

            PaymentOption creditCard = new PaymentOption();
            creditCard.setName("CREDIT_CARD");
            creditCard.setIconUrl("https://example.com/icons/credit-card.png");
            paymentOptionRepository.save(creditCard);

            PaymentOption debitCard = new PaymentOption();
            debitCard.setName("DEBIT_CARD");
            debitCard.setIconUrl("https://example.com/icons/debit-card.png");
            paymentOptionRepository.save(debitCard);

            PaymentOption upi = new PaymentOption();
            upi.setName("UPI");
            upi.setIconUrl("https://example.com/icons/upi.png");
            paymentOptionRepository.save(upi);

            PaymentOption cash = new PaymentOption();
            cash.setName("CASH");
            cash.setIconUrl("https://example.com/icons/cash.png");
            paymentOptionRepository.save(cash);

            log.info("Payment options seeded successfully: 4 options created");
        } else {
            log.info("Payment options already exist, skipping seed");
        }
    }
}