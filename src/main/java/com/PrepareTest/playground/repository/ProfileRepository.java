package com.PrepareTest.playground.repository;

import com.PrepareTest.playground.entity.Profile;
import org.springframework.data.repository.CrudRepository;

public interface ProfileRepository extends CrudRepository<Profile, Long> {
}