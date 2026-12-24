package devops.devoir01.controller;

import org.springframework.boot.jackson.JacksonComponent;
import org.springframework.context.i18n.LocaleContextHolder;
import tools.jackson.core.JsonGenerator;
import tools.jackson.databind.SerializationContext;
import tools.jackson.databind.ValueSerializer;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAccessor;

@JacksonComponent(type = {LocalDate.class, Instant.class})
public class ApiDateSerializer extends ValueSerializer<TemporalAccessor> {

    @Override
    public void serialize(TemporalAccessor value,
                          JsonGenerator generator,
                          SerializationContext context) {

        String language = LocaleContextHolder.getLocale().getLanguage();

        String pattern;

        if (language.equals("fr"))
            pattern = "dd/MM/yyyy";
        else
            pattern = "MM/dd/yyyy";

        if (value instanceof Instant)
            pattern += " HH:mm:ss";

        DateTimeFormatter formatter = DateTimeFormatter
                .ofPattern(pattern)
                .withZone(ZoneOffset.UTC);

        generator.writeString(formatter.format(value));
    }
}