package devops.devoir01.controller;

import devops.devoir01.model.*;
import devops.devoir01.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

import static devops.devoir01.controller.ApiErrors.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;

@Tag(name = "Utilisateurs", description = "Gestion des utilisateurs")
@RestController
@CrossOrigin(origins = "http://localhost:5173")
@RequestMapping(value = {"/user", "/v1/user"}, version = "1")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @Operation(
            summary = "Lister les utilisateurs",
            description = "Retourne la liste paginée des utilisateurs triés par date d'inscription décroissante."
    )
    @ApiResponse(responseCode = "200", description = "Liste des utilisateurs")
    @ApiResponse(responseCode = "400", description = "Paramètres de pagination invalides")

    @GetMapping
    public ResponseEntity<?> list(
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "limit", defaultValue = "10") int limit) {

        if (invalidPage(page, limit)) return params();

        return ResponseEntity.ok(userService.list(page, limit));
    }


    @Operation(
            summary = "Consulter un utilisateur",
            description = "Retourne les informations complètes d'un utilisateur à partir de son identifiant."
    )
    @ApiResponse(responseCode = "200", description = "Utilisateur trouvé")
    @ApiResponse(responseCode = "400", description = "Identifiant invalide")
    @ApiResponse(responseCode = "404", description = "Utilisateur introuvable")
    @GetMapping("/{id}")
    public ResponseEntity<?> get(@PathVariable("id") String id) {

        if (!validId(id)) return params();

        UserFull user = userService.get(normalizedId(id));

        if (user == null) return notFound();

        return ResponseEntity.ok(user);
    }
    @Operation(
            summary = "Créer un utilisateur",
            description = "Crée un utilisateur. Les champs firstName, lastName et email sont obligatoires."
    )
    @ApiResponse(responseCode = "201", description = "Utilisateur créé avec succès")
    @ApiResponse(responseCode = "400", description = "Données invalides")

    @PostMapping
    public ResponseEntity<?> create(@Valid @RequestBody UserCreate request) {

        if (userService.invalidBirthDate(request.dateOfBirth()))
            return body();

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(userService.create(request));
    }
    @Operation(
            summary = "Modifier un utilisateur",
            description = "Modifie uniquement les champs envoyés. La modification de l'adresse email est interdite."
    )
    @ApiResponse(responseCode = "200", description = "Utilisateur modifié avec succès")
    @ApiResponse(responseCode = "400", description = "Données invalides")
    @ApiResponse(responseCode = "404", description = "Utilisateur introuvable")

    @PatchMapping("/{id}")
    public ResponseEntity<?> update(
            @PathVariable("id") String id,
            @Valid @RequestBody UserUpdate request) {

        if (!validId(id)) return params();

        if (userService.invalidBirthDate(request.dateOfBirth()))
            return body();

        UserFull user = userService.update(normalizedId(id), request);

        if (user == null) return notFound();

        return ResponseEntity.ok(user);
    }

    @Operation(
            summary = "Supprimer un utilisateur",
            description = "Supprime l'utilisateur, ses modèles, ses évaluations et les évaluations associées à ses modèles. Retourne son identifiant."
    )
    @ApiResponse(responseCode = "200", description = "Utilisateur supprimé avec succès")
    @ApiResponse(responseCode = "400", description = "Identifiant invalide")
    @ApiResponse(responseCode = "404", description = "Utilisateur introuvable")

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable("id") String id) {

        if (!validId(id)) return params();

        String userId = userService.delete(normalizedId(id));

        if (userId == null) return notFound();

        return ResponseEntity.ok(Map.of("id", userId));
    }
}