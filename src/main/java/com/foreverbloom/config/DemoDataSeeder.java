package com.foreverbloom.config;

import com.foreverbloom.dto.category.CategoryRequest;
import com.foreverbloom.dto.coupon.CouponRequest;
import com.foreverbloom.dto.product.ProductRequest;
import com.foreverbloom.entity.Address;
import com.foreverbloom.entity.Category;
import com.foreverbloom.entity.Coupon;
import com.foreverbloom.entity.Order;
import com.foreverbloom.entity.OrderItem;
import com.foreverbloom.entity.Payment;
import com.foreverbloom.entity.Product;
import com.foreverbloom.entity.Review;
import com.foreverbloom.entity.Role;
import com.foreverbloom.entity.User;
import com.foreverbloom.entity.enums.DiscountType;
import com.foreverbloom.entity.enums.OrderStatus;
import com.foreverbloom.entity.enums.PaymentMethod;
import com.foreverbloom.entity.enums.PaymentStatus;
import com.foreverbloom.entity.enums.RoleName;
import com.foreverbloom.repository.AddressRepository;
import com.foreverbloom.repository.CategoryRepository;
import com.foreverbloom.repository.CouponRepository;
import com.foreverbloom.repository.OrderRepository;
import com.foreverbloom.repository.ProductRepository;
import com.foreverbloom.repository.ReviewRepository;
import com.foreverbloom.repository.RoleRepository;
import com.foreverbloom.repository.UserRepository;
import com.foreverbloom.service.CategoryService;
import com.foreverbloom.service.CouponService;
import com.foreverbloom.service.ProductService;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.security.SecureRandom;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.UUID;

/**
 * Seeds a realistic demo dataset for local development: 8 categories, 30 products,
 * 1 admin + 10 demo users, 20 delivered orders, 15 reviews and 5 coupons.
 *
 * <p>Runs on every boot and is fully idempotent — every record is created only if
 * its natural key (name, email, code, order number, user+product pair) is absent.
 * Products/categories/coupons are created through the existing services; users,
 * orders, reviews and addresses are built directly from the existing entities and
 * repositories because the corresponding services require an authenticated
 * {@code SecurityContext}.
 *
 * <p>Created {@code createdAt} values are backdated via a native update so the
 * "new arrivals" listing (sorted by {@code createdAt} desc) returns a meaningful
 *, recent subset instead of all 30 products sharing one timestamp.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DemoDataSeeder implements CommandLineRunner {

    private static final String DEMO_PASSWORD = "Demo@1234";
    private static final String ADMIN_EMAIL = "reshmasulaiman598@gmail.com";
    private static final String ADMIN_PASSWORD = "@aafireshu89";

    private static final BigDecimal FREE_SHIPPING_THRESHOLD = new BigDecimal("999.00");
    private static final BigDecimal STANDARD_SHIPPING = new BigDecimal("49.00");
    private static final int ESTIMATED_DELIVERY_DAYS = 5;
    private static final String ORDER_NUMBER_ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";

    private static final List<CategorySeed> CATEGORIES = List.of(
            new CategorySeed("Ribbon Rose", "Hand-tied ribbon roses sculpted petal by petal from satin.",
                    "/images/forever-red-rose-bouquet.jpeg"),
            new CategorySeed("Chocolate", "Chocolate bouquets built from Ferrero Rocher, KitKat and Belgian bars.",
                    "/images/chocolate-love-bouquet.jpeg"),
            new CategorySeed("Gift Hamper", "Curated hampers pairing flowers with chocolates and keepsakes.",
                    "/images/luxury-ferrero-bouquet.jpeg"),
            new CategorySeed("Roses", "Fresh-cut roses for classic occasions.",
                    "/images/forever-red-rose-bouquet.jpeg"),
            new CategorySeed("Orchids", "Elegant orchid arrangements with a refined silhouette.",
                    "/images/purple-gift-bouquet.jpeg"),
            new CategorySeed("Same-Day Delivery", "Express arrangements delivered across the city within hours.",
                    "/images/sweet-moments-bouquet.jpeg"),
            new CategorySeed("Wedding", "Wedding party flowers, from bridal bouquets to mandap accents.",
                    "/images/purple-celebration-bouquet.jpeg"),
            new CategorySeed("Festival", "Festive arrangements for Diwali, Rakhi and beyond.",
                    "/images/purple-gift-bouquet.jpeg"));

    private static final List<ProductSeed> PRODUCTS = List.of(
            // Ribbon Rose (9)
            new ProductSeed("Forever Red Rose Bouquet",
                    "A dozen hand-folded crimson ribbon roses arranged around a single long-stem silhouette. Each petal is shaped and heat-set by hand, then wrapped in tissue with a satin bow.",
                    "1599.00", "1299.00", 42, "/images/forever-red-rose-bouquet.jpeg", "Ribbon Rose", true, 120),
            new ProductSeed("Single Ribbon Rose Bouquet",
                    "One perfectly sculpted ribbon rose on a wrapped stem, finished with satin and a handwritten note card. A classic first gift.",
                    "699.00", "499.00", 60, "/images/single-ribbon-rose-bouquet.jpeg", "Ribbon Rose", true, 150),
            new ProductSeed("Purple Gift Bouquet",
                    "Eight velvet-purple ribbon roses with pearl-headed pins, finished in a tissue-lined gift wrap with a matching card.",
                    "1499.00", "1199.00", 35, "/images/purple-gift-bouquet.jpeg", "Ribbon Rose", true, 90),
            new ProductSeed("Purple Celebration Bouquet",
                    "A fuller eleven-stem arrangement in layered purples with silver foliage accents — built for milestone moments.",
                    "1699.00", "1399.00", 28, "/images/purple-celebration-bouquet.jpeg", "Ribbon Rose", false, 75),
            new ProductSeed("Sweet Moments Bouquet",
                    "Soft pink and cream ribbon roses with mini chocolate truffles tucked between the stems.",
                    "1099.00", "849.00", 45, "/images/sweet-moments-bouquet.jpeg", "Ribbon Rose", false, 60),
            new ProductSeed("Ivory Elegance Bouquet",
                    "Ivory and blush ribbon roses with eucalyptus-green leaves — an understated thank-you or wedding favour.",
                    "1449.00", "1199.00", 32, "/images/single-ribbon-rose-bouquet.jpeg", "Ribbon Rose", false, 45),
            new ProductSeed("Blush Velvet Bouquet",
                    "Nine dusty-rose ribbon roses wrapped in blush organza with a silk bow. A new arrival for spring gifting.",
                    "1699.00", "1399.00", 24, "/images/purple-gift-bouquet.jpeg", "Ribbon Rose", false, 0),
            new ProductSeed("Crimson Classic Bouquet",
                    "Classic deep-red ribbon roses presented in a cylindrical gift box — a safe, timeless choice.",
                    "1299.00", "1049.00", 38, "/images/forever-red-rose-bouquet.jpeg", "Ribbon Rose", false, 110),
            new ProductSeed("Pastel Dreams Bouquet",
                    "A pastel mix of lavender, blush and buttercream ribbon roses arranged in a reusable muslin wrap.",
                    "1599.00", "1299.00", 20, "/images/purple-celebration-bouquet.jpeg", "Ribbon Rose", false, 30),
            // Chocolate (7)
            new ProductSeed("Chocolate Love Bouquet",
                    "Hand-wrapped Ferrero Rocher blooms fanned into a bouquet and finished with a gold ribbon. The classic sweet-meets-flower gift.",
                    "1399.00", "1099.00", 36, "/images/chocolate-love-bouquet.jpeg", "Chocolate", true, 130),
            new ProductSeed("KitKat Chocolate Bouquet",
                    "A playful bouquet of KitKat fingers fanned with tissue and a mini greeting card — guaranteed crowd-pleaser.",
                    "1299.00", "999.00", 40, "/images/kitkat-chocolate-bouquet.jpeg", "Chocolate", true, 85),
            new ProductSeed("Luxury Ferrero Bouquet",
                    "Eighteen Ferrero Rocher wrapped like roses in gold foil, arranged in a premium gift box with a satin finish.",
                    "2999.00", "2499.00", 22, "/images/luxury-ferrero-bouquet.jpeg", "Chocolate", true, 100),
            new ProductSeed("Ferrero Bliss Jar",
                    "A glass jar packed with Ferrero Rocher, hazelnut pralines and a ribbon handle. New arrival for gifting season.",
                    "1799.00", "1499.00", 26, "/images/luxury-ferrero-bouquet.jpeg", "Chocolate", false, 0),
            new ProductSeed("Belgian Delight Bouquet",
                    "Assorted Belgian chocolate squares fanned in a kraft wrap with a handwritten tag.",
                    "1299.00", "1049.00", 30, "/images/chocolate-love-bouquet.jpeg", "Chocolate", false, 55),
            new ProductSeed("Truffle Rose Box",
                    "Six chocolate truffle 'roses' on stems presented in a keepsake window box.",
                    "1699.00", "1399.00", 18, "/images/chocolate-love-bouquet.jpeg", "Chocolate", false, 40),
            new ProductSeed("KitKat Sundae Stick",
                    "KitKat fingers dipped and drizzled, arranged like a giant sundae on a stick. Fun, shareable and snap-worthy.",
                    "999.00", "799.00", 34, "/images/kitkat-chocolate-bouquet.jpeg", "Chocolate", false, 25),
            // Gift Hamper (5)
            new ProductSeed("Red Rose Gift Hamper",
                    "A dozen red ribbon roses with a box of assorted chocolates and a thank-you card in a lidded hamper.",
                    "2999.00", "2499.00", 16, "/images/forever-red-rose-bouquet.jpeg", "Gift Hamper", true, 95),
            new ProductSeed("Ferrero Luxury Hamper",
                    "Ferrero Rocher, a premium chocolate bar, a soy candle and dried petals in a lidded keepsake hamper.",
                    "3999.00", "3499.00", 12, "/images/luxury-ferrero-bouquet.jpeg", "Gift Hamper", true, 80),
            new ProductSeed("KitKat Fun Hamper",
                    "KitKat favourites, a small plush and bubble-wrap confetti in a playful gift box.",
                    "1799.00", "1499.00", 25, "/images/kitkat-chocolate-bouquet.jpeg", "Gift Hamper", false, 50),
            new ProductSeed("Purple Bliss Hamper",
                    "A purple rose bouquet with a lavender soy candle and a mini photo frame in a woven box.",
                    "2199.00", "1899.00", 14, "/images/purple-gift-bouquet.jpeg", "Gift Hamper", false, 35),
            new ProductSeed("Mini Sundae Hamper",
                    "A small indulgence: two chocolate roses, a praline bar and a tea sachet in a kraft box. New arrival.",
                    "1499.00", "1299.00", 28, "/images/sweet-moments-bouquet.jpeg", "Gift Hamper", false, 0),
            // Roses (3)
            new ProductSeed("Coral Day-Lily Bouquet",
                    "Fresh coral roses with gladioli and greenery in a glass vase, arranged to order. New arrival.",
                    "1899.00", "1599.00", 15, "/images/purple-gift-bouquet.jpeg", "Roses", false, 0),
            new ProductSeed("Classic Red Rose Dozen",
                    "Twelve premium red roses with gypsophila, wrapped in kraft paper with a care card.",
                    "2499.00", "2199.00", 20, "/images/forever-red-rose-bouquet.jpeg", "Roses", false, 70),
            new ProductSeed("Pink Sunrise Bouquet",
                    "Pink roses and lisianthus with a cotton twine wrap for a soft morning feel.",
                    "1499.00", "1249.00", 22, "/images/purple-celebration-bouquet.jpeg", "Roses", false, 20),
            // Orchids (2)
            new ProductSeed("White Dendrobium Arrangement",
                    "A sculptural spray of white dendrobium orchids with a ceramic dish. New arrival — lasts for weeks.",
                    "1999.00", "1699.00", 10, "/images/purple-gift-bouquet.jpeg", "Orchids", false, 0),
            new ProductSeed("Purple Phalaenopsis Gift",
                    "A single phalaenopsis stem in a textured planter — long-lasting, low-maintenance elegance.",
                    "1599.00", "1349.00", 12, "/images/purple-gift-bouquet.jpeg", "Orchids", false, 65),
            // Same-Day Delivery (2)
            new ProductSeed("Midnight Delivery Rose Box",
                    "A single red ribbon rose in a black keepsake box with same-day doorstep delivery. New arrival.",
                    "899.00", "749.00", 40, "/images/single-ribbon-rose-bouquet.jpeg", "Same-Day Delivery", false, 0),
            new ProductSeed("Express Blush Bunch",
                    "A same-day bunch of blush ribbon roses with a quick-delivery guarantee for city orders.",
                    "1299.00", "1099.00", 30, "/images/purple-gift-bouquet.jpeg", "Same-Day Delivery", false, 15),
            // Wedding (1)
            new ProductSeed("Bridal Pearl Bouquet",
                    "Ivory ribbon roses with pearl pins and trailing satin — a bridal favourite. New arrival.",
                    "2999.00", "2499.00", 8, "/images/purple-celebration-bouquet.jpeg", "Wedding", false, 0),
            // Festival (1)
            new ProductSeed("Diwali Mithai Hamper",
                    "A festive hamper of rose petals, dry fruits and a diya, ready for Diwali gifting. New arrival.",
                    "1899.00", "1599.00", 18, "/images/sweet-moments-bouquet.jpeg", "Festival", false, 0));

    private static final List<CouponSeed> COUPONS = List.of(
            new CouponSeed("WELCOME10", "10% off your first order above ₹999", DiscountType.PERCENTAGE,
                    "10.00", "999.00", "200.00", 500),
            new CouponSeed("BLOOM20", "20% off orders above ₹1,999", DiscountType.PERCENTAGE,
                    "20.00", "1999.00", "800.00", 300),
            new CouponSeed("FERRERO15", "15% off chocolate gifts above ₹1,499", DiscountType.PERCENTAGE,
                    "15.00", "1499.00", "500.00", 400),
            new CouponSeed("FREESHIP49", "Free shipping credit of ₹49 on orders above ₹999",
                    DiscountType.FIXED, "49.00", "999.00", null, 1000),
            new CouponSeed("VALENTINE25", "25% off premium hampers above ₹2,499", DiscountType.PERCENTAGE,
                    "25.00", "2499.00", "1200.00", 200));

    private static final List<UserSeed> USERS = List.of(
            new UserSeed("Priya", "Sharma", "priya.sharma@example.com", "+91 98111 00001",
                    "12, Rose Lane, Andheri West", "Mumbai", "Maharashtra", "400053"),
            new UserSeed("Rahul", "Verma", "rahul.verma@example.com", "+91 98111 00002",
                    "45, MG Road, Indiranagar", "Bengaluru", "Karnataka", "560038"),
            new UserSeed("Ananya", "Iyer", "ananya.iyer@example.com", "+91 98111 00003",
                    "8, Anna Salai, T. Nagar", "Chennai", "Tamil Nadu", "600017"),
            new UserSeed("Arjun", "Mehta", "arjun.mehta@example.com", "+91 98111 00004",
                    "22, Hauz Khas Village", "New Delhi", "Delhi", "110016"),
            new UserSeed("Sneha", "Reddy", "sneha.reddy@example.com", "+91 98111 00005",
                    "77, Banjara Hills", "Hyderabad", "Telangana", "500034"),
            new UserSeed("Vikram", "Singh", "vikram.singh@example.com", "+91 98111 00006",
                    "5, Park Street", "Kolkata", "West Bengal", "700016"),
            new UserSeed("Meera", "Nair", "meera.nair@example.com", "+91 98111 00007",
                    "310, FC Road, Shivajinagar", "Pune", "Maharashtra", "411005"),
            new UserSeed("Karthik", "Rao", "karthik.rao@example.com", "+91 98111 00008",
                    "19, SG Highway, Bodakdev", "Ahmedabad", "Gujarat", "380054"),
            new UserSeed("Divya", "Kapoor", "divya.kapoor@example.com", "+91 98111 00009",
                    "3, Marine Drive, Ernakulam", "Kochi", "Kerala", "682031"),
            new UserSeed("Aditya", "Bose", "aditya.bose@example.com", "+91 98111 00010",
                    "61, Hazratganj", "Lucknow", "Uttar Pradesh", "226001"));

    private static final List<ReviewSeed> REVIEWS = List.of(
            new ReviewSeed(0, "Forever Red Rose Bouquet", 5, "Stunning petals",
                    "The petals look hand-folded, not machine-made. Arrived in a sturdy box and the red is deeper than the photos."),
            new ReviewSeed(1, "Single Ribbon Rose Bouquet", 5, "Perfect first gift",
                    "Small but beautifully finished. The note card and satin wrap made it feel personal."),
            new ReviewSeed(2, "Purple Gift Bouquet", 4, "Elegant but compact",
                    "Lovely colour and the pearl pins are a nice touch. A touch smaller than expected, still great value."),
            new ReviewSeed(3, "Chocolate Love Bouquet", 5, "Best of both",
                    "Ferrero fanned like roses — clever and delicious. The chocolate stayed intact in transit."),
            new ReviewSeed(4, "Luxury Ferrero Bouquet", 5, "Premium feel",
                    "Gifted this to my mother; the gold wrap and box looked far more expensive than what I paid."),
            new ReviewSeed(5, "KitKat Chocolate Bouquet", 4, "Playful and sweet",
                    "Kids loved it. Fanned neatly and the card was included. Would buy again for birthdays."),
            new ReviewSeed(6, "Red Rose Gift Hamper", 5, "Complete package",
                    "Roses plus a good box of chocolates. Delivery was on time and the hamper arrived spotless."),
            new ReviewSeed(7, "Sweet Moments Bouquet", 4, "Soft and gentle",
                    "Pastel roses with truffles tucked in — nice for a thank-you. The wrapping got a little crumpled in transit."),
            new ReviewSeed(8, "Single Ribbon Rose Bouquet", 3, "Nice but small",
                    "Well made, but smaller than I pictured from the listing. Fine for a quick gesture."),
            new ReviewSeed(9, "Bridal Pearl Bouquet", 5, "Bridal-ready",
                    "Ordered for my sister's engagement. The pearls and trailing satin were exactly as promised."),
            new ReviewSeed(0, "Ferrero Luxury Hamper", 5, "Impressive hamper",
                    "Candle, pralines and dried petals in a lidded box — a classy corporate gift."),
            new ReviewSeed(2, "Purple Celebration Bouquet", 4, "Festive purples",
                    "Rich colour mix and a good stem count. Foliage could be greener but overall lovely."),
            new ReviewSeed(4, "KitKat Fun Hamper", 5, "Kids' favourite",
                    "The plush and the bubble wrap made it a hit at the party. Fast delivery."),
            new ReviewSeed(6, "Forever Red Rose Bouquet", 4, "Classic choice",
                    "Reliable and classic. Petals were neat, though a few had slight creases from packing."),
            new ReviewSeed(8, "Diwali Mithai Hamper", 5, "Festive and thoughtful",
                    "Rose petals, dry fruits and a diya — beautifully festive. My aunt was delighted."));

    private final CategoryService categoryService;
    private final ProductService productService;
    private final CouponService couponService;

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final OrderRepository orderRepository;
    private final ReviewRepository reviewRepository;
    private final AddressRepository addressRepository;
    private final CouponRepository couponRepository;

    private final PasswordEncoder passwordEncoder;
    private final EntityManager entityManager;

    @Override
    @Transactional
    public void run(String... args) {
        seedRoles();
        Map<String, Category> categories = seedCategories();
        Map<String, Long> productIds = seedProducts(categories);
        backdateProductCreatedAt(productIds);
        seedAdminUser();
        List<User> users = seedUsers();
        seedAddresses(users);
        Map<String, Coupon> coupons = seedCoupons();
        seedOrders(users, coupons);
        seedReviews(users, productIds);
        log.info("Demo seed summary: products={}, categories={}, users={}, orders={}, reviews={}, coupons={}",
                productIds.size(), categories.size(), users.size(), ORDERS_SEED_COUNT, REVIEWS.size(), coupons.size());
    }

    private void seedRoles() {
        for (RoleName name : RoleName.values()) {
            if (roleRepository.findByName(name).isEmpty()) {
                roleRepository.save(Role.builder().name(name).build());
            }
        }
    }

    private Map<String, Category> seedCategories() {
        Map<String, Category> byName = new LinkedHashMap<>();
        for (CategorySeed seed : CATEGORIES) {
            Category category = categoryRepository.findByName(seed.name()).orElseGet(() -> {
                CategoryRequest request = new CategoryRequest(seed.name(), seed.description(), seed.imageUrl());
                return categoryRepository.findByName(categoryService.createCategory(request).name())
                        .orElseThrow();
            });
            byName.put(seed.name(), category);
        }
        return byName;
    }

    private Map<String, Long> seedProducts(Map<String, Category> categories) {
        Map<String, Long> idsByName = new HashMap<>();
        for (Product existing : productRepository.findAll()) {
            idsByName.put(existing.getName(), existing.getId());
        }
        for (ProductSeed seed : PRODUCTS) {
            if (idsByName.containsKey(seed.name())) {
                continue;
            }
            Category category = categories.get(seed.category());
            ProductRequest request = new ProductRequest(
                    seed.name(),
                    seed.description(),
                    new BigDecimal(seed.price()),
                    new BigDecimal(seed.discountPrice()),
                    seed.stock(),
                    seed.imageUrl(),
                    category.getId(),
                    seed.featured(),
                    true);
            idsByName.put(seed.name(), productService.createProduct(request).id());
        }
        return idsByName;
    }

    private void backdateProductCreatedAt(Map<String, Long> productIds) {
        entityManager.flush();
        LocalDateTime now = LocalDateTime.now();
        for (ProductSeed seed : PRODUCTS) {
            Long id = productIds.get(seed.name());
            if (id == null || seed.ageInDays() <= 0) {
                continue;
            }
            entityManager.createNativeQuery("UPDATE products SET created_at = :date WHERE id = :id")
                    .setParameter("date", now.minusDays(seed.ageInDays()))
                    .setParameter("id", id)
                    .executeUpdate();
        }
    }

    private void seedAdminUser() {
        if (userRepository.existsByRolesName(RoleName.ROLE_ADMIN)) {
            return;
        }
        Role adminRole = roleRepository.findByName(RoleName.ROLE_ADMIN).orElseThrow();
        User admin = User.builder()
                .firstName("ForeverBloom")
                .lastName("Admin")
                .fullName("ForeverBloom Admin")
                .email(ADMIN_EMAIL)
                .password(passwordEncoder.encode(ADMIN_PASSWORD))
                .phone("+91 90000 00000")
                .enabled(true)
                .roles(Set.of(adminRole))
                .build();
        userRepository.save(admin);
        log.info("Seeded demo admin user {}", ADMIN_EMAIL);
    }

    private List<User> seedUsers() {
        List<User> seeded = new ArrayList<>();
        Role userRole = roleRepository.findByName(RoleName.ROLE_USER).orElseThrow();
        for (UserSeed seed : USERS) {
            if (userRepository.existsByEmail(seed.email())) {
                userRepository.findByEmail(seed.email()).ifPresent(seeded::add);
                continue;
            }
            User user = User.builder()
                    .firstName(seed.firstName())
                    .lastName(seed.lastName())
                    .fullName(seed.firstName() + " " + seed.lastName())
                    .email(seed.email())
                    .password(passwordEncoder.encode(DEMO_PASSWORD))
                    .phone(seed.phone())
                    .enabled(true)
                    .roles(Set.of(userRole))
                    .build();
            seeded.add(userRepository.save(user));
        }
        return seeded;
    }

    private void seedAddresses(List<User> users) {
        for (int i = 0; i < users.size(); i++) {
            User user = users.get(i);
            if (addressRepository.countByUserId(user.getId()) > 0) {
                continue;
            }
            UserSeed seed = USERS.get(i);
            Address address = Address.builder()
                    .user(user)
                    .fullName(user.getFullName())
                    .phone(seed.phone())
                    .addressLine1(seed.addressLine1())
                    .city(seed.city())
                    .state(seed.state())
                    .postalCode(seed.postalCode())
                    .country("India")
                    .defaultAddress(true)
                    .build();
            addressRepository.save(address);
        }
    }

    private Map<String, Coupon> seedCoupons() {
        Map<String, Coupon> byCode = new HashMap<>();
        LocalDate today = LocalDate.now();
        for (CouponSeed seed : COUPONS) {
            byCode.put(seed.code(), couponRepository.findByCode(seed.code()).orElseGet(() -> {
                CouponRequest request = new CouponRequest(
                        seed.code(),
                        seed.description(),
                        seed.discountType(),
                        new BigDecimal(seed.discountValue()),
                        new BigDecimal(seed.minimumOrderAmount()),
                        seed.maxDiscountAmount() != null ? new BigDecimal(seed.maxDiscountAmount()) : null,
                        today,
                        today.plusMonths(5),
                        seed.usageLimit(),
                        true);
                return couponRepository.findByCode(couponService.createCoupon(request).code()).orElseThrow();
            }));
        }
        return byCode;
    }

    private void seedOrders(List<User> users, Map<String, Coupon> coupons) {
        Random random = new Random(7L);
        Map<String, Product> productsByName = new HashMap<>();
        for (Product product : productRepository.findAll()) {
            productsByName.put(product.getName(), product);
        }
        List<String> productNames = PRODUCTS.stream().map(ProductSeed::name).toList();

        int created = 0;
        for (int i = 0; i < ORDERS_SEED_COUNT; i++) {
            User user = users.get(i % users.size());
            LocalDate orderDate = LocalDate.now().minusDays(random.nextInt(60));

            List<OrderItem> items = new ArrayList<>();
            BigDecimal subtotal = BigDecimal.ZERO;
            int itemCount = 1 + random.nextInt(3);
            List<String> picked = new ArrayList<>();
            for (int j = 0; j < itemCount; j++) {
                String name = productNames.get(random.nextInt(productNames.size()));
                while (picked.contains(name)) {
                    name = productNames.get(random.nextInt(productNames.size()));
                }
                picked.add(name);
                Product product = productsByName.get(name);
                int quantity = 1 + random.nextInt(3);
                BigDecimal unitPrice = product.getDiscountPrice() != null
                        ? product.getDiscountPrice() : product.getPrice();
                items.add(OrderItem.builder()
                        .product(product)
                        .quantity(quantity)
                        .unitPrice(unitPrice)
                        .subtotal(unitPrice.multiply(BigDecimal.valueOf(quantity)))
                        .build());
                subtotal = subtotal.add(unitPrice.multiply(BigDecimal.valueOf(quantity)));
            }

            BigDecimal discount = BigDecimal.ZERO;
            Coupon coupon = null;
            BigDecimal orderSubtotal = subtotal;
            List<Coupon> applicable = coupons.values().stream()
                    .filter(c -> c.getMinimumOrderAmount() != null
                            && orderSubtotal.compareTo(c.getMinimumOrderAmount()) >= 0)
                    .toList();
            if (!applicable.isEmpty() && random.nextDouble() < 0.35) {
                coupon = applicable.get(random.nextInt(applicable.size()));
                discount = applyCouponDiscount(coupon, orderSubtotal);
            }

            BigDecimal shipping = orderSubtotal.compareTo(FREE_SHIPPING_THRESHOLD) >= 0
                    ? BigDecimal.ZERO : STANDARD_SHIPPING;
            BigDecimal total = orderSubtotal.subtract(discount).add(shipping);
            LocalDateTime orderDateTime = orderDate.atTime(10 + random.nextInt(10), random.nextInt(60));

            String orderNumber;
            do {
                orderNumber = "FB-" + orderDate.format(DateTimeFormatter.BASIC_ISO_DATE) + "-" + randomOrderSuffix();
            } while (orderRepository.existsByOrderNumber(orderNumber));

            Order order = Order.builder()
                    .orderNumber(orderNumber)
                    .user(user)
                    .shippingAddress(addressRepository.findByUserId(user.getId()).stream().findFirst().orElse(null))
                    .status(OrderStatus.DELIVERED)
                    .subtotal(subtotal)
                    .discountAmount(discount)
                    .shippingAmount(shipping)
                    .totalAmount(total)
                    .orderDate(orderDateTime)
                    .estimatedDeliveryDate(orderDate.plusDays(ESTIMATED_DELIVERY_DAYS))
                    .build();
            if (coupon != null) {
                order.setCoupon(coupon);
            }
            items.forEach(item -> item.setOrder(order));
            order.setItems(items);
            orderRepository.save(order);

            PaymentMethod method = PaymentMethod.values()[i % 3];
            Payment payment = Payment.builder()
                    .order(order)
                    .user(user)
                    .paymentMethod(method)
                    .amount(total)
                    .status(PaymentStatus.SUCCESS)
                    .transactionId(method == PaymentMethod.CASH_ON_DELIVERY
                            ? null : "TXN-" + UUID.randomUUID().toString().substring(0, 12).toUpperCase())
                    .paidAt(orderDateTime.plusMinutes(5))
                    .build();
            order.setPayment(payment);
            orderRepository.save(order);

            items.forEach(item -> {
                Product product = item.getProduct();
                product.setStockQuantity(Math.max(0, product.getStockQuantity() - item.getQuantity()));
            });
            if (coupon != null) {
                couponRepository.incrementUsedCount(coupon.getId());
            }
            created++;
        }
        log.info("Seeded {} demo orders", created);
    }

    private BigDecimal applyCouponDiscount(Coupon coupon, BigDecimal subtotal) {
        BigDecimal discount = coupon.getDiscountType() == DiscountType.PERCENTAGE
                ? subtotal.multiply(coupon.getDiscountValue())
                        .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP)
                : coupon.getDiscountValue();
        if (coupon.getMaxDiscountAmount() != null
                && discount.compareTo(coupon.getMaxDiscountAmount()) > 0) {
            discount = coupon.getMaxDiscountAmount();
        }
        if (discount.compareTo(subtotal) > 0) {
            discount = subtotal;
        }
        return discount;
    }

    private String randomOrderSuffix() {
        SecureRandom random = new SecureRandom();
        StringBuilder suffix = new StringBuilder(6);
        for (int i = 0; i < 6; i++) {
            suffix.append(ORDER_NUMBER_ALPHABET.charAt(random.nextInt(ORDER_NUMBER_ALPHABET.length())));
        }
        return suffix.toString();
    }

    private void seedReviews(List<User> users, Map<String, Long> productIds) {
        int created = 0;
        for (ReviewSeed seed : REVIEWS) {
            User user = users.get(seed.userIndex() % users.size());
            Long productId = productIds.get(seed.productName());
            if (user == null || productId == null
                    || reviewRepository.existsByUserIdAndProductId(user.getId(), productId)) {
                continue;
            }
            Product product = productRepository.getReferenceById(productId);
            Review review = Review.builder()
                    .user(user)
                    .product(product)
                    .rating(seed.rating())
                    .title(seed.title())
                    .comment(seed.comment())
                    .build();
            reviewRepository.save(review);
            created++;
        }
        log.info("Seeded {} demo reviews", created);
    }

    private static final int ORDERS_SEED_COUNT = 20;

    private record CategorySeed(String name, String description, String imageUrl) {
    }

    private record ProductSeed(String name, String description, String price, String discountPrice,
                               int stock, String imageUrl, String category, boolean featured, int ageInDays) {
    }

    private record CouponSeed(String code, String description, DiscountType discountType,
                              String discountValue, String minimumOrderAmount, String maxDiscountAmount,
                              int usageLimit) {
    }

    private record UserSeed(String firstName, String lastName, String email, String phone,
                            String addressLine1, String city, String state, String postalCode) {
    }

    private record ReviewSeed(int userIndex, String productName, int rating, String title, String comment) {
    }
}
