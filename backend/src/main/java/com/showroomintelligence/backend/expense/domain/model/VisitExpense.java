package com.showroomintelligence.backend.expense.domain.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Gasto de una visita (CRM premium). Superconjunto de campos para cubrir todas las
 * categorías (traslado, hotel, restaurante, catering, merchandising, evento) en una
 * sola tabla; cada categoría usa los que necesita. N gastos por visita (CRUD).
 */
public record VisitExpense(
        UUID id,
        UUID visitId,
        ExpenseCategory category,
        BigDecimal cost,
        String responsible,      // "a cargo de"
        Integer people,
        LocalDate date,
        String time,             // hora "HH:mm"
        String notes,            // observaciones / intolerancias / peticiones
        // Traslado
        String pickup,
        String destination,
        String serviceType,      // INTERNO, TAXI, ALQUILER, TREN, AVION
        // Hotel
        Integer rooms,
        String roomType,
        LocalDate checkIn,
        LocalDate checkOut,
        String location,
        // Restaurante
        String placeName,
        // Catering
        String mealType,         // DESAYUNO, ALMUERZO, COMIDA, CENA
        // Merchandising
        Integer bags,
        String description
) {
    public VisitExpense {
        if (visitId == null) throw new IllegalArgumentException("visitId obligatorio");
        if (category == null) throw new IllegalArgumentException("category obligatoria");
        if (cost == null || cost.signum() < 0) throw new IllegalArgumentException("cost debe ser >= 0");
    }
}
