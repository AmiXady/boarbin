package kz.amixady.boarbin.user.repository;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import kz.amixady.boarbin.user.domain.EmailAddress;

@Converter(autoApply = true)
public class EmailAddressConverter implements AttributeConverter<EmailAddress, String> {

    @Override
    public String convertToDatabaseColumn(EmailAddress attribute) {
        return attribute != null ? attribute.value() : null;
    }

    @Override
    public EmailAddress convertToEntityAttribute(String dbData) {
        return dbData != null ? new EmailAddress(dbData) : null;
    }
}
