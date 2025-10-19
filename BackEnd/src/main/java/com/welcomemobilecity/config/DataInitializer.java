package com.welcomemobilecity.config;

import com.welcomemobilecity.entity.Category;
import com.welcomemobilecity.entity.Product;
import com.welcomemobilecity.entity.User;
import com.welcomemobilecity.repository.CategoryRepository;
import com.welcomemobilecity.repository.ProductRepository;
import com.welcomemobilecity.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class DataInitializer implements CommandLineRunner {
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private ProductRepository productRepository;
    
    @Autowired
    private CategoryRepository categoryRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Override
    public void run(String... args) throws Exception {
        // Create admin user
        if (!userRepository.existsByEmail("admin@welcomemobilecity.com")) {
            User admin = new User();
            admin.setName("Admin User");
            admin.setEmail("admin@welcomemobilecity.com");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setPhone("+1234567890");
            admin.setAddress("Admin Address");
            admin.setRole(User.Role.ADMIN);
            userRepository.save(admin);
        }
        
        // Create sample user
        if (!userRepository.existsByEmail("user@example.com")) {
            User user = new User();
            user.setName("John Doe");
            user.setEmail("user@example.com");
            user.setPassword(passwordEncoder.encode("user123"));
            user.setPhone("+1234567891");
            user.setAddress("123 Main St, City, State");
            user.setRole(User.Role.USER);
            userRepository.save(user);
        }
        
        // Create sample products
        if (productRepository.count() == 0) {
            createSampleProducts();
        }
    }
    
    private void createSampleProducts() {
        // Mobile Phones
        Product iphone = new Product();
        iphone.setName("iPhone 15 Pro");
        iphone.setDescription("Latest iPhone with advanced features");
        iphone.setPrice(new BigDecimal("999.99"));
        iphone.setQuantity(10);
        // Get Mobile Phones category
        Category mobileCategory = categoryRepository.findByNameIgnoreCase("Mobile Phones")
                .orElseThrow(() -> new RuntimeException("Mobile Phones category not found"));
        iphone.setCategory(mobileCategory);
        iphone.setBrand("Apple");
        iphone.setSku("IPH15PRO");
        iphone.setImageUrl("https://upload.wikimedia.org/wikipedia/commons/6/6c/IPhone_15_Pro_Blue_Titanium_PNG.png");
        productRepository.save(iphone);
        
        Product samsung = new Product();
        samsung.setName("Samsung Galaxy S24");
        samsung.setDescription("Premium Android smartphone");
        samsung.setPrice(new BigDecimal("899.99"));
        samsung.setQuantity(15);
        samsung.setCategory(mobileCategory);
        samsung.setBrand("Samsung");
        samsung.setSku("SGS24");
        samsung.setImageUrl("https://images.samsung.com/is/image/samsung/p6pim/levant/2401/gallery/levant-galaxy-s24-s921-sm-s921blbamea-thumb-539678580?$344_344_PNG$");
        productRepository.save(samsung);
        
        // Speakers
        Category speakersCategory = categoryRepository.findByNameIgnoreCase("Speakers")
                .orElseThrow(() -> new RuntimeException("Speakers category not found"));
        Product speaker = new Product();
        speaker.setName("JBL Charge 5");
        speaker.setDescription("Portable Bluetooth speaker with excellent sound quality");
        speaker.setPrice(new BigDecimal("149.99"));
        speaker.setQuantity(20);
        speaker.setCategory(speakersCategory);
        speaker.setBrand("JBL");
        speaker.setSku("JBLCH5");
        speaker.setImageUrl("https://www.jbl.com/on/demandware.static/-/Sites-masterCatalog_Harman/default/dw3c59e2a9/JBL_Charge_5_Hero_Blue_1605x1605.png");
        productRepository.save(speaker);
        
        // Back Cases
        Category casesCategory = categoryRepository.findByNameIgnoreCase("Back Cases")
                .orElseThrow(() -> new RuntimeException("Back Cases category not found"));
        Product case1 = new Product();
        case1.setName("iPhone 15 Pro Clear Case");
        case1.setDescription("Transparent protective case for iPhone 15 Pro");
        case1.setPrice(new BigDecimal("29.99"));
        case1.setQuantity(50);
        case1.setCategory(casesCategory);
        case1.setBrand("Spigen");
        case1.setSku("SPGIPH15C");
        case1.setImageUrl("https://www.spigen.com/products/iphone-15-series-case-ultra-hybrid-crystal-clear");
        productRepository.save(case1);
        
        // Headsets
        Category headsetsCategory = categoryRepository.findByNameIgnoreCase("Headsets")
                .orElseThrow(() -> new RuntimeException("Headsets category not found"));
        Product headset = new Product();
        headset.setName("Sony WH-1000XM5");
        headset.setDescription("Premium noise-canceling wireless headphones");
        headset.setPrice(new BigDecimal("399.99"));
        headset.setQuantity(8);
        headset.setCategory(headsetsCategory);
        headset.setBrand("Sony");
        headset.setSku("SONYWH1000XM5");
        headset.setImageUrl("https://m.media-amazon.com/images/I/61dFl3cOqPL._AC_SL1500_.jpg");
        productRepository.save(headset);
        
        // Accessories
        Category accessoriesCategory = categoryRepository.findByNameIgnoreCase("Accessories")
                .orElseThrow(() -> new RuntimeException("Accessories category not found"));
        Product charger = new Product();
        charger.setName("USB-C Fast Charger");
        charger.setDescription("30W USB-C fast charging adapter");
        charger.setPrice(new BigDecimal("19.99"));
        charger.setQuantity(30);
        charger.setCategory(accessoriesCategory);
        charger.setBrand("Anker");
        charger.setSku("ANKUSBC30");
        charger.setImageUrl("https://www.anker.com/ae/products/a2337-30w-usb-c-charger");
        productRepository.save(charger);
    }
}
