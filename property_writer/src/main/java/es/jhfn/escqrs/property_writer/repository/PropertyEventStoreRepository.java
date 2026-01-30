package es.jhfn.escqrs.property_writer.repository;

import es.jhfn.escqrs.property_writer.domain.Entity;
import es.jhfn.escqrs.property_writer.domain.Property;
import es.jhfn.escqrs.property_writer.usecase.PropertyWriteRepository;
import org.jooq.DSLContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbitmq.client.RabbitAmqpTemplate;

import static org.jooq.impl.DSL.*;

public class PropertyEventStoreRepository implements PropertyWriteRepository {

    private static final Logger logger = LoggerFactory.getLogger(PropertyEventStoreRepository.class);

    private final DSLContext dsl;
    private final RabbitAmqpTemplate events;

    public PropertyEventStoreRepository(DSLContext dsl, RabbitAmqpTemplate events) {
        this.dsl = dsl;
        this.events = events;
    }

    @Override
    public void save(Entity entity) {

        for(Property property: entity.properties()) {
            logger.info("Saving event for entity {}, property {}:{}", entity.id(), property.id(), property.value());
            var result = dsl.insertInto(table("events"), field("entity_id"), field("property_id"), field("property_value"))
                .values(entity.id(), property.id(), property.value())
                .execute();
            if (result == 1) {
                logger.info("Event saved for entity {} {}:{}", entity.id(), property.id(), property.value());
                events.convertAndSend(String.format("%s.%s.%d", entity.id(), property.id(), property.value()));
                logger.info("Event sent for entity {} {}:{}", entity.id(), property.id(), property.value());
            }
        }
    }
}
