package gasVolcan.microservicios.carrito.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(
    name = "carrito_item",
    uniqueConstraints = @UniqueConstraint(name = "uk_usuario_producto", columnNames = {"usuario_id", "producto_id"})
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CarritoItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "usuario_id", nullable = false)
    private Long usuarioId;

    @Column(name = "producto_id", nullable = false)
    private Long productoId;

    @Column(nullable = false)
    private Integer cantidad;
}