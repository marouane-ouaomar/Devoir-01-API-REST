package devops.devoir01.service;

import devops.devoir01.dao.*;
import devops.devoir01.model.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;
import java.util.ArrayList;

@Service
@Transactional
public class ModelService {

    private final ModelDao modelDao;
    private final UserDao userDao;
    private final EvaluationDao evaluationDao;

    public ModelService(ModelDao modelDao, UserDao userDao,
                        EvaluationDao evaluationDao) {
        this.modelDao = modelDao;
        this.userDao = userDao;
        this.evaluationDao = evaluationDao;
    }

    private PageRequest pagination(int page, int limit) {
        return PageRequest.of(page, limit,
                Sort.by("publishDate").descending());
    }

    public ListResponse<ModelPreview> list(
            int page, int limit, Integer offset,
            String sort, String order,
            String framework, String q) {

        if (!Set.of("name", "framework", "publishDate", "downloads").contains(sort))
            return null;

        if (!order.equalsIgnoreCase("asc") && !order.equalsIgnoreCase("desc"))
            return null;

        Sort sorting = Sort.by(sort);

        if (order.equalsIgnoreCase("asc"))
            sorting = sorting.ascending();
        else
            sorting = sorting.descending();

        sorting = sorting.and(Sort.by("id"));

        PageRequest pageable;

        if (offset != null)
            pageable = new OffsetPageRequest(offset, limit, sorting);
        else
            pageable = PageRequest.of(page, limit, sorting);

        Page<ModelPreview> result = modelDao
                .search(framework, q, pageable)
                .map(ModelPreview::from);

        return ListResponse.from(result);
    }

    public ListResponse<ModelPreview> byUser(String id, int page, int limit) {

        if (!userDao.existsById(id)) return null;

        Page<ModelPreview> result = modelDao
                .findByOwner_Id(id, pagination(page, limit))
                .map(ModelPreview::from);

        return ListResponse.from(result);
    }

    public ListResponse<ModelPreview> byTag(String tag, int page, int limit) {

        Page<ModelPreview> result = modelDao
                .findByTag(tag, pagination(page, limit))
                .map(ModelPreview::from);

        return ListResponse.from(result);
    }

    public ModelResponse get(String id) {

        Model model = modelDao.findById(id).orElse(null);

        if (model == null) return null;

        return ModelResponse.from(model);
    }

    public ModelResponse create(ModelCreate request) {

        UserFull owner = userDao.findById(
                request.owner().toLowerCase()
        ).orElse(null);

        if (owner == null) return null;

        Model model = new Model();

        model.setName(request.name());
        model.setDescription(request.description());
        model.setFramework(request.framework());
        model.setVersion(request.version());
        model.setArtifactUrl(request.artifactUrl());
        model.setOwner(owner);
        model.setDownloads(0);

        if (request.tags() != null)
            model.setTags(new ArrayList<>(request.tags()));

        return ModelResponse.from(modelDao.save(model));
    }

    public ModelResponse update(String id, ModelUpdate request) {

        Model model = modelDao.findById(id).orElse(null);

        if (model == null) return null;

        if (request.name() != null)
            model.setName(request.name());

        if (request.description() != null)
            model.setDescription(request.description());

        if (request.framework() != null)
            model.setFramework(request.framework());

        if (request.version() != null)
            model.setVersion(request.version());

        if (request.artifactUrl() != null)
            model.setArtifactUrl(request.artifactUrl());

        if (request.downloads() != null)
            model.setDownloads(request.downloads());

        if (request.tags() != null) {
            model.getTags().clear();
            model.getTags().addAll(request.tags());
        }

        return ModelResponse.from(modelDao.save(model));
    }

    public String delete(String id) {

        Model model = modelDao.findById(id).orElse(null);

        if (model == null) return null;

        evaluationDao.deleteByModel_Id(id);
        evaluationDao.flush();

        modelDao.delete(model);

        return id;
    }

    public ListResponse<String> tags(int page, int limit) {

        Page<String> result = modelDao
                .findAllTags(PageRequest.of(page, limit));

        return ListResponse.from(result);
    }
}