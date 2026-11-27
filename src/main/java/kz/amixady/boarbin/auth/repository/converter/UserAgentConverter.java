package kz.amixady.boarbin.auth.repository.converter;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import kz.amixady.boarbin.auth.domain.UserAgent;

@Converter(autoApply = true)
public class UserAgentConverter implements AttributeConverter<UserAgent, String> {

    @Override
    public String convertToDatabaseColumn(UserAgent attribute) {
        return attribute != null ? attribute.value() : null;
    }

    @Override
    public UserAgent convertToEntityAttribute(String dbData) {
        return UserAgent.ofNullable(dbData);
    }
}
