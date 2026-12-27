package edu.repository;

import edu.model.CriminalRecord;

import java.util.Optional;

public class CriminalRecordRepository extends edu.repository.BaseRepository<CriminalRecord> {

    private static final String COLLECTION_NAME = "criminal_records";

    public CriminalRecordRepository() {
        super(COLLECTION_NAME, CriminalRecord.class);
    }

    public Optional<CriminalRecord> findByRecordId(String recordId) {
        return findOneByField("recordId", recordId);
    }
}