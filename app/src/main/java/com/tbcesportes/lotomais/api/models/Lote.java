package com.tbcesportes.lotomais.api.models;

public class Lote {

    public Lote(int id, String num_lote) {
        this.id = id;
        this.num_lote = num_lote;
    }

    public int id;
    public String num_lote;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }


    public String getNumLote() {
        return num_lote;
    }

    public void setNumLote(String num_lote) {
        this.num_lote = num_lote;
    }
}
