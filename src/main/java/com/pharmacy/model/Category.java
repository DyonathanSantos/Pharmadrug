package com.pharmacy.model;

/** Categorias permitidas para os produtos do Pharmacy. */
public enum Category {
    MEDICAMENTOS("Medicamentos"),
    VITAMINAS("Vitaminas"),
    DERMOCOSMETICOS("Dermocosméticos"),
    CUIDADOS("Cuidados"),
    HIGIENE("Higiene"),
    SUPLEMENTOS("Suplementos");

    private final String label;

    Category(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    /** Lê tanto os novos valores do Enum quanto categorias antigas já gravadas no SQLite. */
    public static Category fromDatabase(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Categoria do produto não informada.");
        }

        String normalized = value.trim();
        for (Category category : values()) {
            if (category.name().equalsIgnoreCase(normalized)
                    || category.label.equalsIgnoreCase(normalized)) {
                return category;
            }
        }

        if (normalized.equalsIgnoreCase("Cuidados com a pele")) {
            return CUIDADOS;
        }
        if (normalized.equalsIgnoreCase("Dermocosmeticos")) {
            return DERMOCOSMETICOS;
        }

        throw new IllegalArgumentException("Categoria não reconhecida no banco: " + value);
    }

    @Override
    public String toString() {
        return label;
    }
}
