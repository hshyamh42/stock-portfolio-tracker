package com.angelbroking.repository;

import java.util.List;

import org.springframework.data.repository.CrudRepository;

import com.angelbroking.entity.LastTradedPrice;

public interface LastTradedPriceRepository extends CrudRepository<LastTradedPrice, Long> {

	List<LastTradedPrice> findTop6ByOrderByChangePercentageDesc();
	
	List<LastTradedPrice> findTop3ByOrderByChangePercentage();

}
