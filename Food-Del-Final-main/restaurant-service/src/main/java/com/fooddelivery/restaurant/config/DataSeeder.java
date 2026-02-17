package com.fooddelivery.restaurant.config;

import com.fooddelivery.restaurant.entity.MenuItem;
import com.fooddelivery.restaurant.entity.Restaurant;
import com.fooddelivery.restaurant.repository.MenuItemRepository;
import com.fooddelivery.restaurant.repository.RestaurantRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataSeeder implements CommandLineRunner {

    private final RestaurantRepository restaurantRepository;
    private final MenuItemRepository menuItemRepository;

    @Override
    public void run(String... args) {
        // Data seeding disabled - use UI or scripts to create data
        log.info("ℹ️  Data seeding is disabled. Use the UI or setup scripts to create restaurants.");
        
        /* Uncomment to enable auto-seeding on startup
        if (restaurantRepository.count() == 0) {
            seedRestaurants();
        } else {
            log.info("ℹ️  Restaurants already exist, skipping seed data");
        }
        */
    }

    private void seedRestaurants() {
        log.info("🌱 Seeding restaurant data...");

        // Restaurant 1: Pizza Palace
        Restaurant pizzaPalace = Restaurant.builder()
                .name("Pizza Palace")
                .description("Authentic Italian pizzas with fresh ingredients")
                .address("123 Main St, Downtown")
                .phone("+1-555-0101")
                .active(true)
                .ownerId(2L) // Assuming owner user ID
                .cuisineType("Italian")
                .rating(4.5)
                .deliveryTime(30)
                .deliveryFee(2.99)
                .status("OPEN")
                .build();

        // Restaurant 2: Burger Haven
        Restaurant burgerHaven = Restaurant.builder()
                .name("Burger Haven")
                .description("Gourmet burgers and craft beers")
                .address("456 Oak Ave, Midtown")
                .phone("+1-555-0102")
                .active(true)
                .ownerId(2L)
                .cuisineType("American")
                .rating(4.3)
                .deliveryTime(25)
                .deliveryFee(1.99)
                .status("OPEN")
                .build();

        // Restaurant 3: Sushi Express
        Restaurant sushiExpress = Restaurant.builder()
                .name("Sushi Express")
                .description("Fresh sushi and Japanese cuisine")
                .address("789 Pine Rd, Uptown")
                .phone("+1-555-0103")
                .active(true)
                .ownerId(2L)
                .cuisineType("Japanese")
                .rating(4.7)
                .deliveryTime(35)
                .deliveryFee(3.49)
                .status("OPEN")
                .build();

        // Restaurant 4: Taco Fiesta
        Restaurant tacoFiesta = Restaurant.builder()
                .name("Taco Fiesta")
                .description("Authentic Mexican street food")
                .address("321 Elm St, Westside")
                .phone("+1-555-0104")
                .active(true)
                .ownerId(2L)
                .cuisineType("Mexican")
                .rating(4.2)
                .deliveryTime(20)
                .deliveryFee(1.49)
                .status("OPEN")
                .build();

        // Restaurant 5: Thai Spice
        Restaurant thaiSpice = Restaurant.builder()
                .name("Thai Spice")
                .description("Traditional Thai dishes with authentic flavors")
                .address("654 Maple Dr, Eastside")
                .phone("+1-555-0105")
                .active(true)
                .ownerId(2L)
                .cuisineType("Thai")
                .rating(4.6)
                .deliveryTime(40)
                .deliveryFee(2.49)
                .status("OPEN")
                .build();

        List<Restaurant> restaurants = restaurantRepository.saveAll(Arrays.asList(
                pizzaPalace, burgerHaven, sushiExpress, tacoFiesta, thaiSpice
        ));

        log.info("✅ Created {} restaurants", restaurants.size());

        // Seed menu items for each restaurant
        seedMenuItems(restaurants);
    }

    private void seedMenuItems(List<Restaurant> restaurants) {
        log.info("🌱 Seeding menu items...");

        // Pizza Palace Menu
        Restaurant pizzaPalace = restaurants.get(0);
        List<MenuItem> pizzaItems = Arrays.asList(
                createMenuItem(pizzaPalace, "Margherita Pizza", "Classic tomato, mozzarella, and basil", new BigDecimal("12.99"), "Main Course", true),
                createMenuItem(pizzaPalace, "Pepperoni Pizza", "Loaded with pepperoni and cheese", new BigDecimal("14.99"), "Main Course", true),
                createMenuItem(pizzaPalace, "Vegetarian Pizza", "Fresh vegetables and cheese", new BigDecimal("13.99"), "Main Course", true),
                createMenuItem(pizzaPalace, "Garlic Bread", "Toasted bread with garlic butter", new BigDecimal("4.99"), "Appetizer", true),
                createMenuItem(pizzaPalace, "Tiramisu", "Classic Italian dessert", new BigDecimal("6.99"), "Dessert", true)
        );

        // Burger Haven Menu
        Restaurant burgerHaven = restaurants.get(1);
        List<MenuItem> burgerItems = Arrays.asList(
                createMenuItem(burgerHaven, "Classic Burger", "Beef patty with lettuce, tomato, and cheese", new BigDecimal("10.99"), "Main Course", true),
                createMenuItem(burgerHaven, "Bacon Cheeseburger", "Double beef with bacon and cheese", new BigDecimal("13.99"), "Main Course", true),
                createMenuItem(burgerHaven, "Veggie Burger", "Plant-based patty with fresh toppings", new BigDecimal("11.99"), "Main Course", true),
                createMenuItem(burgerHaven, "French Fries", "Crispy golden fries", new BigDecimal("3.99"), "Side", true),
                createMenuItem(burgerHaven, "Onion Rings", "Beer-battered onion rings", new BigDecimal("4.99"), "Side", true),
                createMenuItem(burgerHaven, "Milkshake", "Chocolate, vanilla, or strawberry", new BigDecimal("5.99"), "Beverage", true)
        );

        // Sushi Express Menu
        Restaurant sushiExpress = restaurants.get(2);
        List<MenuItem> sushiItems = Arrays.asList(
                createMenuItem(sushiExpress, "California Roll", "Crab, avocado, and cucumber", new BigDecimal("8.99"), "Main Course", true),
                createMenuItem(sushiExpress, "Spicy Tuna Roll", "Fresh tuna with spicy mayo", new BigDecimal("10.99"), "Main Course", true),
                createMenuItem(sushiExpress, "Salmon Nigiri", "Fresh salmon over rice (2 pieces)", new BigDecimal("6.99"), "Main Course", true),
                createMenuItem(sushiExpress, "Miso Soup", "Traditional Japanese soup", new BigDecimal("3.99"), "Appetizer", true),
                createMenuItem(sushiExpress, "Edamame", "Steamed soybeans with sea salt", new BigDecimal("4.99"), "Appetizer", true),
                createMenuItem(sushiExpress, "Green Tea Ice Cream", "Matcha flavored ice cream", new BigDecimal("5.99"), "Dessert", true)
        );

        // Taco Fiesta Menu
        Restaurant tacoFiesta = restaurants.get(3);
        List<MenuItem> tacoItems = Arrays.asList(
                createMenuItem(tacoFiesta, "Beef Tacos", "Seasoned beef with fresh toppings (3 pcs)", new BigDecimal("8.99"), "Main Course", true),
                createMenuItem(tacoFiesta, "Chicken Tacos", "Grilled chicken with salsa (3 pcs)", new BigDecimal("8.99"), "Main Course", true),
                createMenuItem(tacoFiesta, "Fish Tacos", "Battered fish with cabbage slaw (3 pcs)", new BigDecimal("10.99"), "Main Course", true),
                createMenuItem(tacoFiesta, "Burrito Bowl", "Rice, beans, meat, and toppings", new BigDecimal("11.99"), "Main Course", true),
                createMenuItem(tacoFiesta, "Nachos", "Tortilla chips with cheese and jalapeños", new BigDecimal("6.99"), "Appetizer", true),
                createMenuItem(tacoFiesta, "Churros", "Fried dough with cinnamon sugar", new BigDecimal("4.99"), "Dessert", true)
        );

        // Thai Spice Menu
        Restaurant thaiSpice = restaurants.get(4);
        List<MenuItem> thaiItems = Arrays.asList(
                createMenuItem(thaiSpice, "Pad Thai", "Stir-fried noodles with shrimp", new BigDecimal("12.99"), "Main Course", true),
                createMenuItem(thaiSpice, "Green Curry", "Spicy coconut curry with vegetables", new BigDecimal("13.99"), "Main Course", true),
                createMenuItem(thaiSpice, "Tom Yum Soup", "Hot and sour Thai soup", new BigDecimal("7.99"), "Appetizer", true),
                createMenuItem(thaiSpice, "Spring Rolls", "Fresh vegetables wrapped in rice paper (4 pcs)", new BigDecimal("5.99"), "Appetizer", true),
                createMenuItem(thaiSpice, "Mango Sticky Rice", "Sweet rice with fresh mango", new BigDecimal("6.99"), "Dessert", true),
                createMenuItem(thaiSpice, "Thai Iced Tea", "Sweet and creamy iced tea", new BigDecimal("3.99"), "Beverage", true)
        );

        menuItemRepository.saveAll(pizzaItems);
        menuItemRepository.saveAll(burgerItems);
        menuItemRepository.saveAll(sushiItems);
        menuItemRepository.saveAll(tacoItems);
        menuItemRepository.saveAll(thaiItems);

        log.info("✅ Created menu items for all restaurants");
    }

    private MenuItem createMenuItem(Restaurant restaurant, String name, String description, 
                                   BigDecimal price, String category, boolean available) {
        return MenuItem.builder()
                .restaurantId(restaurant.getId())
                .name(name)
                .description(description)
                .price(price)
                .category(category)
                .available(available)
                .build();
    }
}
