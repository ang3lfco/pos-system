package com.pos.config;

import java.io.InputStream;
import java.util.Properties;

public class AppConfig{
    private static final Properties props = new Properties();

    static{
        try(InputStream is = AppConfig.class.getClassLoader().getResourceAsStream("app.properties")){
            if(is != null){
                props.load(is);
            }
            else{
                throw new RuntimeException("No se encontró app.properties en el classpath");
            }
        }
        catch(Exception e){
            throw new RuntimeException("Error cargando app.properties", e);
        }
    }

    public static String get(String key){
        return props.getProperty(key, "");
    }

    public static String getApiUrl(){
        return get("api.base-url");
    }

    public static String getWsUrl(){
        return get("ws.url");
    }
}
