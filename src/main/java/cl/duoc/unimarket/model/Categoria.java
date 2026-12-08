package cl.duoc.unimarket.model;

import jakarta.persistence.*;

@Entity
@Table(name = "categoria")
public class Categoria {

    /** Identificador legible (slug), por ejemplo "tecnologia". */
    @Id
    @Column(length = 60)
    private String valor;

    @Column(nullable = false, unique = true, length = 100)
    private String etiqueta;

    @Column(nullable = false, length = 255)
    private String descripcion = "";

    public Categoria() {}

    public Categoria(String valor, String etiqueta, String descripcion) {
        this.valor = valor;
        this.etiqueta = etiqueta;
        this.descripcion = descripcion;
    }

    public String getValor() { return valor; }
    public void setValor(String valor) { this.valor = valor; }
    public String getEtiqueta() { return etiqueta; }
    public void setEtiqueta(String etiqueta) { this.etiqueta = etiqueta; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
}
