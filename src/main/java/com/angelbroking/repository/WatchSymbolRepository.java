package com.angelbroking.repository;

import com.angelbroking.entity.HistoricalData;
import com.angelbroking.entity.WatchSymbol;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;

import java.util.Date;
import java.util.List;

public interface WatchSymbolRepository extends CrudRepository<WatchSymbol, Long> {

    List<WatchSymbol> findByAppUserName(String appUserName);


}
