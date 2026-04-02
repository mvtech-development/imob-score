package com.imobscore.service;

import com.imobscore.entity.AttachmentType;
import net.sourceforge.tess4j.ITesseract;
import net.sourceforge.tess4j.Tesseract;
import net.sourceforge.tess4j.TesseractException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class NativeOcrService {

    @Value("${ocr.tessdata.path:}")
    private String tessDataPath;

    public Map<String, Object> analyzeImage(byte[] imageBytes, AttachmentType type) {
        Map<String, Object> result = new HashMap<>();
        String text = runTesseract(imageBytes);
        result.put("raw", text);

        if (type == AttachmentType.SERASA_SCREENSHOT) {
            Integer score = parseSerasaScore(text);
            if (score != null) result.put("serasaScore", score);
            return result;
        }

        BigDecimal creditAmount = parseCurrencyNearKeywords(text, "credito", "crédito", "aprovado", "limite");
        BigDecimal installment = parseCurrencyNearKeywords(text, "parcela", "prestacao", "prestação");
        String bank = parseBank(text);

        if (creditAmount != null) result.put("creditAmount", creditAmount);
        if (installment != null) result.put("installment", installment);
        if (bank != null) result.put("bank", bank);

        return result;
    }

    private String runTesseract(byte[] imageBytes) {
        try {
            BufferedImage image = ImageIO.read(new ByteArrayInputStream(imageBytes));
            if (image == null) {
                return "OCR analyzer could not decode the image.";
            }

            ITesseract tesseract = new Tesseract();
            if (tessDataPath != null && !tessDataPath.isBlank()) {
                tesseract.setDatapath(tessDataPath);
            }
            tesseract.setLanguage("por");
            return tesseract.doOCR(image);
        } catch (TesseractException e) {
            return "OCR processing error: " + e.getMessage();
        } catch (Exception e) {
            return "OCR runtime error: " + e.getMessage();
        }
    }

    private Integer parseSerasaScore(String text) {
        Matcher m = Pattern.compile("(?:score|serasa)\\D{0,20}(\\d{3})", Pattern.CASE_INSENSITIVE).matcher(text);
        if (m.find()) {
            return Integer.parseInt(m.group(1));
        }

        Matcher fallback = Pattern.compile("\\b([3-9]\\d{2})\\b").matcher(text);
        return fallback.find() ? Integer.parseInt(fallback.group(1)) : null;
    }

    private BigDecimal parseCurrencyNearKeywords(String text, String... keywords) {
        String lower = text.toLowerCase();
        for (String keyword : keywords) {
            int index = lower.indexOf(keyword.toLowerCase());
            if (index >= 0) {
                int start = Math.max(0, index - 80);
                int end = Math.min(text.length(), index + 80);
                BigDecimal parsed = parseFirstCurrency(text.substring(start, end));
                if (parsed != null) return parsed;
            }
        }

        return parseFirstCurrency(text);
    }

    private BigDecimal parseFirstCurrency(String snippet) {
        Matcher m = Pattern.compile("(?:R\\$\\s*)?([0-9]{1,3}(?:[.][0-9]{3})*(?:,[0-9]{2})|[0-9]+)").matcher(snippet);
        if (!m.find()) return null;

        String value = m.group(1).replace(".", "").replace(",", ".");
        try {
            return new BigDecimal(value);
        } catch (Exception e) {
            return null;
        }
    }

    private String parseBank(String text) {
        String[] banks = {"caixa", "itau", "itaú", "bradesco", "santander", "bb", "banco do brasil", "nubank", "inter"};
        String lower = text.toLowerCase();
        for (String bank : banks) {
            if (lower.contains(bank)) {
                return bank;
            }
        }
        return null;
    }
}
