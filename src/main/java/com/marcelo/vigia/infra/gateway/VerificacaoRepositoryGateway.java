package com.marcelo.vigia.infra.gateway;

import com.marcelo.vigia.core.entities.Verificacao;
import com.marcelo.vigia.core.gateway.VerificacaoGateway;
import com.marcelo.vigia.infra.gateway.mapper.VerificacaoEntityMapper;
import com.marcelo.vigia.infra.persistence.VerificacaoRepository;
import org.springframework.data.domain.Limit;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Component
public class VerificacaoRepositoryGateway implements VerificacaoGateway {

    private final VerificacaoRepository repository;

    private final VerificacaoEntityMapper mapper;


    public VerificacaoRepositoryGateway(VerificacaoRepository repository, VerificacaoEntityMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public Verificacao salvar(Verificacao verificacao) {
        return mapper.toDomain(repository.save(mapper.toEntity(verificacao)));
    }

    @Override
    public List<Verificacao> buscarUltimas(UUID servicoId, int quantidade) {
        return repository.findByServico_IdOrderByMomentoDesc(servicoId, Limit.of(quantidade)).stream().map(mapper::toDomain).toList();
    }

    @Override
    public Verificacao buscarPorId(UUID id) {
        return repository.findById(id).map(mapper::toDomain).orElse(null);
    }
}
