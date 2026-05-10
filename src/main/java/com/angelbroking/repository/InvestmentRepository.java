package com.angelbroking.repository;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;

import com.angelbroking.entity.Investment;

public interface InvestmentRepository extends CrudRepository<Investment, Long> {

	@Query(value = "Select i from Investment i where i.username=:username")
	List<Investment> findByUsernameAndStatus(@Param("username") String username);

	@Query(value = "SELECT COALESCE(SUM(AVG_PRICE*QUANTITY),0) FROM investment where username=:username", nativeQuery = true)
	Double getTotalInvestment(@Param("username") String username);

//	@Query(value = "SELECT COALESCE(SUM(LTP*QUANTITY),0) FROM investment where username=:username", nativeQuery = true)
//	Double getCurrentValue(@Param("username") String username);

	@Query("Select token from Investment")
	List<Long> findAllTokens();

	@Query("Select i from Investment i")
	List<Investment> findInvestments();


}
