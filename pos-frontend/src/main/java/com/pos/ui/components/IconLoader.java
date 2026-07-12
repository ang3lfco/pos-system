package com.pos.ui.components;

import javax.swing.*;
import java.awt.*;
import java.util.HashMap;
import java.util.Map;

public class IconLoader{
    private static final Map<String, ImageIcon> CACHE = new HashMap<>();
    public static ImageIcon load(String path, int size){
        String key = path + "_" + size;

        if(CACHE.containsKey(key)){
            return CACHE.get(key);
        }

        try{
            ImageIcon raw = new ImageIcon(
                IconLoader.class.getResource(path)
            );

            Image scaled = raw.getImage().getScaledInstance(
                size,
                size,
                Image.SCALE_SMOOTH
            );

            ImageIcon icon = new ImageIcon(scaled);
            CACHE.put(key, icon);
            return icon;
        }
        catch(Exception e){
            e.printStackTrace();
            return null;
        }
    }
}