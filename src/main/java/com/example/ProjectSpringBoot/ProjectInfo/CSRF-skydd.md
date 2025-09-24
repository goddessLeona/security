
## Demonstrera att CSRF-skydd fungerar ##

För att demostrera att CSRF-skydd fungerar har jag gjort några simpla test i dev tools med 
web inspectorn.

Test 1.
Se så att CSRF-skydd fungerar när en användare lägger till en ny växt. Så här ser det ut i min 
frontend javascript. När jag lägger till växter från frontend så fungerar det som det ska.
En växt blir tilllagd :)

````
//User that is logged in can add a plant and the old list get updated-----------------------

document.addEventListener("DOMContentLoaded", () => {
const plantForm = document.getElementById("add-plant-form");

if (!plantForm) return;

plantForm.addEventListener("submit", async function (e) {
e.preventDefault();

    const plantData = {
      name: document.getElementById("plantName").value,
      type: document.getElementById("plantType").value,
      description: document.getElementById("plantDescription").value,
      stock: parseInt(document.getElementById("plantStock").value),
    };

    const messageElement = document.getElementById("add-plant-message");

    try {
      // Get CSRF token first

      const csrfRes = await fetch("http://localhost:8080/csrf-token", {
        credentials: "include",
      });

      const csrfData = await csrfRes.json();
      const csrfToken = csrfData.token;

      // Send post request with CSRF token

      const response = await fetch(
        "http://localhost:8080/users/me-upload-plant",
        {
          method: "POST",
          headers: {
            "Content-Type": "application/json",
            "X-CSRF-TOKEN": csrfToken,
          },
          credentials: "include",
          body: JSON.stringify(plantData),
        }
      );

      const data = await response.json();

      //201 = created
      if (response.status === 201) {
        messageElement.textContent = data.message;

        //updaterar inlogad användares plant colection
        if (typeof loadMyPlants === "function") {
          loadMyPlants();
        }

        if (typeof loadUserPlants === "function") {
          loadUserPlants();
        }

        plantForm.reset();
      } else {
        messageElement.textContent = data.message;
      }
    } catch (error) {
      console.error("Error adding plants", error);
      messageElement.style.display = "block";
      messageElement.textContent = "could not connect to the server.";
    }
});
});
````

2. startar programet och går localhost och loggar in som vanligt. Seddan öppna jag inspektorn
och går till consolen. Där jag lägger till in en fake js 
För att testa och se så vi inte får tillgång, eftersom vi inte har rätt CSRF tolken

````json
fetch("http://localhost:8080/users/me-upload-plant", {
method: "POST",
headers: { "Content-Type": "application/json" },
credentials: "include",
body: JSON.stringify({
name: "FakePlant",
type: "EvilType",
description: "Planted by attacker",
stock: 666,
}),
})
.then(res => {
console.log("Status:", res.status, res.statusText);
return res.text(); 
})
.then(body => console.log("Body:", body))
.catch(err => console.error("Error:", err));

````
Vad jag fick i min inteleji consol när jag körde det

event=not_found status=404 ip=0:0:0:0:0:0:0:1 uri=/.well-known/appspecific/com.chrome.devtools.json
event=not_found status=404 ip=0:0:0:0:0:0:0:1 uri=/favicon.ico
event=access_denied status 403 ip=0:0:0:0:0:0:0:1 uri=/users/me-upload-plant

vilket jag då tolkar som att server faktiskt blockerade POST-anropet till /users/me-upload-plant
eftersom CSRF-token saknades. Alltså: CSRF-skyddet fungerar precis som det ska!!!

3. Sen kolla jag med en fake toolken

````json
const res = await fetch("http://localhost:8080/users/me-upload-plant", {
method: "POST",
headers: {
"Content-Type": "application/json",
"X-CSRF-TOKEN": "123fakeToken", // fake token
},
credentials: "include",
body: JSON.stringify({
name: "FakePlant2",
type: "BadType",
description: "Invalid token attempt",
stock: 13,
}),
});

console.log("Status:", res.status, res.statusText);
try {
const json = await res.json();
console.log("Body (json):", json);
} catch (e) {
const text = await res.text();
console.log("Body (text):", text);
}
console.log("Response headers:");
for (const [k, v] of res.headers) console.log(k + ":", v);
````
Result i min inteleji consoler:
event=access_denied status 403 ip=0:0:0:0:0:0:0:1 uri=/users/me-upload-plant
Igen blev POST blockerad eftersom token inte matchar den giltiga.