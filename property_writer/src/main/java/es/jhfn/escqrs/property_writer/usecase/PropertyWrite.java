package es.jhfn.escqrs.property_writer.usecase;

import es.jhfn.escqrs.property_writer.domain.Entity;

public class PropertyWrite {

    private PropertyWriteRepository repository;

    public PropertyWrite(PropertyWriteRepository repository) {
        this.repository = repository;
    }

    public void execute(Entity entity) {
        repository.save(entity);
    }
}
