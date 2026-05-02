package com.iare.weather;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class MetarTranslatorService {

    private static final Pattern WIND_PATTERN = Pattern.compile("(\\d{3}|VRB)(\\d{2,3})(?:G(\\d{2,3}))?KT");
    private static final Pattern VISIBILITY_PATTERN = Pattern.compile("\\s(\\d{4}|\\d{1,2}SM|\\d{1,2}/\\d{1,2}SM)\\s");
    private static final Pattern CLOUD_PATTERN = Pattern.compile("(FEW|SCT|BKN|OVC|VV)(\\d{3})");
    private static final Pattern ALTIMETER_PATTERN = Pattern.compile("\\s([AQ])(\\d{4})(?:\\s|$)");

    public List<String> translateMetar(String rawMetar) {
        List<String> translations = new ArrayList<>();
        if (rawMetar == null || rawMetar.isEmpty()) {
            return translations;
        }

        // Sanitize string (Module 11)
        String sanitized = rawMetar.replaceAll("[^a-zA-Z0-9\\s/]", "") + " ";

        // Extract Wind
        Matcher windMatcher = WIND_PATTERN.matcher(sanitized);
        if (windMatcher.find()) {
            String dir = windMatcher.group(1);
            String speed = windMatcher.group(2);
            String gusts = windMatcher.group(3);

            String dirStr = dir.equals("VRB") ? "variable directions" : dir + "°";
            String windStr = "Wind: " + dirStr + " at " + Integer.parseInt(speed) + " knots";
            if (gusts != null) {
                windStr += ", gusting to " + Integer.parseInt(gusts) + " knots";
            }
            translations.add(windStr);
        }

        // Extract Visibility
        Matcher visMatcher = VISIBILITY_PATTERN.matcher(sanitized);
        if (visMatcher.find()) {
            String vis = visMatcher.group(1);
            if (vis.endsWith("SM")) {
                translations.add("Visibility: " + vis.replace("SM", "") + " Statute Miles");
            } else {
                translations.add("Visibility: " + vis + " meters");
            }
        }

        // Extract Clouds
        Matcher cloudMatcher = CLOUD_PATTERN.matcher(sanitized);
        while (cloudMatcher.find()) {
            String type = cloudMatcher.group(1);
            int height = Integer.parseInt(cloudMatcher.group(2)) * 100;
            String typeStr = switch (type) {
                case "FEW" -> "Few clouds";
                case "SCT" -> "Scattered clouds";
                case "BKN" -> "Broken clouds";
                case "OVC" -> "Overcast clouds";
                case "VV" -> "Vertical visibility";
                default -> "Clouds";
            };
            translations.add("Clouds: " + typeStr + " at " + height + " feet");
        }

        // Extract Altimeter
        Matcher altMatcher = ALTIMETER_PATTERN.matcher(sanitized);
        if (altMatcher.find()) {
            String type = altMatcher.group(1);
            String value = altMatcher.group(2);
            if (type.equals("A")) {
                double inHg = Integer.parseInt(value) / 100.0;
                translations.add("Altimeter setting: " + inHg + " inHg");
            } else if (type.equals("Q")) {
                translations.add("Altimeter setting: " + Integer.parseInt(value) + " hPa");
            }
        }

        return translations;
    }
}
