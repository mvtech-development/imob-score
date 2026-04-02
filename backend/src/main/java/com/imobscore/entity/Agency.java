package com.imobscore.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "agencies")
public class Agency {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String slug;

    private String city;

    @Column(unique = true)
    private String cnpj;

    private String cep;

    private String street;

    private String neighborhood;

    @Column(name = "address_number")
    private String addressNumber;

    @Column(name = "address_complement")
    private String addressComplement;

    @Column(name = "financing_annual_interest_rate")
    private java.math.BigDecimal financingAnnualInterestRate;

    @Column(name = "serasa_low_score_threshold")
    private Integer serasaLowScoreThreshold;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getSlug() { return slug; }
    public void setSlug(String slug) { this.slug = slug; }
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    public String getCnpj() { return cnpj; }
    public void setCnpj(String cnpj) { this.cnpj = cnpj; }
    public String getCep() { return cep; }
    public void setCep(String cep) { this.cep = cep; }
    public String getStreet() { return street; }
    public void setStreet(String street) { this.street = street; }
    public String getNeighborhood() { return neighborhood; }
    public void setNeighborhood(String neighborhood) { this.neighborhood = neighborhood; }
    public String getAddressNumber() { return addressNumber; }
    public void setAddressNumber(String addressNumber) { this.addressNumber = addressNumber; }
    public String getAddressComplement() { return addressComplement; }
    public void setAddressComplement(String addressComplement) { this.addressComplement = addressComplement; }
    public java.math.BigDecimal getFinancingAnnualInterestRate() { return financingAnnualInterestRate; }
    public void setFinancingAnnualInterestRate(java.math.BigDecimal financingAnnualInterestRate) { this.financingAnnualInterestRate = financingAnnualInterestRate; }
    public Integer getSerasaLowScoreThreshold() { return serasaLowScoreThreshold; }
    public void setSerasaLowScoreThreshold(Integer serasaLowScoreThreshold) { this.serasaLowScoreThreshold = serasaLowScoreThreshold; }
}
