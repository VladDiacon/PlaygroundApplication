package com.PrepareTest.playground.repositories;

import com.PrepareTest.playground.entities.Address;
import org.springframework.data.repository.CrudRepository;

public interface AddressRepository extends CrudRepository<Address, Long> {
}