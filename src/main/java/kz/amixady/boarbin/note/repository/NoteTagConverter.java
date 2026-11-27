package kz.amixady.boarbin.note.repository;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import kz.amixady.boarbin.note.domain.NoteTag;

@Converter(autoApply = true)
public class NoteTagConverter implements AttributeConverter<NoteTag, String> {

    @Override
    public String convertToDatabaseColumn(NoteTag tag) {
        return tag == null ? null : tag.value();
    }

    @Override
    public NoteTag convertToEntityAttribute(String value) {
        return value == null ? null : new NoteTag(value);
    }
}