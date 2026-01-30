package es.jhfn.escqrs.property_writer.domain;

import java.util.List;

public record Entity(String id, List<Property> properties) {

}
