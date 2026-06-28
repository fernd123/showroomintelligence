package com.showroomintelligence.backend.shared.config;

import com.showroomintelligence.backend.auth.domain.model.Role;
import com.showroomintelligence.backend.auth.domain.model.User;
import com.showroomintelligence.backend.auth.domain.port.out.PasswordHasher;
import com.showroomintelligence.backend.auth.domain.port.out.UserRepository;
import com.showroomintelligence.backend.collection.domain.model.StyleWeight;
import com.showroomintelligence.backend.collection.domain.port.in.ManageCollectionUseCase;
import com.showroomintelligence.backend.collection.domain.port.in.ManageCollectionUseCase.CreateCollectionCommand;
import com.showroomintelligence.backend.collection.domain.port.out.CollectionRepository;
import com.showroomintelligence.backend.expense.domain.model.ResponsibleOption;
import com.showroomintelligence.backend.expense.domain.port.out.ResponsibleOptionRepository;
import com.showroomintelligence.backend.gamification.domain.model.MissionGoalType;
import com.showroomintelligence.backend.gamification.domain.port.in.ManageMissionUseCase;
import com.showroomintelligence.backend.gamification.domain.port.in.ManageMissionUseCase.CreateMissionCommand;
import com.showroomintelligence.backend.gamification.domain.port.out.MissionRepository;
import com.showroomintelligence.backend.visitortype.domain.port.in.ManageVisitorTypeUseCase;
import com.showroomintelligence.backend.visitortype.domain.port.in.ManageVisitorTypeUseCase.VisitorTypeCommand;
import com.showroomintelligence.backend.visitortype.domain.port.out.VisitorTypeRepository;
import com.showroomintelligence.backend.survey.domain.model.QuestionType;
import com.showroomintelligence.backend.survey.domain.port.in.SurveyUseCase;
import com.showroomintelligence.backend.survey.domain.port.in.SurveyUseCase.OptionCommand;
import com.showroomintelligence.backend.survey.domain.port.in.SurveyUseCase.QuestionCommand;
import com.showroomintelligence.backend.survey.domain.port.out.SurveyQuestionRepository;
import com.showroomintelligence.backend.module.domain.model.PremiumModule;
import com.showroomintelligence.backend.module.domain.port.in.ManageModulesUseCase;
import com.showroomintelligence.backend.showroom.domain.model.Showroom;
import com.showroomintelligence.backend.showroom.domain.port.in.ManageShowroomUseCase;
import com.showroomintelligence.backend.showroom.domain.port.in.ManageShowroomUseCase.CreateShowroomCommand;
import com.showroomintelligence.backend.showroom.domain.port.out.ShowroomRepository;
import com.showroomintelligence.backend.collection.domain.model.Collection;
import com.showroomintelligence.backend.visit.domain.model.InteractionType;
import com.showroomintelligence.backend.visit.domain.model.Visit;
import com.showroomintelligence.backend.visit.domain.port.in.VisitUseCase;
import com.showroomintelligence.backend.visit.domain.port.in.VisitUseCase.StartVisitCommand;
import com.showroomintelligence.backend.visit.domain.port.out.VisitRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Semilla de datos para desarrollo (solo perfil local):
 * un usuario administrador y tres sedes de ejemplo.
 */
@Component
@Profile("local")
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final UserRepository users;
    private final PasswordHasher passwordHasher;
    private final ShowroomRepository showrooms;
    private final ManageShowroomUseCase manageShowroom;
    private final CollectionRepository collections;
    private final ManageCollectionUseCase manageCollection;
    private final MissionRepository missions;
    private final ManageMissionUseCase manageMission;
    private final VisitorTypeRepository visitorTypes;
    private final ManageVisitorTypeUseCase manageVisitorType;
    private final SurveyQuestionRepository surveyQuestions;
    private final SurveyUseCase survey;
    private final ResponsibleOptionRepository responsibleOptions;
    private final VisitUseCase visitUseCase;
    private final VisitRepository visitRepository;
    private final ManageModulesUseCase manageModules;

    public DataSeeder(UserRepository users, PasswordHasher passwordHasher,
                      ShowroomRepository showrooms, ManageShowroomUseCase manageShowroom,
                      CollectionRepository collections, ManageCollectionUseCase manageCollection,
                      MissionRepository missions, ManageMissionUseCase manageMission,
                      VisitorTypeRepository visitorTypes, ManageVisitorTypeUseCase manageVisitorType,
                      SurveyQuestionRepository surveyQuestions, SurveyUseCase survey,
                      ResponsibleOptionRepository responsibleOptions,
                      VisitUseCase visitUseCase, VisitRepository visitRepository,
                      ManageModulesUseCase manageModules) {
        this.users = users;
        this.passwordHasher = passwordHasher;
        this.showrooms = showrooms;
        this.manageShowroom = manageShowroom;
        this.collections = collections;
        this.manageCollection = manageCollection;
        this.missions = missions;
        this.manageMission = manageMission;
        this.visitorTypes = visitorTypes;
        this.manageVisitorType = manageVisitorType;
        this.surveyQuestions = surveyQuestions;
        this.survey = survey;
        this.responsibleOptions = responsibleOptions;
        this.visitUseCase = visitUseCase;
        this.visitRepository = visitRepository;
        this.manageModules = manageModules;
    }

    @Override
    public void run(String... args) {
        seedAdmin();
        seedModules();
        seedShowrooms();
        seedCollections();
        seedMissions();
        seedVisitorTypes();
        seedSurvey();
        seedResponsibleOptions();
        seedVisits();
    }

    private void seedModules() {
        // Activa módulos por defecto para entorno local (dev tiene 3 sedes → necesita MULTIPLE_SITES)
        manageModules.setActive(PremiumModule.ZONES,          true);
        manageModules.setActive(PremiumModule.SURVEY,         true);
        manageModules.setActive(PremiumModule.OBJECTIVES,     true);
        manageModules.setActive(PremiumModule.MULTIPLE_SITES, true);
        log.info("[seed] módulos por defecto activados (ZONES, SURVEY, OBJECTIVES, MULTIPLE_SITES)");
    }

    private void seedAdmin() {
        String adminEmail = "admin@marvella.com";
        if (!users.existsByEmail(adminEmail)) {
            users.save(new User(
                    UUID.randomUUID(), adminEmail, passwordHasher.hash("admin123"),
                    "Elena Ruiz", Role.ADMIN, null, true));
            log.info("[seed] Usuario admin creado -> {} / admin123", adminEmail);
        }
    }

    private void seedShowrooms() {
        if (showrooms.count() > 0) {
            return;
        }
        manageShowroom.create(new CreateShowroomCommand("Showroom Madrid", null, "Calle Serrano 24", "Madrid", "Elena Ruiz"));
        manageShowroom.create(new CreateShowroomCommand("Showroom Levante", null, "Av. del Puerto 110", "Valencia", "Lucía Sanz"));
        manageShowroom.create(new CreateShowroomCommand("Showroom Norte", null, "Gran Vía 8", "Bilbao", "Pablo Gil"));
        log.info("[seed] 3 showrooms de ejemplo creados");
    }

    private void seedCollections() {
        if (collections.count() > 0) {
            return;
        }
        List<Showroom> all = showrooms.findAll(false);
        UUID madrid = all.stream().filter(s -> s.code().equals("MADRID")).map(Showroom::id).findFirst().orElse(null);

        // Disponible en todas las sedes
        manageCollection.create(new CreateCollectionCommand(
                "Colección Petra", "Piedra natural de gran formato, acabado cálido.", "Marvella",
                "https://marvella.com/petra", "REF-PETRA-01", List.of("Pulido", "Mate", "Satinado"), List.of("120x120", "60x120"),
                List.of(), List.of(new StyleWeight("natural", 3), new StyleWeight("minimalista", 1)),
                List.of(), true, Set.of()));

        // Disponible solo en Madrid
        manageCollection.create(new CreateCollectionCommand(
                "Madera Roble Bio", "Porcelánico efecto madera sostenible.", "Marvella",
                "https://marvella.com/roble-bio", "REF-ROBLE-01", List.of("Mate"), List.of("20x120"),
                List.of(), List.of(new StyleWeight("natural", 2), new StyleWeight("industrial", 1)),
                List.of(), false, madrid != null ? Set.of(madrid) : Set.of()));

        // Más colecciones para pruebas (todas las sedes)
        manageCollection.create(new CreateCollectionCommand(
                "Mármol Calacatta", "Mármol blanco con vetas grises, elegante y atemporal.", "Marvella",
                "https://marvella.com/calacatta", "REF-CALA-01", List.of("Pulido", "Mate"), List.of("120x260", "60x120"),
                List.of(), List.of(new StyleWeight("minimalista", 3), new StyleWeight("clasico", 2)),
                List.of(), true, Set.of()));
        manageCollection.create(new CreateCollectionCommand(
                "Cemento Urbano", "Efecto cemento industrial para espacios contemporáneos.", "Marvella",
                "https://marvella.com/cemento", "REF-CEM-01", List.of("Mate", "Antideslizante"), List.of("60x60", "80x80"),
                List.of(), List.of(new StyleWeight("industrial", 3), new StyleWeight("minimalista", 1)),
                List.of(), true, Set.of()));
        manageCollection.create(new CreateCollectionCommand(
                "Terrazo Veneciano", "Terrazo con áridos de colores, estilo retro renovado.", "Marvella",
                "https://marvella.com/terrazo", "REF-TER-01", List.of("Pulido"), List.of("60x60", "90x90"),
                List.of(), List.of(new StyleWeight("clasico", 2), new StyleWeight("mediterraneo", 2)),
                List.of(), true, Set.of()));
        manageCollection.create(new CreateCollectionCommand(
                "Pizarra Negra", "Pizarra natural de tono profundo para exteriores e interiores.", "Marvella",
                "https://marvella.com/pizarra", "REF-PIZ-01", List.of("Natural", "Texturizado"), List.of("40x60", "60x120"),
                List.of(), List.of(new StyleWeight("natural", 2), new StyleWeight("industrial", 2)),
                List.of(), true, Set.of()));
        manageCollection.create(new CreateCollectionCommand(
                "Travertino Clásico", "Piedra travertino de tonos cálidos, aire mediterráneo.", "Marvella",
                "https://marvella.com/travertino", "REF-TRA-01", List.of("Pulido", "Envejecido"), List.of("60x120", "80x80"),
                List.of(), List.of(new StyleWeight("mediterraneo", 3), new StyleWeight("clasico", 1)),
                List.of(), true, Set.of()));
        manageCollection.create(new CreateCollectionCommand(
                "Roble Nórdico", "Tarima cerámica efecto madera clara, estilo escandinavo.", "Marvella",
                "https://marvella.com/roble-nordico", "REF-RON-01", List.of("Mate"), List.of("20x120", "30x180"),
                List.of(), List.of(new StyleWeight("minimalista", 2), new StyleWeight("natural", 2)),
                List.of(), true, Set.of()));

        log.info("[seed] colecciones de ejemplo creadas");
    }

    private void seedMissions() {
        List<Showroom> all = showrooms.findAll(false);
        UUID madrid = all.stream().filter(s -> s.code().equals("MADRID")).map(Showroom::id).findFirst().orElse(null);
        if (madrid == null || missions.countByShowroom(madrid) > 0) {
            return;
        }
        manageMission.create(new CreateMissionCommand(madrid, "Recorre las 4 zonas", "explore", MissionGoalType.VISIT_ZONES, 4, 40, true, Set.of()));
        manageMission.create(new CreateMissionCommand(madrid, "Descubre 5 estilos", "palette", MissionGoalType.DISCOVER_STYLES, 5, 50, true, Set.of()));
        manageMission.create(new CreateMissionCommand(madrid, "Marca 3 favoritos", "favorite", MissionGoalType.MARK_FAVORITES, 3, 30, true, Set.of()));
        manageMission.create(new CreateMissionCommand(madrid, "Completa tu perfil", "auto_awesome", MissionGoalType.COMPLETE_SURVEY, 1, 60, true, Set.of()));
        log.info("[seed] misiones de ejemplo creadas (Madrid)");
    }

    private void seedVisitorTypes() {
        if (visitorTypes.count() > 0) {
            return;
        }
        manageVisitorType.create(new VisitorTypeCommand("Arquitecto", "architecture", "Enfocado en formatos grandes y fichas técnicas", "tecnico", 0));
        manageVisitorType.create(new VisitorTypeCommand("Interiorista", "chair", "Prioriza atmósferas, texturas y combinaciones", "ambientes", 1));
        manageVisitorType.create(new VisitorTypeCommand("Particular", "home", "Lenguaje cercano, ideas para el hogar", "inspiracion", 2));
        manageVisitorType.create(new VisitorTypeCommand("Promotor", "domain", "Volumen, disponibilidad y plazos", "stock", 3));
        log.info("[seed] tipos de visitante de ejemplo creados");
    }

    private void seedSurvey() {
        if (surveyQuestions.count() > 0) {
            return;
        }
        survey.createQuestion(new QuestionCommand(
                "¿Qué atmósfera se alinea más con tu proyecto?", QuestionType.VISUAL, 0,
                List.of(
                        new OptionCommand("Minimalismo Lumínico", null, java.util.Map.of("minimalista", 3, "clasico", 1)),
                        new OptionCommand("Texturas Orgánicas", null, java.util.Map.of("natural", 3, "mediterraneo", 2)))));
        survey.createQuestion(new QuestionCommand(
                "¿Mate o pulido?", QuestionType.OPTION, 1,
                List.of(
                        new OptionCommand("Mate", null, java.util.Map.of("natural", 2, "industrial", 1)),
                        new OptionCommand("Pulido", null, java.util.Map.of("minimalista", 2, "clasico", 1)))));
        log.info("[seed] encuesta de ejemplo creada");
    }

    private void seedVisits() {
        List<Showroom> all = showrooms.findAll(false);
        if (all.isEmpty() || !visitRepository.findByShowroom(all.get(0).id()).isEmpty()) {
            return;
        }
        // Cada visitante de ejemplo va a UNA sede concreta, no a todas.
        for (int i = 0; i < all.size(); i++) {
            Showroom s = all.get(i);
            List<Collection> avail = collections.findAvailableInShowroom(s.id());
            if (avail.isEmpty()) {
                continue;
            }
            // Lead caliente: correo único por sede para evitar duplicados entre sedes.
            String hotEmail  = "marta"  + (i + 1) + "@estudiomf.com";
            String warmEmail = "luis"   + (i + 1) + "@gmail.com";

            Visit hot = visitUseCase.start(new StartVisitCommand(s.id(), "Marta Ferrer", hotEmail, "+34600111222",
                    "Arquitecto", "Estudio MF", null, java.util.Map.of("minimalista", 70, "natural", 30)));
            visitUseCase.registerInteraction(hot.id(), avail.get(0).id(), InteractionType.LOVE);
            visitUseCase.registerInteraction(hot.id(), avail.get(0).id(), InteractionType.SAVE);
            visitUseCase.registerInteraction(hot.id(), avail.get(avail.size() - 1).id(), InteractionType.PHOTO);
            visitUseCase.registerInteraction(hot.id(), avail.get(avail.size() - 1).id(), InteractionType.VIEW);
            visitUseCase.finish(hot.id());

            Visit warm = visitUseCase.start(new StartVisitCommand(s.id(), "Luis Pardo", warmEmail, "+34600333444",
                    "Particular", null, null, java.util.Map.of("natural", 50, "industrial", 50)));
            visitUseCase.registerInteraction(warm.id(), avail.get(0).id(), InteractionType.LIKE);
            visitUseCase.registerInteraction(warm.id(), avail.get(0).id(), InteractionType.VIEW);

            Visit cold = visitUseCase.start(new StartVisitCommand(s.id(), "Ana Soler", null, null,
                    "Interiorista", "Nórdico", null, java.util.Map.of("minimalista", 100)));
            visitUseCase.registerInteraction(cold.id(), avail.get(0).id(), InteractionType.VIEW);
        }
        log.info("[seed] visitas de ejemplo creadas para las sedes");
    }

    private void seedResponsibleOptions() {
        if (responsibleOptions.count() > 0) {
            return;
        }
        for (String name : new String[]{"Agente", "Cliente", "Comercial"}) {
            responsibleOptions.save(new ResponsibleOption(java.util.UUID.randomUUID(), name, true));
        }
        log.info("[seed] opciones 'A cargo de' por defecto creadas");
    }
}
