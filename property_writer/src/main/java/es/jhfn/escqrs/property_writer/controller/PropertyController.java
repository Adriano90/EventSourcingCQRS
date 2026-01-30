package es.jhfn.escqrs.property_writer.controller;

import es.jhfn.escqrs.property_writer.domain.Entity;
import es.jhfn.escqrs.property_writer.usecase.PropertyWrite;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class PropertyController {

    @Autowired
    private PropertyWrite useCase;

    @PutMapping("entities/{entityId}/properties/{propertyId}")
    public void add(@PathVariable("entityId") String entityId,
                    @PathVariable("propertyId") String propertyId,
                    @RequestBody Property property) {
        var entity = new Entity(entityId, List.of(new es.jhfn.escqrs.property_writer.domain.Property(propertyId, property.value)));
        useCase.execute(entity);
    }

    public record Property(int value) {}
}
