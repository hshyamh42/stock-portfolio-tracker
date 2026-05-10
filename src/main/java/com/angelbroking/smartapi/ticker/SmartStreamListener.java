package com.angelbroking.smartapi.ticker;

import com.angelbroking.smartapi.models.*;
import com.angelbroking.smartapi.models.SmartStreamError;

import java.text.ParseException;

public interface SmartStreamListener {
	void onLTPArrival(LTP ltp) throws ParseException;
	void onQuoteArrival(Quote quote) throws ParseException;
	void onSnapQuoteArrival(SnapQuote snapQuote);

	void onDepthArrival(Depth depth);
	
	void onConnected();
	void onDisconnected();
	void onError(SmartStreamError error);
	void onPong();
}