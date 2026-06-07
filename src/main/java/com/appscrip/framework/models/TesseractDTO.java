package com.appscrip.framework.models;
public class TesseractDTO
{
    private static String ectractedText;

    public static String getEctractedText() {
        return ectractedText;
    }

    public static void setEctractedText(String ectractedText) {
        TesseractDTO.ectractedText = ectractedText;
    }
}
