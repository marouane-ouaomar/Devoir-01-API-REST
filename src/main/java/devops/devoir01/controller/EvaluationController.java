package devops.devoir01.controller;

import devops.devoir01.dao.*;
import devops.devoir01.model.*;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
import java.util.Set;

import static devops.devoir01.controller.ApiErrors.*;

@RestController
public class EvaluationController {

    private final EvaluationDao evaluationDao;
    private final ModelDao modelDao;
    private final UserDao userDao;

    public EvaluationController(EvaluationDao evaluationDao, ModelDao modelDao, UserDao userDao) {
        this.evaluationDao = evaluationDao;
        this.modelDao = modelDao;
        this.userDao = userDao;
    }

    private PageRequest pagination(int page, int limit) {
        return PageRequest.of(page, limit, Sort.by("publishDate").descending());
    }

    @GetMapping("/evaluation")
    public ResponseEntity<?> list(
        @RequestParam(name = "page", defaultValue = "0") int page,
        @RequestParam(name = "limit", defaultValue = "10") int limit) {

        if (invalidPage(page, limit)) return params();

        Page<EvaluationResponse> result = evaluationDao
            .findAll(pagination(page, limit))
            .map(EvaluationResponse::from);

        return ResponseEntity.ok(ListResponse.from(result));
    }

    @GetMapping("/model/{id}/evaluation")
    public ResponseEntity<?> byModel(
        @PathVariable("id") String id,
        @RequestParam(name = "page", defaultValue = "0") int page,
        @RequestParam(name = "limit", defaultValue = "10") int limit) {

        if (!validId(id) || invalidPage(page, limit)) return params();
        String modelId = normalizedId(id);

        if (!modelDao.existsById(modelId)) return notFound();

        Page<EvaluationResponse> result = evaluationDao
            .findByModel_Id(modelId, pagination(page, limit))
            .map(EvaluationResponse::from);

        return ResponseEntity.ok(ListResponse.from(result));
    }

    @GetMapping("/user/{id}/evaluation")
    public ResponseEntity<?> byUser(
        @PathVariable("id") String id,
        @RequestParam(name = "page", defaultValue = "0") int page,
        @RequestParam(name = "limit", defaultValue = "10") int limit) {

        if (!validId(id) || invalidPage(page, limit)) return params();
        String userId = normalizedId(id);

        if (!userDao.existsById(userId)) return notFound();

        Page<EvaluationResponse> result = evaluationDao
            .findByAuthor_Id(userId, pagination(page, limit))
            .map(EvaluationResponse::from);

        return ResponseEntity.ok(ListResponse.from(result));
    }

    @PostMapping("/evaluation")
    public ResponseEntity<?> create(@Valid @RequestBody EvaluationCreate request) {
        if (!validId(request.author()) || !validId(request.model())) return body();

        double value = request.value();

        if (!Double.isFinite(value) || value < 0) return body();

        if (Set.of("accuracy", "f1", "auc").contains(request.metric()) && value > 1) {
            return body();
        }

        UserFull author = userDao.findById(normalizedId(request.author())).orElse(null);
        Model model = modelDao.findById(normalizedId(request.model())).orElse(null);

        if (author == null || model == null) return body();

        Evaluation evaluation = new Evaluation();
        evaluation.setMetric(request.metric());
        evaluation.setValue(value);
        evaluation.setDatasetName(request.datasetName());
        evaluation.setComment(request.comment());
        evaluation.setAuthor(author);
        evaluation.setModel(model);

        return ResponseEntity.status(HttpStatus.CREATED)
            .body(EvaluationResponse.from(evaluationDao.save(evaluation)));
    }

    @DeleteMapping("/evaluation/{id}")
    public ResponseEntity<?> delete(@PathVariable("id") String id) {
        if (!validId(id)) return params();

        Evaluation evaluation = evaluationDao.findById(normalizedId(id)).orElse(null);
        if (evaluation == null) return notFound();

        String evaluationId = evaluation.getId();
        evaluationDao.delete(evaluation);

        return ResponseEntity.ok(Map.of("id", evaluationId));
    }
}
