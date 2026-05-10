package com.angelbroking.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.angelbroking.service.MarketService;

@RestController
@RequestMapping(path = "/market")
public class MarketController {


	@GetMapping(path = "/reload")
	public String gainers() {
//		marketService.loadLastTradedData();

		return "reloaded";
	}

}
