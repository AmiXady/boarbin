package kz.amixady.boarbin.auth.repository.converter;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import kz.amixady.boarbin.auth.domain.IpAddress;

@Converter(autoApply = true)
public class IpAddressConverter implements AttributeConverter<IpAddress, String> {

    @Override
    public String convertToDatabaseColumn(IpAddress attribute) {
        return attribute != null ? attribute.value() : null;
    }

    @Override
    public IpAddress convertToEntityAttribute(String dbData) {
        return IpAddress.ofNullable(dbData);
    }
}
