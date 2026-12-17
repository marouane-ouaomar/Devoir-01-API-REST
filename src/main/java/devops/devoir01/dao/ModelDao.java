package devops.devoir01.dao;

import devops.devoir01.model.Model;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ModelDao extends JpaRepository<Model, String> {

    Page<Model> findByOwner_Id(String ownerId, Pageable pageable);

    @Query("select m from Model m where :tag member of m.tags")
    Page<Model> findByTag(@Param("tag") String tag, Pageable pageable);

    @Query(
        value = "select distinct t from Model m join m.tags t order by t",
        countQuery = "select count(distinct t) from Model m join m.tags t"
    )
    Page<String> findAllTags(Pageable pageable);

    void deleteByOwner_Id(String ownerId);
}
