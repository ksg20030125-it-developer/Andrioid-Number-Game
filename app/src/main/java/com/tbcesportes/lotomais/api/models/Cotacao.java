package com.tbcesportes.lotomais.api.models;

public class Cotacao {

    private int id;
    private String tipo_aposta;
    private int quantidade_numeros;
    private double valor_normal;
    private double aceite_normal;
    private double valor_especial;
    private double aceite_especial;
    private double min_aposta;
    private double max_aposta;
    private String texto_select;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTipo_aposta() {
        return tipo_aposta;
    }

    public void setTipo_aposta(String tipo_aposta) {
        this.tipo_aposta = tipo_aposta;
    }

    public int getQuantidade_numeros() {
        return quantidade_numeros;
    }

    public void setQuantidade_numeros(int quantidade_numeros) {
        this.quantidade_numeros = quantidade_numeros;
    }

    public double getValor_normal() {
        return valor_normal;
    }

    public void setValor_normal(double valor_normal) {
        this.valor_normal = valor_normal;
    }

    public double getAceite_normal() {
        return aceite_normal;
    }

    public void setAceite_normal(double aceite_normal) {
        this.aceite_normal = aceite_normal;
    }

    public double getValor_especial() {
        return valor_especial;
    }

    public void setValor_especial(double valor_especial) {
        this.valor_especial = valor_especial;
    }

    public double getAceite_especial() {
        return aceite_especial;
    }

    public void setAceite_especial(double aceite_especial) {
        this.aceite_especial = aceite_especial;
    }

    public double getMin_aposta() {
        return min_aposta;
    }

    public void setMin_aposta(double min_aposta) {
        this.min_aposta = min_aposta;
    }

    public double getMax_aposta() {
        return max_aposta;
    }

    public void setMax_aposta(double max_aposta) {
        this.max_aposta = max_aposta;
    }

    public String getTexto_select() {
        return texto_select;
    }

    public void setTexto_select(String texto_select) {
        this.texto_select = texto_select;
    }
}
