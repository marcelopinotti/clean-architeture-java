package com.marcelo.vigia.infra.gateway;

import com.marcelo.vigia.core.entities.Incidente;
import com.marcelo.vigia.core.enums.Status;
import com.marcelo.vigia.core.gateway.IncidenteGateway;
import com.marcelo.vigia.infra.gateway.mapper.IncidenteEntityMapper;
import com.marcelo.vigia.infra.persistence.IncidenteRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

@Component
public class IncidenteRepositoryGateway implements IncidenteGateway {

    private final IncidenteRepository repository;
    private final IncidenteEntityMapper mapper;

    public IncidenteRepositoryGateway(IncidenteRepository repository, IncidenteEntityMapper mapper) {
        this.repository = Objects.requireNonNull(repository, "repository is required");
        this.mapper = Objects.requireNonNull(mapper, "mapper is required");
    }

    @Override
    public Incidente salvar(Incidente incidente) {
        return mapper.toDomain(repository.save(mapper.toEntity(incidente)));
    }

    @Override
    public Optional<Incidente> buscarPorId(UUID id) {
        return repository.findById(id).map(mapper::toDomain);
    }

    @Override
    public Optional<Incidente> buscarAtivoPorServico(UUID servicoId) {
        return repository.findFirstByServico_IdAndStatusNotOrderByAbertoEmDesc(servicoId, Status.RESOLVIDO)
                .map(mapper::toDomain);
    }

    @Override
    public List<Incidente> buscarPorServico(UUID servicoId) {
        return repository.findByServico_IdOrderByAbertoEmDesc(servicoId).stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public Incidente atualizar(Incidente incidente) {
        return mapper.toDomain(repository.save(mapper.toEntity(incidente)));
    }


}
