package com.imobscore.config;

import com.imobscore.entity.Agency;
import com.imobscore.entity.Broker;
import com.imobscore.entity.QualificationLink;
import com.imobscore.repository.AgencyRepository;
import com.imobscore.repository.BrokerRepository;
import com.imobscore.repository.QualificationLinkRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;

@Configuration
@ConditionalOnProperty(value = "app.seed.enabled", havingValue = "true")
public class SeedDataConfig {

    @Bean
    CommandLineRunner seed(AgencyRepository agencyRepository,
                           BrokerRepository brokerRepository,
                           QualificationLinkRepository linkRepository) {
        return args -> {
            if (agencyRepository.count() > 0) {
                return;
            }

            Agency agency = new Agency();
            agency.setName("Imob Prime");
            agency.setSlug("imob-prime");
            agency = agencyRepository.save(agency);

            Broker broker = new Broker();
            broker.setName("Carla Vendas");
            broker.setSlug("carla-vendas");
            broker.setAgency(agency);
            broker = brokerRepository.save(broker);

            QualificationLink link = new QualificationLink();
            link.setAgency(agency);
            link.setBroker(broker);
            link.setSlug("imob-prime-carla");
            link.setActive(true);
            linkRepository.save(link);
        };
    }
}
