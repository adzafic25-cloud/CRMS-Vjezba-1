package edu.repository;

import edu.model.Prisoner;

import java.util.Optional;

public class PrisonerRepository extends edu.repository.BaseRepository<Prisoner> {

    private static final String COLLECTION_NAME = "prisoners";

    public PrisonerRepository() {
        super(COLLECTION_NAME, Prisoner.class);
    }

    public Optional<Prisoner> findByPrisonerId(String prisonerId) {
        return findOneByField("prisonerId", prisonerId);
    }
}