package com.imobscore.service;

import com.imobscore.dto.AuthLoginRequest;
import com.imobscore.dto.AuthResponse;
import com.imobscore.dto.AuthSignupRequest;
import com.imobscore.dto.CreateBrokerRequest;
import com.imobscore.dto.CreateBrokerResponse;
import com.imobscore.dto.PublicAgencyOptionResponse;
import com.imobscore.entity.Agency;
import com.imobscore.entity.AuthToken;
import com.imobscore.entity.Broker;
import com.imobscore.entity.BrokerAccountType;
import com.imobscore.entity.QualificationLink;
import com.imobscore.repository.AgencyRepository;
import com.imobscore.repository.AuthTokenRepository;
import com.imobscore.repository.BrokerRepository;
import com.imobscore.repository.QualificationLinkRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
public class AuthService {

    private static final int TOKEN_DAYS = 30;
    private static final BigDecimal DEFAULT_FINANCING_ANNUAL_INTEREST_RATE = new BigDecimal("0.12");
    private static final int DEFAULT_SERASA_LOW_SCORE_THRESHOLD = 400;

    private final AgencyRepository agencyRepository;
    private final BrokerRepository brokerRepository;
    private final QualificationLinkRepository qualificationLinkRepository;
    private final AuthTokenRepository authTokenRepository;
    private final SlugService slugService;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public AuthService(AgencyRepository agencyRepository,
                       BrokerRepository brokerRepository,
                       QualificationLinkRepository qualificationLinkRepository,
                       AuthTokenRepository authTokenRepository,
                       SlugService slugService) {
        this.agencyRepository = agencyRepository;
        this.brokerRepository = brokerRepository;
        this.qualificationLinkRepository = qualificationLinkRepository;
        this.authTokenRepository = authTokenRepository;
        this.slugService = slugService;
    }

    public List<PublicAgencyOptionResponse> listPublicAgencies() {
        return agencyRepository.findAllByOrderByNameAsc().stream()
                .map(agency -> new PublicAgencyOptionResponse(agency.getId(), agency.getName(), agency.getCity()))
                .toList();
    }

    @Transactional
    public AuthResponse signup(AuthSignupRequest request) {
        String email = normalizeEmail(request.email());
        if (brokerRepository.existsByEmailIgnoreCase(email)) {
            throw new IllegalArgumentException("Email already registered");
        }

        BrokerAccountType accountType = parseAccountType(request.accountType());
        String normalizedPhone = sanitizePhone(request.phone());
        String normalizedCity = normalizeRequiredText(request.city(), "City");
        String normalizedCpf = null;
        Agency agency;

        if (accountType == BrokerAccountType.AGENCY) {
            if (request.agencyName() == null || request.agencyName().isBlank()) {
                throw new IllegalArgumentException("Agency name is required for agency signup");
            }

            String cnpj = DocumentValidator.onlyDigits(request.cnpj());
            if (!DocumentValidator.isValidCnpj(cnpj)) {
                throw new IllegalArgumentException("Invalid CNPJ");
            }
            if (agencyRepository.existsByCnpj(cnpj)) {
                throw new IllegalArgumentException("CNPJ already registered");
            }

            if (!DocumentValidator.isValidCep(request.cep())) {
                throw new IllegalArgumentException("Invalid CEP");
            }

            agency = new Agency();
            agency.setName(request.agencyName().trim());
            agency.setCity(normalizedCity);
            agency.setSlug(uniqueAgencySlug(request.agencyName()));
            agency.setCnpj(cnpj);
            agency.setCep(DocumentValidator.onlyDigits(request.cep()));
            agency.setStreet(normalizeRequiredText(request.street(), "Street"));
            agency.setNeighborhood(normalizeRequiredText(request.neighborhood(), "Neighborhood"));
            agency.setAddressNumber(normalizeRequiredText(request.addressNumber(), "Address number"));
            agency.setAddressComplement(normalizeOptionalText(request.addressComplement()));
            agency.setFinancingAnnualInterestRate(DEFAULT_FINANCING_ANNUAL_INTEREST_RATE);
            agency.setSerasaLowScoreThreshold(DEFAULT_SERASA_LOW_SCORE_THRESHOLD);
            agency = agencyRepository.save(agency);
        } else {
            if (request.agencyId() == null) {
                throw new IllegalArgumentException("Agency selection is required for broker signup");
            }
            agency = agencyRepository.findById(request.agencyId())
                    .orElseThrow(() -> new EntityNotFoundException("Agency not found"));
            normalizedCpf = sanitizeCpf(request.cpf());
            if (brokerRepository.existsByCpf(normalizedCpf)) {
                throw new IllegalArgumentException("CPF already registered");
            }
        }

        Broker broker = new Broker();
        broker.setAgency(agency);
        broker.setName(request.name().trim());
        broker.setPhone(normalizedPhone);
        broker.setCpf(normalizedCpf);
        broker.setCity(normalizedCity);
        broker.setEmail(email);
        broker.setPasswordHash(passwordEncoder.encode(request.password()));
        broker.setSlug(uniqueBrokerSlug(request.name()));
        broker.setAccountType(accountType);
        broker = brokerRepository.save(broker);

        createQualificationLink(agency, broker);

        String token = issueToken(broker);
        return toAuthResponse(token, broker);
    }

    @Transactional
    public AuthResponse login(AuthLoginRequest request) {
        String email = normalizeEmail(request.email());
        Broker broker = brokerRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new IllegalArgumentException("Invalid email or password"));

        if (broker.getPasswordHash() == null || !passwordEncoder.matches(request.password(), broker.getPasswordHash())) {
            throw new IllegalArgumentException("Invalid email or password");
        }

        String token = issueToken(broker);
        return toAuthResponse(token, broker);
    }

    @Transactional
    public CreateBrokerResponse createBroker(Long agencyId, CreateBrokerRequest request) {
        String email = normalizeEmail(request.email());
        if (brokerRepository.existsByEmailIgnoreCase(email)) {
            throw new IllegalArgumentException("Email already registered");
        }

        Agency agency = agencyRepository.findById(agencyId)
                .orElseThrow(() -> new EntityNotFoundException("Agency not found"));

        Broker broker = new Broker();
        String normalizedCpf = sanitizeCpf(request.cpf());
        if (brokerRepository.existsByCpf(normalizedCpf)) {
            throw new IllegalArgumentException("CPF already registered");
        }

        broker.setAgency(agency);
        broker.setName(request.name().trim());
        broker.setPhone(sanitizePhone(request.phone()));
        broker.setCpf(normalizedCpf);
        broker.setCity(normalizeRequiredText(request.city(), "City"));
        broker.setEmail(email);
        broker.setPasswordHash(passwordEncoder.encode(request.password()));
        broker.setSlug(uniqueBrokerSlug(request.name()));
        broker.setAccountType(BrokerAccountType.BROKER);
        broker = brokerRepository.save(broker);

        QualificationLink link = createQualificationLink(agency, broker);

        return new CreateBrokerResponse(
                broker.getId(),
                agency.getId(),
                broker.getName(),
                broker.getEmail(),
                link.getSlug()
        );
    }

    @Transactional
    public Broker resolveToken(String rawToken) {
        if (rawToken == null || rawToken.isBlank()) {
            return null;
        }

        AuthToken authToken = authTokenRepository.findById(rawToken).orElse(null);
        if (authToken == null) {
            return null;
        }

        if (authToken.getExpiresAt().isBefore(OffsetDateTime.now())) {
            authTokenRepository.delete(authToken);
            return null;
        }

        return authToken.getBroker();
    }

    private String issueToken(Broker broker) {
        authTokenRepository.deleteByBrokerId(broker.getId());

        AuthToken token = new AuthToken();
        token.setToken(UUID.randomUUID().toString().replace("-", "") + UUID.randomUUID().toString().replace("-", ""));
        token.setBroker(broker);
        token.setCreatedAt(OffsetDateTime.now());
        token.setExpiresAt(OffsetDateTime.now().plusDays(TOKEN_DAYS));
        authTokenRepository.save(token);

        return token.getToken();
    }

    private QualificationLink createQualificationLink(Agency agency, Broker broker) {
        QualificationLink link = new QualificationLink();
        link.setAgency(agency);
        link.setBroker(broker);
        link.setActive(true);
        link.setSlug(uniqueQualificationSlug(agency.getName(), broker.getName()));
        return qualificationLinkRepository.save(link);
    }

    private AuthResponse toAuthResponse(String token, Broker broker) {
        return new AuthResponse(
                token,
                broker.getId(),
                broker.getName(),
                broker.getAccountType().name(),
                broker.getAgency().getId(),
                broker.getAgency().getName(),
                broker.getAgency().getCity()
        );
    }

    private BrokerAccountType parseAccountType(String accountType) {
        if (accountType == null || accountType.isBlank()) {
            throw new IllegalArgumentException("Account type is required");
        }
        try {
            return BrokerAccountType.valueOf(accountType.trim().toUpperCase(Locale.ROOT));
        } catch (Exception ex) {
            throw new IllegalArgumentException("Invalid account type. Use AGENCY or BROKER");
        }
    }

    private String uniqueAgencySlug(String agencyName) {
        String base = slugService.toSlug(agencyName);
        return uniqueSlug(base, slug -> agencyRepository.findBySlug(slug).isPresent());
    }

    private String uniqueBrokerSlug(String brokerName) {
        String base = slugService.toSlug(brokerName);
        return uniqueSlug(base, slug -> brokerRepository.findBySlug(slug).isPresent());
    }

    private String uniqueQualificationSlug(String agencyName, String brokerName) {
        String base = slugService.toSlug(agencyName) + "-" + slugService.toSlug(brokerName);
        return uniqueSlug(base, qualificationLinkRepository::existsBySlug);
    }

    private String uniqueSlug(String base, java.util.function.Predicate<String> exists) {
        String candidate = base;
        int suffix = 2;
        while (exists.test(candidate)) {
            candidate = base + "-" + suffix;
            suffix++;
        }
        return candidate;
    }

    private String normalizeEmail(String email) {
        return email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
    }

    private String sanitizePhone(String phone) {
        String digits = DocumentValidator.onlyDigits(phone);
        if (!DocumentValidator.isValidPhoneBr(digits)) {
            throw new IllegalArgumentException("Invalid phone number. Use 11 digits");
        }
        return digits;
    }

    private String sanitizeCpf(String cpf) {
        String digits = DocumentValidator.onlyDigits(cpf);
        if (!DocumentValidator.isValidCpf(digits)) {
            throw new IllegalArgumentException("Invalid CPF");
        }
        return digits;
    }

    private String normalizeRequiredText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " is required");
        }
        return value.trim();
    }

    private String normalizeOptionalText(String value) {
        return value == null ? null : value.trim();
    }
}
