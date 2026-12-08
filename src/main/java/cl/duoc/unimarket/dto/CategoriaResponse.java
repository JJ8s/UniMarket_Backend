package cl.duoc.unimarket.dto;

import cl.duoc.unimarket.model.Categoria;

public record CategoriaResponse(String valor, String etiqueta, String descripcion) {
    public static CategoriaResponse desde(Categoria c) {
        return new CategoriaResponse(c.getValor(), c.getEtiqueta(), c.getDescripcion());
    }
}
