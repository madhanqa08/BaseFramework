package com.appscrip.framework.validators;
import java.util.stream.Collectors;
public class OcrExtract
{
    public String prepareOCRText(String ocrText)
    {
        if (ocrText == null || ocrText.isBlank()) {
            return "";
        }
        ocrText = ocrText.replaceAll("\\s+", " ").trim();

        // limit token usage
        if (ocrText.length() > 300) {
            ocrText = ocrText.substring(0, 300);
        }
        ocrText.lines()
                .limit(5)
                .collect(Collectors.joining(" "));
        return ocrText;
    }
}
