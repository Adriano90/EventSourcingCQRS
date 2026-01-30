package es.jhfn.escqrs.property_writer.repository;

import com.rabbitmq.client.ConnectionFactory;
import es.jhfn.escqrs.property_writer.domain.Entity;
import es.jhfn.escqrs.property_writer.domain.Property;
import es.jhfn.escqrs.property_writer.usecase.PropertyWriteRepository;
import org.jooq.DSLContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbitmq.client.RabbitAmqpTemplate;

import java.io.IOException;
import java.util.concurrent.TimeoutException;

public class PropertyEventStoreRepository implements PropertyWriteRepository {

    private static final Logger logger = LoggerFactory.getLogger(PropertyEventStoreRepository.class);

    private final DSLContext dsl;
    private final RabbitAmqpTemplate events;

    public PropertyEventStoreRepository(DSLContext dsl, RabbitAmqpTemplate events) {
        this.dsl = dsl;
        this.events = events;
    }

    private static final String INSERT =
        """
        INSERT INTO "event".events
        (entity_id, property_id, property_value)
        VALUES('%s', '%s', %d);
        """;

    @Override
    public void save(Entity entity) {

        for(Property property: entity.properties()) {
            logger.info("Saving event for entity {}, property {}:{}", entity.id(), property.id(), property.value());
            var result = dsl.query(String.format(INSERT, entity.id(), property.id(), property.value()))
                .execute();

            result = dsl.insertInto()
            if (result == 1) {
                logger.info("Event saved for entity {} {}:{}", entity.id(), property.id(), property.value());
                events.convertAndSend(String.format("%s.%s.%d", entity.id(), property.id(), property.value()));
                logger.info("Event sent for entity {} {}:{}", entity.id(), property.id(), property.value());
            }
        }
    }
}
