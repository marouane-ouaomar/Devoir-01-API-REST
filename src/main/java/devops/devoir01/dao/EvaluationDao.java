package devops.devoir01.dao;

import devops.devoir01.model.Evaluation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EvaluationDao extends JpaRepository<Evaluation, String> {

    Page<Evaluation> findByModel_Id(String modelId, Pageable pageable);

    Page<Evaluation> findByAuthor_Id(String authorId, Pageable pageable);

    Page<Evaluation> findByMetric(String metric, Pageable pageable);

    void deleteByAuthor_Id(String authorId);

    void deleteByModel_Owner_Id(String ownerId);

    void deleteByModel_Id(String modelId);


}
