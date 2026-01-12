package com.tbcesportes.lotomais.util;

import java.util.HashMap;
import java.util.Map;

public class Session {

    public static final String BEARER = "BEARER";

    private static Map<String,Object> session;

    public static Object getValue () {
        return "";
    }

    public static Object get(String chave) {
        if (session == null) {
            return null;
        } else {
            return session.get(chave);
        }
    }

    public static String set(String chave, Object valor){
        if (session == null){
            session = new HashMap<String,Object>();
        }

        session.put(chave, valor);
        return null;
    }

}
