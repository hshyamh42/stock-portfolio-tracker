package com.angelbroking.repository;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;

import com.angelbroking.entity.PriceAlert;

public interface PriceAlertRepository extends CrudRepository<PriceAlert, Long> {

	@Query("Select token from PriceAlert")
	List<Long> findAllTokens();

	@Query("Select alert from PriceAlert alert where name=:name and triggerPrice=:triggerPrice and triggerPercentage=:triggerPercentage and triggerCondition=:triggerCondition and username=:username")
	List<PriceAlert> findBy(
			@Param("name") String name, 
			@Param("triggerPrice") Double triggerPrice,
			@Param("triggerPercentage") Double triggerPercentage,
			@Param("triggerCondition") String triggerCondition,
			@Param("username") String username);

}
