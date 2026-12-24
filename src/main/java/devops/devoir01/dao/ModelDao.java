package devops.devoir01.dao;

import devops.devoir01.model.Model;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ModelDao extends JpaRepository<Model, String> {

    @Query("""
        SELECT m FROM Model m
        WHERE (:framework = '' OR LOWER(m.framework) = LOWER(:framework))
        AND (:q = ''
        OR LOWER(m.name) LIKE LOWER(CONCAT('%', :q, '%'))
        OR LOWER(m.description) LIKE LOWER(CONCAT('%', :q, '%')))
        """)
    Page<Model> search(
            @Param("framework") String framework,
            @Param("q") String q,
            Pageable pageable
    );

    Page<Model> findByOwner_Id(String ownerId, Pageable pageable);

    @Query("SELECT m FROM Model m WHERE :tag MEMBER OF m.tags")
    Page<Model> findByTag(@Param("tag") String tag, Pageable pageable);

    @Query(
            value = "SELECT DISTINCT t AS tagName FROM Model m JOIN m.tags t ORDER BY tagName",
            countQuery = "SELECT COUNT(DISTINCT t) FROM Model m JOIN m.tags t"
    )
    Page<String> findAllTags(Pageable pageable);

    void deleteByOwner_Id(String ownerId);
}