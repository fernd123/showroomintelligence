package com.showroomintelligence.backend.survey.domain.model;

/** Tipo de pregunta de la encuesta. */
public enum QuestionType {
    VISUAL,   // opciones con imagen
    OPTION,   // opciones de texto
    SCALE     // escala (1..N)
}
