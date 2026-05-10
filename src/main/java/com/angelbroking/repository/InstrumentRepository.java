package com.angelbroking.repository;

import java.util.Optional;

import org.springframework.data.repository.CrudRepository;

import com.angelbroking.entity.Instrument;

public interface InstrumentRepository extends CrudRepository<Instrument, Long> {

	Optional<Instrument> findOneBySymbol(String symbol);

}
