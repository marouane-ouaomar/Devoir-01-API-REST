package devops.devoir01.dao;

import devops.devoir01.model.UserFull;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserDao extends JpaRepository<UserFull, String> {
}