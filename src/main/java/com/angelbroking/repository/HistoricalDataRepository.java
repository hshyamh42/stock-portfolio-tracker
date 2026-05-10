package com.angelbroking.repository;

import java.util.Date;
import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;

import com.angelbroking.entity.HistoricalData;

public interface HistoricalDataRepository extends CrudRepository<HistoricalData, Long> {

	@Query(value = "select per_cal.symbol,per_cal.old, per_cal.new,round(per_cal.change_per,2) rounded_value, per_cal.to_date, per_cal.from_date from (select r1.symbol,r1.close old,r2.close new,r1.created_date to_date,r2.created_date from_date, ((r2.close-r1.close)/r1.close)*100 change_per from (select symbol,close,created_date, row_number() over(partition by symbol order by created_date) as row_num from historical_data where created_date>:fromDate) r1, (select symbol,close,created_date, row_number() over(partition by symbol order by created_date desc) as row_num from historical_data where created_date<:toDate) r2 where r1.symbol=r2.symbol and (r1.row_num=1 and r2.row_num=1)) per_cal where per_cal.change_per>1 order by rounded_value desc limit 0,14", nativeQuery = true)
	List<Object[]> findTopGainers(@Param("fromDate") Date start, @Param("toDate") Date end);
	
	@Query(value = "select per_cal.symbol,per_cal.old, per_cal.new,round(per_cal.change_per,2) rounded_value, per_cal.to_date, per_cal.from_date from (select r1.symbol,r1.close old,r2.close new,r1.created_date to_date,r2.created_date from_date, ((r2.close-r1.close)/r1.close)*100 change_per from (select symbol,close,created_date, row_number() over(partition by symbol order by created_date) as row_num from historical_data where created_date>=(select min(created_date) from historical_data)) r1, (select symbol,close,created_date, row_number() over(partition by symbol order by created_date desc) as row_num from historical_data where created_date<=(select max(created_date) from historical_data)) r2 where r1.symbol=r2.symbol and (r1.row_num=1 and r2.row_num=1)) per_cal where per_cal.change_per>1 order by rounded_value desc limit 0,14", nativeQuery = true)
	List<Object[]> findTopGainersSoFar();

}
