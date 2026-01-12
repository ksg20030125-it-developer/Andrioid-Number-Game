package com.tbcesportes.lotomais.api.models;

import java.util.ArrayList;
import java.util.List;

public class Bilhete {

    private int id;
    private double valor;
    private String codigo;
    private String status;
    private String data;
    private Cotacao cotacao;
    private Concurso concurso;
    private Terminal terminal;
    private List<Integer> numeros;
    private String usuario;
    private String numbers;
    private int lote;
    private String num_lote;
    private String terminal_id;
    private String usuario_id;

    public Bilhete() {
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public double getValor() {
        return valor;
    }

    public void setValor(double valor) {
        this.valor = valor;
    }

    public Concurso getConcurso() {
        return concurso;
    }

    public void setConcurso(Concurso concurso) {
        this.concurso = concurso;
    }

    public List<Integer> getNumeros() {
        return numeros;
    }

    public void setNumeros(List<Integer> numeros) {
        this.numeros = numeros;
    }

    public Terminal getTerminal() {
        return terminal;
    }

    public void setTerminal(Terminal terminal) {
        this.terminal = terminal;
    }

    public Cotacao getCotacao() {
        return cotacao;
    }

    public void setCotacao(Cotacao cotacao) {
        this.cotacao = cotacao;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getData() {
        return data;
    }

    public void setData(String data) {
        this.data = data;
    }

    public String getUsuario() {
        return usuario;
    }

    public void setUsuario(String usuario) {
        this.usuario = usuario;
    }

    public int getQtdeNumeros(){
        return (this.getNumbers().split(" - ")).length;
    }

    public int getLote() { return lote; }

    public void setLote(int lote) { this.lote = lote; }

    public String getNum_lote() { return num_lote; }

    public void setNum_lote(String num_lote) { this.num_lote = num_lote; }

    public String getTerminal_id() { return terminal_id; }

    public void setTerminal_id(String terminal_id) { this.terminal_id = terminal_id; }

    public String getUsuario_id() { return usuario_id; }

    public void setUsuario_id(String usuario_id) { this.usuario_id = usuario_id; }

    public String getNumbers() {
        return numbers;
    }

    public ArrayList<String> getNumbers(int qtde)
    {
        ArrayList<String> linhas = new ArrayList<>();
        String[] numeros = this.getNumbers().split(" - ");
        int limite = qtde;
        String linha = "";
        for (int i = 0; i < numeros.length; i++) {
            if (i == (limite-1)) {
                linha += completeToLeft(numeros[i],'0',2);
                linhas.add(linha);
                linha = "";
                limite += qtde;
            } else {
                if (i == (numeros.length-1)) {
                    linha += completeToLeft(numeros[i],'0',2);

                    linhas.add(linha);
                } else {
                    linha += completeToLeft(numeros[i],'0',2) + "|";
                }
            }
        }
        return linhas;
    }

    public void setNumbers(String numbers) {
        this.numbers = numbers;
    }

    public static String completeToLeft(String value, char c, int size) {
        String result = value;
        while (result.length() < size) {
            result = c + result;
        }
        return result;
    }
}
