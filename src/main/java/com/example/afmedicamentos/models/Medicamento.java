package com.example.afmedicamentos.models;

public class Medicamento {
    private String id;
    private String nome;
    private String descricao;
    private String horario;
    private boolean consumido;

    // Construtor vazio (Firebase precisa dele)
    public Medicamento() {
    }

    // Construtor para criar um medicamento novo
    public Medicamento(String nome, String descricao, String horario) {
        this.nome = nome;
        this.descricao = descricao;
        this.horario = horario;
        this.consumido = false;
    }

    // Métodos para pegar (get) e modificar (set) os dados
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public String getHorario() {
        return horario;
    }

    public void setHorario(String horario) {
        this.horario = horario;
    }

    public boolean isConsumido() {
        return consumido;
    }

    public void setConsumido(boolean consumido) {
        this.consumido = consumido;
    }
}
