package es.jhfn.escqrs.property_writer;

import com.rabbitmq.client.amqp.Environment;
import com.rabbitmq.client.amqp.impl.AmqpEnvironmentBuilder;
import es.jhfn.escqrs.property_writer.repository.PropertyEventStoreRepository;
import es.jhfn.escqrs.property_writer.usecase.PropertyWrite;
import es.jhfn.escqrs.property_writer.usecase.PropertyWriteRepository;
import org.jooq.DSLContext;
import org.jooq.SQLDialect;
import org.jooq.impl.DataSourceConnectionProvider;
import org.jooq.impl.DefaultConfiguration;
import org.jooq.impl.DefaultDSLContext;
import org.springframework.amqp.core.FanoutExchange;
import org.springframework.amqp.rabbitmq.client.AmqpConnectionFactory;
import org.springframework.amqp.rabbitmq.client.RabbitAmqpTemplate;
import org.springframework.amqp.rabbitmq.client.SingleAmqpConnectionFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.datasource.TransactionAwareDataSourceProxy;

import javax.sql.DataSource;

@Configuration
public class PropertyWriterConfig {

    @Bean
    public PropertyWrite propertyWrite(PropertyWriteRepository repository) {
        return new PropertyWrite(repository);
    }

    @Bean
    public PropertyWriteRepository  propertyRepository(DSLContext dsl, RabbitAmqpTemplate rabbitAmqpTemplate) {
        return new PropertyEventStoreRepository(dsl, rabbitAmqpTemplate);
    }

    @Autowired
    private DataSource dataSource;

    @Bean
    public DataSourceConnectionProvider connectionProvider() {
        return new DataSourceConnectionProvider
            (new TransactionAwareDataSourceProxy(dataSource));
    }

    public DefaultConfiguration configuration() {
        DefaultConfiguration jooqConfiguration = new DefaultConfiguration();
        jooqConfiguration.set(connectionProvider());
        jooqConfiguration.setSQLDialect(SQLDialect.POSTGRES);

        return jooqConfiguration;
    }

    @Bean
    public DefaultDSLContext dsl() {
        var dsl = new DefaultDSLContext(configuration());
        dsl.setSchema("event").execute();

        return dsl;
    }

    public Environment environment(String host, String user, String password, int port) {
        return new AmqpEnvironmentBuilder()
            .connectionSettings()
            .port(port)
            .host(host)
            .username(user)
            .password(password)
            .environmentBuilder()
            .build();
    }

    @Bean
    public AmqpConnectionFactory connectionFactory(@Value("${rabbitmq.host}") String host,
                                                   @Value("${rabbitmq.user}") String user,
                                                   @Value("${rabbitmq.user}") String password,
                                                   @Value("${rabbitmq.port}") int port) {
        return new SingleAmqpConnectionFactory(environment(host, user, password, port));
    }

    @Bean
    public RabbitAmqpTemplate eventStore(AmqpConnectionFactory connectionFactory) {
        var rabbitAmqpTemplate = new RabbitAmqpTemplate(connectionFactory);
        rabbitAmqpTemplate.setExchange("eventStore");

        return rabbitAmqpTemplate;
    }

    @Bean
    public FanoutExchange eventStoreExchange() {
        return new FanoutExchange("eventStore");
    }
}
