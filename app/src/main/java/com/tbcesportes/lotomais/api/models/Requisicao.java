package com.tbcesportes.lotomais.api.models;

import java.util.ArrayList;
import java.util.List;

public class Requisicao {

    public boolean Error;
    public String Message;

    public List<Concurso> concursos;
    public List<Cotacao> cotacoes;
    public ArrayList<Bilhete> bilhetes;
    public ArrayList<ResumoBilhete> resumos;
    public Usuario usuario;
    public Bilhete bilhete;
    public Terminal terminal;

}
