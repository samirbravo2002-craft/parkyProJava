package com.example.ejercicio.parqueadero.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * ENTIDAD Cliente: tabla "cliente".
 * La llave es el número de documento (NO es autoincremental: se escribe en el formulario).
 * Los datos de la persona (nombre, correo, celular) están en la tabla usuario (id_usuario).
 * @Data (Lombok) genera getters, setters, equals, hashCode y toString al compilar.
 */
@Data
@Entity
@Table(name = "cliente")
public class Cliente {

    @Id
    @NotNull(message = "El número de documento es obligatorio")
    @Column(name = "no_documento_cliente")
    private Integer noDocumento;

    // EAGER = al cargar el cliente se carga también su usuario (en la misma consulta)
    @NotNull(message = "El cliente debe tener un usuario")
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "id_usuario", nullable = false)
    private Usuario usuario;

    // En Thymeleaf se usa como ${cliente.nombreCompleto}
    public String getNombreCompleto() {
        return usuario == null ? "" : usuario.getNombreCompleto();
    }
}
