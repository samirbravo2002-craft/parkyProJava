package com.example.ejercicio.parqueadero.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.ToString;

/**
 * ENTIDAD Usuario: tabla "usuario".
 * Aquí están los datos personales (nombre, correo, celular) y la contraseña.
 * Se inicia sesión con el CORREO (correo_usuario) y la contraseña (contrasenia).
 * Un cliente también es un usuario (con rol CLIENTE), pero el cliente NO entra a este módulo.
 * @Data (Lombok) genera getters, setters, equals, hashCode y toString al compilar.
 */
@Data
@Entity
@Table(name = "usuario")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_usuario")
    private Integer idUsuario;

    @Size(max = 20, message = "Máximo 20 caracteres")
    @Column(name = "tipo_documento", length = 20)
    private String tipoDocumento;

    @Size(max = 20, message = "Máximo 20 caracteres")
    @Column(name = "nombre_usuario", length = 20)
    private String nombre;

    @Size(max = 20, message = "Máximo 20 caracteres")
    @Column(name = "apellido_usuario", length = 20)
    private String apellido;

    @Size(max = 20, message = "Máximo 20 caracteres")
    @Column(name = "numero_celular", length = 20)
    private String celular;

    @NotBlank(message = "El correo es obligatorio")
    @Email(message = "Correo no válido")
    @Size(max = 100, message = "Máximo 100 caracteres")
    @Column(name = "correo_usuario", length = 100, unique = true)
    private String correo;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_rol")
    private Rol rol;

    // Puede estar en texto plano (insertado a mano) o en BCrypt. Ver ClaveFlexibleEncoder.
    @NotBlank(message = "La contraseña es obligatoria")
    @ToString.Exclude
    @Column(name = "contrasenia", length = 255)
    private String contrasenia;

    @Column(name = "estado_usuario")
    private Boolean estado = true;

    // true si está activo. Un estado NULL en la base también se toma como activo
    public boolean isActivo() {
        return !Boolean.FALSE.equals(estado);
    }

    // "Nombre Apellido" sin espacios de más (se muestra en el encabezado y en las listas)
    public String getNombreCompleto() {
        String n = nombre == null ? "" : nombre.trim();
        String a = apellido == null ? "" : apellido.trim();
        return (n + " " + a).trim();
    }
}
