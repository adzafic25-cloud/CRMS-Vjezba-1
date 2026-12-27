package edu.service;

import edu.model.Crime;
import edu.model.CrimeType;
import edu.repository.CrimeRepository;
import org.bson.Document;
import org.bson.types.ObjectId;

import java.util.List;
import java.util.Optional;

public class CrimeService {

    private final CrimeRepository repository;

    public CrimeService() {
        this.repository = new CrimeRepository();
    }

    public Crime addCrime(Crime crime) {
        repository.save(crime);
        return crime;
    }

    public List<Crime> getAllCrimes() {
        return repository.findAll();
    }

    public Optional<Crime> getCrimeByObjectId(ObjectId id) {
        return repository.findById(id);
    }

    public Optional<Crime> getCrimeByAppId(String crimeId) {
        return repository.findByCrimeId(crimeId);
    }

    public List<Crime> getCrimesByType(CrimeType type) {
        return repository.findByField("type", type);
    }

    public void updateCrime(ObjectId id, Document updates) {
        repository.update(id, new Document("$set", updates));
    }

    public void deleteCrime(ObjectId id) {
        repository.deleteById(id);
    }

    public void deleteCrimeByAppId(String crimeId) {
        repository.findByCrimeId(crimeId)
                .ifPresent(crime -> repository.deleteById(crime.getId()));
    }
}