package com.angelbroking.controller.ui;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import com.angelbroking.dto.Order;

@Controller
public class OrderController {

	@GetMapping("/order")
	public String main(Model model) {
		model.addAttribute("order", new Order());
		return "order";
	}

	@PostMapping("/placeOrder")
	public String greetingSubmit(@ModelAttribute Order order, Model model) {
		model.addAttribute("greeting", order);
		return "result";
	}

}
