package com.angelbroking.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.angelbroking.service.InstrumentService;

@RestController
@RequestMapping(path = "/instrument")
public class InstrumentController {

	@Autowired
	InstrumentService instrumentService;

	@GetMapping(path = "/reload")
	public String reload() {

		try {
			instrumentService.process();
		} catch (Exception ioe) {
			return "FAILED, due to " + ioe.getMessage();
		}

		return "Reloaded";
	}

}
