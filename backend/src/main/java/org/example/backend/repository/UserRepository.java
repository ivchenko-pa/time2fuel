package org.example.backend.repository;

import org.example.backend.model.MongoUser;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends MongoRepository<MongoUser, String> {
    Optional<MongoUser> findByEmail(String email);
    boolean existsMongoUserByEmail(String email);
}
