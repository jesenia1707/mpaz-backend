
package main.java.com.example.demo.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.util.UriUtils;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

@Service
public class SupabaseStorageService {

    @Value("${supabase.url}")
    private String supabaseUrl;

    @Value("${supabase.storage.bucket}")
    private String bucket;

    @Value("${supabase.storage.key}")
    private String secretKey;

    private final RestTemplate restTemplate = new RestTemplate();

    public String subirArchivo(MultipartFile archivo)
            throws IOException {

        if (archivo == null || archivo.isEmpty()) {
            throw new IllegalArgumentException(
                    "Debe seleccionar un archivo.");
        }

        String nombreOriginal = archivo.getOriginalFilename();

        if (nombreOriginal == null || nombreOriginal.isBlank()) {
            throw new IllegalArgumentException(
                    "El archivo no tiene un nombre válido.");
        }

        String nombreSeguro = UUID.randomUUID()
                + "_" + nombreOriginal.replaceAll("[^a-zA-Z0-9._-]", "_");

        String ruta = "materiales/" + nombreSeguro;

        String url = supabaseUrl
                + "/storage/v1/object/"
                + UriUtils.encodePathSegment(bucket, StandardCharsets.UTF_8)
                + "/"
                + UriUtils.encodePath(ruta, StandardCharsets.UTF_8);

        HttpHeaders headers = new HttpHeaders();
        headers.set("apikey", secretKey);
        headers.setBearerAuth(secretKey);
        headers.setContentType(
                archivo.getContentType() != null
                        ? MediaType.parseMediaType(archivo.getContentType())
                        : MediaType.APPLICATION_OCTET_STREAM);
        headers.set("x-upsert", "false");

        ByteArrayResource recurso = new ByteArrayResource(archivo.getBytes()) {
            @Override
            public String getFilename() {
                return nombreSeguro;
            }
        };

        HttpEntity<ByteArrayResource> request = new HttpEntity<>(recurso, headers);

        restTemplate.exchange(
                url,
                HttpMethod.POST,
                request,
                String.class);

        return ruta;
    }
}
