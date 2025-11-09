package ru.klimov.ormframeworktask.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.klimov.ormframeworktask.enitty.User;

import java.util.UUID;


@Repository
public interface UserRepository extends JpaRepository<User, UUID> {
}