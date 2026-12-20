package portfolio.fr01.model;
public record User(long id, String name, String email, Role role, Role requestedRole) {}
