package com.showroomintelligence.backend.report.application;

import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;
import com.showroomintelligence.backend.collection.domain.model.Collection;
import com.showroomintelligence.backend.collection.domain.port.out.CollectionRepository;
import com.showroomintelligence.backend.report.domain.model.PageConfig;
import com.showroomintelligence.backend.report.domain.model.PageType;
import com.showroomintelligence.backend.report.domain.model.ReportTemplate;
import com.showroomintelligence.backend.report.domain.port.out.ReportTemplateRepository;
import com.showroomintelligence.backend.shared.domain.NotFoundException;
import com.showroomintelligence.backend.visit.domain.model.Interaction;
import com.showroomintelligence.backend.visit.domain.model.InteractionType;
import com.showroomintelligence.backend.visit.domain.model.Visit;
import com.showroomintelligence.backend.visit.domain.model.VisitStatus;
import com.showroomintelligence.backend.visit.domain.port.out.VisitRepository;
import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Genera el PDF del informe de visita usando la plantilla configurada por el showroom.
 * Incluye gráfico de araña de personalidad (imagen PNG base64), colecciones favoritas y ficha técnica.
 */
@Service
public class PdfReportService {

    private static final DateTimeFormatter DATE_SHORT  = DateTimeFormatter.ofPattern("dd/MM/yyyy").withZone(ZoneId.systemDefault());
    private static final DateTimeFormatter DATE_LONG_ES = DateTimeFormatter.ofPattern("d 'de' MMMM 'de' yyyy", new Locale("es")).withZone(ZoneId.systemDefault());

    private final VisitRepository visitRepository;
    private final CollectionRepository collectionRepository;
    private final ReportTemplateRepository templateRepository;

    public PdfReportService(VisitRepository visitRepository,
                            CollectionRepository collectionRepository,
                            ReportTemplateRepository templateRepository) {
        this.visitRepository = visitRepository;
        this.collectionRepository = collectionRepository;
        this.templateRepository = templateRepository;
    }

    public byte[] generate(UUID visitId) {
        Visit visit = visitRepository.findById(visitId)
                .orElseThrow(() -> new NotFoundException("Visita no encontrada: " + visitId));

        ReportTemplate tmpl = templateRepository.findByShowroomId(visit.showroomId())
                .orElseGet(() -> new ReportTemplate(UUID.randomUUID(), visit.showroomId(), null, null,
                        "#3B6CFF", ReportTemplate.DEFAULT_BG, ReportTemplate.DEFAULT_FONT,
                        true, true, ReportTemplate.defaultPages(), java.time.Instant.now()));

        // Colecciones con interacción positiva
        List<UUID> likedIds = visit.interactions().stream()
                .filter(i -> i.type() == InteractionType.LOVE
                        || i.type() == InteractionType.SAVE
                        || i.type() == InteractionType.LIKE)
                .map(Interaction::collectionId)
                .distinct()
                .toList();
        List<Collection> liked = likedIds.stream()
                .map(id -> collectionRepository.findById(id).orElse(null))
                .filter(Objects::nonNull)
                .toList();

        // Vector medio del showroom (para comparativa)
        Map<String, Double> avgVector = computeShowroomAvg(visit.showroomId());

        String html = buildHtml(visit, tmpl, liked, avgVector);
        return renderPdf(html);
    }

    /** Genera un PDF de muestra con datos ficticios usando la plantilla guardada del showroom. */
    public byte[] generatePreview(UUID showroomId) {
        ReportTemplate tmpl = templateRepository.findByShowroomId(showroomId)
                .orElseGet(() -> new ReportTemplate(UUID.randomUUID(), showroomId, null, null,
                        "#3B6CFF", ReportTemplate.DEFAULT_BG, ReportTemplate.DEFAULT_FONT,
                        true, true, ReportTemplate.defaultPages(), java.time.Instant.now()));

        Visit fakeVisit = new Visit(
                UUID.randomUUID(), showroomId,
                "María García", "maria.garcia@ejemplo.com", "+34 612 345 678",
                "Interiorista", null, null,
                Map.of("Contemporáneo", 8, "Natural", 6, "Clásico", 3,
                       "Minimalista", 7, "Vanguardista", 5, "Ecléctico", 4),
                List.of(),
                "Proyecto de reforma de salón de 45m²",
                java.time.Instant.now().minusSeconds(2700),
                java.time.Instant.now(),
                VisitStatus.FINISHED
        );

        List<Collection> fakeCollections = List.of(
                new Collection(UUID.randomUUID(), "Colección Nordic", "Porcelana de gran formato con texturas nórdicas", "ERGON",
                        null, "NRD-120", List.of("Mate", "Silk"), List.of("120x120cm", "60x120cm"),
                        List.of(), List.of(), List.of(), true, Set.of(), true),
                new Collection(UUID.randomUUID(), "Serie Botánica", "Inspirada en la naturaleza con motivos vegetales", "VIVES",
                        null, "BOT-60", List.of("Mate", "Natural"), List.of("60x60cm", "30x90cm"),
                        List.of(), List.of(), List.of(), true, Set.of(), true),
                new Collection(UUID.randomUUID(), "Urban Concrete", "Cemento decorativo de líneas urbanas y contemporáneas", "TAU",
                        null, "UBC-80", List.of("Mate", "Rugoso"), List.of("80x80cm"),
                        List.of(), List.of(), List.of(), true, Set.of(), true),
                new Collection(UUID.randomUUID(), "Terra Warm", "Colección cálida en tonos tierra y ocres mediterráneos", "PORCELANOSA",
                        null, "TRW-90", List.of("Mate", "Pulido"), List.of("90x90cm", "45x90cm"),
                        List.of(), List.of(), List.of(), true, Set.of(), true)
        );

        Map<String, Double> fakeAvg = new LinkedHashMap<>(Map.of(
                "Contemporáneo", 5.5, "Natural", 4.8, "Clásico", 4.2,
                "Minimalista", 5.0, "Vanguardista", 3.9, "Ecléctico", 4.5
        ));

        String html = buildHtml(fakeVisit, tmpl, fakeCollections, fakeAvg);
        return renderPdf(html);
    }

    // ── Helpers ──────────────────────────────────────────────────────────────

    private Map<String, Double> computeShowroomAvg(UUID showroomId) {
        List<Visit> all = visitRepository.findByShowroom(showroomId);
        List<Map<String, Integer>> vectors = all.stream()
                .filter(v -> v.status() == VisitStatus.FINISHED && !v.initialVector().isEmpty())
                .map(Visit::initialVector)
                .toList();
        if (vectors.isEmpty()) return Map.of();
        Set<String> keys = vectors.stream().flatMap(m -> m.keySet().stream()).collect(Collectors.toCollection(LinkedHashSet::new));
        Map<String, Double> avg = new LinkedHashMap<>();
        for (String k : keys) {
            double mean = vectors.stream().mapToInt(m -> m.getOrDefault(k, 0)).average().orElse(0);
            avg.put(k, mean);
        }
        return avg;
    }

    // ── HTML builder ─────────────────────────────────────────────────────────

    private int countPages(ReportTemplate tmpl, List<Collection> liked) {
        int total = 0;
        for (PageConfig p : tmpl.pages()) {
            if (!p.included()) continue;
            total += (p.type() == PageType.COLLECTION_DETAIL) ? liked.size() + 1 : 1;
        }
        return total;
    }

    private String buildHtml(Visit visit, ReportTemplate tmpl, List<Collection> liked, Map<String, Double> avg) {
        String accent  = tmpl.accentColor() != null ? tmpl.accentColor() : "#3B6CFF";
        String bgColor = tmpl.bgColor()     != null ? tmpl.bgColor()     : ReportTemplate.DEFAULT_BG;
        String font    = tmpl.fontFamily()  != null ? tmpl.fontFamily()  : ReportTemplate.DEFAULT_FONT;
        java.time.Instant now = java.time.Instant.now();
        String dateLong      = DATE_LONG_ES.format(now);             // "25 de junio de 2026"
        String dateLongUpper = dateLong.toUpperCase();               // "25 DE JUNIO DE 2026"

        String footerLeft   = (tmpl.footerBrand() && tmpl.companyName() != null && !tmpl.companyName().isBlank())
                              ? tmpl.companyName().toUpperCase() : "";
        String visitorName  = visit.visitorName() != null && !visit.visitorName().isBlank() ? " &#160;&#183;&#160; PARA " + esc(visit.visitorName()).toUpperCase() : "";
        String footerCenter = "INFORME DE VISITA" + visitorName + (tmpl.footerDate() ? " &#160;&#183;&#160; " + dateLongUpper : "");
        int totalPages = countPages(tmpl, liked);

        StringBuilder sb = new StringBuilder();
        sb.append(htmlHead(accent, bgColor, font));

        int pageNum = 0;
        for (PageConfig p : tmpl.pages()) {
            if (!p.included()) continue;
            if (p.type() == PageType.COLLECTION_DETAIL) {
                for (Collection c : liked) {
                    pageNum++;
                    sb.append(pageCollectionItem(c, visit, tmpl, p, accent, footerLeft, footerCenter, pageNum, totalPages));
                }
                pageNum++;
                sb.append(pageCollectionSummary(liked, p, accent, footerLeft, footerCenter, pageNum, totalPages));
            } else {
                pageNum++;
                sb.append(switch (p.type()) {
                    case COVER      -> pageCover(visit, tmpl, p, accent, dateLong);
                    case HEATMAP    -> pageHeatmap(p, accent, footerLeft, footerCenter, pageNum, totalPages);
                    case PERSONALITY -> pagePersonality(visit, p, accent, avg, footerLeft, footerCenter, pageNum, totalPages);
                    case FAVORITES  -> pageFavorites(liked, p, accent, footerLeft, footerCenter, pageNum, totalPages);
                    case WORKSPACE  -> pageWorkspace(p, accent, footerLeft, footerCenter, pageNum, totalPages);
                    case NEWS       -> pageNews(p, accent, footerLeft, footerCenter, pageNum, totalPages);
                    case CLOSING    -> pageClosing(visit, tmpl, p, accent, dateLong);
                    default -> "";
                });
            }
        }

        sb.append("</body></html>");
        return sb.toString();
    }

    private String htmlHead(String accent, String bgColor, String font) {
        return """
                <!DOCTYPE html>
                <html xmlns="http://www.w3.org/1999/xhtml">
                <head><meta charset="UTF-8"/>
                <style>
                @font-face { font-family: 'Lato'; src: url('fonts/Lato-Regular.ttf'); font-weight: 400; font-style: normal; }
                @font-face { font-family: 'Lato'; src: url('fonts/Lato-Bold.ttf'); font-weight: 700; font-style: normal; }
                @font-face { font-family: 'Lato'; src: url('fonts/Lato-Italic.ttf'); font-weight: 400; font-style: italic; }
                @font-face { font-family: 'Manrope'; src: url('fonts/Manrope-Regular.ttf'); font-weight: 400; font-style: normal; }
                @font-face { font-family: 'Manrope'; src: url('fonts/Manrope-Bold.ttf'); font-weight: 700; font-style: normal; }
                @page { size: A4 portrait; margin: 0; }
                * { box-sizing: border-box; margin: 0; padding: 0; }
                body { font-family: %3$s; background: %2$s; color: #1A1D24; }
                .page { width: 210mm; height: 297mm; page-break-after: always; overflow: hidden; background: %2$s; }
                .page-dark { background: #1A1D24; color: #F5F0EB; }
                .pg-body { height: 287mm; overflow: hidden; }
                .pg-body-dark { height: 297mm; overflow: hidden; }
                .content { padding: 0 14mm 6mm; }
                .content-dark { padding: 16mm 16mm; }
                h1.pg-title { font-size: 26pt; font-weight: 900; letter-spacing: -0.02em; margin-bottom: 4mm; line-height: 1.1; }
                h2.pg-sub { font-size: 12pt; font-weight: 400; color: #6B7280; margin-bottom: 8mm; }
                .footer { height: 10mm; border-top: 1px solid #E5E7EB; padding: 0 14mm; }
                .col-grid { display: table; width: 100%%; border-spacing: 4mm; }
                .col-row  { display: table-row; }
                .col-cell { display: table-cell; width: 50%%; vertical-align: top; }
                .col-card { background: #fff; border: 1px solid #E5E7EB; border-radius: 3mm; overflow: hidden; margin-bottom: 4mm; }
                .col-img  { width: 100%%; height: 28mm; background: #E5E7EB; }
                .col-img img { width: 100%%; height: 28mm; object-fit: cover; display: block; }
                .col-info { padding: 3mm; }
                .col-name { font-size: 10pt; font-weight: 700; margin-bottom: 1mm; }
                .col-brand{ font-size: 8pt; color: #6B7280; }
                table.detail { width: 100%%; border-collapse: collapse; font-size: 9pt; }
                table.detail th { text-align: left; padding: 2mm 3mm; background: #F3F4F6; font-weight: 700; border-bottom: 1px solid #E5E7EB; }
                table.detail td { padding: 2mm 3mm; border-bottom: 1px solid #E5E7EB; vertical-align: top; }
                table.detail tr:last-child td { border-bottom: none; }
                .pill-accent { display: inline-block; background: %1$s22; color: %1$s; border-radius: 999px; padding: 0.5mm 3mm; font-size: 8pt; font-weight: 700; }
                .mono { font-family: 'Courier New', Courier, monospace; }
                .spider-wrap { text-align: center; margin: 4mm 0; }
                .legend { display: table; margin: 4mm auto 0; font-size: 8.5pt; color: #4B5563; }
                .legend-row { display: table-row; }
                .legend-cell { display: table-cell; padding: 1mm 4mm 1mm 0; vertical-align: middle; }
                .legend-dot { display: inline-block; width: 10px; height: 10px; border-radius: 50%%; margin-right: 4px; vertical-align: middle; }
                .cover-logo { max-height: 16mm; max-width: 50mm; display: block; margin-bottom: 8mm; filter: brightness(0) invert(1); }
                .cover-visitor { font-size: 34pt; font-weight: 900; letter-spacing: -0.03em; line-height: 1.05; color: #F5F0EB; margin-bottom: 3mm; }
                .cover-tag { font-size: 11pt; color: #9CA3AF; margin-bottom: 12mm; }
                .cover-company { font-size: 10pt; color: #6B7280; }
                .closing-big { font-size: 38pt; font-weight: 900; letter-spacing: -0.03em; color: #F5F0EB; line-height: 1.05; margin-bottom: 4mm; }
                .placeholder-img { width: 100%%; height: 60mm; background: linear-gradient(135deg, #E5E7EB 0%%, #D1D5DB 100%%); border-radius: 3mm; display: table; text-align: center; }
                .placeholder-label { display: table-cell; vertical-align: middle; font-size: 9pt; color: #9CA3AF; }
                .workspace-text { font-size: 10.5pt; line-height: 1.7; color: #374151; margin-top: 4mm; }
                .cd-header { display: table; width: 100%%; padding: 5mm 14mm; border-bottom: 1px solid #E5E7EB; }
                .cd-header-left { display: table-cell; vertical-align: middle; width: 55mm; }
                .cd-header-logo { max-height: 10mm; max-width: 50mm; display: block; }
                .cd-header-brand { font-size: 11pt; font-weight: 900; letter-spacing: -0.02em; }
                .cd-header-right { display: table-cell; text-align: right; vertical-align: middle; }
                .cd-header-tag { font-size: 8pt; font-style: italic; font-weight: 600; }
                .cd-header-company { font-size: 7pt; font-weight: 700; letter-spacing: 0.06em; text-transform: uppercase; margin-top: 1mm; }
                .cd-body { padding: 5mm 14mm 10mm; }
                .cd-title { font-size: 26pt; font-weight: 900; letter-spacing: -0.02em; line-height: 1.05; margin-bottom: 4mm; }
                .cd-hero { width: 100%%; height: 70mm; object-fit: cover; display: block; border-radius: 2mm; margin-bottom: 5mm; }
                .cd-hero-ph { width: 100%%; height: 70mm; background: #E5E7EB; border-radius: 2mm; margin-bottom: 5mm; display: table; }
                .cd-hero-ph-lbl { display: table-cell; vertical-align: middle; text-align: center; font-size: 9pt; color: #9CA3AF; }
                .cd-desc { font-size: 9.5pt; line-height: 1.75; margin-bottom: 6mm; }
                .cd-section { font-size: 14pt; font-weight: 700; margin-bottom: 3mm; color: #1A1D24; }
                .cd-formats { display: table; width: 80%%; font-size: 9pt; color: #374151; line-height: 1.85; margin-bottom: 6mm; }
                .cd-fmt-col { display: table-cell; width: 33%%; vertical-align: top; }
                .cd-btn { display: inline-block; border: 1.5px solid; border-radius: 2mm; padding: 2mm 7mm; font-size: 9pt; font-weight: 600; text-decoration: none; }
                .pf-cols { display: table; width: 100%%; table-layout: fixed; margin-top: 4mm; }
                .pf-left { display: table-cell; width: 86mm; vertical-align: top; }
                .pf-right { display: table-cell; vertical-align: top; padding-left: 7mm; }
                .pf-section-label { font-size: 7.5pt; font-weight: 700; letter-spacing: 0.12em; margin-bottom: 3mm; }
                .pf-narrative { font-size: 9pt; line-height: 1.75; color: #374151; margin-bottom: 5mm; }
                .pf-legend { margin-top: 3mm; font-size: 8pt; color: #6B7280; display: table; }
                .pf-legend-cell { display: table-cell; padding-right: 8mm; vertical-align: middle; }
                .pf-dot { display: inline-block; width: 10px; height: 10px; border-radius: 50%%; margin-right: 4px; vertical-align: middle; }
                .pf-bar-row { display: table; width: 100%%; margin-bottom: 2.5mm; }
                .pf-bar-name { display: table-cell; width: 26mm; font-size: 9pt; color: #1A1D24; font-weight: 500; vertical-align: middle; }
                .pf-bar-wrap { display: table-cell; vertical-align: middle; padding-right: 3mm; }
                .pf-bar-track { height: 5px; background: #E5E7EB; border-radius: 3px; }
                .pf-bar-fill { height: 5px; border-radius: 3px; }
                .pf-bar-num { display: table-cell; width: 8mm; text-align: right; font-size: 9pt; font-weight: 700; vertical-align: middle; }
                </style>
                </head><body>
                """.formatted(accent, bgColor, font);
    }

    // ── Pages ─────────────────────────────────────────────────────────────────

    private String pageCover(Visit visit, ReportTemplate tmpl, PageConfig p, String accent, String dateLong) {
        String name = visit.visitorName() != null ? esc(visit.visitorName()) : "Visitante";
        String logo = tmpl.logoUrl() != null
                ? "<img class=\"cover-logo\" src=\"" + esc(tmpl.logoUrl()) + "\" alt=\"logo\"/>"
                : "<div style=\"height:16mm;\"></div>";
        String company = tmpl.companyName() != null ? esc(tmpl.companyName()) : "";
        return "<div class=\"page page-dark\">"
            + "<div class=\"pg-body-dark\" style=\"display:table;width:100%;\">"
            + "<div style=\"position:relative;height:6px;background:" + accent + ";\"></div>"
            + "<div class=\"content-dark\" style=\"height:291mm;display:table;width:100%;\">"
            + "<div style=\"display:table-cell;vertical-align:bottom;padding-bottom:20mm;\">"
            + logo
            + "<div class=\"cover-visitor\">" + name + "</div>"
            + "<div class=\"cover-tag\">" + esc(p.title() != null ? p.title() : "Tu memoria de dise&#241;o") + " &#160;&#183;&#160; " + dateLong + "</div>"
            + "<div class=\"cover-company\">" + company + "</div>"
            + "</div></div></div></div>";
    }

    private String pageHeatmap(PageConfig p, String accent, String footerLeft, String footerCenter, int num, int total) {
        String img = p.imageUrl() != null
                ? "<img src=\"" + esc(p.imageUrl()) + "\" style=\"width:100%;height:70mm;object-fit:cover;border-radius:3mm;display:block;\"/>"
                : "<div class=\"placeholder-img\"><div class=\"placeholder-label\">Imagen del showroom<br/>(pr&#243;ximamente mapa de calor)</div></div>";
        String sub = p.subtitle() != null && !p.subtitle().isBlank()
                ? "<p style=\"font-size:10pt;color:#6B7280;margin-bottom:6mm;\">" + esc(p.subtitle()) + "</p>" : "";
        return wrapPage("", pgHeader(accent, p.title() != null ? p.title() : "Mapa del showroom", num)
            + "<div class=\"content\">" + sub + img + "</div>",
            footerDiv(footerLeft, footerCenter, num, total));
    }

    private String pagePersonality(Visit visit, PageConfig p, String accent, Map<String, Double> avg,
                                   String footerLeft, String footerCenter, int num, int total) {
        Map<String, Integer> vector = visit.initialVector();
        if (vector.isEmpty()) {
            return pageWorkspace(new PageConfig(PageType.PERSONALITY, true,
                    p.title(), "Sin datos de encuesta disponibles",
                    "El visitante no complet&#243; la encuesta de personalidad.", null),
                    accent, footerLeft, footerCenter, num, total);
        }

        List<Map.Entry<String, Integer>> sorted = vector.entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                .collect(Collectors.toList());
        int maxVal = sorted.isEmpty() ? 1 : Math.max(sorted.get(0).getValue(), 1);

        String chartUri = spiderChartPng(vector, avg, accent);
        String narrative = buildPersonalityNarrative(sorted);

        StringBuilder bars = new StringBuilder();
        for (Map.Entry<String, Integer> e : sorted) {
            int pct = (int) Math.round(e.getValue() * 100.0 / maxVal);
            bars.append("<div class=\"pf-bar-row\">")
                .append("<div class=\"pf-bar-name\">").append(esc(capitalize(e.getKey()))).append("</div>")
                .append("<div class=\"pf-bar-wrap\"><div class=\"pf-bar-track\">")
                .append("<div class=\"pf-bar-fill\" style=\"width:").append(pct).append("%;background:").append(accent).append(";\"></div>")
                .append("</div></div>")
                .append("<div class=\"pf-bar-num\" style=\"color:").append(accent).append(";\">").append(pct).append("</div>")
                .append("</div>");
        }

        String bodyHtml = pgHeader(accent, p.title() != null ? p.title() : "Tu perfil de gusto", num)
            + "<div class=\"content\">"
            + "<p style=\"font-size:10pt;color:#6B7280;margin-bottom:6mm;\">" + esc(p.subtitle() != null ? p.subtitle() : "Vector de personalidad construido a partir de tu encuesta y los materiales que marcaste.") + "</p>"
            + "<div class=\"pf-cols\">"
            + "<div class=\"pf-left\">"
            + "<img src=\"" + chartUri + "\" style=\"width:82mm;height:82mm;\" alt=\"spider\"/>"
            + "<div class=\"pf-legend\">"
            + "<div class=\"pf-legend-cell\"><span class=\"pf-dot\" style=\"background:" + accent + ";\"></span>Tu perfil</div>"
            + "<div class=\"pf-legend-cell\"><span class=\"pf-dot\" style=\"border:1.5px dashed #9CA3AF;\"></span>Media del showroom</div>"
            + "</div></div>"
            + "<div class=\"pf-right\">"
            + "<div class=\"pf-section-label\" style=\"color:" + accent + ";\">LECTURA DEL PERFIL</div>"
            + "<p class=\"pf-narrative\">" + narrative + "</p>"
            + bars
            + "</div></div>"
            + "</div>";
        return wrapPage("", bodyHtml, footerDiv(footerLeft, footerCenter, num, total));
    }

    private String buildPersonalityNarrative(List<Map.Entry<String, Integer>> sorted) {
        if (sorted.isEmpty()) return "Perfil no disponible.";
        String top1 = capitalize(sorted.get(0).getKey());
        String top2 = sorted.size() > 1 ? capitalize(sorted.get(1).getKey()) : null;
        String last = sorted.size() > 2 ? capitalize(sorted.get(sorted.size() - 1).getKey()) : null;

        StringBuilder sb = new StringBuilder();
        sb.append("Tu criterio se inclina con fuerza hacia lo <b>").append(esc(top1)).append("</b>");
        if (top2 != null) sb.append(" y lo <b>").append(esc(top2)).append("</b>");
        sb.append(": buscas materiales y espacios que transmiten autenticidad y carácter propio.");
        sb.append(" Frente a la media de visitantes del showroom, estos rasgos definen con claridad tu manera de entender el espacio.");
        if (last != null) sb.append(" Tu perfil se aleja claramente de lo <b>").append(esc(last)).append("</b>.");
        return sb.toString();
    }

    private String pageFavorites(List<Collection> liked, PageConfig p, String accent,
                                 String footerLeft, String footerCenter, int num, int total) {
        StringBuilder cards = new StringBuilder("<div class=\"col-grid\">");
        for (int i = 0; i < liked.size(); i += 2) {
            cards.append("<div class=\"col-row\">");
            cards.append(collectionCard(liked.get(i)));
            if (i + 1 < liked.size()) cards.append(collectionCard(liked.get(i + 1)));
            else cards.append("<div class=\"col-cell\"></div>");
            cards.append("</div>");
        }
        cards.append("</div>");
        String body = liked.isEmpty()
                ? "<p style=\"color:#9CA3AF;font-size:10pt;\">No se registraron colecciones favoritas en esta visita.</p>"
                : cards.toString();
        String sub = p.subtitle() != null && !p.subtitle().isBlank() ? esc(p.subtitle()) : liked.size() + " colecciones seleccionadas";
        return wrapPage("", pgHeader(accent, p.title() != null ? p.title() : "Colecciones que te han gustado", num)
            + "<div class=\"content\"><p style=\"font-size:10pt;color:#6B7280;margin-bottom:6mm;\">" + sub + "</p>" + body + "</div>",
            footerDiv(footerLeft, footerCenter, num, total));
    }

    private String collectionCard(Collection c) {
        String thumb = c.attachments().stream()
                .filter(a -> "image".equals(a.type()))
                .findFirst().map(a -> a.url()).orElse(null);
        String imgTag = thumb != null
                ? "<div class=\"col-img\"><img src=\"" + esc(thumb) + "\" alt=\"\"/></div>"
                : "<div class=\"col-img\"><div style=\"height:28mm;background:#E5E7EB;\"></div></div>";
        return "<div class=\"col-cell\"><div class=\"col-card\">" + imgTag
                + "<div class=\"col-info\"><div class=\"col-name\">" + esc(c.name()) + "</div>"
                + "<div class=\"col-brand\">" + esc(c.brand() != null ? c.brand() : "") + "</div></div>"
                + "</div></div>";
    }

    /** Una página de ficha por colección, con diseño rico: cabecera estándar, imagen, descripción, formatos y enlace. */
    private String pageCollectionItem(Collection c, Visit visit, ReportTemplate tmpl,
                                      PageConfig p, String accent,
                                      String footerLeft, String footerCenter, int num, int total) {

        // Hero image (primera imagen de tipo "image" en los attachments)
        String heroUrl = c.attachments().stream()
                .filter(a -> "image".equals(a.type()))
                .findFirst().map(a -> a.url()).orElse(null);
        String heroHtml = heroUrl != null
                ? "<img class=\"cd-hero\" src=\"" + esc(heroUrl) + "\" alt=\"" + esc(c.name()) + "\"/>"
                : "<div class=\"cd-hero-ph\"><div class=\"cd-hero-ph-lbl\">" + esc(c.name()) + "</div></div>";

        // Descripción
        String desc = c.description() != null && !c.description().isBlank()
                ? "<p class=\"cd-desc\" style=\"color:" + accent + ";\">" + esc(c.description()) + "</p>" : "";

        // Formatos
        String fmtBlock = "";
        if (!c.formats().isEmpty()) {
            fmtBlock = "<div class=\"cd-section\">Formatos</div>" + formatsGrid(c.formats());
        }

        // Botón Ver colección
        String btn = c.externalUrl() != null
                ? "<div style=\"margin-top:5mm;\"><a class=\"cd-btn\" href=\"" + esc(c.externalUrl())
                  + "\" style=\"color:" + accent + ";border-color:" + accent + ";\">Ver la colección</a></div>"
                : "";

        String bodyHtml = pgHeader(accent, c.name(), num)
            + "<div class=\"cd-body\">" + heroHtml + desc + fmtBlock + btn + "</div>";
        return wrapPage("", bodyHtml, footerDiv(footerLeft, footerCenter, num, total));
    }

    /** Grid de formatos en 3 columnas. */
    private String formatsGrid(List<String> formats) {
        int perCol = (int) Math.ceil(formats.size() / 3.0);
        StringBuilder html = new StringBuilder("<div class=\"cd-formats\">");
        for (int col = 0; col < 3; col++) {
            html.append("<div class=\"cd-fmt-col\">");
            int from = col * perCol;
            int to   = Math.min(from + perCol, formats.size());
            for (int i = from; i < to; i++) {
                html.append(esc(formats.get(i))).append("<br/>");
            }
            html.append("</div>");
        }
        html.append("</div>");
        return html.toString();
    }

    /** Página de resumen/tabla con todas las colecciones. */
    private String pageCollectionSummary(List<Collection> liked, PageConfig p, String accent,
                                         String footerLeft, String footerCenter, int num, int total) {
        StringBuilder rows = new StringBuilder();
        for (Collection c : liked) {
            String ref      = c.reference()   != null ? c.reference()   : "-";
            String finishes = String.join(", ", c.finishes());
            String formats  = String.join(", ", c.formats());
            String url = c.externalUrl() != null
                    ? "<a href=\"" + esc(c.externalUrl()) + "\" style=\"color:" + accent + ";\">" + esc(c.externalUrl()) + "</a>" : "-";
            rows.append("<tr><td><strong>").append(esc(c.name())).append("</strong></td>")
                    .append("<td class=\"mono\">").append(esc(ref)).append("</td>")
                    .append("<td>").append(esc(finishes)).append("</td>")
                    .append("<td>").append(esc(formats)).append("</td>")
                    .append("<td>").append(url).append("</td></tr>");
        }
        String body = liked.isEmpty()
                ? "<p style=\"color:#9CA3AF;font-size:10pt;\">Sin colecciones favoritas en esta visita.</p>"
                : "<table class=\"detail\"><thead><tr>"
                  + "<th>Colecci&#243;n</th><th>Ref.</th><th>Acabados</th><th>Formatos</th><th>URL</th>"
                  + "</tr></thead><tbody>" + rows + "</tbody></table>";
        String sub = p.subtitle() != null && !p.subtitle().isBlank() ? esc(p.subtitle()) : "Referencias y detalles de todas las piezas seleccionadas";
        return wrapPage("", pgHeader(accent, p.title() != null ? p.title() : "Resumen de colecciones", num)
            + "<div class=\"content\"><p style=\"font-size:10pt;color:#6B7280;margin-bottom:6mm;\">" + sub + "</p>" + body + "</div>",
            footerDiv(footerLeft, footerCenter, num, total));
    }

    private String pageWorkspace(PageConfig p, String accent, String footerLeft, String footerCenter, int num, int total) {
        String text = p.customText() != null
                ? "<p class=\"workspace-text\">" + esc(p.customText()) + "</p>"
                : "<p style=\"color:#9CA3AF;font-size:10pt;\">Espacio reservado para describir tu proyecto o lugar de trabajo.</p>";
        String img = p.imageUrl() != null
                ? "<img src=\"" + esc(p.imageUrl()) + "\" style=\"width:100%;height:55mm;object-fit:cover;border-radius:3mm;margin-bottom:5mm;\"/>"
                : "";
        return wrapPage("", pgHeader(accent, p.title() != null ? p.title() : "Tu espacio", num)
            + "<div class=\"content\">"
            + (p.subtitle() != null && !p.subtitle().isBlank() ? "<p style=\"font-size:10pt;color:#6B7280;margin-bottom:6mm;\">" + esc(p.subtitle()) + "</p>" : "")
            + img + text + "</div>",
            footerDiv(footerLeft, footerCenter, num, total));
    }

    private String pageNews(PageConfig p, String accent, String footerLeft, String footerCenter, int num, int total) {
        String text = p.customText() != null
                ? "<p class=\"workspace-text\">" + esc(p.customText()) + "</p>"
                : "<p style=\"color:#9CA3AF;font-size:10pt;\">Espacio para novedades y pr&#243;ximas incorporaciones del showroom.</p>";
        String img = p.imageUrl() != null
                ? "<img src=\"" + esc(p.imageUrl()) + "\" style=\"width:100%;height:55mm;object-fit:cover;border-radius:3mm;margin-bottom:5mm;\"/>"
                : "";
        return wrapPage("", pgHeader(accent, p.title() != null ? p.title() : "Novedades del showroom", num)
            + "<div class=\"content\">"
            + "<p style=\"font-size:10pt;color:#6B7280;margin-bottom:6mm;\">" + esc(p.subtitle() != null ? p.subtitle() : "Pr&#243;ximas incorporaciones") + "</p>"
            + img + text + "</div>",
            footerDiv(footerLeft, footerCenter, num, total));
    }

    private String pageClosing(Visit visit, ReportTemplate tmpl, PageConfig p, String accent, String dateLong) {
        String logo = tmpl.logoUrl() != null
                ? "<img class=\"cover-logo\" src=\"" + esc(tmpl.logoUrl()) + "\" alt=\"logo\" style=\"margin-bottom:6mm;\"/>"
                : "";
        String company = tmpl.companyName() != null ? esc(tmpl.companyName()) : "";
        String name = visit.visitorName() != null ? esc(visit.visitorName()) : "Visitante";
        String bigTitle = esc(p.title() != null ? p.title() : "Gracias por tu visita");
        String subText = esc(p.subtitle() != null ? p.subtitle() : "Tu criterio nos inspira. Guarda este informe, compártelo con tu arquitecto, y cuando quieras retomar el recorrido, aquí estaremos.");

        String closingFooter = "<div style=\"position:absolute;bottom:0;left:0;right:0;padding:5mm 16mm;"
            + "border-top:1px solid rgba(255,255,255,0.12);font-size:7pt;letter-spacing:0.08em;color:#6B7280;\">"
            + (company.isEmpty() ? "" : company + "&#160;&#8226;&#160;") + dateLong
            + "</div>";

        return "<div class=\"page page-dark\">"
            + "<div style=\"position:absolute;top:0;left:0;right:0;height:6px;background:" + accent + ";\"></div>"
            + "<div class=\"content-dark\" style=\"height:100%;display:table;width:100%;\">"
            + "<div style=\"display:table-cell;vertical-align:middle;\">"
            + logo
            + "<div style=\"font-size:8pt;font-weight:700;letter-spacing:0.18em;color:" + accent + ";margin-bottom:5mm;\">HASTA PRONTO</div>"
            + "<div class=\"closing-big\">" + bigTitle + ",<br/>" + name + "</div>"
            + "<div style=\"font-size:10pt;color:#9CA3AF;max-width:110mm;line-height:1.65;margin-top:4mm;\">" + subText + "</div>"
            + "</div></div>"
            + closingFooter
            + "</div>";
    }

    /** Footer con 2 columnas: empresa a la izquierda, info de visita centrada. Sin número de página. */
    private static String footerDiv(String left, String center, int num, int total) {
        String fLeft   = left   != null ? left   : "";
        String fCenter = center != null ? center : "";
        return "<div class=\"footer\">"
            + "<table style=\"width:100%%;height:10mm;border-collapse:collapse;\">"
            + "<tr>"
            + "<td style=\"font-size:7pt;font-weight:700;letter-spacing:0.06em;color:#9CA3AF;vertical-align:middle;white-space:nowrap;\">" + fLeft + "</td>"
            + "<td style=\"font-size:7pt;color:#9CA3AF;text-align:center;vertical-align:middle;white-space:nowrap;\">" + fCenter + "</td>"
            + "<td style=\"white-space:nowrap;\"></td>"
            + "</tr></table>"
            + "</div>";
    }

    /** Cabecera estándar para todas las páginas: 02 · TÍTULO ─────────── */
    private static String pgHeader(String accent, String title, int num) {
        String numStr = String.format("%02d", num);
        return "<table style=\"width:100%%;padding:8mm 14mm 5mm;border-collapse:collapse;\">"
            + "<tr>"
            + "<td style=\"white-space:nowrap;vertical-align:middle;padding:8mm 6mm 5mm 14mm;\">"
            + "<span style=\"color:" + accent + ";font-size:9pt;font-weight:700;\">" + numStr + "</span>"
            + "<span style=\"color:#9CA3AF;padding:0 3mm;\">&#183;</span>"
            + "<span style=\"font-size:8pt;font-weight:700;letter-spacing:0.1em;color:#6B7280;\">" + esc(title).toUpperCase() + "</span>"
            + "</td>"
            + "<td style=\"vertical-align:middle;padding:8mm 14mm 5mm 0;width:100%%;\">"
            + "<div style=\"height:1px;background:#D1D5DB;\"></div>"
            + "</td>"
            + "</tr></table>";
    }

    /** Envuelve una página con body de contenido (287mm) + footer (10mm). */
    private static String wrapPage(String pageClass, String bodyHtml, String footerHtml) {
        return "<div class=\"page " + pageClass + "\">"
            + "<div class=\"pg-body\">" + bodyHtml + "</div>"
            + footerHtml
            + "</div>";
    }

    // ── Spider chart (PNG base64 via Java AWT) ────────────────────────────────

    private String spiderChartPng(Map<String, Integer> visitor, Map<String, Double> avg, String accentHex) {
        // Union of keys from visitor + avg
        Set<String> keySet = new LinkedHashSet<>(visitor.keySet());
        keySet.addAll(avg.keySet());
        List<String> keys = new ArrayList<>(keySet);
        int n = keys.size();

        int size = 500, cx = 250, cy = 240, r = 170;

        BufferedImage img = new BufferedImage(size, size + 60, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        // Background transparent
        g.setComposite(AlphaComposite.Clear);
        g.fillRect(0, 0, size, size + 60);
        g.setComposite(AlphaComposite.SrcOver);

        // Grid circles
        g.setStroke(new BasicStroke(1f));
        g.setColor(new Color(0xE5E7EB));
        for (int lvl = 1; lvl <= 4; lvl++) {
            int[] xs = new int[n], ys = new int[n];
            for (int i = 0; i < n; i++) {
                double ang = -Math.PI / 2 + i * 2 * Math.PI / n;
                xs[i] = (int) (cx + r * lvl / 4.0 * Math.cos(ang));
                ys[i] = (int) (cy + r * lvl / 4.0 * Math.sin(ang));
            }
            g.drawPolygon(xs, ys, n);
        }

        // Axes & labels
        g.setFont(new Font("SansSerif", Font.PLAIN, 13));
        for (int i = 0; i < n; i++) {
            double ang = -Math.PI / 2 + i * 2 * Math.PI / n;
            int px = (int) (cx + r * Math.cos(ang));
            int py = (int) (cy + r * Math.sin(ang));
            g.setColor(new Color(0xD1D5DB));
            g.drawLine(cx, cy, px, py);

            String label = capitalize(keys.get(i));
            FontMetrics fm = g.getFontMetrics();
            double lx = cx + (r + 28) * Math.cos(ang);
            double ly = cy + (r + 28) * Math.sin(ang);
            g.setColor(new Color(0x6B7280));
            g.drawString(label, (int) (lx - fm.stringWidth(label) / 2.0), (int) (ly + fm.getAscent() / 2.5));
        }

        // Normalize visitor
        int maxV = visitor.values().stream().mapToInt(v -> v).max().orElse(1);
        double[] vNorm = keys.stream().mapToDouble(k -> visitor.getOrDefault(k, 0) / (double) maxV).toArray();

        // Normalize avg
        double maxA = avg.values().stream().mapToDouble(v -> v).max().orElse(1);
        double[] aNorm = keys.stream().mapToDouble(k -> avg.getOrDefault(k, 0.0) / maxA).toArray();

        // Avg polygon
        if (!avg.isEmpty()) {
            drawPolygon(g, keys, aNorm, cx, cy, r, new Color(0x9CA3AF40, true), new Color(0x9CA3AF));
        }

        // Visitor polygon
        Color accentColor = parseHex(accentHex);
        Color fill = new Color(accentColor.getRed(), accentColor.getGreen(), accentColor.getBlue(), 60);
        drawPolygon(g, keys, vNorm, cx, cy, r, fill, accentColor);

        // Dots on visitor vertices
        g.setColor(accentColor);
        for (int i = 0; i < n; i++) {
            double ang = -Math.PI / 2 + i * 2 * Math.PI / n;
            int px = (int) (cx + vNorm[i] * r * Math.cos(ang));
            int py = (int) (cy + vNorm[i] * r * Math.sin(ang));
            g.fillOval(px - 5, py - 5, 10, 10);
        }

        g.dispose();

        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            ImageIO.write(img, "PNG", baos);
            return "data:image/png;base64," + Base64.getEncoder().encodeToString(baos.toByteArray());
        } catch (Exception e) {
            return "";
        }
    }

    private void drawPolygon(Graphics2D g, List<String> keys, double[] norm, int cx, int cy, int r, Color fill, Color stroke) {
        int n = keys.size();
        Path2D path = new Path2D.Double();
        for (int i = 0; i < n; i++) {
            double ang = -Math.PI / 2 + i * 2 * Math.PI / n;
            double px = cx + norm[i] * r * Math.cos(ang);
            double py = cy + norm[i] * r * Math.sin(ang);
            if (i == 0) path.moveTo(px, py);
            else path.lineTo(px, py);
        }
        path.closePath();
        g.setColor(fill);
        g.fill(path);
        g.setColor(stroke);
        g.setStroke(new BasicStroke(2f));
        g.draw(path);
    }

    // ── PDF render ────────────────────────────────────────────────────────────

    private byte[] renderPdf(String html) {
        try (ByteArrayOutputStream os = new ByteArrayOutputStream()) {
            PdfRendererBuilder builder = new PdfRendererBuilder();
            builder.useFastMode();
            // Provide classpath base URL so @font-face src: url('fonts/...') can resolve
            String base = PdfReportService.class.getResource("/").toString();
            builder.withHtmlContent(html, base);
            builder.toStream(os);
            builder.run();
            return os.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Error generando PDF", e);
        }
    }

    // ── Utilities ─────────────────────────────────────────────────────────────

    private static String esc(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
    }

    private static String capitalize(String s) {
        if (s == null || s.isEmpty()) return s;
        return Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }

    private static Color parseHex(String hex) {
        try { return Color.decode(hex); } catch (Exception e) { return new Color(0x3B6CFF); }
    }
}
