package com.toursphere.config;

import com.toursphere.activity.Activity;
import com.toursphere.activity.ActivityRepository;
import com.toursphere.analytics.CrowdingLevel;
import com.toursphere.analytics.DestinationCapacity;
import com.toursphere.analytics.DestinationCapacityRepository;
import com.toursphere.analytics.SustainabilityMetric;
import com.toursphere.analytics.SustainabilityMetricRepository;
import com.toursphere.analytics.VisitorMetric;
import com.toursphere.analytics.VisitorMetricRepository;
import com.toursphere.business.Accommodation;
import com.toursphere.business.BusinessService;
import com.toursphere.business.BusinessType;
import com.toursphere.business.TourismBusiness;
import com.toursphere.business.TourismBusinessRepository;
import com.toursphere.business.VerificationStatus;
import com.toursphere.destination.Attraction;
import com.toursphere.destination.Destination;
import com.toursphere.destination.DestinationCategory;
import com.toursphere.destination.DestinationCategoryRepository;
import com.toursphere.destination.DestinationFacility;
import com.toursphere.destination.DestinationImage;
import com.toursphere.destination.DestinationRepository;
import com.toursphere.event.EventStatus;
import com.toursphere.event.TourismEvent;
import com.toursphere.event.TourismEventRepository;
import com.toursphere.guide.Guide;
import com.toursphere.guide.GuideAvailability;
import com.toursphere.guide.GuideAvailabilityRepository;
import com.toursphere.guide.GuideRepository;
import com.toursphere.review.Review;
import com.toursphere.review.ReviewRepository;
import com.toursphere.review.ReviewTargetType;
import com.toursphere.user.Role;
import com.toursphere.user.User;
import com.toursphere.user.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Random;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Seeds a clearly-labelled sample dataset so the platform is usable on first run.
 * All visitor and sustainability metrics are flagged as simulated / estimated.
 */
@Component
@ConditionalOnProperty(name = "toursphere.seed.enabled", havingValue = "true", matchIfMissing = true)
public class DataSeeder implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final UserRepository userRepository;
    private final DestinationCategoryRepository categoryRepository;
    private final DestinationRepository destinationRepository;
    private final TourismBusinessRepository businessRepository;
    private final GuideRepository guideRepository;
    private final GuideAvailabilityRepository guideAvailabilityRepository;
    private final ActivityRepository activityRepository;
    private final TourismEventRepository eventRepository;
    private final VisitorMetricRepository visitorMetricRepository;
    private final DestinationCapacityRepository capacityRepository;
    private final SustainabilityMetricRepository sustainabilityRepository;
    private final ReviewRepository reviewRepository;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(UserRepository userRepository,
                      DestinationCategoryRepository categoryRepository,
                      DestinationRepository destinationRepository,
                      TourismBusinessRepository businessRepository,
                      GuideRepository guideRepository,
                      GuideAvailabilityRepository guideAvailabilityRepository,
                      ActivityRepository activityRepository,
                      TourismEventRepository eventRepository,
                      VisitorMetricRepository visitorMetricRepository,
                      DestinationCapacityRepository capacityRepository,
                      SustainabilityMetricRepository sustainabilityRepository,
                      ReviewRepository reviewRepository,
                      PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.categoryRepository = categoryRepository;
        this.destinationRepository = destinationRepository;
        this.businessRepository = businessRepository;
        this.guideRepository = guideRepository;
        this.guideAvailabilityRepository = guideAvailabilityRepository;
        this.activityRepository = activityRepository;
        this.eventRepository = eventRepository;
        this.visitorMetricRepository = visitorMetricRepository;
        this.capacityRepository = capacityRepository;
        this.sustainabilityRepository = sustainabilityRepository;
        this.reviewRepository = reviewRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (destinationRepository.count() > 0) {
            log.info("TourSphere sample data already present; skipping seeding.");
            return;
        }
        log.info("Seeding TourSphere sample dataset (visitor and sustainability data is simulated/estimated)...");

        User admin = user("admin@toursphere.local", "Admin@12345", "Platform Administrator", EnumSet.of(Role.ADMIN));
        User authority = user("authority@toursphere.local", "Authority@12345", "Tourism Authority Officer",
                EnumSet.of(Role.TOURISM_AUTHORITY, Role.DESTINATION_MANAGER));
        User manager = user("manager@toursphere.local", "Manager@12345", "Destination Manager",
                EnumSet.of(Role.DESTINATION_MANAGER));
        User owner = user("business@toursphere.local", "Business@12345", "Local Business Owner",
                EnumSet.of(Role.BUSINESS_OWNER));
        User guideUser1 = user("guide1@toursphere.local", "Guide@12345", "Aria Fischer",
                EnumSet.of(Role.GUIDE));
        User guideUser2 = user("guide2@toursphere.local", "Guide@12345", "Kenji Watanabe",
                EnumSet.of(Role.GUIDE));
        User visitor = user("visitor@toursphere.local", "Visitor@12345", "Sam Traveler",
                EnumSet.of(Role.VISITOR));
        User visitor2 = user("visitor2@toursphere.local", "Visitor@12345", "Priya Wanderer",
                EnumSet.of(Role.VISITOR));
        User visitor3 = user("visitor3@toursphere.local", "Visitor@12345", "Diego Nomad",
                EnumSet.of(Role.VISITOR));

        DestinationCategory coastal = category("Coastal", "Sun, sea and shoreline escapes", "waves");
        DestinationCategory heritage = category("Heritage", "Historic towns and cultural treasures", "landmark");
        DestinationCategory nature = category("Nature", "National parks and wild landscapes", "trees");
        DestinationCategory cultural = category("Cultural", "Living cultures and local traditions", "sparkles");
        DestinationCategory mountain = category("Mountain", "Highlands, peaks and alpine trails", "mountain");

        Destination santorini = destination("Santorini Caldera", "santorini-caldera",
                "Whitewashed villages perched on volcanic cliffs above the Aegean Sea.",
                "A famous caldera destination known for sunset viewpoints, cliffside villages and volcanic beaches.",
                "Santorini was shaped by a massive Bronze Age eruption, leaving the iconic caldera that defines the island today.",
                36.3932, 25.4615, "Oia, Santorini", "South Aegean", "Greece", coastal,
                "Spring, Autumn", true, "https://picsum.photos/seed/santorini/1200/800");
        addFacilities(santorini, "Visitor Center", "Restrooms", "Accessible Viewpoints", "Local Guides");
        addAttractions(santorini, "Oia Sunset Point", "Caldera Trail", "Red Beach", "Ancient Akrotiri");

        Destination kyoto = destination("Kyoto Gion District", "kyoto-gion",
                "Traditional wooden machiya, tea houses and lantern-lit lanes.",
                "A heritage district celebrated for geisha culture, temples and seasonal cherry blossoms.",
                "Gion developed as a entertainment district during the Edo period and remains a centre of traditional arts.",
                35.0037, 135.7788, "Gion, Kyoto", "Kansai", "Japan", heritage,
                "Spring, Autumn", true, "https://picsum.photos/seed/kyoto/1200/800");
        addFacilities(kyoto, "Information Desk", "Restrooms", "Wheelchair Routes", "Tea Houses");
        addAttractions(kyoto, "Kiyomizu-dera", "Gion Corner", "Philosopher's Path", "Yasaka Shrine");

        Destination banff = destination("Banff National Park", "banff-national-park",
                "Turquoise lakes, glacier peaks and wildlife in the Canadian Rockies.",
                "Canada's oldest national park with alpine trails, lakes and mountain towns.",
                "Established in 1885, Banff pioneered Canada's national park system.",
                51.4968, -115.9281, "Banff, Alberta", "Alberta", "Canada", nature,
                "Summer", true, "https://picsum.photos/seed/banff/1200/800");
        addFacilities(banff, "Visitor Center", "Shuttle Service", "Accessible Trails", "Campgrounds");
        addAttractions(banff, "Lake Louise", "Moraine Lake", "Sulphur Mountain Gondola", "Johnston Canyon");

        Destination marrakech = destination("Marrakech Medina", "marrakech-medina",
                "A labyrinth of souks, riads and spice-scented squares.",
                "A vibrant cultural medina with markets, palaces and gardens.",
                "Founded in 1070, Marrakech's medina is a UNESCO World Heritage site.",
                31.6295, -7.9811, "Medina, Marrakech", "Marrakech-Safi", "Morocco", cultural,
                "Spring, Autumn", false, "https://picsum.photos/seed/marrakech/1200/800");
        addFacilities(marrakech, "Guide Services", "Restrooms", "Accessible Entrances", "Local Markets");
        addAttractions(marrakech, "Jemaa el-Fnaa", "Majorelle Garden", "Bahia Palace", "Souks");

        Destination amalfi = destination("Amalfi Coast", "amalfi-coast",
                "Cliffside towns, lemon groves and Mediterranean coves.",
                "A dramatic coastline of pastel villages connected by winding coastal roads.",
                "Amalfi was a powerful maritime republic in the Middle Ages.",
                40.6340, 14.6027, "Amalfi, Campania", "Campania", "Italy", coastal,
                "Spring, Summer", true, "https://picsum.photos/seed/amalfi/1200/800");
        addFacilities(amalfi, "Ferry Terminal", "Accessible Beaches", "Tourist Office", "Guided Boat Tours");
        addAttractions(amalfi, "Positano Beach", "Path of the Gods", "Ravello Villas", "Emerald Grotto");

        Destination drakensberg = destination("Drakensberg Highlands", "drakensberg-highlands",
                "Dramatic escarpments, rock art and mountain trails.",
                "A mountain region with hiking, San rock art and sweeping valley views.",
                "The Drakensberg range holds thousands of San rock art sites.",
                -29.5000, 29.2000, "uKhahlamba, KwaZulu-Natal", "KwaZulu-Natal", "South Africa", mountain,
                "Autumn, Winter", false, "https://picsum.photos/seed/drakensberg/1200/800");
        addFacilities(drakensberg, "Mountain Lodge", "Guided Hikes", "Rest Camps", "Visitor Information");
        addAttractions(drakensberg, "Cathedral Peak", "Tugela Falls", "San Rock Art Caves", "Sani Pass");

        Destination reykjavik = destination("Reykjavik & Golden Circle", "reykjavik-golden-circle",
                "Geothermal wonders, waterfalls and Nordic city culture.",
                "A gateway to Iceland's geothermal landscapes, waterfalls and geysers.",
                "Reykjavik is the world's northernmost capital of a sovereign state.",
                64.1466, -21.9426, "Reykjavik", "Capital Region", "Iceland", nature,
                "Summer", true, "https://picsum.photos/seed/reykjavik/1200/800");
        addFacilities(reykjavik, "Tourist Info", "Geothermal Pools", "Accessible Tours", "Shuttle Transfers");
        addAttractions(reykjavik, "Thingvellir National Park", "Gullfoss", "Geysir", "Blue Lagoon");

        Destination hoian = destination("Hoi An Ancient Town", "hoi-an-ancient-town",
                "Lantern-lit streets, tailors and riverside markets.",
                "A preserved trading port with colourful lanterns and riverside charm.",
                "Hoi An flourished as a Southeast Asian trading port from the 15th to 19th centuries.",
                15.8801, 108.3380, "Hoi An, Quang Nam", "Quang Nam", "Vietnam", heritage,
                "Spring", false, "https://picsum.photos/seed/hoian/1200/800");
        addFacilities(hoian, "Visitor Center", "Bicycle Rentals", "Accessible Streets", "Local Guides");
        addAttractions(hoian, "Japanese Covered Bridge", "Night Market", "An Bang Beach", "Tra Que Village");

        List<Destination> allDestinations = List.of(santorini, kyoto, banff, marrakech, amalfi,
                drakensberg, reykjavik, hoian);

        // Businesses
        TourismBusiness hotel = business(owner, "Caldera View Boutique Hotel", BusinessType.HOTEL,
                "A boutique hotel overlooking the caldera with 24 rooms and a rooftop pool.",
                "https://picsum.photos/seed/caldera-hotel/1200/800", santorini, 36.3945, 25.4590);
        hotel.addService(BusinessService.builder().name("Caldera Sunset Suite")
                .description("Suite with private terrace and caldera view.")
                .category("ROOM").priceAmount(new BigDecimal("320.00")).currency("EUR")
                .durationMinutes(null).capacity(2).available(true)
                .latitude(36.3945).longitude(25.4590)
                .imageUrl("https://picsum.photos/seed/caldera-suite/800/600").build());
        hotel.addAccommodation(Accommodation.builder().name("Caldera Sunset Suite").roomType("Suite")
                .maxGuests(2).pricePerNight(new BigDecimal("320.00")).currency("EUR").totalRooms(6)
                .amenities("Private terrace,Sea view,Breakfast,Wi-Fi").available(true).build());
        hotel.addAccommodation(Accommodation.builder().name("Garden Double").roomType("Double")
                .maxGuests(2).pricePerNight(new BigDecimal("180.00")).currency("EUR").totalRooms(18)
                .amenities("Garden view,Breakfast,Wi-Fi").available(true).build());
        businessRepository.save(hotel);

        TourismBusiness agency = business(owner, "Aegean Routes Travel", BusinessType.TRAVEL_AGENCY,
                "Locally run agency specialising in island hopping and cultural tours.",
                "https://picsum.photos/seed/aegean-agency/1200/800", santorini, 36.4, 25.45);
        agency.addService(BusinessService.builder().name("Island Sunset Sailing")
                .description("Half-day sailing tour around the caldera with a local skipper.")
                .category("TOUR").priceAmount(new BigDecimal("95.00")).currency("EUR")
                .durationMinutes(240).capacity(12).available(true)
                .latitude(36.39).longitude(25.43)
                .imageUrl("https://picsum.photos/seed/sailing/800/600").build());
        businessRepository.save(agency);

        TourismBusiness operator = business(owner, "Kyoto Culture Walks", BusinessType.TOUR_OPERATOR,
                "Small-group walking tours through Kyoto's historic districts.",
                "https://picsum.photos/seed/kyoto-walks/1200/800", kyoto, 35.003, 135.778);
        operator.addService(BusinessService.builder().name("Gion Evening Walk")
                .description("Guided evening walk through Gion's lantern-lit lanes.")
                .category("TOUR").priceAmount(new BigDecimal("45.00")).currency("USD")
                .durationMinutes(120).capacity(10).available(true)
                .latitude(35.003).longitude(135.778)
                .imageUrl("https://picsum.photos/seed/gion-walk/800/600").build());
        businessRepository.save(operator);

        // Guides
        Guide guide1 = guide(guideUser1, "Aria Fischer", "Certified guide specialised in Aegean history and sailing.",
                "English,Greek,German", "History,Sailing,Photography", new BigDecimal("40.00"), "EUR", 9,
                santorini, "https://picsum.photos/seed/guide-aria/400/400");
        Guide guide2 = guide(guideUser2, "Kenji Watanabe", "Licensed Kyoto guide focused on temples and food culture.",
                "English,Japanese", "Culture,Food,Temples", new BigDecimal("35.00"), "USD", 12,
                kyoto, "https://picsum.photos/seed/guide-kenji/400/400");
        for (int i = 1; i <= 10; i++) {
            availability(guide1, LocalDate.now().plusDays(i));
            availability(guide2, LocalDate.now().plusDays(i));
        }

        // Activities
        activity(santorini, hotel, "Caldera Kayak Tour", "Paddle along the volcanic caldera at sunrise.",
                "Water", 180, new BigDecimal("60.00"), "EUR", "Moderate",
                "https://picsum.photos/seed/kayak/800/600");
        activity(santorini, null, "Volcano Hike", "Walk the active volcanic island of Nea Kameni.",
                "Hiking", 150, new BigDecimal("25.00"), "EUR", "Easy",
                "https://picsum.photos/seed/volcano/800/600");
        activity(kyoto, operator, "Tea Ceremony Workshop", "Learn the traditions of Japanese tea ceremony.",
                "Culture", 90, new BigDecimal("40.00"), "USD", "Easy",
                "https://picsum.photos/seed/tea/800/600");
        activity(banff, null, "Lake Louise Canoeing", "Glide across turquoise glacier-fed waters.",
                "Water", 120, new BigDecimal("70.00"), "CAD", "Easy",
                "https://picsum.photos/seed/canoe/800/600");
        activity(marrakech, null, "Souk Food Tour", "Taste your way through Marrakech's souks.",
                "Food", 180, new BigDecimal("35.00"), "USD", "Easy",
                "https://picsum.photos/seed/souk-food/800/600");
        activity(amalfi, null, "Path of the Gods Hike", "Coastal ridge hike with panoramic views.",
                "Hiking", 240, new BigDecimal("0.00"), "EUR", "Hard",
                "https://picsum.photos/seed/path-gods/800/600");
        activity(reykjavik, null, "Golden Circle Day Tour", "Geysers, waterfalls and national park in one day.",
                "Sightseeing", 480, new BigDecimal("89.00"), "EUR", "Easy",
                "https://picsum.photos/seed/golden-circle/800/600");
        activity(hoian, null, "Lantern Making Class", "Craft your own traditional Hoi An lantern.",
                "Craft", 120, new BigDecimal("18.00"), "USD", "Easy",
                "https://picsum.photos/seed/lantern/800/600");

        // Events
        event("Santorini Sunset Festival", "An evening of local music and food at caldera viewpoints.",
                santorini, agency, "Oia Amphitheatre", 36.4618, 25.3753,
                LocalDate.now().plusDays(20), LocalDate.now().plusDays(22), 300,
                new BigDecimal("20.00"), "EUR", "Festival", EventStatus.PUBLISHED,
                "https://picsum.photos/seed/sunset-festival/1200/800");
        event("Kyoto Cherry Blossom Walks", "Guided blossom walks through historic districts.",
                kyoto, operator, "Maruyama Park", 35.0037, 135.7788,
                LocalDate.now().plusDays(45), LocalDate.now().plusDays(50), 150,
                new BigDecimal("0.00"), "USD", "Cultural", EventStatus.PUBLISHED,
                "https://picsum.photos/seed/blossom/1200/800");
        event("Banff Mountain Film Night", "Outdoor adventure films under the stars.",
                banff, null, "Banff Centre", 51.1784, -115.5708,
                LocalDate.now().plusDays(10), LocalDate.now().plusDays(10), 200,
                new BigDecimal("15.00"), "CAD", "Film", EventStatus.PUBLISHED,
                "https://picsum.photos/seed/film-night/1200/800");
        event("Marrakech Spice Market Fair", "A celebration of Moroccan spices and cuisine.",
                marrakech, null, "Jemaa el-Fnaa", 31.6258, -7.9891,
                LocalDate.now().plusDays(30), LocalDate.now().plusDays(33), 500,
                new BigDecimal("0.00"), "USD", "Market", EventStatus.PUBLISHED,
                "https://picsum.photos/seed/spice-fair/1200/800");
        event("Hoi An Lantern Festival", "Monthly full-moon lantern release on the river.",
                hoian, null, "Hoi An Riverside", 15.8801, 108.3380,
                LocalDate.now().plusDays(15), LocalDate.now().plusDays(15), 400,
                new BigDecimal("5.00"), "USD", "Festival", EventStatus.PUBLISHED,
                "https://picsum.photos/seed/lantern-festival/1200/800");

        // Simulated visitor metrics + capacity + sustainability
        Random random = new Random(42);
        for (Destination d : allDestinations) {
            int base = 300 + random.nextInt(400);
            for (int i = 29; i >= 0; i--) {
                LocalDate date = LocalDate.now().minusDays(i);
                int weekendBoost = (date.getDayOfWeek().getValue() >= 6) ? 180 : 0;
                int visitors = base + weekendBoost + random.nextInt(120);
                visitorMetricRepository.save(VisitorMetric.builder()
                        .destination(d).metricDate(date).visitorCount(visitors)
                        .simulated(true).source("simulated-seed")
                        .occupancyEstimate(Math.round(visitors / 50.0) / 100.0).build());
            }
            int last = base + random.nextInt(120);
            int capacityUnits = 4000 + random.nextInt(4000);
            double util = Math.round((last * 10000.0) / capacityUnits) / 100.0;
            capacityRepository.save(DestinationCapacity.builder()
                    .destination(d).dailyCapacity(capacityUnits).currentOccupancy(last)
                    .thresholdPct(85).crowdingLevel(crowding(util)).build());
            sustainabilityRepository.save(SustainabilityMetric.builder()
                    .destination(d).metricDate(LocalDate.now())
                    .visitorDistributionIndex(round2(0.4 + random.nextDouble() * 0.5))
                    .capacityUtilizationPct(util)
                    .seasonalPressureIndex(round2(0.3 + random.nextDouble() * 0.6))
                    .publicFacilityUtilizationPct(round2(0.3 + random.nextDouble() * 0.6))
                    .localBusinessParticipationPct(round2(0.4 + random.nextDouble() * 0.5))
                    .estimated(true)
                    .notes("Estimated indicators derived from simulated visitor flows (sample data).")
                    .build());
        }

        // Reviews
        seedReviews(List.of(visitor, visitor2, visitor3), allDestinations, hotel, guide1, guide2);

        log.info("TourSphere sample data seeded. Demo accounts: admin@toursphere.local / Admin@12345, "
                + "authority@toursphere.local / Authority@12345, business@toursphere.local / Business@12345, "
                + "guide1@toursphere.local / Guide@12345, visitor@toursphere.local / Visitor@12345");
    }

    private void seedReviews(List<User> visitors, List<Destination> destinations,
                             TourismBusiness hotel, Guide guide1, Guide guide2) {
        String[] comments = {
                "Beautiful and well organised, would visit again.",
                "Stunning views and friendly locals.",
                "A memorable experience with great food.",
                "Crowded at peak times but worth it.",
                "Excellent guides and accessible facilities."
        };
        for (int i = 0; i < destinations.size(); i++) {
            Destination d = destinations.get(i);
            User reviewer = visitors.get(i % visitors.size());
            int rating = 4 + (i % 2);
            reviewRepository.save(Review.builder().user(reviewer).targetType(ReviewTargetType.DESTINATION)
                    .targetId(d.getId()).rating(rating).title("Wonderful destination")
                    .comment(comments[i % comments.length]).build());
            d.setAverageRating((double) rating);
            d.setRatingCount(1);
            destinationRepository.save(d);
        }
        reviewRepository.save(Review.builder().user(visitors.get(0)).targetType(ReviewTargetType.BUSINESS)
                .targetId(hotel.getId()).rating(5).title("Excellent stay")
                .comment("Boutique hotel with an unbeatable caldera view.").build());
        hotel.setAverageRating(5.0);
        hotel.setRatingCount(1);
        businessRepository.save(hotel);
        reviewRepository.save(Review.builder().user(visitors.get(1)).targetType(ReviewTargetType.GUIDE)
                .targetId(guide1.getId()).rating(5).title("Fantastic guide")
                .comment("Aria knows every corner of the island.").build());
        guide1.setAverageRating(5.0);
        guide1.setRatingCount(1);
        guideRepository.save(guide1);
        reviewRepository.save(Review.builder().user(visitors.get(2)).targetType(ReviewTargetType.GUIDE)
                .targetId(guide2.getId()).rating(5).title("Patient and knowledgeable")
                .comment("Kenji made the temples come alive.").build());
        guide2.setAverageRating(5.0);
        guide2.setRatingCount(1);
        guideRepository.save(guide2);
    }

    private User user(String email, String password, String name, EnumSet<Role> roles) {
        return userRepository.save(User.builder()
                .email(email)
                .passwordHash(passwordEncoder.encode(password))
                .fullName(name)
                .enabled(true)
                .roles(roles)
                .build());
    }

    private DestinationCategory category(String name, String description, String icon) {
        return categoryRepository.save(DestinationCategory.builder()
                .name(name).slug(slug(name)).description(description).icon(icon).build());
    }

    private Destination destination(String name, String slug, String summary, String description,
                                    String history, double lat, double lng, String address, String region,
                                    String country, DestinationCategory category, String bestSeason,
                                    boolean featured, String heroImage) {
        Destination d = Destination.builder()
                .name(name).slug(slug).summary(summary).description(description).history(history)
                .latitude(lat).longitude(lng).address(address).region(region).country(country)
                .category(category).bestSeason(bestSeason).featured(featured).active(true).sampleData(true)
                .heroImageUrl(heroImage)
                .operatingHours("Open daily, hours vary by season")
                .accessibilityInfo("Step-free access available at main entrances; some historic lanes are uneven.")
                .seasonalInfo("Peak season " + bestSeason + "; off-season offers fewer crowds.")
                .build();
        for (int i = 1; i <= 3; i++) {
            d.addImage(DestinationImage.builder()
                    .destination(d)
                    .url("https://picsum.photos/seed/" + slug + "-" + i + "/1200/800")
                    .caption(name + " gallery image " + i)
                    .sortOrder(i)
                    .build());
        }
        return destinationRepository.save(d);
    }

    private void addFacilities(Destination d, String... names) {
        for (String name : names) {
            d.addFacility(DestinationFacility.builder()
                    .destination(d).name(name)
                    .type("General")
                    .description("Sample facility data")
                    .wheelchairAccessible(true)
                    .build());
        }
        destinationRepository.save(d);
    }

    private void addAttractions(Destination d, String... names) {
        for (String name : names) {
            d.addAttraction(Attraction.builder()
                    .destination(d).name(name)
                    .description("Sample attraction data for " + name + ".")
                    .category("Attraction")
                    .latitude(d.getLatitude()).longitude(d.getLongitude())
                    .entryFee(BigDecimal.ZERO).familyFriendly(true)
                    .build());
        }
        destinationRepository.save(d);
    }

    private TourismBusiness business(User owner, String name, BusinessType type, String description,
                                     String heroImage, Destination destination, double lat, double lng) {
        return businessRepository.save(TourismBusiness.builder()
                .owner(owner).name(name).type(type).description(description)
                .email("contact@" + slug(name) + ".sample").phone("+1-000-000-0000")
                .website("https://example.com/" + slug(name))
                .address("Sample address").latitude(lat).longitude(lng)
                .destination(destination).verificationStatus(VerificationStatus.VERIFIED)
                .active(true).heroImageUrl(heroImage)
                .averageRating(0.0).ratingCount(0)
                .build());
    }

    private Guide guide(User user, String name, String bio, String languages, String specializations,
                        BigDecimal rate, String currency, int years, Destination destination, String photo) {
        return guideRepository.save(Guide.builder()
                .user(user).displayName(name).bio(bio).languages(languages)
                .specializations(specializations).hourlyRate(rate).currency(currency)
                .yearsExperience(years).destination(destination)
                .verificationStatus(VerificationStatus.VERIFIED).available(true)
                .averageRating(0.0).ratingCount(0).photoUrl(photo)
                .build());
    }

    private void availability(Guide guide, LocalDate date) {
        guideAvailabilityRepository.save(GuideAvailability.builder()
                .guide(guide).availableDate(date)
                .startTime(java.time.LocalTime.of(9, 0)).endTime(java.time.LocalTime.of(17, 0))
                .available(true).note("Sample availability")
                .build());
    }

    private void activity(Destination destination, TourismBusiness business, String name, String description,
                          String category, int duration, BigDecimal price, String currency,
                          String difficulty, String image) {
        activityRepository.save(Activity.builder()
                .destination(destination).business(business).name(name).description(description)
                .category(category).durationMinutes(duration).priceAmount(price).currency(currency)
                .latitude(destination.getLatitude()).longitude(destination.getLongitude())
                .difficulty(difficulty).active(true).imageUrl(image)
                .build());
    }

    private void event(String name, String description, Destination destination, TourismBusiness organizer,
                       String venue, double lat, double lng, LocalDate start, LocalDate end, int capacity,
                       BigDecimal price, String currency, String category, EventStatus status, String image) {
        eventRepository.save(TourismEvent.builder()
                .name(name).description(description).destination(destination).organizer(organizer)
                .venueName(venue).latitude(lat).longitude(lng).startDate(start).endDate(end)
                .startTime(java.time.LocalTime.of(18, 0)).endTime(java.time.LocalTime.of(22, 0))
                .capacity(capacity).bookedCount(0).ticketPrice(price).currency(currency)
                .category(category).status(status).heroImageUrl(image)
                .build());
    }

    private CrowdingLevel crowding(double util) {
        if (util < 40) return CrowdingLevel.LOW;
        if (util < 70) return CrowdingLevel.MODERATE;
        if (util < 90) return CrowdingLevel.HIGH;
        return CrowdingLevel.CRITICAL;
    }

    private double round2(double v) {
        return Math.round(v * 100.0) / 100.0;
    }

    private static String slug(String input) {
        return input.toLowerCase().replaceAll("[^a-z0-9]+", "-").replaceAll("(^-|-$)", "");
    }
}
