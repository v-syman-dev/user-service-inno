package by.vladislav.user.converter;

import java.sql.Date;
import java.time.YearMonth;

import jakarta.persistence.AttributeConverter;

public class YearMonthDateConverter implements AttributeConverter<YearMonth, Date> {
  @Override
  public Date convertToDatabaseColumn(YearMonth attribute) {
    if (attribute == null) {
      return null;
    }

    return Date.valueOf(attribute.atDay(1));
  }

  @Override
  public YearMonth convertToEntityAttribute(Date dbData) {
    if (dbData == null) {
      return null;
    }

    return YearMonth.from(dbData.toLocalDate());
  }
}
