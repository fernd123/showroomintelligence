package com.showroomintelligence.backend.visit.domain.model;

import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Agregado raíz de una visita al showroom.
 *
 * <p>Es mutable de forma controlada: las interacciones se acumulan y de ellas se
 * derivan el <b>Lead Score</b> (suma de pesos) y el <b>vector de estilo de salida</b>
 * (mezcla del vector inicial de la encuesta con los pesos de las colecciones tocadas).
 */
public class Visit {

    private final UUID id;
    private final UUID showroomId;
    private final String visitorName;
    private final String visitorEmail;
    private final String visitorPhone;
    private final String visitorType;
    private final String companyName;          // opcional: si acude como empresa
    private final UUID assignedSalesId;         // opcional: comercial asignado (null = libre)
    private final Map<String, Integer> initialVector;  // de la encuesta
    private final List<Interaction> interactions;
    private final String generalComments;
    private final Instant startedAt;
    private Instant finishedAt;
    private VisitStatus status;
    private String cancelReason;

    public Visit(UUID id, UUID showroomId, String visitorName, String visitorEmail, String visitorPhone,
                 String visitorType, String companyName, UUID assignedSalesId,
                 Map<String, Integer> initialVector, List<Interaction> interactions,
                 Instant startedAt, Instant finishedAt, VisitStatus status) {
        this(id, showroomId, visitorName, visitorEmail, visitorPhone, visitorType, companyName, assignedSalesId,
                initialVector, interactions, null, startedAt, finishedAt, status);
    }

    public Visit(UUID id, UUID showroomId, String visitorName, String visitorEmail, String visitorPhone,
                 String visitorType, String companyName, UUID assignedSalesId,
                 Map<String, Integer> initialVector, List<Interaction> interactions, String generalComments,
                 Instant startedAt, Instant finishedAt, VisitStatus status) {
        if (showroomId == null) {
            throw new IllegalArgumentException("showroomId obligatorio");
        }
        this.id = id;
        this.showroomId = showroomId;
        this.visitorName = visitorName;
        this.visitorEmail = visitorEmail;
        this.visitorPhone = visitorPhone;
        this.visitorType = visitorType;
        this.companyName = companyName;
        this.assignedSalesId = assignedSalesId;
        this.initialVector = initialVector == null ? new LinkedHashMap<>() : new LinkedHashMap<>(initialVector);
        this.interactions = interactions == null ? new ArrayList<>() : new ArrayList<>(interactions);
        this.generalComments = generalComments;
        this.startedAt = startedAt == null ? Instant.now() : startedAt;
        this.finishedAt = finishedAt;
        this.status = status == null ? VisitStatus.ACTIVE : status;
    }

    /** Crea una visita nueva (activa). */
    public static Visit start(UUID showroomId, String visitorName, String visitorEmail, String visitorPhone,
                              String visitorType, String companyName, UUID assignedSalesId,
                              Map<String, Integer> initialVector) {
        return new Visit(UUID.randomUUID(), showroomId, visitorName, visitorEmail, visitorPhone, visitorType,
                companyName, assignedSalesId, initialVector, new ArrayList<>(), null,
                Instant.now(), null, VisitStatus.ACTIVE);
    }

    /** Registra una interacción. No se permite si la visita ya está finalizada. */
    public Interaction addInteraction(UUID collectionId, InteractionType type) {
        if (status == VisitStatus.FINISHED) {
            throw new IllegalStateException("La visita ya está finalizada");
        }
        Interaction interaction = new Interaction(UUID.randomUUID(), collectionId, type, Instant.now());
        interactions.add(interaction);
        return interaction;
    }

    /** Cierra la visita. */
    public void finish() {
        if (status != VisitStatus.ACTIVE) {
            throw new IllegalStateException("La visita no está activa");
        }
        this.status = VisitStatus.FINISHED;
        this.finishedAt = Instant.now();
    }

    /** Cancela la visita con un motivo. */
    public void cancel(String reason) {
        if (status == VisitStatus.CANCELLED) {
            throw new IllegalStateException("La visita ya está cancelada");
        }
        this.status = VisitStatus.CANCELLED;
        this.finishedAt = Instant.now();
        this.cancelReason = reason;
    }

    /** Restaura el motivo de cancelación al reconstruir desde persistencia. */
    public void restoreCancelReason(String reason) {
        this.cancelReason = reason;
    }

    /** Lead Score = suma de los pesos de todas las interacciones. */
    public int leadScore() {
        return interactions.stream().mapToInt(i -> i.type().weight()).sum();
    }

    /** ¿Es un lead caliente? Umbral de negocio. */
    public boolean isHotLead() {
        return leadScore() >= 100;
    }

    /** Interest Score por colección (suma de pesos agrupada por pieza). */
    public Map<UUID, Integer> interestScoreByCollection() {
        Map<UUID, Integer> scores = new LinkedHashMap<>();
        for (Interaction i : interactions) {
            scores.merge(i.collectionId(), i.type().weight(), Integer::sum);
        }
        return scores;
    }

    public UUID id() { return id; }
    public UUID showroomId() { return showroomId; }
    public String visitorName() { return visitorName; }
    public String visitorEmail() { return visitorEmail; }
    public String visitorPhone() { return visitorPhone; }
    public String visitorType() { return visitorType; }
    public String companyName() { return companyName; }
    public UUID assignedSalesId() { return assignedSalesId; }
    public Map<String, Integer> initialVector() { return new LinkedHashMap<>(initialVector); }
    public List<Interaction> interactions() { return List.copyOf(interactions); }
    public String generalComments() { return generalComments; }
    public Instant startedAt() { return startedAt; }
    public Instant finishedAt() { return finishedAt; }
    public VisitStatus status() { return status; }
    public String cancelReason() { return cancelReason; }
}
