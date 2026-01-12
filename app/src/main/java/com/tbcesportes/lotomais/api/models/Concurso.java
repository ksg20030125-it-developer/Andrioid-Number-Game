package com.tbcesportes.lotomais.api.models;

public class Concurso {

    private int id;
    private String numero_id;
    private String data_fim;
    private String status;
    private String tipo_aposta;
    private String texto_select;

    public Concurso() {

    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNumero_id() {
        return numero_id;
    }

    public void setNumero_id(String numero_id) {
        this.numero_id = numero_id;
    }

    public String getData_fim() {
        return data_fim;
    }

    public void setData_fim(String data_fim) {
        this.data_fim = data_fim;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getTipo_aposta() {
        return tipo_aposta;
    }

    public void setTipo_aposta(String tipo_aposta) {
        this.tipo_aposta = tipo_aposta;
    }

    public String getTexto_select() {
        return texto_select;
    }

    public void setTexto_select(String texto_select) {
        this.texto_select = texto_select;
    }
}
