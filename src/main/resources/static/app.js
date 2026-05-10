var stompClient = null;

function showGreeting(investments) {
	// document.getElementById('balance').innerHTML = message;
	
	var content = "<table><tr></tr><tr><th rowspan='2'>Symbol</th><th rowspan='2'>Avg.Price</th><th rowspan='2'>LTP</th><th rowspan='2'>Current Value</th><th colspan='2'>Today</th><th colspan='2'>Overall</th></tr><tr><th>P/L</th><th>%</th><th>P/L</th><th>%</th></tr>";

//	var content = "<table><tr><th>Symbol</th><th>Avg.Price</th><th>LTP</th><th>Current Value</th><th>%</th></tr>";
	var total = 0;
	var totalInvestment = 0;
	var currentValue = 0
	var diff = 0
	var todayLossProfit = 0;
	let formatter = new Intl.NumberFormat('en-IN', {
            style: 'currency',
            currency: 'INR'
        });


   var investment;
	for (var index = 0; index < investments.length; index++) {
	    investment = investments[index];
		var column1 = "<td>" + investment.symbol + "</td>";
		var column2 = "<td>" + investment.avgPrice + "</td>";
		var column3 = "<td>" + investment.ltp + "</td>";
		var column4 = "<td>"+ (investment.quantity * investment.ltp).toFixed(2) + "</td>";
		var column5;
//		if (investments[index].dayProfitLoss < 0) {
//			column5 = "<td><span class='loser'>"+ investments[index].dayProfitLoss.toFixed(2)+ "</span></td>";
//		}else{
//			column5 = "<td><span class='gainer'>"+ investments[index].dayProfitLoss.toFixed(2)+ "</span></td>";
//		}
        todayLossProfit=todayLossProfit+investment.dayProfitLoss;
		if (investment.dayProfitLoss < 0) {
			column5 = "<td><span class='loser'>"+ formatter.format(investment.dayProfitLoss)+ "</span></td>";
		}else{
			column5 = "<td><span class='gainer'>"+ formatter.format(investment.dayProfitLoss)+ "</span></td>";
		}

		var column6;
		if (investment.dayProfitLoss < 0) {
			column6 = "<td><span class='loser'>"+ investment.dayProfitLossPercentage.toFixed(2)+ "</span></td>";
		}else{
			column6 = "<td><span class='gainer'>"+ investment.dayProfitLossPercentage.toFixed(2)+ "</span></td>";
		}
        var column7;

        var profitOrLossUntilToday = (investment.ltp-investment.avgPrice)*investment.quantity;

		if (investment.cumulativeProfitOrLoss < 0) {
			column7 = "<td><span class='loser'>"+ formatter.format(investment.cumulativeProfitOrLoss)+ "</span></td>";
		}else{
			column7 = "<td><span class='gainer'>"+ formatter.format(investment.cumulativeProfitOrLoss)+ "</span></td>";
		}
		
		var column8;
	
		if (investment.cumulativeProfitOrLossPercentage < 0) {
			column8 = "<td><span class='loser'>" + investment.cumulativeProfitOrLossPercentage.toFixed(2) + "</span></td>";
		} else {
			column8 = "<td><span class='gainer'>" + investment.cumulativeProfitOrLossPercentage.toFixed(2) + "</span></td>";
		}
		total += investment.quantity * investment.ltp;
		if(index % 2== 0){
		content += "<tr class='even-row'>" + column1 + column2 + column3 + column4 + column5 + column6+column7+column8+ "</tr>";
		}else{
		content += "<tr class='odd-row'>" + column1 + column2 + column3 + column4 + column5 + column6+column7+column8+ "</tr>";
		}

		totalInvestment += investment.quantity * investment.avgPrice;
		currentValue += investment.quantity * investment.ltp;
		diff = (currentValue - totalInvestment);
	}
	if(todayLossProfit<0){
	    content = content.replace("Today", "<spa style='color: red;'>Today( "+todayLossProfit.toFixed(2)+"</span>)");
	}else{
	content = content.replace("Today", "<spa style='color: green;'>Today ("+todayLossProfit.toFixed(2)+"</span>)");
	}
	document.getElementById("investments").innerHTML = content;

	var tableHeader = "<table><tr><th>Investment</th><th>Current Value</th><th>Portfolio P/L</th></tr>";


	var col1 = "<td>" + formatter.format(lotalInvestment)+ "</td>"
	var col2 = "<td>" + formatter.format(currentValue) + "</td>"
	var col3 = "";
	if (diff < 0) {
		col3 = "<td><span class='loser'>" + formatter.format(diff) + "</span></td>";
	}else{
		 col3 = "<td><span class='gainer'>" + formatter.format(diff) + "</span></td>";
	}

	var investmentsSummary = tableHeader + "<tr>" + col1 + col2 + col3 +"</tr></table>"
	document.getElementById("investmentsSummary").innerHTML = investmentsSummary;

}

$(function() {
	var socket = new SockJS('/gs-guide-websocket');
	stompClient = Stomp.over(socket);
	stompClient.connect({}, function(frame) {
		stompClient.subscribe('/topic/greetings', function(greeting) {
			showGreeting(JSON.parse(greeting.body));
		});
	});
});

$(document).ready(function() {
    $.getJSON('/OpenAPIScripMaster.json', function(data) {
     console.log(data);
    });
});

 function submitForm() {
                const form = document.getElementById('watchSymbolForm');
                const formData = new FormData(form);

                const headers = new Headers();
                headers.append('Content-Type', 'application/json');
                headers.append('X-CSRF-TOKEN', formData.get('_csrf'));

                fetch('/addInvestment', {
                    method: 'POST',
                    body: JSON.stringify(Object.fromEntries(formData)),
                    headers: headers
                })
                .then(response => response.json())
                .then(data => {
                    document.getElementById('response').innerHTML = `<p>${data.message}</p>`;
                })
                .catch(error => {
                    console.error('Error:', error);
                    document.getElementById('response').innerHTML = `<p style="color: red;">An error occurred.</p>`;
                });
 }

 function calDiff() {
        var oldPrice = document.getElementById('oldPrice').value;
        var newPrice = document.getElementById('newPrice').value;
        var percentage = (newPrice - oldPrice) / oldPrice;
        var changePercentage = (percentage * 100).toFixed(2);
        var result= document.getElementById('result')
        if(changePercentage<0){
            result.innerText = changePercentage +"%";
            result.style.color = "red";
            result.style.backgroundColor = "yellow";
        }else{
            result.innerText = changePercentage+"%";
            result.style.color = "green";
            result.style.backgroundColor = "yellow";
        }
 }




