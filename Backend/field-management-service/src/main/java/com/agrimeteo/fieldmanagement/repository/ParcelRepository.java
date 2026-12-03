package com.agrimeteo.fieldmanagement.repository;

import com.agrimeteo.fieldmanagement.model.Parcel;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface ParcelRepository
        extends MongoRepository<Parcel, String> {

    List<Parcel> findByOwnerId(String ownerId);

    List<Parcel> findByCropTypeIgnoreCase(String cropType);

    List<Parcel> findByNameContainingIgnoreCase(String name);
}