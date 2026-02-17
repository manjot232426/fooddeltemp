package com.fooddel.delivery.config;

import com.fooddel.delivery.entity.DeliveryAgent;
import com.fooddel.delivery.repository.AgentRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Arrays;

@Configuration
public class DataSeeder {

    @Bean
    CommandLineRunner initAgents(AgentRepository agentRepository) {
        return args -> {
            // Data seeding disabled - agents are created when users register with AGENT role
            System.out.println("ℹ️  Agent data seeding is disabled. Agents are created from user registrations.");
            
            /* Uncomment to enable auto-seeding on startup
            if (agentRepository.count() == 0) {
                DeliveryAgent a1 = new DeliveryAgent(null, "John Doe", "555-0101", DeliveryAgent.AgentStatus.AVAILABLE);
                DeliveryAgent a2 = new DeliveryAgent(null, "Jane Smith", "555-0102",
                        DeliveryAgent.AgentStatus.AVAILABLE);
                DeliveryAgent a3 = new DeliveryAgent(null, "Mike Johnson", "555-0103", DeliveryAgent.AgentStatus.BUSY);
                DeliveryAgent a4 = new DeliveryAgent(null, "Sarah Wilson", "555-0104",
                        DeliveryAgent.AgentStatus.OFFLINE);

                agentRepository.saveAll(Arrays.asList(a1, a2, a3, a4));
                System.out.println("Seeded delivery agents");
            }
            */
        };
    }
}
