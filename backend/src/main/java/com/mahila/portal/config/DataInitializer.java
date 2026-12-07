package com.mahila.portal.config;

import com.mahila.portal.entity.*;
import com.mahila.portal.entity.enums.*;
import com.mahila.portal.repository.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

    private final RoleRepository roleRepository;
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;
    private final ShgGroupRepository shgGroupRepository;
    private final ShgMemberRepository shgMemberRepository;
    private final ProductRepository productRepository;
    private final AddressRepository addressRepository;
    private final PasswordEncoder passwordEncoder;
    private final boolean seedDemo;

    public DataInitializer(
            RoleRepository roleRepository,
            CategoryRepository categoryRepository,
            UserRepository userRepository,
            ShgGroupRepository shgGroupRepository,
            ShgMemberRepository shgMemberRepository,
            ProductRepository productRepository,
            AddressRepository addressRepository,
            PasswordEncoder passwordEncoder,
            @Value("${app.seed.demo-data:true}") boolean seedDemo) {
        this.roleRepository = roleRepository;
        this.categoryRepository = categoryRepository;
        this.userRepository = userRepository;
        this.shgGroupRepository = shgGroupRepository;
        this.shgMemberRepository = shgMemberRepository;
        this.productRepository = productRepository;
        this.addressRepository = addressRepository;
        this.passwordEncoder = passwordEncoder;
        this.seedDemo = seedDemo;
    }

    @Override
    @Transactional
    public void run(String... args) {
        Role adminRole = ensureRole(RoleName.ADMIN, "Platform Administrator");
        Role shgRole = ensureRole(RoleName.SHG, "Women Self-Help Group Seller");
        Role customerRole = ensureRole(RoleName.CUSTOMER, "Portal Customer");

        ensureDefaultCategories();

        if (seedDemo && userRepository.count() == 0) {
            seedDemoUsersAndCatalog(adminRole, shgRole, customerRole);
        }
    }

    private Role ensureRole(RoleName name, String description) {
        return roleRepository.findByName(name)
                .orElseGet(() -> roleRepository.save(new Role(name, description)));
    }

    private void ensureDefaultCategories() {
        if (categoryRepository.count() > 0) {
            return;
        }
        List<String[]> defaults = List.of(
                new String[]{"Handicrafts", "हस्तकला वस्तू", "handicrafts", "Traditional rural handicrafts, bamboo baskets, terracotta, and artisan creations", "bi-palette"},
                new String[]{"Homemade Food", "घरगुती खाद्यपदार्थ", "homemade-food", "Authentic Maharashtrian pickles, papads, masalas, laddu, and snacks", "bi-basket"},
                new String[]{"Clothing", "पारंपरिक वस्त्रे", "clothing", "Handloom sarees, cotton kurtas, dupattas, and stitched apparel", "bi-bag-heart"},
                new String[]{"Jewellery", "दागिने व अलंकार", "jewellery", "Handmade oxidized, thread, and traditional Maharashtrian jewellery", "bi-gem"},
                new String[]{"Decorative Items", "सजावटीच्या वस्तू", "decorative-items", "Torans, diyas, wall hangings, and festive handcrafted decor", "bi-stars"},
                new String[]{"Organic Products", "सेंद्रिय उत्पादने", "organic-products", "Chemical-free honey, herbal soaps, cold-pressed oils, and millets", "bi-flower1"},
                new String[]{"Agricultural Products", "कृषी उत्पादने", "agricultural-products", "Farm-fresh grains, pulses, spices, and value-added agro goods", "bi-tree"},
                new String[]{"Handmade Gifts", "हस्तनिर्मित भेटवस्तू", "handmade-gifts", "Curated eco-friendly gift hampers and artisanal souvenir boxes", "bi-gift"},
                new String[]{"Other Products", "इतर उत्पादने", "other-products", "Other quality handmade products by Mahila Bachat Gat", "bi-grid"}
        );
        for (String[] row : defaults) {
            Category c = new Category();
            c.setNameEn(row[0]);
            c.setNameMr(row[1]);
            c.setSlug(row[2]);
            c.setDescription(row[3]);
            c.setIconName(row[4]);
            c.setActive(true);
            categoryRepository.save(c);
        }
    }

    private void seedDemoUsersAndCatalog(Role adminRole, Role shgRole, Role customerRole) {
        String encodedDemoPass = passwordEncoder.encode("Password@123");

        User admin = createUser("Portal Administrator", "admin@mahilaportal.in", "9800000001", encodedDemoPass, adminRole, "en");
        User shgUser1 = createUser("Sunita Deshmukh", "savitribai.shg@mahilaportal.in", "9822001122", encodedDemoPass, shgRole, "mr");
        User shgUser2 = createUser("Kavita Patil", "annapurna.shg@mahilaportal.in", "9822003344", encodedDemoPass, shgRole, "mr");
        User shgUser3 = createUser("Meera Jadhav", "jijau.shg@mahilaportal.in", "9822005566", encodedDemoPass, shgRole, "en");
        User customer1 = createUser("Priya Kulkarni", "priya.customer@mahilaportal.in", "9823007788", encodedDemoPass, customerRole, "en");
        createUser("Rahul Shinde", "rahul.customer@mahilaportal.in", "9823009900", encodedDemoPass, customerRole, "mr");

        ShgGroup shg1 = createShg(shgUser1, "Savitribai Phule Mahila Bachat Gat", "MH-SAT-SHG-2021-0142",
                "Wai", "Wai", "Satara", "412803", "Sunita Deshmukh", "9822001122",
                "Empowering 18 rural women artisans crafting authentic Kolhapuri and Satara handicrafts, bamboo baskets, and handwoven home decor.",
                ShgVerificationStatus.VERIFIED);

        ShgGroup shg2 = createShg(shgUser2, "Annapurna Grameen Mahila Bachat Gat", "MH-KOL-SHG-2020-0891",
                "Panhala", "Panhala", "Kolhapur", "416201", "Kavita Patil", "9822003344",
                "Traditional homemade Maharashtrian masalas, cold-pressed oils, papads, pickles, and organic millet snacks prepared hygienically by 15 women.",
                ShgVerificationStatus.VERIFIED);

        createShg(shgUser3, "Rajmata Jijau Hastakala Bachat Gat", "MH-PAI-SHG-2024-0318",
                "Paithan", "Paithan", "Chhatrapati Sambhajinagar", "431107", "Meera Jadhav", "9822005566",
                "Handloom Paithani dupattas, embroidered potlis, and traditional Maharashtrian jewellery crafted by women weavers.",
                ShgVerificationStatus.PENDING);

        createMember(shg1, "Sunita Deshmukh", "President (अध्यक्षा)", "9822001122", 38, "4521", "Bamboo & Cane Craft");
        createMember(shg1, "Mangal Pawar", "Secretary (सचिवा)", "9822001123", 34, "7812", "Natural Dye Weaving");
        createMember(shg2, "Kavita Patil", "President (अध्यक्षा)", "9822003344", 40, "9120", "Traditional Masala Blending");

        Category handicrafts = categoryRepository.findBySlug("handicrafts").orElseThrow();
        Category food = categoryRepository.findBySlug("homemade-food").orElseThrow();
        Category decor = categoryRepository.findBySlug("decorative-items").orElseThrow();
        Category organic = categoryRepository.findBySlug("organic-products").orElseThrow();
        Category gifts = categoryRepository.findBySlug("handmade-gifts").orElseThrow();
        Category jewellery = categoryRepository.findBySlug("jewellery").orElseThrow();
        Category agro = categoryRepository.findBySlug("agricultural-products").orElseThrow();

        createProduct(shg1, handicrafts, "Handwoven Bamboo Storage Basket Set", "हातविणलेली बांबूची टोपली सेट",
                "Eco-friendly, durable 3-piece bamboo storage basket set handwoven by women artisans of Wai, Satara.",
                new BigDecimal("650.00"), new BigDecimal("549.00"), 25, "Set of 3", true, "/images/products/bamboo-basket.svg");

        createProduct(shg1, decor, "Festive Marigold & Cotton Toran", "झेंडू आणि सुती तोरण",
                "Traditional Maharashtrian doorway toran crafted with hand-braided cotton yarn, wooden beads, and vibrant saffron-green tassels.",
                new BigDecimal("420.00"), new BigDecimal("360.00"), 40, "Piece", true, "/images/products/festive-toran.svg");

        createProduct(shg2, food, "Kolhapuri Kanda Lasun Masala (500g)", "कोल्हापुरी कांदा लसूण मसाला (५०० ग्रॅम)",
                "Authentic sun-dried Kolhapuri Kanda Lasun Masala pounded in small batches without preservatives or artificial colours.",
                new BigDecimal("320.00"), new BigDecimal("285.00"), 60, "500g Pack", true, "/images/products/kolhapuri-masala.svg");

        createProduct(shg2, food, "Homemade Nachni (Ragi) Papad (500g)", "घरगुती नाचणी पापड (५०० ग्रॅम)",
                "Crispy, iron-rich finger millet papads sun-dried in Panhala by Annapurna Mahila Bachat Gat.",
                new BigDecimal("210.00"), null, 45, "500g Pack", false, "/images/products/nachni-papad.svg");

        createProduct(shg2, organic, "Wild Forest Raw Honey (500ml)", "सेंद्रिय रानमधाची बाटली (५०० मिली)",
                "Pure unprocessed multifloral honey ethically harvested from Sahyadri foothills.",
                new BigDecimal("480.00"), new BigDecimal("440.00"), 30, "500ml Bottle", true, "/images/products/forest-honey.svg");

        createProduct(shg1, gifts, "Rural Artisan Eco Gift Hamper", "ग्रामीण हस्तकला इको भेटवस्तू संच",
                "Curated gift box containing a terracotta diya pair, hand-painted bookmark, and woven jute pouch.",
                new BigDecimal("799.00"), new BigDecimal("699.00"), 18, "Gift Box", false, "/images/products/eco-gift-hamper.svg");

        createProduct(shg1, jewellery, "Handcrafted Silk Thread Jhumka Earrings", "रेशमी धाग्याचे झुमके",
                "Lightweight festive jhumka earrings wrapped with vibrant green and saffron silk threads.",
                new BigDecimal("250.00"), new BigDecimal("199.00"), 50, "Pair", false, "/images/products/silk-jhumka.svg");

        createProduct(shg2, agro, "Organic Indrayani Rice (2 kg)", "सेंद्रिय इंद्रायणी तांदूळ (२ किलो)",
                "Aromatic Indrayani rice grown sustainably by women farmers in the Sahyadri belt.",
                new BigDecimal("280.00"), new BigDecimal("260.00"), 80, "2 kg Bag", false, "/images/products/indrayani-rice.svg");

        Address addr = new Address();
        addr.setUser(customer1);
        addr.setRecipientName("Priya Kulkarni");
        addr.setPhone("9823007788");
        addr.setAddressLine1("Flat 402, Sahyadri Residency, Kothrud");
        addr.setVillageOrCity("Pune");
        addr.setTaluka("Haveli");
        addr.setDistrict("Pune");
        addr.setState("Maharashtra");
        addr.setPincode("411038");
        addr.setLandmark("Near Karve Statue");
        addr.setDefaultAddress(true);
        addressRepository.save(addr);
    }

    private User createUser(String fullName, String email, String phone, String passwordHash, Role role, String lang) {
        User u = new User();
        u.setFullName(fullName);
        u.setEmail(email);
        u.setPhone(phone);
        u.setPasswordHash(passwordHash);
        u.setRole(role);
        u.setActive(true);
        u.setPreferredLanguage(lang);
        return userRepository.save(u);
    }

    private ShgGroup createShg(User owner, String name, String regNo, String village, String taluka,
                               String district, String pincode, String contact, String mobile,
                               String description, ShgVerificationStatus status) {
        ShgGroup g = new ShgGroup();
        g.setUser(owner);
        g.setGroupName(name);
        g.setRegistrationNumber(regNo);
        g.setVillage(village);
        g.setTaluka(taluka);
        g.setDistrict(district);
        g.setState("Maharashtra");
        g.setPincode(pincode);
        g.setContactPerson(contact);
        g.setMobileNumber(mobile);
        g.setEmail(owner.getEmail());
        g.setDescription(description);
        g.setVerificationStatus(status);
        if (status == ShgVerificationStatus.VERIFIED) {
            g.setVerifiedAt(LocalDateTime.now());
        }
        return shgGroupRepository.save(g);
    }

    private void createMember(ShgGroup shg, String name, String roleInGroup, String phone, int age, String aadhaarLast4, String skill) {
        ShgMember m = new ShgMember();
        m.setShgGroup(shg);
        m.setFullName(name);
        m.setRoleInGroup(roleInGroup);
        m.setPhone(phone);
        m.setAge(age);
        m.setAadhaarLastFour(aadhaarLast4);
        m.setSkillArea(skill);
        m.setActive(true);
        m.setJoinedDate(LocalDate.now().minusYears(2));
        shgMemberRepository.save(m);
    }

    private void createProduct(ShgGroup shg, Category category, String name, String nameMr, String description,
                               BigDecimal price, BigDecimal discountPrice, int stock, String unit,
                               boolean featured, String imageUrl) {
        Product p = new Product();
        p.setShgGroup(shg);
        p.setCategory(category);
        p.setName(name);
        p.setNameMr(nameMr);
        p.setDescription(description);
        p.setPrice(price);
        p.setDiscountPrice(discountPrice);
        p.setStockQuantity(stock);
        p.setUnit(unit);
        p.setApprovalStatus(ProductApprovalStatus.APPROVED);
        p.setActive(true);
        p.setFeatured(featured);

        ProductImage img = new ProductImage();
        img.setProduct(p);
        img.setImageUrl(imageUrl);
        img.setPrimaryImage(true);
        img.setSortOrder(1);
        p.getImages().add(img);

        productRepository.save(p);
    }
}
