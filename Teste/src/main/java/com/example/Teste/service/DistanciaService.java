package com.example.Teste.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
public class DistanciaService {

    // Injeta o valor da chave da API do application.properties
    @Value("${openrouteservice.api.key}")
    private String orsApiKey;

    // RestTemplate instanciado (melhor seria injetá-lo, mas vamos manter a sua estrutura)
    private final RestTemplate restTemplate = new RestTemplate();

    public double calcularDistanciaKm(String origem, String destino) {

        double[] c1 = buscarCoordenadas(origem);
        double[] c2 = buscarCoordenadas(destino);

        if (c1 == null || c2 == null) {
            log.warn("Coordenadas nulas! Retornando -1.");
            return -1;
        }

        // Mantemos a fórmula Haversine para calcular a distância entre os dois pontos
        return haversine(c1[0], c1[1], c2[0], c2[1]);
    }

    /**
     * Busca coordenadas (latitude e longitude) usando a API Geocoding do OpenRouteService (ORS).
     */
    private double[] buscarCoordenadas(String endereco) {
        try {
            // 1. NORMALIZAÇÃO: Limpa a string para evitar erros de busca
            String enderecoNormalizado = endereco
                    .replace(",", " ") 
                    .replace(".", "")  
                    .replaceAll("\\s+", " ")
                    .trim();
            
            // 2. CODIFICAÇÃO
            String encoded = URLEncoder.encode(enderecoNormalizado, StandardCharsets.UTF_8);

            // Endpoint de Geocoding do OpenRouteService. Usamos a API Key e o texto limpo.
            String url =
                "https://api.openrouteservice.org/geocode/search?api_key=" + orsApiKey + "&text=" + encoded + "&limit=1";

            log.info("URL de Busca ORS: " + url);

            // 3. CONFIGURAÇÃO HTTP: O ORS exige o cabeçalho Accept
            var headers = new HttpHeaders();
            headers.set("Accept", "application/json, application/geo+json");
            
            var entity = new HttpEntity<>(headers);

            // 4. REQUISIÇÃO HTTP: Retorna um Map<String, Object> (FeatureCollection GeoJSON)
            var response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    entity,
                    new ParameterizedTypeReference<Map<String, Object>>() {}
            );

            Map<String, Object> body = response.getBody();
            
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> features = (List<Map<String, Object>>) body.get("features");

            log.info("Status HTTP: " + response.getStatusCode() + " - Features encontradas: " + (features != null ? features.size() : 0));

            if (features == null || features.isEmpty()) {
                log.warn("Nenhuma feature encontrada pelo OpenRouteService.");
                return null;
            }

            // 5. EXTRAÇÃO DE LATITUDE E LONGITUDE: A coordenada está aninhada
            @SuppressWarnings("unchecked")
            Map<String, Object> geometry = (Map<String, Object>) features.get(0).get("geometry");
            
            @SuppressWarnings("unchecked")
            List<Double> coordinates = (List<Double>) geometry.get("coordinates");

            // O ORS retorna [longitude, latitude] no GeoJSON, precisamos inverter:
            double lon = coordinates.get(0);
            double lat = coordinates.get(1);

            return new double[]{lat, lon};

        } catch (Exception e) {
            log.warn("Erro no OpenRouteService: " + e.getMessage());
            return null;
        }
    }


    /**
     * Calcula a distância entre dois pontos (Haversine).
     */
    private double haversine(double lat1, double lon1, double lat2, double lon2) {
        final double R = 6371; // Raio médio da Terra em km
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);

        double a =
                Math.sin(dLat / 2) * Math.sin(dLat / 2)
                        + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                        * Math.sin(dLon / 2) * Math.sin(dLon / 2);

        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));

        return R * c;
    }
}