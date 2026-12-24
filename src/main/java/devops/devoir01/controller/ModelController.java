package devops.devoir01.controller;

import devops.devoir01.model.*;
import devops.devoir01.service.ModelService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;

import java.util.Map;

import static devops.devoir01.controller.ApiErrors.*;

@Tag(name = "Modèles ML et Tags", description = "Gestion des modèles de Machine Learning et des tags")
@RestController
@CrossOrigin(origins = "http://localhost:5173")
@RequestMapping(value = {"", "/v1"}, version = "1")
public class ModelController {

    private final ModelService modelService;

    public ModelController(ModelService modelService) {
        this.modelService = modelService;
    }

    @Operation(
            summary = "Lister les modèles ML",
            description = """
                Retourne une liste paginée des modèles ML.
                Permet le tri, le filtrage par framework et la recherche
                par nom ou description.
                Les paramètres page et offset sont mutuellement exclusifs.
                """,
            parameters = {
                    @Parameter(name = "page", description = "Numéro de page à partir de 0"),
                    @Parameter(name = "limit", description = "Nombre de résultats par page"),
                    @Parameter(name = "offset", description = "Nombre de résultats à ignorer"),
                    @Parameter(name = "sort", description = "Champ de tri parmi name, framework, publishDate et downloads"),
                    @Parameter(name = "order", description = "Ordre de tri asc ou desc"),
                    @Parameter(name = "framework", description = "Filtrage par framework", example = "sklearn"),
                    @Parameter(name = "q", description = "Recherche par nom ou description", example = "iris")
            }
    )
    @ApiResponse(responseCode = "200", description = "Liste des modèles")
    @ApiResponse(responseCode = "400", description = "Paramètres invalides")

    @GetMapping("/model")
    public ResponseEntity<?> list(
            @RequestParam(required = false) Integer page,
            @RequestParam(defaultValue = "10") int limit,
            @RequestParam(required = false) Integer offset,
            @RequestParam(defaultValue = "publishDate") String sort,
            @RequestParam(defaultValue = "desc") String order,
            @RequestParam(defaultValue = "") String framework,
            @RequestParam(defaultValue = "") String q) {

        if (page != null && offset != null) return params();

        if (page == null) page = 0;

        if (invalidPage(page, limit)) return params();

        if (offset != null && offset < 0) return params();

        ListResponse<ModelPreview> models = modelService.list(
                page, limit, offset, sort, order, framework, q
        );

        if (models == null) return params();

        return ResponseEntity.ok(models);
    }
    @Operation(
            summary = "Lister les modèles d'un utilisateur",
            description = "Retourne les modèles d'un utilisateur triés par date de publication décroissante avec pagination."
    )
    @ApiResponse(responseCode = "200", description = "Liste des modèles de l'utilisateur")
    @ApiResponse(responseCode = "400", description = "Paramètres invalides")
    @ApiResponse(responseCode = "404", description = "Utilisateur introuvable")

    @GetMapping("/user/{id}/model")
    public ResponseEntity<?> byUser(
            @PathVariable String id,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int limit) {

        if (!validId(id) || invalidPage(page, limit)) return params();

        ListResponse<ModelPreview> models =
                modelService.byUser(normalizedId(id), page, limit);

        if (models == null) return notFound();

        return ResponseEntity.ok(models);
    }

    @Operation(
            summary = "Lister les modèles par tag",
            description = "Retourne les modèles associés à un tag, triés par date de publication décroissante avec pagination."
    )
    @ApiResponse(responseCode = "200", description = "Liste des modèles associés au tag")
    @ApiResponse(responseCode = "400", description = "Paramètres invalides")

    @GetMapping("/tag/{tag}/model")
    public ResponseEntity<?> byTag(
            @PathVariable String tag,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int limit) {

        if (invalidPage(page, limit)) return params();

        return ResponseEntity.ok(modelService.byTag(tag, page, limit));
    }

    @Operation(
            summary = "Consulter un modèle ML",
            description = "Retourne les informations complètes d'un modèle à partir de son identifiant."
    )
    @ApiResponse(responseCode = "200", description = "Modèle trouvé")
    @ApiResponse(responseCode = "400", description = "Identifiant invalide")
    @ApiResponse(responseCode = "404", description = "Modèle introuvable")

    @GetMapping("/model/{id}")
    public ResponseEntity<?> get(@PathVariable String id) {

        if (!validId(id)) return params();

        ModelResponse model = modelService.get(normalizedId(id));

        if (model == null) return notFound();

        return ResponseEntity.ok(model);
    }

    @Operation(
            summary = "Créer un modèle ML",
            description = """
                Crée un nouveau modèle ML.
                Les champs owner, name, framework et version sont obligatoires.
                Les frameworks acceptés sont pytorch, tensorflow, sklearn,
                xgboost et other.
                """
    )
    @ApiResponse(responseCode = "201", description = "Modèle créé avec succès")
    @ApiResponse(responseCode = "400", description = "Données invalides ou propriétaire inexistant")

    @PostMapping("/model")
    public ResponseEntity<?> create(@Valid @RequestBody ModelCreate request) {

        if (!validId(request.owner())) return body();

        ModelResponse model = modelService.create(request);

        if (model == null) return body();

        return ResponseEntity.status(HttpStatus.CREATED).body(model);
    }
    @Operation(
            summary = "Modifier un modèle ML",
            description = "Modifie les champs envoyés. La modification du propriétaire est interdite."
    )
    @ApiResponse(responseCode = "200", description = "Modèle modifié avec succès")
    @ApiResponse(responseCode = "400", description = "Données invalides")
    @ApiResponse(responseCode = "404", description = "Modèle introuvable")

    @PatchMapping("/model/{id}")
    public ResponseEntity<?> update(
            @PathVariable String id,
            @Valid @RequestBody ModelUpdate request) {

        if (!validId(id)) return params();

        ModelResponse model =
                modelService.update(normalizedId(id), request);

        if (model == null) return notFound();

        return ResponseEntity.ok(model);
    }
    @Operation(
            summary = "Supprimer un modèle ML",
            description = "Supprime le modèle et ses évaluations associées. Retourne son identifiant."
    )
    @ApiResponse(responseCode = "200", description = "Modèle supprimé avec succès")
    @ApiResponse(responseCode = "400", description = "Identifiant invalide")
    @ApiResponse(responseCode = "404", description = "Modèle introuvable")

    @DeleteMapping("/model/{id}")
    public ResponseEntity<?> delete(@PathVariable String id) {

        if (!validId(id)) return params();

        String modelId = modelService.delete(normalizedId(id));

        if (modelId == null) return notFound();

        return ResponseEntity.ok(Map.of("id", modelId));
    }
    @Operation(
            summary = "Lister les tags",
            description = "Retourne la liste paginée des tags distincts triés par ordre alphabétique."
    )
    @ApiResponse(responseCode = "200", description = "Liste des tags")
    @ApiResponse(responseCode = "400", description = "Paramètres de pagination invalides")

    @GetMapping("/tag")
    public ResponseEntity<?> tags(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int limit) {

        if (invalidPage(page, limit)) return params();

        return ResponseEntity.ok(modelService.tags(page, limit));
    }
}