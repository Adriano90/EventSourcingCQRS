package es.jhfn.escqrs.property_writer.usecase;

import es.jhfn.escqrs.property_writer.domain.Entity;

public interface PropertyWriteRepository {
    void save(Entity entity);
}
