package com.PrepareTest.playground.repositories;

import com.PrepareTest.playground.entities.Profile;
import org.springframework.data.repository.CrudRepository;

public interface ProfileRepository extends CrudRepository<Profile, Long> {
}