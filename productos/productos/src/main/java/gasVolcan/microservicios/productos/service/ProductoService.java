package gasVolcan.microservicios.productos.service;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import gasVolcan.microservicios.productos.dto.ProductoRequest;
import gasVolcan.microservicios.productos.dto.ProductoResponse;
import gasVolcan.microservicios.productos.exception.ProductoNoEncontradoException;
import gasVolcan.microservicios.productos.exception.StockInsuficienteException;
import gasVolcan.microservicios.productos.model.Producto;
import gasVolcan.microservicios.productos.repository.ProductoRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ProductoService {

    private final ProductoRepository repository;

    
    @Transactional(readOnly = true)
    public List<ProductoResponse> listar(String nombre) {
        List<Producto> productos = (nombre == null || nombre.isBlank())
                ? repository.findAll()
                : repository.findByNombreContainingIgnoreCase(nombre.trim());
        return productos.stream().map(ProductoResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public ProductoResponse obtener(Long id) {
        return ProductoResponse.from(buscar(id));
    }

    
    @Transactional(readOnly = true)
    public List<ProductoResponse> obtenerPorIds(List<Long> ids) {
        return repository.findAllById(ids).stream().map(ProductoResponse::from).toList();
    }



    @Transactional
    public ProductoResponse crear(ProductoRequest req) {
        Producto producto = Producto.builder()
                .nombre(req.nombre().trim())
                .descripcion(req.descripcion())
                .precio(req.precio())
                .stock(req.stock())
                .imagen(req.imagen())
                .build();
        return ProductoResponse.from(repository.save(producto));
    }

    @Transactional
    public ProductoResponse actualizar(Long id, ProductoRequest req) {
        Producto producto = buscar(id);
        producto.setNombre(req.nombre().trim());
        producto.setDescripcion(req.descripcion());
        producto.setPrecio(req.precio());
        producto.setStock(req.stock());
        producto.setImagen(req.imagen());
        return ProductoResponse.from(repository.save(producto));
    }

    @Transactional
    public void eliminar(Long id) {
        if (!repository.existsById(id)) {
            throw new ProductoNoEncontradoException(id);
        }
        repository.deleteById(id);
    }

    

    @Transactional
    public ProductoResponse descontarStock(Long id, int cantidad) {
        int filas = repository.descontarStock(id, cantidad);
        if (filas == 0) {
      
            Producto producto = buscar(id);
            throw new StockInsuficienteException(producto.getNombre(), producto.getStock(), cantidad);
        }
        return ProductoResponse.from(buscar(id));
    }

    @Transactional
    public ProductoResponse reponerStock(Long id, int cantidad) {
        if (repository.reponerStock(id, cantidad) == 0) {
            throw new ProductoNoEncontradoException(id);
        }
        return ProductoResponse.from(buscar(id));
    }

    private Producto buscar(Long id) {
        return repository.findById(id).orElseThrow(() -> new ProductoNoEncontradoException(id));
    }
}

