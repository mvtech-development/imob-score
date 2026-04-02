package com.imobscore.service;

import com.imobscore.entity.Lead;
import com.imobscore.entity.LeadScore;
import org.springframework.stereotype.Service;

import java.text.NumberFormat;
import java.util.Locale;

@Service
public class SummaryService {

    private final NumberFormat brlFormat = NumberFormat.getCurrencyInstance(new Locale("pt", "BR"));

    public String buildSummary(Lead lead, LeadScore score) {
        String desired = lead.getDesiredPropertyValue() != null ? brlFormat.format(lead.getDesiredPropertyValue()) : "valor não informado";
        String income = lead.getGrossFamilyIncome() != null ? brlFormat.format(lead.getGrossFamilyIncome()) : "não informado";
        String downPayment = lead.getDownPayment() != null ? brlFormat.format(lead.getDownPayment()) : "não informado";
        String credit = score.getEstimatedCapacity() != null ? brlFormat.format(score.getEstimatedCapacity()) : "não informado";

        String fitMessage = switch (score.getClassification()) {
            case HIGH -> "Ótimo encaixe financeiro com alta probabilidade de compra.";
            case MEDIUM -> "Encaixe parcial. Vale oferecer opções dentro de uma faixa otimizada.";
            case LOW -> "Fit financeiro baixo no momento. Recomenda-se ajustar faixa de imóvel e estratégia de crédito.";
        };

        return "Lead interessado em imóveis em torno de " + desired + ", renda familiar " + income
                + ", entrada " + downPayment + ", capacidade estimada " + credit + ". " + fitMessage;
    }
}
