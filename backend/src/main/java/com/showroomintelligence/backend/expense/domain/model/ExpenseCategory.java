package com.showroomintelligence.backend.expense.domain.model;

/**
 * Categoría de gasto de una visita (módulo premium CRM de visitas).
 * Cubre las secciones de la ficha: traslado, hotel, restaurante, catering, merch, evento.
 */
public enum ExpenseCategory {
    TRANSPORT,       // traslado
    HOTEL,
    RESTAURANT,      // restaurante
    CATERING,
    MERCHANDISING,
    EVENT,           // visita experiencial / evento
    OTHER
}
