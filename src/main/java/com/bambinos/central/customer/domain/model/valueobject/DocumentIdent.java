package com.bambinos.central.customer.domain.model.valueobject;

import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.Getter;

import java.util.Objects;

@Getter
@Embeddable
public class DocumentIdent {
    @Enumerated(EnumType.STRING)
    private DocumentType documentType;

    private String number;

    protected DocumentIdent() {}

    public DocumentIdent(DocumentType type, String number){
        if(type == null){
            throw new IllegalArgumentException("Document type cannot be null");
        }
        if(number == null || number.isBlank()){
            throw new IllegalArgumentException("Document number cannot be null or empty");
        }
        this.documentType = type;
        this.number = number.trim();
    }

    @Override
    public boolean equals(Object o){
        if(this == o) return true;
        if(!(o instanceof DocumentIdent that)) return false;
        return documentType == that.documentType && number.equals(that.number);
    }

    @Override
    public int hashCode(){
        return Objects.hash(documentType, number);
    }

    @Override
    public String toString(){
        return "DocumentIdent{type='" + documentType + "', number='" + number + "'}";
    }

}
