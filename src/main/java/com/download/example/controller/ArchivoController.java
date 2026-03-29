package com.download.example.controller;

import com.download.example.key.DatosArchivo;
import com.download.example.key.GoogleDriveService;
import com.google.api.services.drive.Drive;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.ByteArrayOutputStream;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@RestController
public class ArchivoController {

    // Mapa para guardar temporalmente el ID y el Nombre del archivo de Drive
    private final Map<String, DatosArchivo> tokensDrive = new ConcurrentHashMap<>();

    /**
     * Paso 1: Listar archivos desde Google Drive
     */
    @GetMapping("/archivos")
    public List<Map<String, String>> listarArchivosDesdeDrive() {
        try {
            Drive service = GoogleDriveService.getDriveService();

            // Pedimos a Google el ID y el Nombre de los últimos 20 archivos
            var result = service.files().list()
                    .setPageSize(20)
                    .setFields("files(id, name)")
                    .execute();

            List<Map<String, String>> listaParaWeb = new ArrayList<>();
            for (var file : result.getFiles()) {
                Map<String, String> datos = new HashMap<>();
                datos.put("id", file.getId());
                datos.put("name", file.getName());
                listaParaWeb.add(datos);
            }
            return listaParaWeb;
        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    /**
     * Paso 2: Preparar la descarga y generar un token seguro
     */
    @GetMapping("/preparar")
    public String prepararArchivo(@RequestParam String id, @RequestParam String nombre) {
        // Generamos un identificador único para esta descarga
        String token = UUID.randomUUID().toString();

        // Guardamos el objeto DatosArchivo (ID + Nombre con extensión)
        tokensDrive.put(token, new DatosArchivo(id, nombre));

        return token;
    }

    /**
     * Paso 3: Descarga real del flujo de datos desde la nube al navegador
     */
    @GetMapping("/descargar/{token}")
    public ResponseEntity<byte[]> descargarDesdeDrive(@PathVariable String token) {
        try {
            // Recuperamos los datos usando el token y lo borramos del mapa
            DatosArchivo datos = tokensDrive.remove(token);

            if (datos == null) {
                return ResponseEntity.status(HttpStatus.GONE).build();
            }

            Drive service = GoogleDriveService.getDriveService();
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();

            // "Succionamos" el archivo de los servidores de Google
            service.files().get(datos.id).executeMediaAndDownloadTo(outputStream);
            byte[] contenido = outputStream.toByteArray();

            // Configuramos las cabeceras para que el navegador reconozca el NOMBRE y EXTENSIÓN
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + datos.nombre + "\"")
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .body(contenido);

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }
    }
}