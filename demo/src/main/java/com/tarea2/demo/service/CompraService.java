package com.tarea2.demo.service;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.tarea2.demo.dto.ComprasPorUnidadDTO;

import jakarta.annotation.PostConstruct;
import tools.jackson.databind.ObjectMapper;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.tarea2.demo.dto.CompraUnidadItemDTO;

@Service 
public class CompraService {
    @Value ("${csv.path}")
    private String csvPath;

    private final ObjectMapper objectMapper;
    private final Map<String, Double> valoresUf = new HashMap<>();
    private final Map<String, Double> valoresDolar = new HashMap<>();

    public CompraService(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    private record MindicadorArchivoDto(List<SerieItemDto> serie) {
        @JsonIgnoreProperties(ignoreUnknown = true)
        public record SerieItemDto(String fecha, double valor) {}
    }

    @PostConstruct
    public void cargarDatosLocales(){
        cargarArchivo("uf-2026.json", valoresUf);
        cargarArchivo("dolar-2026.json", valoresDolar);
    }

    private void cargarArchivo(String nombreArchivo, Map<String, Double> destino){
        try {
            ClassPathResource recurso = new ClassPathResource(nombreArchivo);
            try (InputStream is = recurso.getInputStream()) {
               MindicadorArchivoDto datos = objectMapper.readValue(is, MindicadorArchivoDto.class);
               if (datos != null && datos.serie() != null) {
                    for (MindicadorArchivoDto.SerieItemDto item : datos.serie()){
                        if (item.fecha() != null && item.fecha().length() >= 10) {
                            String fechaIso = item.fecha().substring(0,10);
                            destino.put(fechaIso, item.valor());
                        }
                    }
               }
            }
        } catch (Exception e) {
            System.err.println("No se pudo cargar el archivo " + nombreArchivo + ": " + e.getMessage());
            e.printStackTrace();
        }
    }



    public ComprasPorUnidadDTO obtenerComprasPorUnidad (String parametroUnidad){
        Map<String, Double> mapaValores;
        String unidadCsv;

        if("uf".equalsIgnoreCase(parametroUnidad)){
            unidadCsv = "UF";
            mapaValores = valoresUf;
        }else if ("dolar".equalsIgnoreCase(parametroUnidad)) {
            unidadCsv = "USD";
            mapaValores = valoresDolar;
        }else{
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unidad no válida. Use 'uf' o 'dolar'.");
        }

        List<CompraUnidadItemDTO> listaCompras = new ArrayList<>();
        long totalPesos = 0;

        try {
            Path path = Path.of(csvPath);
            if (!Files.exists(path)) {
                throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
                "No se encuentra el archivo CSV: " + path.toAbsolutePath());
            }

            List <String> lineas = Files.readAllLines(path);

            for (int i = 1; i < lineas.size(); i++) {
                String linea = lineas.get(i).trim();
                if (linea.isEmpty()) {
                    continue;
                }

                String[] columnas = linea.split(",");
                int id = Integer.parseInt(columnas[0].trim());
                String producto = columnas[1].trim();
                Double monto = Double.parseDouble(columnas[2].trim());
                String unidad = columnas[3].trim();
                String fecha = columnas[4].trim();

                if (unidad.equalsIgnoreCase(unidadCsv)) {
                    double valor_unidad = consultarValorIndicador(mapaValores, fecha);
                    long monto_pesos = Math.round(monto * valor_unidad);

                    listaCompras.add(new CompraUnidadItemDTO(
                        id, producto, monto, fecha, valor_unidad, monto_pesos
                    ));
                    totalPesos+= monto_pesos;
                }
            }
            
        }catch(ResponseStatusException e){
            throw e;
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error leyendo el archivo CSV", e);
        }
        return new ComprasPorUnidadDTO(unidadCsv, listaCompras, totalPesos);
    }

    private double consultarValorIndicador(Map<String, Double> mapa, String fecha){
            LocalDate fechaIso = LocalDate.parse(fecha);

            for (int i = 0; i < 7; i++) {
                String fechaBuscar = fechaIso.minusDays(i).toString();
                if (mapa.containsKey(fechaBuscar)) {
                    return mapa.get(fechaBuscar);
                }
            }
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No hay cotización disponible para la fecha " + fechaIso);
    }
}
