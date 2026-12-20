package com.marcelo.vigia.infra.gateway;

import com.marcelo.vigia.core.entities.ResultadoHttp;
import com.marcelo.vigia.core.gateway.VerificadorHttp;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.time.Duration;

// Gateway que não é banco: implementa a porta VerificadorHttp chamando a URL de verdade.
// O core só recebe um ResultadoHttp e não sabe que existe RestClient.
@Component
public class RestClientVerificadorHttp implements VerificadorHttp {

    private final RestClient restClient;

    public RestClientVerificadorHttp() {
        // Sem timeout, um serviço travado prenderia a thread do scheduler para sempre
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(5));
        factory.setReadTimeout(Duration.ofSeconds(5));
        this.restClient = RestClient.builder().requestFactory(factory).build();
    }

    @Override
    public ResultadoHttp verificar(String url) {
        long inicio = System.nanoTime();
        boolean sucesso;
        try {
            // exchange não lança exceção em 4xx/5xx: só lemos o status
            sucesso = restClient.get().uri(url)
                    .exchange((req, res) -> res.getStatusCode().is2xxSuccessful());
        } catch (Exception e) { // timeout, DNS, conexão recusada = serviço fora
            sucesso = false;
        }
        long tempoMs = Duration.ofNanos(System.nanoTime() - inicio).toMillis();
        return new ResultadoHttp(sucesso, tempoMs);
    }
}
