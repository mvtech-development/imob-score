package com.imobscore.service;

import com.imobscore.entity.AttachmentType;
import net.sourceforge.tess4j.ITesseract;
import net.sourceforge.tess4j.Tesseract;
import net.sourceforge.tess4j.TesseractException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.awt.image.RescaleOp;
import java.io.ByteArrayInputStream;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class NativeOcrService {

    @Value("${ocr.tessdata.path:}")
    private String tessDataPath;

    public Map<String, Object> analyzeImage(byte[] imageBytes, AttachmentType type) {
        Map<String, Object> result = new HashMap<>();

        BufferedImage image = decodeImage(imageBytes);
        if (image == null) {
            result.put("raw", "OCR analyzer could not decode the image.");
            return result;
        }

        String originalText = runTesseract(image);
        String enhancedText = runTesseract(preprocessImage(image));
        String text = String.join("\n", originalText, enhancedText);

        result.put("raw", text);

        if (type == AttachmentType.SERASA_SCREENSHOT) {
            Integer score = parseSerasaScore(text);
            if (score != null) {
                result.put("serasaScore", score);
            }
            return result;
        }

        BigDecimal creditAmount = parseCurrencyNearKeywords(text, true, "credito", "crédito", "aprovado", "limite", "carta", "consorcio", "consórcio");
        BigDecimal installment = parseCurrencyNearKeywords(text, true, "parcela", "prestacao", "prestação");
        String bank = parseBank(text);
        String consortium = parseConsortium(text);

        if (creditAmount != null) result.put("creditAmount", creditAmount);
        if (installment != null) result.put("installment", installment);
        if (bank != null) result.put("bank", bank);
        if (consortium != null) result.put("consortium", consortium);

        return result;
    }

    private BufferedImage decodeImage(byte[] imageBytes) {
        try {
            return ImageIO.read(new ByteArrayInputStream(imageBytes));
        } catch (Exception e) {
            return null;
        }
    }

    private String runTesseract(BufferedImage image) {
        try {
            Path dataPath = resolveTessDataPath();
            if (dataPath == null) {
                return "OCR unavailable: tessdata path not found.";
            }

            String language = resolveLanguage(dataPath);
            if (language == null) {
                return "OCR unavailable: no por/eng traineddata found.";
            }

            ITesseract tesseract = new Tesseract();
            tesseract.setDatapath(dataPath.toString());
            tesseract.setLanguage(language);
            tesseract.setPageSegMode(6);
            return tesseract.doOCR(image);
        } catch (TesseractException e) {
            return "OCR processing error: " + e.getMessage();
        } catch (Exception e) {
            return "OCR runtime error: " + e.getMessage();
        }
    }

    private Path resolveTessDataPath() {
        List<String> candidates = new ArrayList<>();
        if (tessDataPath != null && !tessDataPath.isBlank()) {
            candidates.add(tessDataPath.trim());
        }
        candidates.add("/usr/share/tesseract-ocr/4.00/tessdata");
        candidates.add("/usr/share/tesseract-ocr/5/tessdata");
        candidates.add("/usr/share/tesseract-ocr/tessdata");

        for (String candidate : candidates) {
            try {
                Path path = Path.of(candidate);
                if (Files.isDirectory(path)) {
                    return path;
                }
            } catch (Exception ignored) {
                // Ignore invalid path and continue trying fallbacks.
            }
        }
        return null;
    }

    private String resolveLanguage(Path dataPath) {
        boolean hasPor = Files.exists(dataPath.resolve("por.traineddata"));
        boolean hasEng = Files.exists(dataPath.resolve("eng.traineddata"));

        if (hasPor && hasEng) {
            return "por+eng";
        }
        if (hasPor) {
            return "por";
        }
        if (hasEng) {
            return "eng";
        }
        return null;
    }

    private BufferedImage preprocessImage(BufferedImage original) {
        BufferedImage grayscale = new BufferedImage(original.getWidth(), original.getHeight(), BufferedImage.TYPE_BYTE_GRAY);
        Graphics2D g = grayscale.createGraphics();
        g.drawImage(original, 0, 0, null);
        g.dispose();

        BufferedImage contrast = new BufferedImage(grayscale.getWidth(), grayscale.getHeight(), BufferedImage.TYPE_BYTE_GRAY);
        RescaleOp op = new RescaleOp(1.4f, 18f, null);
        op.filter(grayscale, contrast);

        BufferedImage binary = new BufferedImage(contrast.getWidth(), contrast.getHeight(), BufferedImage.TYPE_BYTE_BINARY);
        Graphics2D gb = binary.createGraphics();
        gb.drawImage(contrast, 0, 0, null);
        gb.dispose();

        return binary;
    }

    private Integer parseSerasaScore(String text) {
        String normalized = normalizeScoreText(text);

        Integer byScale = firstMatch(
                normalized,
                Pattern.compile("\\b([0-9OISBL]{3})\\s*[/|]\\s*1\\s*0\\s*0\\s*0\\b", Pattern.CASE_INSENSITIVE),
                300,
                999
        );
        if (byScale != null) {
            return byScale;
        }

        Integer byKeyword = firstMatch(
                normalized,
                Pattern.compile("(?:serasa\\s*score|score)\\D{0,80}([0-9OISBL]{3})", Pattern.CASE_INSENSITIVE),
                300,
                999
        );
        if (byKeyword != null) {
            return byKeyword;
        }

        Integer byPontuacao = firstMatch(
                normalized,
                Pattern.compile("(?:pontuacao|pontuação)\\D{0,80}([0-9OISBL]{3})", Pattern.CASE_INSENSITIVE),
                300,
                999
        );
        if (byPontuacao != null) {
            return byPontuacao;
        }

        Matcher all = Pattern.compile("\\b([0-9OISBL]{3})\\b").matcher(normalized);
        Integer best = null;
        while (all.find()) {
            Integer value = parseOcrInt(all.group(1));
            if (value == null) {
                continue;
            }
            if (value >= 300 && value <= 999) {
                best = best == null ? value : Math.max(best, value);
            }
        }
        return best;
    }

    private Integer firstMatch(String text, Pattern pattern, int min, int max) {
        Matcher matcher = pattern.matcher(text);
        while (matcher.find()) {
            Integer value = parseOcrInt(matcher.group(1));
            if (value == null) {
                continue;
            }
            if (value >= min && value <= max) {
                return value;
            }
        }
        return null;
    }

    private Integer parseOcrInt(String token) {
        if (token == null || token.isBlank()) {
            return null;
        }

        String normalized = token
                .replace('O', '0')
                .replace('o', '0')
                .replace('I', '1')
                .replace('l', '1')
                .replace('S', '5')
                .replace('s', '5')
                .replace('B', '8');

        String digits = normalized.replaceAll("\\D", "");
        if (digits.isBlank()) {
            return null;
        }

        try {
            return Integer.parseInt(digits);
        } catch (Exception e) {
            return null;
        }
    }

    private String normalizeScoreText(String text) {
        if (text == null) {
            return "";
        }
        return text
                .replace('\n', ' ')
                .replace('\r', ' ')
                .replaceAll("\\s{2,}", " ")
                .trim();
    }

    private BigDecimal parseCurrencyNearKeywords(String text, boolean preferAfterKeyword, String... keywords) {
        String lower = text.toLowerCase();
        for (String keyword : keywords) {
            String normalizedKeyword = keyword.toLowerCase();
            int fromIndex = 0;
            while (true) {
                int index = lower.indexOf(normalizedKeyword, fromIndex);
                if (index < 0) {
                    break;
                }

                if (preferAfterKeyword) {
                    BigDecimal after = parseCurrencyAfter(text, index + normalizedKeyword.length(), 80);
                    if (after != null) {
                        return after;
                    }
                }

                int start = Math.max(0, index - 60);
                int end = Math.min(text.length(), index + normalizedKeyword.length() + 60);
                BigDecimal parsed = parseFirstCurrency(text.substring(start, end));
                if (parsed != null) {
                    return parsed;
                }

                fromIndex = index + normalizedKeyword.length();
            }
        }

        return parseFirstCurrency(text);
    }

    private BigDecimal parseCurrencyAfter(String text, int startIndex, int maxWindow) {
        if (startIndex < 0 || startIndex >= text.length()) {
            return null;
        }
        int end = Math.min(text.length(), startIndex + maxWindow);
        String snippet = text.substring(startIndex, end);
        return parseFirstCurrency(snippet);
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

    private String parseConsortium(String text) {
        String lower = text.toLowerCase();
        String[] consortiumNames = {
                "embracon", "rodobens", "magalu", "porto", "disal", "unifisa",
                "mycon", "hs", "itau", "bradesco", "santander", "caixa", "banco do brasil"
        };
        for (String name : consortiumNames) {
            if (lower.contains("consorcio " + name) || lower.contains("consórcio " + name) || lower.contains(name + " consorcio")) {
                return normalizeCompanyName(name);
            }
        }

        Matcher matcher = Pattern.compile("(?:consorcio|consórcio)\\D{0,25}([a-zA-Z0-9]{2,}(?:\\s+[a-zA-Z0-9]{2,}){0,2})").matcher(lower);
        if (matcher.find()) {
            return normalizeCompanyName(matcher.group(1));
        }
        return null;
    }

    private String normalizeCompanyName(String value) {
        if (value == null) {
            return null;
        }
        String normalized = value.trim().replaceAll("\\s{2,}", " ");
        if (normalized.isBlank()) {
            return null;
        }
        return Character.toUpperCase(normalized.charAt(0)) + normalized.substring(1);
    }
}
