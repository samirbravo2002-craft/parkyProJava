package com.example.ejercicio.parqueadero.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * ENTIDAD Rol: tabla "rol".
 * En la base de datos el nombre va SIN el prefijo "ROLE_" (ADMINISTRADOR, CONTROLADOR, CLIENTE).
 * @Data (Lombok) genera getters, setters, equals, hashCode y toString al compilar.
 */
@Data
@Entity
@Table(name = "rol")
public class Rol {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_rol")
    private Integer idRol;

    @Size(max = 20, message = "Máximo 20 caracteres")
    @Column(name = "nombre_rol", length = 20)
    private String nombre;

    @Column(name = "estado_rol")
    private Boolean estado = true;
}
