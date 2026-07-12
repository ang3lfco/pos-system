package com.pos.ui.components;

import java.awt.*;
import java.io.InputStream;

public class FontLoader{
    public static final Font OUTFIT_REGULAR = loadFont("/fonts/Outfit-Regular.ttf");
    public static final Font OUTFIT_MEDIUM = loadFont("/fonts/Outfit-Medium.ttf");
    public static final Font OUTFIT_SEMIBOLD = loadFont("/fonts/Outfit-SemiBold.ttf");
    public static final Font OUTFIT_BOLD = loadFont("/fonts/Outfit-Bold.ttf");
    public static final Font DMSANS_SEMIBOLD = loadFont("/fonts/DMSans-SemiBold.ttf");

    private static Font loadFont(String path){
        try{
            InputStream is = FontLoader.class.getResourceAsStream(path);
            if(is == null){
                throw new RuntimeException("No se encontro la fuente: " + path);
            }
            return Font.createFont(Font.TRUETYPE_FONT, is);
        }
        catch(Exception e){
            e.printStackTrace();
            return new Font("Arial", Font.PLAIN, 14);
        }
    }

    public static Font outfitRegular(float size){
        return OUTFIT_REGULAR.deriveFont(size);
    }

    public static Font outfitMedium(float size){
        return OUTFIT_MEDIUM.deriveFont(size);
    }

    public static Font outfitSemiBold(float size){
        return OUTFIT_SEMIBOLD.deriveFont(size);
    }

    public static Font outfitBold(float size){
        return OUTFIT_BOLD.deriveFont(size);
    }

    public static Font dmSansSemiBold(float size){
        return DMSANS_SEMIBOLD.deriveFont(size);
    }
}