package com.tbcesportes.lotomais.api.models;

public class ResumoBilhete {

    private String codigo;
    private String tipo;
    private String status;
    private String data;
    private String concurso_id;

    public ResumoBilhete() {
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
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

    public String getConcurso_id() {
        return concurso_id;
    }

    public void setConcurso_id(String concurso_id) {
        this.concurso_id = concurso_id;
    }
}
