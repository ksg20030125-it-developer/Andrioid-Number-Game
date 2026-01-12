package com.tbcesportes.lotomais.api.models;

public class Terminal {

    private int    id;
    private String codigo;
    private int    idUsuario;

    public Terminal(){}

    public Terminal(int id, String codigo, int idUsuario) {
        this.id = id;
        this.codigo = codigo;
        this.idUsuario = idUsuario;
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

    public int getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(int idUsuario) {
        this.idUsuario = idUsuario;
    }
}
