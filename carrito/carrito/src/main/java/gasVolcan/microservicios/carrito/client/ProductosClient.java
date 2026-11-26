package gasVolcan.microservicios.carrito.client;

import gasVolcan.microservicios.carrito.dto.ProductoDto;
import gasVolcan.microservicios.carrito.dto.StockRequest;
import gasVolcan.microservicios.carrito.exception.ApiException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class ProductosClient {

    private final RestClient restClient;

    public ProductosClient(@Value("${productos.base-url}") String baseUrl) {
        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .build();
    }

    public ProductoDto obtenerPorId(Long id) {
        try {
            return restClient.get()
                    .uri("/api/productos/{id}", id)
                    .retrieve()
                    .body(ProductoDto.class);
        } catch (HttpClientErrorException.NotFound e) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Producto no encontrado: " + id);
        } catch (Exception e) {
            throw new ApiException(HttpStatus.BAD_GATEWAY, "Error al consultar ms-productos: " + e.getMessage());
        }
    }

    public List<ProductoDto> obtenerPorIds(List<Long> ids) {
        if (ids == null || ids.isEmpty()) return Collections.emptyList();
        String joined = ids.stream().map(String::valueOf).collect(Collectors.joining(","));
        try {
            return restClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/api/productos/lote")
                            .queryParam("ids", joined)
                            .build())
                    .retrieve()
                    .body(new ParameterizedTypeReference<>() {});
        } catch (Exception e) {
            throw new ApiException(HttpStatus.BAD_GATEWAY, "Error al consultar lote de productos: " + e.getMessage());
        }
    }

    public void descontarStock(Long productoId, int cantidad) {
        try {
            restClient.post()
                    .uri("/api/productos/{id}/stock/descontar", productoId)
                    .headers(this::aplicarBearerToken)
                    .body(new StockRequest(cantidad))
                    .retrieve()
                    .toBodilessEntity();
        } catch (HttpClientErrorException.Conflict e) {
            throw new ApiException(HttpStatus.CONFLICT, "Stock insuficiente para el producto " + productoId);
        } catch (HttpClientErrorException.NotFound e) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Producto no encontrado: " + productoId);
        } catch (Exception e) {
            throw new ApiException(HttpStatus.BAD_GATEWAY, "No se pudo descontar stock: " + e.getMessage());
        }
    }

    public void reponerStock(Long productoId, int cantidad) {
        try {
            restClient.post()
                    .uri("/api/productos/{id}/stock/reponer", productoId)
                    .headers(this::aplicarBearerToken)
                    .body(new StockRequest(cantidad))
                    .retrieve()
                    .toBodilessEntity();
        } catch (Exception e) {
            throw new ApiException(HttpStatus.BAD_GATEWAY, "No se pudo reponer stock: " + e.getMessage());
        }
    }

    private void aplicarBearerToken(HttpHeaders headers) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth instanceof JwtAuthenticationToken jwtAuth) {
            headers.setBearerAuth(jwtAuth.getToken().getTokenValue());
        }
    }
}