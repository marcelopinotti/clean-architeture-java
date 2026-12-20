package com.marcelo.vigia.core.gateway;

import com.marcelo.vigia.core.entities.ResultadoHttp;

public interface VerificadorHttp {
    ResultadoHttp verificar(String url);
}
