package com.angelbroking.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping(path = "/fund")
public class FundController {

//	@Autowired
//	FundService fundService;

	@GetMapping(path = "/available")
	public Double reload() {
		return 0.0d;
	}

}
