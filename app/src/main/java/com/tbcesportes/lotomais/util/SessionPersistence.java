package com.tbcesportes.lotomais.util;

import android.content.Context;
import android.content.SharedPreferences;
import android.preference.PreferenceManager;

public class SessionPersistence {

    public SharedPreferences myPreferences;
    public static final String VALOR_DEFAULT = "";

    public SessionPersistence(Context activityContext) {
        myPreferences = PreferenceManager.getDefaultSharedPreferences(activityContext);
    }

    public Object get(String chave) {
        return myPreferences.getString(chave,VALOR_DEFAULT);
    }

    public Object set(String chave, Object valor){
        SharedPreferences.Editor myEditor = myPreferences.edit();
        if (valor instanceof String) {
            myEditor.putString(chave,(String) valor);
            myEditor.commit();
        }else if(valor instanceof Integer){
            myEditor.putInt(chave, (Integer) valor);
            myEditor.commit();
        }
        return get(chave);
    }

    public Object clear(){
        SharedPreferences.Editor myEditor = myPreferences.edit();
        myEditor.clear();
        myEditor.commit();

        return true;
    }

}
