package devops.devoir01.service;

import devops.devoir01.dao.*;
import devops.devoir01.model.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
public class UserService {

    private final UserDao userDao;
    private final ModelDao modelDao;
    private final EvaluationDao evaluationDao;

    public UserService(UserDao userDao, ModelDao modelDao,
                       EvaluationDao evaluationDao) {
        this.userDao = userDao;
        this.modelDao = modelDao;
        this.evaluationDao = evaluationDao;
    }

    public ListResponse<UserPreview> list(int page, int limit) {

        Page<UserPreview> result = userDao.findAll(
                PageRequest.of(page, limit, Sort.by("registerDate").descending())
        ).map(UserPreview::from);

        return ListResponse.from(result);
    }

    public UserFull get(String id) {
        return userDao.findById(id).orElse(null);
    }

    public boolean invalidBirthDate(LocalDate date) {
        return date != null && date.isBefore(LocalDate.of(1900, 1, 1));
    }

    public UserFull create(UserCreate request) {

        UserFull user = new UserFull();

        user.setTitle(request.title() == null ? "" : request.title());
        user.setFirstName(request.firstName());
        user.setLastName(request.lastName());
        user.setEmail(request.email());
        user.setOrganization(request.organization());
        user.setDateOfBirth(request.dateOfBirth());
        user.setPhone(request.phone());
        user.setPicture(request.picture());
        user.setLocation(request.location());

        return userDao.save(user);
    }

    @Transactional
    public UserFull update(String id, UserUpdate request) {

        UserFull user = get(id);

        if (user == null) return null;

        if (request.title() != null) user.setTitle(request.title());
        if (request.firstName() != null) user.setFirstName(request.firstName());
        if (request.lastName() != null) user.setLastName(request.lastName());
        if (request.organization() != null) user.setOrganization(request.organization());
        if (request.dateOfBirth() != null) user.setDateOfBirth(request.dateOfBirth());
        if (request.phone() != null) user.setPhone(request.phone());
        if (request.picture() != null) user.setPicture(request.picture());

        if (request.location() != null) {

            Location current = user.getLocation();
            Location changes = request.location();

            if (current == null) current = new Location();

            if (changes.getStreet() != null) current.setStreet(changes.getStreet());
            if (changes.getCity() != null) current.setCity(changes.getCity());
            if (changes.getState() != null) current.setState(changes.getState());
            if (changes.getCountry() != null) current.setCountry(changes.getCountry());
            if (changes.getTimezone() != null) current.setTimezone(changes.getTimezone());

            user.setLocation(current);
        }

        return userDao.save(user);
    }

    @Transactional
    public String delete(String id) {

        UserFull user = get(id);

        if (user == null) return null;

        evaluationDao.deleteByAuthor_Id(id);
        evaluationDao.deleteByModel_Owner_Id(id);
        evaluationDao.flush();

        modelDao.deleteByOwner_Id(id);
        modelDao.flush();

        userDao.delete(user);

        return id;
    }
}