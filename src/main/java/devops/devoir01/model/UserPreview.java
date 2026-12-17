package devops.devoir01.model;

public record UserPreview(
    String id,
    String title,
    String firstName,
    String lastName,
    String picture
) {
    public static UserPreview from(UserFull user) {
        return new UserPreview(
            user.getId(), user.getTitle(), user.getFirstName(),
            user.getLastName(), user.getPicture()
        );
    }
}
