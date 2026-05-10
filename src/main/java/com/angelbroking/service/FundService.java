package com.angelbroking.service;

import java.text.DecimalFormat;

import com.angelbroking.smartapi.SmartConnect;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

//@Service
public class FundService {

	@Autowired
	AngelBrokingService angelBrokingService;

	public Double getAvailableFund() {
		DecimalFormat df2 = new DecimalFormat("#.##");
		SmartConnect smartConnect = angelBrokingService.getSmartConnect();
		JSONObject rmsJsonPojo = smartConnect.getRMS();

		if (rmsJsonPojo != null) {
			return rmsJsonPojo.getDouble("availablecash");
		}
		return 0d;
	}


}
