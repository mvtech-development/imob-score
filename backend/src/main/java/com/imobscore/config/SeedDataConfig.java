package com.imobscore.config;

import com.imobscore.entity.Agency;
import com.imobscore.entity.Broker;
import com.imobscore.entity.BrokerAccountType;
import com.imobscore.entity.QualificationLink;
import com.imobscore.repository.AgencyRepository;
import com.imobscore.repository.BrokerRepository;
import com.imobscore.repository.QualificationLinkRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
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
            agency.setCity("Sao Paulo");
            agency = agencyRepository.save(agency);

            BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
            Broker broker = new Broker();
            broker.setName("Carla Vendas");
            broker.setSlug("carla-vendas");
            broker.setAgency(agency);
            broker.setPhone("11999990000");
            broker.setCity("Sao Paulo");
            broker.setEmail("carla@imobprime.com");
            broker.setPasswordHash(encoder.encode("123456"));
            broker.setAccountType(BrokerAccountType.AGENCY);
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
