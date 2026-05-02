package com.smartcourier.admin.config;

import com.smartcourier.admin.entity.Hub;
import com.smartcourier.admin.repository.HubRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner adminSeedData(HubRepository hubRepository) {
        return args -> {
            if (hubRepository.count() == 0) {
                hubRepository.save(Hub.builder().name("Delhi Central Hub").city("Delhi").state("Delhi").managerName("Aarav Singh").active(true).build());
                hubRepository.save(Hub.builder().name("Mumbai West Hub").city("Mumbai").state("Maharashtra").managerName("Riya Shah").active(true).build());
                hubRepository.save(Hub.builder().name("Bengaluru Tech Hub").city("Bengaluru").state("Karnataka").managerName("Kabir Rao").active(true).build());
            }
        };
    }
}
