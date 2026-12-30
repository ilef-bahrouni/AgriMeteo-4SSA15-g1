package esprit.tn.irrigationservice.Services;

import esprit.tn.irrigationservice.Domain.*;
import esprit.tn.irrigationservice.client.FieldClient;
import esprit.tn.irrigationservice.exception.ResourceNotFoundException;
import esprit.tn.irrigationservice.repository.*;
import esprit.tn.irrigationservice.security.CurrentUser;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
@RequiredArgsConstructor
public class IrrigationSystemServiceImp implements IrrigationSystemService {

    private final IrrigationSystemRepository repository;
    private final CurrentUser currentUser;
    private final FieldClient fieldClient;

    @Override
    public IrrigationSystem add(IrrigationSystem entity) {
        entity.setId(null);
        prepare(entity);
        return repository.save(entity);
    }

    @Override
    public List<IrrigationSystem> getAll() {
        return currentUser.isAdmin() ? repository.findAll() : repository.findByUserId(currentUser.id());
    }

    @Override
    public Optional<IrrigationSystem> getById(Long id) {
        Optional<IrrigationSystem> found = repository.findById(id);
        found.ifPresent(s -> currentUser.checkOwner(s.getUserId()));
        return found;
    }

    @Override
    public IrrigationSystem update(Long id, IrrigationSystem entity) {
        find(id);
        entity.setId(id);
        prepare(entity);
        return repository.save(entity);
    }

    @Override
    public void delete(Long id) {
        repository.delete(find(id));
    }

    private IrrigationSystem find(Long id) {
        return getById(id).orElseThrow(() -> new ResourceNotFoundException("Systeme " + id + " introuvable."));
    }

    private void prepare(IrrigationSystem entity) {
        entity.setUserId(fieldClient.findById(entity.getFieldId()).ownerId());
        if (entity.getStatus() == null) {
            entity.setStatus(SystemStatus.ACTIVE);
        }
    }
}
