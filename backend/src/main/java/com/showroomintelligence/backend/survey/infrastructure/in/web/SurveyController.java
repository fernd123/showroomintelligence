package com.showroomintelligence.backend.survey.infrastructure.in.web;

import com.showroomintelligence.backend.survey.domain.model.QuestionType;
import com.showroomintelligence.backend.survey.domain.model.SurveyOption;
import com.showroomintelligence.backend.survey.domain.model.SurveyQuestion;
import com.showroomintelligence.backend.survey.domain.port.in.SurveyUseCase;
import com.showroomintelligence.backend.survey.domain.port.in.SurveyUseCase.OptionCommand;
import com.showroomintelligence.backend.survey.domain.port.in.SurveyUseCase.QuestionCommand;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Adaptador de entrada (REST) de la encuesta.
 * Lectura y submit: autenticado (la app los usa). Gestión de preguntas: ADMIN/MANAGER.
 */
@RestController
@RequestMapping("/api/v1/survey")
@Tag(name = "Encuesta de personalidad")
public class SurveyController {

    private final SurveyUseCase useCase;

    public SurveyController(SurveyUseCase useCase) {
        this.useCase = useCase;
    }

    @GetMapping("/questions")
    @Operation(summary = "Lista las preguntas de la encuesta")
    public List<QuestionResponse> list(@RequestParam(name = "includeInactive", defaultValue = "false") boolean includeInactive) {
        return useCase.listQuestions(includeInactive).stream().map(QuestionResponse::from).toList();
    }

    @PostMapping("/questions")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    @Operation(summary = "Crea una pregunta con sus opciones y pesos")
    public QuestionResponse create(@RequestBody QuestionRequest req) {
        return QuestionResponse.from(useCase.createQuestion(req.toCommand()));
    }

    @PutMapping("/questions/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    @Operation(summary = "Actualiza una pregunta")
    public QuestionResponse update(@PathVariable UUID id, @RequestBody QuestionRequest req) {
        return QuestionResponse.from(useCase.updateQuestion(id, req.toCommand()));
    }

    @DeleteMapping("/questions/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    @Operation(summary = "Desactiva una pregunta")
    public void deactivate(@PathVariable UUID id) {
        useCase.deactivateQuestion(id);
    }

    @PostMapping("/submit")
    @Operation(summary = "Calcula el vector inicial a partir de las opciones elegidas")
    public VectorResponse submit(@RequestBody SubmitRequest req) {
        return new VectorResponse(useCase.computeVector(req.selectedOptionIds()));
    }

    // --- DTOs ---

    public record OptionRequest(String label, String imageUrl, Map<String, Integer> styleWeights) {}

    public record QuestionRequest(
            @NotBlank String text, QuestionType type, int order, List<OptionRequest> options) {
        QuestionCommand toCommand() {
            List<OptionCommand> opts = options == null ? List.of()
                    : options.stream().map(o -> new OptionCommand(o.label(), o.imageUrl(), o.styleWeights())).toList();
            return new QuestionCommand(text, type, order, opts);
        }
    }

    public record SubmitRequest(List<UUID> selectedOptionIds) {}

    public record VectorResponse(Map<String, Integer> vector) {}

    public record OptionResponse(UUID id, String label, String imageUrl, Map<String, Integer> styleWeights) {
        static OptionResponse from(SurveyOption o) {
            return new OptionResponse(o.id(), o.label(), o.imageUrl(), o.styleWeights());
        }
    }

    public record QuestionResponse(
            UUID id, String text, String type, int order, List<OptionResponse> options, boolean active) {
        static QuestionResponse from(SurveyQuestion q) {
            return new QuestionResponse(q.id(), q.text(), q.type().name(), q.order(),
                    q.options().stream().map(OptionResponse::from).toList(), q.active());
        }
    }
}
