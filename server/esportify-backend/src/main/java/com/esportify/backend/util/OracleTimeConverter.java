package com.esportify.backend.util;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalTime;

@Converter
public class OracleTimeConverter implements AttributeConverter<LocalTime, Timestamp> {
    public Timestamp convertToDatabaseColumn(LocalTime value) {
        return value == null ? null : Timestamp.valueOf(LocalDate.of(1970, 1, 1).atTime(value));
    }
    public LocalTime convertToEntityAttribute(Timestamp value) {
        return value == null ? null : value.toLocalDateTime().toLocalTime();
    }
}
