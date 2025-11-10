package com.cosmosboard.gohealth;

import com.cosmosboard.gohealth.entity.Address;
import com.cosmosboard.gohealth.entity.Category;
import com.cosmosboard.gohealth.entity.City;
import com.cosmosboard.gohealth.entity.Company;
import com.cosmosboard.gohealth.entity.Demand;
import com.cosmosboard.gohealth.entity.District;
import com.cosmosboard.gohealth.entity.Employee;
import com.cosmosboard.gohealth.entity.Location;
import com.cosmosboard.gohealth.entity.Offer;
import com.cosmosboard.gohealth.entity.OfferConversation;
import com.cosmosboard.gohealth.entity.Role;
import com.cosmosboard.gohealth.entity.User;
import com.cosmosboard.gohealth.repository.AddressRepository;
import com.cosmosboard.gohealth.repository.CategoryRepository;
import com.cosmosboard.gohealth.repository.CityRepository;
import com.cosmosboard.gohealth.repository.CompanyRepository;
import com.cosmosboard.gohealth.repository.DemandRepository;
import com.cosmosboard.gohealth.repository.DistrictRepository;
import com.cosmosboard.gohealth.repository.EmployeeRepository;
import com.cosmosboard.gohealth.repository.LocationRepository;
import com.cosmosboard.gohealth.repository.OfferConversationRepository;
import com.cosmosboard.gohealth.repository.OfferRepository;
import com.cosmosboard.gohealth.repository.RoleRepository;
import com.cosmosboard.gohealth.repository.UserRepository;
import com.cosmosboard.gohealth.util.AppConstants;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.io.InputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.Month;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Random;

@Service
@Slf4j
@RequiredArgsConstructor
public class Seeder implements CommandLineRunner {
    private static final String NAME = "name";

    private final RoleRepository roleRepository;

    private final PasswordEncoder passwordEncoder;

    private final UserRepository userRepository;

    private final CityRepository cityRepository;

    private final DistrictRepository districtRepository;

    private final CategoryRepository categoryRepository;

    private final AddressRepository addressRepository;

    private final CompanyRepository companyRepository;

    private final LocationRepository locationRepository;

    private final DemandRepository demandRepository;

    private final OfferRepository offerRepository;

    private final OfferConversationRepository offerConversationRepository;

    private final EmployeeRepository employeeRepository;

    private final ObjectMapper objectMapper;

    private final Random randomGenerator = new Random();

    @Value("${spring.jpa.hibernate.ddl-auto}")
    private String ddl;

    @Override
    @Transactional
    public void run(String... args) {
        if ((Objects.equals(ddl, "create") || Objects.equals(ddl, "create-drop")) &&
            (roleRepository.count() < 1 || userRepository.count() < 1 || cityRepository.count() < 1 ||
                districtRepository.count() < 1 || categoryRepository.count() < 1 || addressRepository.count() < 1 ||
                companyRepository.count() < 1 || locationRepository.count() < 1 || demandRepository.count() < 1 ||
                offerRepository.count() < 1 || offerConversationRepository.count() < 1 || employeeRepository.count() < 1)) {
            roleRepository.deleteAll();
            userRepository.deleteAll();
            cityRepository.deleteAll();
            districtRepository.deleteAll();
            categoryRepository.deleteAll();
            addressRepository.deleteAll();
            companyRepository.deleteAll();
            locationRepository.deleteAll();
            demandRepository.deleteAll();
            offerRepository.deleteAll();
            offerConversationRepository.deleteAll();
            employeeRepository.deleteAll();
            log.info("Trying to create dummy data...");
            List<Role> roles = createRoles();
            List<User> users = createUsers(roles);
            List<District> cityAndDistricts = createCityAndDistricts();
            List<Category> categories = createCategories();
            List<Address> addressess = createAddressess(users, cityAndDistricts);
            List<Company> companies = createCompanies(cityAndDistricts, categories);
            createLocations(companies, cityAndDistricts, categories);
            List<Demand> demands = createDemands(users, categories, addressess);
            List<Offer> offers = createOffers(demands, companies);
            createOfferConversations(offers, users);
            List<Employee> employees = createEmployees(users, companies);
            log.info("Dummy data operations successfully.");
        }
    }

    private List<Role> createRoles() {
        List<Role> roleList = new ArrayList<>();
        roleList.add(Role.builder().name(AppConstants.RoleEnum.ADMIN).build());
        roleList.add(Role.builder().name(AppConstants.RoleEnum.USER).build());
        roleList.add(Role.builder().name(AppConstants.RoleEnum.CONSULTANT).build());
        return roleRepository.saveAll(roleList);
    }

    private List<User> createUsers(List<Role> roles ) {
        List<User> userList = new ArrayList<>();
        Role adminRole = roles.get(0);
        Role userRole = roles.get(1);
        Role consultantRole = roles.get(2);

        String encode = passwordEncoder.encode("Secret1.");
        userList.add(User.builder()
                .name("Admin")
                .lastName("Administrator")
                .email("admin@example.com")
                .roles(List.of(userRole, adminRole))
                .password(encode)
                .gender(AppConstants.GenderEnum.MALE)
                .emailActivatedAt(LocalDateTime.now())
                .birthDate(LocalDateTime.of(1999, Month.JANUARY, 1, 12, 34).toLocalDate())
                .gsm("1")
                .title("Title 1")
                .build());
        userList.add(User.builder()
                .name("John")
                .lastName("DOE")
                .email("user@example.com")
                .roles(Collections.singletonList(userRole))
                .password(encode)
                .gender(AppConstants.GenderEnum.FEMALE)
                .emailActivatedAt(LocalDateTime.now())
                .birthDate(LocalDateTime.of(1998, Month.JANUARY, 1, 12, 34).toLocalDate())
                .gsm("2")
                .title("Title 2")
                .build());
        userList.add(User.builder()
                .name("John")
                .lastName("DOE")
                .email("consultant@example.com")
                .roles(Collections.singletonList(consultantRole))
                .password(encode)
                .gender(AppConstants.GenderEnum.MALE)
                .emailActivatedAt(LocalDateTime.now())
                .birthDate(LocalDateTime.of(1997, Month.JANUARY, 1, 12, 34).toLocalDate())
                .gsm("3")
                .title("Title 3")
                .build());
        userList.add(User.builder()
                .name("John2")
                .lastName("DOE2")
                .email("consultant2@example.com")
                .roles(Collections.singletonList(consultantRole))
                .password(encode)
                .gender(AppConstants.GenderEnum.FEMALE)
                .emailActivatedAt(LocalDateTime.now())
                .birthDate(LocalDateTime.of(1996, Month.JANUARY, 1, 12, 34).toLocalDate())
                .gsm("4")
                .title("Title 4")
                .build());
        return userRepository.saveAll(userList);
    }

    private List<District> createCityAndDistricts() {
        List<District> districtList = new ArrayList<>();
        String path = "data/cities.json";
        try {
            Resource resource = new ClassPathResource(path);
            InputStream inputStream = resource.getInputStream();
            JsonNode contextObj = objectMapper.readTree(inputStream);
            for (JsonNode cityObject : contextObj) {
                String cityCode = cityObject.get("code").textValue();
                String cityName = cityObject.get(NAME).textValue();
                JsonNode districts = cityObject.get("districts");
                City city = cityRepository.save(City.builder().name(cityName).code(cityCode).build());
                log.info("Created city: {} - {}...", cityCode, cityName);

                for (JsonNode districtObject : districts) {
                    String districtName = districtObject.get(NAME).textValue();
                    District district = districtRepository.save(District.builder().city(city).name(districtName).build());
                    districtList.add(district);
                    log.info("Creating district: {} for city {}", districtName, cityName);
                }
            }
        } catch (Exception e) {
            log.error("Error: {}", e.getMessage());
            throw new RuntimeException(e.getMessage());
        }
        log.info("Created city and districts.");
        return districtList;
    }

    private List<Category> createCategories() {
        List<Category> categoryList = new ArrayList<>();
        log.info("Creating categories...");
        String path = "data/categories.json";
        try {
            Resource resource = new ClassPathResource(path);
            InputStream inputStream = resource.getInputStream();
            JsonNode contextObj = objectMapper.readTree(inputStream);
            for (JsonNode categoryObject : contextObj) {
                String categoryName = categoryObject.get("name").textValue();
                String categoryDescription = categoryObject.get("description").textValue();
                String categoryContent = categoryObject.get("content").textValue();
                Boolean categoryIsActive = categoryObject.get("isActive").booleanValue();
                Category category = Category.builder()
                        .name(categoryName)
                        .slug(categoryName)
                        .description("Description"+categoryName)
                        .content("Content"+categoryName)
                        .sort(randomGenerator.nextLong())
                        .isActive(randomGenerator.nextBoolean())
                        .description(categoryDescription)
                        .content(categoryContent).isActive(categoryIsActive).build();
                category = categoryRepository.save(category);
                categoryList.add(category);
                log.info("Created category: {}...", category.getName());
            }
        } catch (Exception e) {
            log.error("Error: {}", e.getMessage());
            throw new RuntimeException(e.getMessage());
        }
        log.info("Created categories.");
        return categoryList;
    }

    private List<Address> createAddressess(List<User> userList, List<District> districtList) {
        List<Address> addressList = new ArrayList<>();
        int i = 0;
        for (User user: userList) {
            District district = districtList.get(randomGenerator.nextInt(districtList.size()));
            addressList.add(Address.builder().name("Name"+i).address("Address"+i).user(user).district(district).city(district.getCity()).build());
            i++;
        }
        log.info("Created addresses.");
        return addressRepository.saveAll(addressList);
    }

    private List<Company> createCompanies(List<District> districtList, List<Category> categories) {
        List<Company> companyList = new ArrayList<>();
        District district1 = districtList.get(randomGenerator.nextInt(districtList.size()));
        Company company1 = Company.builder()
                .name("Name1")
                .description("Description1")
                .district(district1)
                .city(district1.getCity())
                .address("Address1")
                .taxOffice("TaxOffice1")
                .taxNumber("TaxNumber1")
                .categories(List.of(categories.get(randomGenerator.nextInt(categories.size()))))
                .build();
        companyList.add(company1);
        District district2 = districtList.get(randomGenerator.nextInt(districtList.size()));
        Company company2 = Company.builder()
                .name("Name2")
                .description("Description2")
                .district(district2)
                .city(district2.getCity())
                .address("Address2")
                .taxOffice("TaxOffice2")
                .taxNumber("TaxNumber2")
                .categories(List.of(categories.get(randomGenerator.nextInt(categories.size()))))
                .build();
        companyList.add(company2);
        log.info("Created Companies.");
        return companyRepository.saveAll(companyList);
    }

    private void createLocations(List<Company> companyList, List<District> districtList, List<Category> categoryList) {
        List<Location> locationList = new ArrayList<>();
        for (Company company: companyList) {
            District district = districtList.get(randomGenerator.nextInt(districtList.size()));
            int fromIndex = randomGenerator.nextInt(categoryList.size() - 2);
            locationList.add(Location.builder()
                    .company(company)
                    .name("Name")
                    .description("Description")
                    .district(district)
                    .city(district.getCity())
                    .categories(categoryList.subList(fromIndex, fromIndex + 2))
                    .isActive(randomGenerator.nextBoolean())
                    .build());
        }
        log.info("Created Locations.");
        locationRepository.saveAll(locationList);
    }

    private List<Demand> createDemands(List<User> userList, List<Category> categoryList, List<Address> addressList) {
        List<Demand> demandList = new ArrayList<>();
        for (User user: userList) {
            if (user.getRoles().stream().anyMatch(r -> "USER".equalsIgnoreCase(r.getName().name()))) {
                Demand demand1 = Demand.builder()
                        .user(user)
                        .category(categoryList.get(randomGenerator.nextInt(categoryList.size())))
                        .address(addressList.get(randomGenerator.nextInt(addressList.size())))
                        .title("Title")
                        .content("Content")
                        .beginDate(LocalDateTime.of(2023, Month.JUNE,1,12,12))
                        .endDate(LocalDateTime.of(2023, Month.DECEMBER,1,12,12))
                        .status(AppConstants.DemandStatusEnum.values()[randomGenerator.nextInt(AppConstants.DemandStatusEnum.values().length)])
                        .statusMessage("StatusMessage")
                        .build();
                demandList.add(demand1);
            }
        }
        log.info("Created Demands.");
        return demandRepository.saveAll(demandList);
    }

    private List<Offer> createOffers(List<Demand> demands, List<Company> companyList) {
        List<Offer> offerList = new ArrayList<>();
        for (Demand demand: demands) {
            Offer offer1 = Offer.builder()
                    .demand(demand)
                    .company(companyList.get(randomGenerator.nextInt(companyList.size())))
                    .price(randomBigDecimal())
                    .transactionAt(LocalDateTime.now())
                    .status(AppConstants.OfferStatusEnum.values()[randomGenerator.nextInt(AppConstants.OfferStatusEnum.values().length)])
                    .build();
            offerList.add(offer1);
        }
        log.info("Created Offers.");
        return offerRepository.saveAll(offerList);
    }

    private void createOfferConversations(List<Offer> offerList, List<User> userList) {
        List<OfferConversation> offerConversationList = new ArrayList<>();
        for (Offer offer: offerList) {
            OfferConversation offerConversation1 = OfferConversation.builder()
                    .offer(offer)
                    .sender(userList.get(randomGenerator.nextInt(userList.size())))
                    .message("Message")
                    .status(AppConstants.OfferConversationStatusEnum.values()[randomGenerator.nextInt(AppConstants.OfferConversationStatusEnum.values().length)])
                    .build();
            OfferConversation offerConversation2 = OfferConversation.builder()
                    .offer(offer)
                    .sender(userList.get(randomGenerator.nextInt(userList.size())))
                    .message("Message")
                    .status(AppConstants.OfferConversationStatusEnum.values()[randomGenerator.nextInt(AppConstants.OfferConversationStatusEnum.values().length)])
                    .build();
            offerConversationList.add(offerConversation1);
            offerConversationList.add(offerConversation2);
        }
        log.info("Created OfferConversations.");
        offerConversationRepository.saveAll(offerConversationList);
    }

    private List<Employee> createEmployees(List<User> userList, List<Company> companyList) {
        List<Employee> employeeList = new ArrayList<>();
        Company company1 = companyList.get(0);
        employeeList.add(Employee.builder().user(userList.get(2)).company(company1).isOwner(true).build());
        employeeList.add(Employee.builder().user(userList.get(3)).company(company1).isOwner(false).build());
        Company company2 = companyList.get(1);
        employeeList.add(Employee.builder().user(userList.get(3)).company(company2).isOwner(true).build());
        employeeList.add(Employee.builder().user(userList.get(2)).company(company2).isOwner(false).build());
        log.info("Created Employees.");
        return employeeRepository.saveAll(employeeList);
    }

    private BigDecimal randomBigDecimal() {
        BigDecimal max = new BigDecimal("100.0");
        return BigDecimal.valueOf(Math.random()).divide(max, RoundingMode.CEILING);
    }
}