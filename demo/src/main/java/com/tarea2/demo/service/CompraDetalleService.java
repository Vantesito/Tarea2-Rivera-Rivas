package com.tarea2.demo.service;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.tarea2.demo.dto.CompraDetalleDTO;

import jakarta.annotation.PostConstruct;
import tools.jackson.databind.ObjectMapper;

@Service
public class CompraDetalleService {

    @Value("${csv.path}")
    private String csvPath;

    private final ObjectMapper objectMapper;
    private final Map<String, Double> valoresUf = new HashMap<>();
    private final Map<String, Double> valoresDolar = new HashMap<>();

    public CompraDetalleService(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    private record SerieMindicador(List<ItemSerie> serie) {
        @JsonIgnoreProperties(ignoreUnknown = true)
        public record ItemSerie(String fecha, double valor) {}
    }

    @PostConstruct
    public void cargarValoresLocales() {
        cargarArchivo("uf-2026.json", valoresUf);
        cargarArchivo("dolar-2026.json", valoresDolar);
    }

    private void cargarArchivo(String nombreArchivo, Map<String, Double> destino) {
        try (InputStream is = new ClassPathResource(nombreArchivo).getInputStream()) {
            SerieMindicador datos = objectMapper.readValue(is, SerieMindicador.class);
            if (datos != null && datos.serie() != null) {
                for (SerieMindicador.ItemSerie item : datos.serie()) {
                    if (item.fecha() != null && item.fecha().length() >= 10) {
                        destino.put(item.fecha().substring(0, 10), item.valor());
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("No se pudo cargar el archivo " + nombreArchivo + ": " + e.getMessage());
        }
    }

    public CompraDetalleDTO obtenerDetalle(int idBuscado) {
        try {
            Path path = Path.of(csvPath);
            if (!Files.exists(path)) {
                throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
                    "No se encuentra el archivo CSV: " + path.toAbsolutePath());
            }

            List<String> lineas = Files.readAllLines(path);

            for (int i = 1; i < lineas.size(); i++) {
                String linea = lineas.get(i).trim();
                if (linea.isEmpty()) {
                    continue;
                }

                String[] columnas = linea.split(",");
                int id = Integer.parseInt(columnas[0].trim());
                if (id != idBuscado) {
                    continue;
                }

                String producto = columnas[1].trim();
                double monto = Double.parseDouble(columnas[2].trim());
                String unidad = columnas[3].trim();
                String fecha = columnas[4].trim();

                Map<String, Double> valores;
                if ("UF".equalsIgnoreCase(unidad)) {
                    valores = valoresUf;
                } else if ("USD".equalsIgnoreCase(unidad)) {
                    valores = valoresDolar;
                } else {
                    throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
                        "Unidad desconocida en el CSV para la compra " + id + ": " + unidad);
                }

                double valorUnidad = buscarValor(valores, fecha);
                long montoPesos = Math.round(monto * valorUnidad);

                return new CompraDetalleDTO(id, producto, monto, unidad, fecha, valorUnidad, montoPesos);
            }
        } catch (ResponseStatusException e) {
            throw e;
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
                "Error leyendo el archivo CSV", e);
        }

        throw new ResponseStatusException(HttpStatus.NOT_FOUND,
            "No existe una compra con id " + idBuscado);
    }

    // Si no hay valor para la fecha exacta (fin de semana o feriado), usa el último día anterior con valor.
    private double buscarValor(Map<String, Double> valores, String fecha) {
        LocalDate fechaCompra = LocalDate.parse(fecha);

        for (int i = 0; i < 7; i++) {
            Double valor = valores.get(fechaCompra.minusDays(i).toString());
            if (valor != null) {
                return valor;
            }
        }
        throw new ResponseStatusException(HttpStatus.NOT_FOUND,
            "No hay cotización disponible para la fecha " + fechaCompra);
    }
}
