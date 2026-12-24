package devops.devoir01.service;

import devops.devoir01.dao.*;
import devops.devoir01.model.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

@Service
@Transactional
public class EvaluationService {

    private final EvaluationDao evaluationDao;
    private final ModelDao modelDao;
    private final UserDao userDao;

    public EvaluationService(EvaluationDao evaluationDao,
                             ModelDao modelDao,
                             UserDao userDao) {
        this.evaluationDao = evaluationDao;
        this.modelDao = modelDao;
        this.userDao = userDao;
    }

    private PageRequest pagination(int page, int limit) {
        return PageRequest.of(page, limit,
                Sort.by("publishDate").descending());
    }

    public ListResponse<EvaluationResponse> list(
            int page, int limit, String metric) {

        PageRequest pageable = pagination(page, limit);

        Page<Evaluation> result;

        if (metric.isBlank())
            result = evaluationDao.findAll(pageable);
        else
            result = evaluationDao.findByMetric(metric, pageable);

        return ListResponse.from(result.map(EvaluationResponse::from));
    }

    public ListResponse<EvaluationResponse> byModel(
            String id, int page, int limit) {

        if (!modelDao.existsById(id)) return null;

        Page<EvaluationResponse> result = evaluationDao
                .findByModel_Id(id, pagination(page, limit))
                .map(EvaluationResponse::from);

        return ListResponse.from(result);
    }

    public ListResponse<EvaluationResponse> byUser(
            String id, int page, int limit) {

        if (!userDao.existsById(id)) return null;

        Page<EvaluationResponse> result = evaluationDao
                .findByAuthor_Id(id, pagination(page, limit))
                .map(EvaluationResponse::from);

        return ListResponse.from(result);
    }

    public EvaluationResponse create(EvaluationCreate request) {

        double value = request.value();

        if (!Double.isFinite(value) || value < 0) return null;

        if (Set.of("accuracy", "f1", "auc").contains(request.metric())
                && value > 1) return null;

        UserFull author = userDao
                .findById(request.author().toLowerCase())
                .orElse(null);

        Model model = modelDao
                .findById(request.model().toLowerCase())
                .orElse(null);

        if (author == null || model == null) return null;

        Evaluation evaluation = new Evaluation();

        evaluation.setMetric(request.metric());
        evaluation.setValue(value);
        evaluation.setDatasetName(request.datasetName());
        evaluation.setComment(request.comment());
        evaluation.setAuthor(author);
        evaluation.setModel(model);

        return EvaluationResponse.from(evaluationDao.save(evaluation));
    }

    public String delete(String id) {

        Evaluation evaluation = evaluationDao.findById(id).orElse(null);

        if (evaluation == null) return null;

        evaluationDao.delete(evaluation);

        return id;
    }
}