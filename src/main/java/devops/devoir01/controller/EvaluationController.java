package devops.devoir01.controller;

import devops.devoir01.model.*;
import devops.devoir01.service.EvaluationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

import static devops.devoir01.controller.ApiErrors.*;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;

@Tag(name = "Évaluations", description = "Gestion des évaluations des modèles ML")
@RestController
@CrossOrigin(origins = "http://localhost:5173")
@RequestMapping(value = {"", "/v1"}, version = "1")
public class EvaluationController {

    private final EvaluationService evaluationService;

    public EvaluationController(EvaluationService evaluationService) {
        this.evaluationService = evaluationService;
    }
    @Operation(
            summary = "Lister les évaluations",
            description = """
                Retourne la liste paginée des évaluations triées
                par date de création décroissante.
                Permet de filtrer les résultats par métrique.
                """,
            parameters = {
                    @Parameter(name = "page", description = "Numéro de page à partir de 0"),
                    @Parameter(name = "limit", description = "Nombre de résultats par page"),
                    @Parameter(name = "metric", description = "Filtrage par métrique", example = "accuracy")
            }
    )
    @ApiResponse(responseCode = "200", description = "Liste des évaluations")
    @ApiResponse(responseCode = "400", description = "Paramètres de pagination invalides")

    @GetMapping("/evaluation")
    public ResponseEntity<?> list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int limit,
            @RequestParam(defaultValue = "") String metric) {

        if (invalidPage(page, limit)) return params();

        return ResponseEntity.ok(
                evaluationService.list(page, limit, metric)
        );
    }

    @Operation(
            summary = "Lister les évaluations d'un modèle",
            description = "Retourne les évaluations d'un modèle triées par date de création décroissante avec pagination."
    )
    @ApiResponse(responseCode = "200", description = "Liste des évaluations du modèle")
    @ApiResponse(responseCode = "400", description = "Paramètres invalides")
    @ApiResponse(responseCode = "404", description = "Modèle introuvable")
    @GetMapping("/model/{id}/evaluation")
    public ResponseEntity<?> byModel(
            @PathVariable String id,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int limit) {

        if (!validId(id) || invalidPage(page, limit)) return params();

        ListResponse<EvaluationResponse> evaluations =
                evaluationService.byModel(normalizedId(id), page, limit);

        if (evaluations == null) return notFound();

        return ResponseEntity.ok(evaluations);
    }

    @Operation(
            summary = "Lister les évaluations d'un utilisateur",
            description = "Retourne les évaluations publiées par un utilisateur avec pagination et tri par date décroissante."
    )
    @ApiResponse(responseCode = "200", description = "Liste des évaluations de l'utilisateur")
    @ApiResponse(responseCode = "400", description = "Paramètres invalides")
    @ApiResponse(responseCode = "404", description = "Utilisateur introuvable")
    @GetMapping("/user/{id}/evaluation")
    public ResponseEntity<?> byUser(
            @PathVariable String id,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int limit) {

        if (!validId(id) || invalidPage(page, limit)) return params();

        ListResponse<EvaluationResponse> evaluations =
                evaluationService.byUser(normalizedId(id), page, limit);

        if (evaluations == null) return notFound();

        return ResponseEntity.ok(evaluations);
    }
    @Operation(
            summary = "Créer une évaluation",
            description = """
                Crée une évaluation pour un modèle ML.
                Les champs author, model, metric et value sont obligatoires.
                Les métriques acceptées sont accuracy, f1, auc, rmse et mae.
                Pour accuracy, f1 et auc, la valeur doit être comprise entre 0 et 1.
                Pour rmse et mae, la valeur doit être positive ou nulle.
                """
    )
    @ApiResponse(responseCode = "201", description = "Évaluation créée avec succès")
    @ApiResponse(responseCode = "400", description = "Données invalides, auteur ou modèle inexistant")

    @PostMapping("/evaluation")
    public ResponseEntity<?> create(
            @Valid @RequestBody EvaluationCreate request) {

        if (!validId(request.author()) || !validId(request.model()))
            return body();

        EvaluationResponse evaluation = evaluationService.create(request);

        if (evaluation == null) return body();

        return ResponseEntity.status(HttpStatus.CREATED).body(evaluation);
    }

    @Operation(
            summary = "Supprimer une évaluation",
            description = "Supprime une évaluation à partir de son identifiant et retourne l'identifiant supprimé."
    )
    @ApiResponse(responseCode = "200", description = "Évaluation supprimée avec succès")
    @ApiResponse(responseCode = "400", description = "Identifiant invalide")
    @ApiResponse(responseCode = "404", description = "Évaluation introuvable")

    @DeleteMapping("/evaluation/{id}")
    public ResponseEntity<?> delete(@PathVariable String id) {

        if (!validId(id)) return params();

        String evaluationId = evaluationService.delete(normalizedId(id));

        if (evaluationId == null) return notFound();

        return ResponseEntity.ok(Map.of("id", evaluationId));
    }
}