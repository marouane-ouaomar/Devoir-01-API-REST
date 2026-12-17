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
import java.time.LocalDate;
import java.util.Map;

import static devops.devoir01.controller.ApiErrors.*;

@RestController
@RequestMapping("/user")
public class UserController {

    private final UserDao userDao;
    private final ModelDao modelDao;
    private final EvaluationDao evaluationDao;

    public UserController(UserDao userDao, ModelDao modelDao, EvaluationDao evaluationDao) {
        this.userDao = userDao;
        this.modelDao = modelDao;
        this.evaluationDao = evaluationDao;
    }

    @GetMapping
    public ResponseEntity<?> list(
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "limit", defaultValue = "10") int limit) {

        if (invalidPage(page, limit)) return params();

        Page<UserPreview> result = userDao.findAll(
                PageRequest.of(page, limit, Sort.by("registerDate").descending())
        ).map(UserPreview::from);

        return ResponseEntity.ok(ListResponse.from(result));
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> get(@PathVariable("id") String id) {
        if (!validId(id)) return params();

        UserFull user = userDao.findById(normalizedId(id)).orElse(null);
        if (user == null) return notFound();

        return ResponseEntity.ok(user);
    }

    @PostMapping
    public ResponseEntity<?> create(@Valid @RequestBody UserCreate request) {
        if (request.dateOfBirth() != null &&
                request.dateOfBirth().isBefore(LocalDate.of(1900, 1, 1))) return body();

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

        return ResponseEntity.status(HttpStatus.CREATED).body(userDao.save(user));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<?> update(
            @PathVariable("id") String id,
            @Valid @RequestBody UserUpdate request) {

        if (!validId(id)) return params();
        if (request.dateOfBirth() != null &&
                request.dateOfBirth().isBefore(LocalDate.of(1900, 1, 1))) return body();

        UserFull user = userDao.findById(normalizedId(id)).orElse(null);
        if (user == null) return notFound();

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

        return ResponseEntity.ok(userDao.save(user));
    }

    @DeleteMapping("/{id}")
    @Transactional
    public ResponseEntity<?> delete(@PathVariable("id") String id) {
        if (!validId(id)) return params();

        UserFull user = userDao.findById(normalizedId(id)).orElse(null);
        if (user == null) return notFound();

        String userId = user.getId();

        // Remove dependent evaluations before models and users.
        evaluationDao.deleteByAuthor_Id(userId);
        evaluationDao.deleteByModel_Owner_Id(userId);
        evaluationDao.flush();

        modelDao.deleteByOwner_Id(userId);
        modelDao.flush();

        userDao.delete(user);

        return ResponseEntity.ok(Map.of("id", userId));
    }
}