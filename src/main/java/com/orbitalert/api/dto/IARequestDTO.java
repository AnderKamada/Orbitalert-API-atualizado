package com.orbitalert.api.dto;

public class IARequestDTO {

    private String descricao;

    public IARequestDTO() {
    }

    public IARequestDTO(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }
}