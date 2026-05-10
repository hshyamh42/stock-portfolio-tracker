const searchInput = document.getElementById('searchInput');
const autocompleteItems = document.getElementById('autocompleteItems');


// Simulated data for autocomplete suggestions
//const suggestions = [
//    "Apple",
//    "Banana",
//    "Cherry",
//    "Date",
//    "Elderberry",
//    "Fig",
//    "Grape",
//    "Honeydew",
//    "Kiwi",
//    "Lemon",
//    "Mango",
//    "Orange",
//    "Papaya",
//    "Quince",
//    "Raspberry",
//    "Strawberry",
//    "Tangerine",
//    "Ugli fruit",
//    "Vanilla",
//    "Watermelon"
//];

let suggestions = [];
let myMap = new Map();

fetch('/OpenAPIScripMaster.json') // Replace with your JSON file URL
  .then(response => {
    if (!response.ok) {
      throw new Error('Network response was not ok');
    }
    return response.json();
  })
  .then(jsonData => {
    console.log('JSON data:', jsonData); // Log the JSON data for verification
    // Convert JSON object to Map
//    const jsonArray = JSON.;
//
    for (let i = 0; i < jsonArray.length; i++) {
      console.log(jsonArray[i]);
    }

    convertJSONToMap(jsonData);

//    console.log('Map from JSON:', mapFromJSON); // Log the Map for verification
  })
  .catch(error => {
    console.error('Fetch error:', error);
  });

// Function to convert JSON object to Map
function convertJSONToMap(jsonData) {
//console.log(jsonData);
  for (let key in jsonData) {
    if (jsonData.hasOwnProperty(key)) {
      if(jsonData[key].symbol.endsWith("-EQ")){
      suggestions.push(jsonData[key].name);
      myMap.set(jsonData[key].name, jsonData[key].token);
      }
    }
  }
}


// Event listener for input changes
document.getElementById('searchInput').addEventListener('input', function() {
    const input = this.value.toLowerCase();
    autocompleteItems.innerHTML = '';

    // Filter suggestions based on user input
    const filteredSuggestions = suggestions.filter(function(suggestion) {
        return suggestion.toLowerCase().startsWith(input);
    });

    // Display filtered suggestions
    filteredSuggestions.forEach(function(suggestion) {
        const li = document.createElement('li');
        li.textContent = suggestion;
        autocompleteItems.appendChild(li);

        // Event listener for when a suggestion is clicked
        li.addEventListener('click', function() {
            searchInput.value = suggestion;
            document.getElementById('tokenInput').value = myMap.get(searchInput.value);
            autocompleteItems.innerHTML = '';
        });
    });

    // Show or hide autocomplete dropdown based on input length
    if (input.length > 0) {
        autocompleteItems.style.display = 'block';
    } else {
        autocompleteItems.style.display = 'none';
    }
});

// Hide autocomplete dropdown when clicking outside of it
document.addEventListener('click', function(e) {
    if (!autocompleteItems.contains(e.target) && e.target !== searchInput) {
        autocompleteItems.style.display = 'none';
    }
});

document.addEventListener("DOMContentLoaded", function() {
            var inputs = document.getElementsByTagName("input");
            for (var i = 0; i < inputs.length; i++) {
                inputs[i].setAttribute("autocomplete", "off");
            }
});

function toggleTextBoxes() {
    var checkBox = document.getElementById("invested");
    var tableData = document.getElementById("investedInputTd");
    if (checkBox.checked) {
        tableData.style.display = "table-cell";
    } else {
        tableData.style.display = "none";
    }
}
