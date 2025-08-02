package com.PrepareTest.playground.repository;

import com.PrepareTest.playground.entity.Address;
import org.springframework.data.repository.CrudRepository;

public interface AddressRepository extends CrudRepository<Address, Long> {
}