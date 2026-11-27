package kz.amixady.boarbin.folder.repository;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import kz.amixady.boarbin.folder.domain.FolderName;

@Converter(autoApply = true)
public class FolderNameConverter
        implements AttributeConverter<FolderName, String> {

    @Override
    public String convertToDatabaseColumn(FolderName name) {
        return name == null ? null : name.value();
    }

    @Override
    public FolderName convertToEntityAttribute(String value) {
        return value == null ? null : new FolderName(value);
    }
}