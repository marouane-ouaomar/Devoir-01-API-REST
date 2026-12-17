package devops.devoir01.controller;

import devops.devoir01.dao.*;
import devops.devoir01.model.*;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import java.util.ArrayList;
import java.util.Map;

import static devops.devoir01.controller.ApiErrors.*;

@RestController
@Transactional
public class ModelController {

    private final ModelDao modelDao;
    private final UserDao userDao;
    private final EvaluationDao evaluationDao;

    public ModelController(ModelDao modelDao, UserDao userDao, EvaluationDao evaluationDao) {
        this.modelDao = modelDao;
        this.userDao = userDao;
        this.evaluationDao = evaluationDao;
    }

    private PageRequest pagination(int page, int limit) {
        return PageRequest.of(page, limit, Sort.by("publishDate").descending());
    }

    @GetMapping("/model")
    public ResponseEntity<?> list(
        @RequestParam(name = "page", defaultValue = "0") int page,
        @RequestParam(name = "limit", defaultValue = "10") int limit) {

        if (invalidPage(page, limit)) return params();

        Page<ModelPreview> result = modelDao.findAll(pagination(page, limit))
            .map(ModelPreview::from);

        return ResponseEntity.ok(ListResponse.from(result));
    }

    @GetMapping("/user/{id}/model")
    public ResponseEntity<?> byUser(
        @PathVariable("id") String id,
        @RequestParam(name = "page", defaultValue = "0") int page,
        @RequestParam(name = "limit", defaultValue = "10") int limit) {

        if (!validId(id) || invalidPage(page, limit)) return params();
        String userId = normalizedId(id);

        if (!userDao.existsById(userId)) return notFound();

        Page<ModelPreview> result = modelDao
            .findByOwner_Id(userId, pagination(page, limit))
            .map(ModelPreview::from);

        return ResponseEntity.ok(ListResponse.from(result));
    }

    @GetMapping("/tag/{tag}/model")
    public ResponseEntity<?> byTag(
        @PathVariable("tag") String tag,
        @RequestParam(name = "page", defaultValue = "0") int page,
        @RequestParam(name = "limit", defaultValue = "10") int limit) {

        if (invalidPage(page, limit)) return params();

        Page<ModelPreview> result = modelDao
            .findByTag(tag, pagination(page, limit))
            .map(ModelPreview::from);

        return ResponseEntity.ok(ListResponse.from(result));
    }

    @GetMapping("/model/{id}")
    public ResponseEntity<?> get(@PathVariable("id") String id) {
        if (!validId(id)) return params();

        Model model = modelDao.findById(normalizedId(id)).orElse(null);
        if (model == null) return notFound();

        return ResponseEntity.ok(ModelResponse.from(model));
    }

    @PostMapping("/model")
    public ResponseEntity<?> create(@Valid @RequestBody ModelCreate request) {
        if (!validId(request.owner())) return body();

        UserFull owner = userDao.findById(normalizedId(request.owner())).orElse(null);
        if (owner == null) return body();

        Model model = new Model();
        model.setName(request.name());
        model.setDescription(request.description());
        model.setFramework(request.framework());
        model.setVersion(request.version());
        model.setArtifactUrl(request.artifactUrl());
        model.setOwner(owner);
        model.setDownloads(0);

        if (request.tags() != null) model.setTags(new ArrayList<>(request.tags()));

        return ResponseEntity.status(HttpStatus.CREATED)
            .body(ModelResponse.from(modelDao.save(model)));
    }

    @PatchMapping("/model/{id}")
    public ResponseEntity<?> update(
        @PathVariable("id") String id,
        @Valid @RequestBody ModelUpdate request) {

        if (!validId(id)) return params();

        Model model = modelDao.findById(normalizedId(id)).orElse(null);
        if (model == null) return notFound();

        if (request.name() != null) model.setName(request.name());
        if (request.description() != null) model.setDescription(request.description());
        if (request.framework() != null) model.setFramework(request.framework());
        if (request.version() != null) model.setVersion(request.version());
        if (request.artifactUrl() != null) model.setArtifactUrl(request.artifactUrl());
        if (request.downloads() != null) model.setDownloads(request.downloads());

        if (request.tags() != null) {
            model.getTags().clear();
            model.getTags().addAll(request.tags());
        }

        return ResponseEntity.ok(ModelResponse.from(modelDao.save(model)));
    }

    @DeleteMapping("/model/{id}")
    public ResponseEntity<?> delete(@PathVariable("id") String id) {
        if (!validId(id)) return params();

        Model model = modelDao.findById(normalizedId(id)).orElse(null);
        if (model == null) return notFound();

        String modelId = model.getId();

        evaluationDao.deleteByModel_Id(modelId);
        evaluationDao.flush();
        modelDao.delete(model);

        return ResponseEntity.ok(Map.of("id", modelId));
    }

    @GetMapping("/tag")
    public ResponseEntity<?> tags(
        @RequestParam(name = "page", defaultValue = "0") int page,
        @RequestParam(name = "limit", defaultValue = "10") int limit) {

        if (invalidPage(page, limit)) return params();

        Page<String> result = modelDao.findAllTags(PageRequest.of(page, limit));

        return ResponseEntity.ok(ListResponse.from(result));
    }
}
