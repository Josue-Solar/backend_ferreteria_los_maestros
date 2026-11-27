package cl.duoc.maestros.model.Productos;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

// Las restricciones de tamaño coinciden con las columnas de la tabla producto
@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "producto")
@Schema(description = "Producto del catálogo de la ferretería")
public class Producto {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(accessMode = Schema.AccessMode.READ_ONLY, example = "1")
    private Long id;

    @NotBlank(message = "La imagen es obligatoria")
    @Size(max = 100, message = "La imagen admite hasta 100 caracteres")
    @Column(name = "url_imagen")
    @Schema(description = "Nombre del archivo de la imagen", example = "taladro.jpg")
    private String urlImagen;

    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 80, message = "El nombre admite hasta 80 caracteres")
    @Column(name = "nombre")
    @Schema(example = "Taladro Percutor 750W")
    private String nombre;

    @NotBlank(message = "La descripción es obligatoria")
    @Size(max = 200, message = "La descripción admite hasta 200 caracteres")
    @Column(name = "descripcion")
    private String descripcion;

    @NotBlank(message = "El detalle es obligatorio")
    @Size(max = 300, message = "El detalle admite hasta 300 caracteres")
    @Column(name = "detalle")
    private String detalle;

    @Positive(message = "El precio debe ser mayor a 0")
    @Column(name = "precio")
    @Schema(description = "Precio en pesos chilenos", example = "39990")
    private int precio;

    @Positive(message = "Debes indicar una categoría")
    @Column(name = "id_CATEGORIA")
    @Schema(description = "Id de una categoría existente", example = "1")
    private int id_CATEGORIA;

    @NotBlank(message = "El SKU es obligatorio")
    @Size(max = 7, message = "El SKU admite hasta 7 caracteres")
    @Column(name = "sku")
    @Schema(description = "Código único del producto", example = "LM-0010")
    private String sku;

    @NotBlank(message = "La marca es obligatoria")
    @Size(max = 40, message = "La marca admite hasta 40 caracteres")
    @Column(name = "marca")
    private String marca;

    @NotBlank(message = "La unidad es obligatoria")
    @Size(max = 10, message = "La unidad admite hasta 10 caracteres")
    @Column(name = "unidad")
    @Schema(example = "Unidad")
    private String unidad;

    @Min(value = 0, message = "El stock no puede ser negativo")
    @Column(name = "stock")
    private int stock;

}
