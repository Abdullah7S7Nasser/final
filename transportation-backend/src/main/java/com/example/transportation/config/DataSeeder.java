package com.example.transportation.config;

import com.example.transportation.model.Route;
import com.example.transportation.model.User;
import com.example.transportation.repository.RouteRepository;
import com.example.transportation.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

        private final UserRepository userRepository;
        private final RouteRepository routeRepository;
        private final PasswordEncoder passwordEncoder;

        @Override
        public void run(String... args) {
                seedUsers();
                seedRoutes();
        }

        private void seedUsers() {
                if (userRepository.count() == 0) {
                        log.info("Seeding default users...");

                        User admin = User.builder()
                                        .username("admin")
                                        .password(passwordEncoder.encode("admin123"))
                                        .email("admin@transportation.com")
                                        .role(User.Role.ADMIN)
                                        .active(true)
                                        .build();
                        userRepository.save(admin);

                        User commuter = User.builder()
                                        .username("user")
                                        .password(passwordEncoder.encode("user123"))
                                        .email("user@transportation.com")
                                        .role(User.Role.COMMUTER)
                                        .active(true)
                                        .build();
                        userRepository.save(commuter);

                        log.info("Default users created: admin/admin123 and user/user123");
                }
        }

        private void seedRoutes() {
                if (routeRepository.count() == 0) {
                        log.info("Seeding default routes with map coordinates...");

                        // Beirut to Tripoli (coastal highway)
                        Route route1 = Route.builder()
                                        .name("Beirut - Tripoli Express")
                                        .origin("Beirut")
                                        .destination("Tripoli")
                                        .originLat(33.8938)
                                        .originLng(35.5018)
                                        .destinationLat(34.4367)
                                        .destinationLng(35.8497)
                                        .stops("Jounieh, Byblos, Batroun")
                                        .stopsCoordinates(
                                                        "[{\"name\":\"Jounieh\",\"lat\":33.9808,\"lng\":35.6178},{\"name\":\"Byblos\",\"lat\":34.1236,\"lng\":35.6512},{\"name\":\"Batroun\",\"lat\":34.2556,\"lng\":35.6589}]")
                                        .schedule("Every 30 minutes from 6:00 AM to 10:00 PM")
                                        .description("Main coastal highway route connecting Beirut to Tripoli")
                                        .active(true)
                                        .build();
                        routeRepository.save(route1);

                        // Beirut to Sidon
                        Route route2 = Route.builder()
                                        .name("Beirut - Sidon")
                                        .origin("Beirut")
                                        .destination("Sidon")
                                        .originLat(33.8938)
                                        .originLng(35.5018)
                                        .destinationLat(33.5633)
                                        .destinationLng(35.3739)
                                        .stops("Khalde, Damour, Jiyeh")
                                        .stopsCoordinates(
                                                        "[{\"name\":\"Khalde\",\"lat\":33.8000,\"lng\":35.4667},{\"name\":\"Damour\",\"lat\":33.7167,\"lng\":35.4500},{\"name\":\"Jiyeh\",\"lat\":33.6667,\"lng\":35.4167}]")
                                        .schedule("Every 20 minutes from 5:30 AM to 11:00 PM")
                                        .description("Southern coastal route from Beirut to Sidon")
                                        .active(true)
                                        .build();
                        routeRepository.save(route2);

                        // Beirut to Zahle (Bekaa)
                        Route route3 = Route.builder()
                                        .name("Beirut - Zahle")
                                        .origin("Beirut")
                                        .destination("Zahle")
                                        .originLat(33.8938)
                                        .originLng(35.5018)
                                        .destinationLat(33.8463)
                                        .destinationLng(35.9019)
                                        .stops("Bhamdoun, Sofar, Chtaura")
                                        .stopsCoordinates(
                                                        "[{\"name\":\"Bhamdoun\",\"lat\":33.8167,\"lng\":35.6500},{\"name\":\"Sofar\",\"lat\":33.8167,\"lng\":35.7167},{\"name\":\"Chtaura\",\"lat\":33.8333,\"lng\":35.8500}]")
                                        .schedule("Every 45 minutes from 6:00 AM to 8:00 PM")
                                        .description("Mountain route to Bekaa Valley via Damascus highway")
                                        .active(true)
                                        .build();
                        routeRepository.save(route3);

                        // Beirut City Bus
                        Route route4 = Route.builder()
                                        .name("Beirut City Bus - Route 1")
                                        .origin("Cola")
                                        .destination("Hamra")
                                        .originLat(33.8747)
                                        .originLng(35.4969)
                                        .destinationLat(33.8969)
                                        .destinationLng(35.4847)
                                        .stops("Verdun, Bliss, AUB")
                                        .stopsCoordinates(
                                                        "[{\"name\":\"Verdun\",\"lat\":33.8833,\"lng\":35.4833},{\"name\":\"Bliss\",\"lat\":33.9000,\"lng\":35.4833},{\"name\":\"AUB\",\"lat\":33.9003,\"lng\":35.4789}]")
                                        .schedule("Every 10 minutes from 6:00 AM to 12:00 AM")
                                        .description("Downtown Beirut circular route")
                                        .active(true)
                                        .build();
                        routeRepository.save(route4);

                        // Tripoli to Byblos
                        Route route5 = Route.builder()
                                        .name("Tripoli - Byblos")
                                        .origin("Tripoli")
                                        .destination("Byblos")
                                        .originLat(34.4367)
                                        .originLng(35.8497)
                                        .destinationLat(34.1236)
                                        .destinationLng(35.6512)
                                        .stops("Chekka, Batroun")
                                        .stopsCoordinates(
                                                        "[{\"name\":\"Chekka\",\"lat\":34.3167,\"lng\":35.7333},{\"name\":\"Batroun\",\"lat\":34.2556,\"lng\":35.6589}]")
                                        .schedule("Every hour from 7:00 AM to 7:00 PM")
                                        .description("Northern coastal route")
                                        .active(true)
                                        .build();
                        routeRepository.save(route5);

                        log.info("Seeded {} default routes with map coordinates", 5);
                }
        }
}
