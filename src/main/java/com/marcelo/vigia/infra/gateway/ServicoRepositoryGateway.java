package com.marcelo.vigia.infra.gateway;

import com.marcelo.vigia.core.entities.Servico;
import com.marcelo.vigia.core.gateway.ServicoGateway;
import com.marcelo.vigia.infra.gateway.mapper.ServicoEntityMapper;
import com.marcelo.vigia.infra.persistence.ServicoRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;


@Component
public class ServicoRepositoryGateway implements ServicoGateway {

    private final ServicoRepository repository;
    private final ServicoEntityMapper mapper;

    public ServicoRepositoryGateway(ServicoRepository repository, ServicoEntityMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public Servico salvar(Servico servico) {
        return mapper.toDomain(repository.save(mapper.toEntity(servico)));
    }

    @Override
    public Optional<Servico> buscarPorId(UUID id) {
        return repository.findById(id).map(mapper::toDomain);
    }

    @Override
    public List<Servico> listarTodos() {
        return repository.findAll().stream().map(mapper::toDomain).toList();
    }
}
