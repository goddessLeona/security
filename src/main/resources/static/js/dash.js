function showSuccess(message) {
  const box = document.getElementById("exchange-message");
  if (!box) return alert(message); // fallback if box is missing

  box.className = "success";
  box.textContent = message;

  // Clear message after 5 seconds
  setTimeout(() => {
    box.textContent = "";
    box.className = "";
  }, 5000);
}

function showError(message) {
  const box = document.getElementById("exchange-message");
  if (!box) return alert(message); // fallback if box is missing

  box.className = "error";
  box.textContent = message;

  // Clear message after 5 seconds
  setTimeout(() => {
    box.textContent = "";
    box.className = "";
  }, 5000);
}

//---------------------------------------------------------------------

const navBar = document.querySelector(".navbar");

const startPage = document.querySelector("#start-page");
const plantPage = document.querySelector("#plant-page");

//move between pages--------------------------------------------------
navBar.addEventListener("click", handelOnNavbarClick);

function handelOnNavbarClick(event) {
  const classList = event.target.classList;
  if (!classList.contains("link")) return;

  handelOnLinkClick(event.target.id);
}

function handelOnLinkClick(id) {
  if (id === "start-link") {
    startPage.classList.add("open");
    plantPage.classList.remove("open");
    logoutPage.classList.remove("open");
  }

  if (id === "plant-link") {
    startPage.classList.remove("open");
    plantPage.classList.add("open");
    logoutPage.classList.remove("open");
  }

  if (id === "logout-link") {
    startPage.classList.remove("open");
    plantPage.classList.remove("open");
    performLogout();
  }
}

//LOG OUT------------------------------------------------------------------
function performLogout() {
  fetch("/csrf-token", { credentials: "include" })
    .then((res) => res.json())
    .then((data) => {
      const csrfToken = data.token;

      return fetch("/logout", {
        method: "POST",
        credentials: "include",
        headers: {
          "X-CSRF-TOKEN": csrfToken,
        },
        redirect: "follow",
      });
    })

    .then((response) => {
      if (response.redirected) {
        window.location.href = response.url;
      } else {
        window.location.href = "/index.html?logout=true";
      }
    })

    .catch((error) => {
      console.error("Logout failed", error);
    });
}

//Welcome user that just logged in-----------------------------------------------

let loggedInUser = null;
const wMessage = document.getElementById("welcomeMessage");

fetch("http://localhost:8080/users/me", { credentials: "include" })
  .then((res) => res.json())
  .then((result) => {
    wMessage.textContent = result.message;

    //save the logged in username
    loggedInUser = result.data.username;

    loadUsers();
    loadUserPlants();
    initExchangeFeature();

    loadPendingOffers();
  })
  .catch((err) => console.error("Failed to load user profile:", err));

// get all plants to the user that is logged in---------------------------------------

function loadMyPlants() {
  const myPlantsContainer = document.getElementById("plantsInfo");
  myPlantsContainer.innerHTML = "";

  fetch("http://localhost:8080/users/my-plants", { credentials: "include" })
    .then((res) => res.json())
    .then((result) => {
      if (
        !result.data ||
        !result.data.plants ||
        result.data.plants.length === 0
      ) {
        myPlantsContainer.innerHTML = `<p>${result.message}</p>`;
        return;
      }

      const plants = result.data.plants;

      plants.forEach((plant) => {
        const div = document.createElement("div");

        const name = document.createElement("strong");
        name.textContent = plant.name;
        div.appendChild(name);
        div.appendChild(document.createElement("br"));

        const description = document.createElement("em");
        description.textContent = plant.description;
        div.appendChild(description);
        div.appendChild(document.createElement("br"));

        const stock = document.createElement("div");
        stock.textContent = `In stock: ${plant.stock}`;
        div.appendChild(stock);

        const hr = document.createElement("hr");
        div.appendChild(hr);

        myPlantsContainer.appendChild(div);
      });
    })
    .catch((err) => console.error("Faild to load plants: ", err));
}

loadMyPlants();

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

//Find plants by CITY------------------------------------------------------

document
  .getElementById("findplantsbycity-form")
  .addEventListener("submit", async function (event) {
    event.preventDefault();

    const city = document.getElementById("city").value;
    const cityMessage = document.getElementById("city-message");
    const resultContainer = document.getElementById("plant-results");

    try {
      //get csrf token first
      const csrfResponse = await fetch("http://localhost:8080/csrf-token", {
        credentials: "include",
      });

      const csrfData = await csrfResponse.json();
      const csrfToken = csrfData.token;

      //Preform GET request
      const response = await fetch(
        `http://localhost:8080/search/city/${encodeURIComponent(city)}`,
        {
          method: "GET",
          headers: {
            "X-CSRF-TOKEN": csrfToken,
          },
          credentials: "include",
        }
      );

      const result = await response.json();

      if (response.ok) {
        cityMessage.textContent = result.message;
        const plants = result.data;

        resultContainer.innerHTML = "";

        if (!plants || plants.length === 0) {
          //resultContainer.textContent = result.message;
          const noResult = document.createElement("div");
          noResult.textContent.result.message;
          resultContainer.appendChild(noResult);
        } else {
          plants.forEach((plant) => {
            const div = document.createElement("div");

            const name = document.createElement("strong");
            name.textContent = plant.name;
            div.appendChild(name);
            div.appendChild(document.createElement("br"));

            const description = document.createElement("em");
            description.textContent = plant.description;
            div.appendChild(description);
            div.appendChild(document.createElement("br"));

            const postedBy = document.createElement("div");
            postedBy.textContent = `Posted by: ${plant.userName}`;
            div.appendChild(postedBy);

            const city = document.createElement("div");
            city.textContent = `City: ${plant.city}`;
            div.appendChild(city);

            const stock = document.createElement("div");
            stock.textContent = `In stock: ${plant.stock}`;
            div.appendChild(stock);

            const hr = document.createElement("hr");
            div.appendChild(hr);

            resultContainer.appendChild(div);
          });
        }
      } else {
        resultContainer.innerHTML = "";
        cityMessage.textContent = result.message;
      }
    } catch (error) {
      cityMessage.textContent = result.message;
    }
  });

//reset sök
document.getElementById("resetCitySearch").addEventListener("click", () => {
  // Rensa input-fältet
  document.getElementById("city").value = "";

  // Rensa meddelande och resultattavla
  document.getElementById("city-message").textContent = "";
  document.getElementById("plant-results").innerHTML = "";
});

//Find plants by Plant Name-----------------------------------------------

document
  .getElementById("findplantsbyName-form")
  .addEventListener("submit", async function (event) {
    event.preventDefault();

    const plantName = document.getElementById("searchPlantName").value;
    const plantMessage = document.getElementById("plantName-message");
    const resultContainer = document.getElementById("searchName-results");

    try {
      //get csrf token first
      const csrfResponse = await fetch("http://localhost:8080/csrf-token", {
        credentials: "include",
      });

      const csrfData = await csrfResponse.json();
      const csrfToken = csrfData.token;

      //Preform GET request
      const response = await fetch(
        `http://localhost:8080/search/byplantname2/${encodeURIComponent(
          plantName
        )}`,
        {
          method: "GET",
          headers: {
            "X-CSRF-TOKEN": csrfToken,
          },
          credentials: "include",
        }
      );

      const result = await response.json();

      if (response.ok) {
        plantMessage.textContent = result.message;
        const plants = result.data;

        resultContainer.innerHTML = "";

        if (!plants || plants.length === 0) {
          //resultContainer.textContent = result.message;
          const noResult = document.createElement("div");
          noResult.textContent.result.message;
          resultContainer.appendChild(noResult);
        } else {
          plants.forEach((plant) => {
            const div = document.createElement("div");

            const userNameEl = document.createElement("strong");
            userNameEl.textContent = plant.userName;
            div.appendChild(userNameEl);
            div.appendChild(document.createElement("br"));

            const cityEl = document.createElement("em");
            cityEl.textContent = plant.city;
            div.appendChild(cityEl);
            div.appendChild(document.createElement("br"));

            const availableEl = document.createElement("div");
            availableEl.textContent = `Available: ${plant.available}`;
            div.appendChild(availableEl);
            div.appendChild(document.createElement("br"));

            const hr = document.createElement("hr");
            div.appendChild(hr);

            resultContainer.appendChild(div);
          });
        }
      } else {
        resultContainer.innerHTML = "";
        plantMessage.textContent = result.message;
      }
    } catch (error) {
      plantMessage.textContent = result.message;
    }
  });

//reset sök
document.getElementById("resetNameSearch").addEventListener("click", () => {
  // Rensa input-fältet
  document.getElementById("searchPlantName").value = "";

  // Rensa meddelande och resultattavla
  document.getElementById("plantName-message").textContent = "";
  document.getElementById("searchName-results").innerHTML = "";
});

//Make an offer as a logged in user-----------------------------------------------

const receiverSelect = document.getElementById("receiver");
const receiverPlantSelect = document.getElementById("receiverPlant");
const offerPlantSelect = document.getElementById("offerPlant");
const messageBox = document.getElementById("exchange-message");

// Load all users for receiver-dropdown
async function loadUsers() {
  if (!loggedInUser) return;

  try {
    const res = await fetch("/users/all2", { credentials: "include" });
    const data = await res.json();
    const users = data || [];

    receiverSelect.innerHTML = "<option value=''>--Select receiver--</option>";
    users.forEach((u) => {
      if (u.userName !== loggedInUser) {
        const option = document.createElement("option");
        option.value = u.userName;
        option.textContent = u.userName;
        receiverSelect.appendChild(option);
      }
    });
  } catch (err) {
    console.error("Error loading users:", err);
    receiverSelect.innerHTML = "<option value=''>Error loading users</option>";
  }
}

// Load logged-in user's plants for offer-dropdown

async function loadUserPlants() {
  if (!loggedInUser) return;

  try {
    const res = await fetch(`/search/username/${loggedInUser}`, {
      credentials: "include",
    });
    const result = await res.json();

    const plants = result.data?.plants || [];
    offerPlantSelect.innerHTML =
      "<option value=''>--Select your plant--</option>";

    // Only include plants with stock > 0
    const availablePlants = plants.filter((p) => p.stock > 0);

    if (availablePlants.length === 0) {
      offerPlantSelect.innerHTML =
        "<option value=''>No plants available</option>";
    } else {
      availablePlants.forEach((p) => {
        const option = document.createElement("option");
        option.value = p.id;
        option.textContent = `${p.name} (Stock: ${p.stock})`;
        offerPlantSelect.appendChild(option);
      });
    }
  } catch (err) {
    console.error("Error loading your plants:", err);
    offerPlantSelect.innerHTML =
      "<option value=''>Error loading plants</option>";
  }
}

// Initialize exchange feature
function initExchangeFeature() {
  if (!loggedInUser) return;

  // Receiver Plant in the Dropdown

  receiverSelect.addEventListener("change", async () => {
    const username = receiverSelect.value;
    console.log("Selected receiver:", username);

    if (!username) {
      receiverPlantSelect.innerHTML =
        "<option value=''>--Select plant--</option>";
      return;
    }

    try {
      const res = await fetch(`/search/username/${username}`, {
        credentials: "include",
      });
      const result = await res.json();

      const plants = result.data?.plants || [];
      receiverPlantSelect.innerHTML = "";

      // Filter out plants with stock <= 0
      const availablePlants = plants.filter((p) => p.stock > 0);

      if (availablePlants.length === 0) {
        receiverPlantSelect.innerHTML =
          "<option value=''>No plants available</option>";
      } else {
        availablePlants.forEach((p) => {
          const option = document.createElement("option");
          option.value = p.id; // must match backend DTO
          option.textContent = `${p.name} (Stock: ${p.stock})`;
          receiverPlantSelect.appendChild(option);
        });
      }
    } catch (err) {
      console.error("Error loading receiver's plants:", err);
      receiverPlantSelect.innerHTML =
        "<option value=''>Error loading plants</option>";
    }
  });

  //  Form Submission Exchnage offer---------------------------------------
  const form = document.getElementById("exchange-offer-form");

  form.addEventListener("submit", async (event) => {
    event.preventDefault();

    //säker validering frontend
    if (!receiverSelect.value) return showError("Please select a receiver.");
    if (!receiverPlantSelect.value)
      return showError("Please select the plant you want.");
    if (!offerPlantSelect.value)
      return showError("Please select your plant to offer.");

    //  Build payload (similary to how the postman looked)
    const payload = {
      userNameSender: loggedInUser,
      userNameReceiver: receiverSelect.value,
      validForDays: Number(document.getElementById("validForDays").value) || 7,
      items: [
        {
          plantId: Number(offerPlantSelect.value),
          ownerUserName: loggedInUser,
          exchangeType: "OFFER",
        },
        {
          plantId: Number(receiverPlantSelect.value),
          ownerUserName: receiverSelect.value,
          exchangeType: "WANT",
        },
      ],
    };

    try {
      // Get CSRF token
      const csrfRes = await fetch("/csrf-token", { credentials: "include" });
      const csrfData = await csrfRes.json();

      // Send exchange offer
      const response = await fetch("/exchange/offer", {
        method: "POST",
        headers: {
          "Content-Type": "application/json",
          "X-CSRF-TOKEN": csrfData.token,
        },
        credentials: "include",
        body: JSON.stringify(payload),
      });

      const result = await response.json();

      if (response.ok) {
        showSuccess(result.message || "Echange offer created!!!");
        form.reset();

        loadUsers();
        loadMyPlants();
        loadUserPlants();

        receiverPlantSelect.innerHTML =
          "<option value=''>--Select plant--</option>";
        offerPlantSelect.innerHTML =
          "<option value=''>--Select your plant--</option>";
      } else {
        showError(result.message || "somthing went wrong creating the offer");
      }
    } catch (err) {
      showError("Nätverksfel: " + err.message);
    }
  });
}

// Get pending information + reply to offer ----------------------------------------------

async function loadPendingOffers() {
  const pendingTable = document.getElementById("pending-offers-table");
  const pendingTableBody = pendingTable.querySelector("tbody");
  const pendingMessage = document.getElementById("pending-message");

  // Clear previous content
  pendingTableBody.innerHTML = "";
  pendingMessage.textContent = "";

  if (!loggedInUser) {
    pendingTable.style.display = "none";
    return;
  }

  try {
    const res = await fetch(
      `/exchange/userOffers/${encodeURIComponent(loggedInUser)}`,
      { credentials: "include" }
    );
    const result = await res.json();

    if (!res.ok || !Array.isArray(result.data)) {
      pendingTable.style.display = "none";
      pendingMessage.className = "error";
      pendingMessage.textContent =
        result.message || "Failed to load pending offers.";
      return;
    }

    // Filter only pending offers
    const pendingOffers = result.data.filter(
      (o) => String(o.status).toUpperCase() === "PENDING"
    );

    if (pendingOffers.length === 0) {
      pendingTable.style.display = "none";
      pendingMessage.className = "";
      pendingMessage.textContent = "You have no pending exchange offers.";
      return;
    }

    // Show table
    pendingTable.style.display = "";
    pendingTableBody.innerHTML = "";

    // Populate table rows
    pendingOffers.forEach((offer) => {
      const row = document.createElement("tr");
      row.innerHTML = `
        <td>${escapeHtml(offer.senderUserName ?? "unknown")}</td>
        <td>${escapeHtml(offer.exchangeYourPlant ?? "")}</td>
        <td>${escapeHtml(offer.getPlant ?? "")}</td>
        <td>
          <button class="btn-accept" data-id="${
            offer.exchangeId
          }">✅ Accept</button>
          <button class="btn-reject" data-id="${
            offer.exchangeId
          }">❌ Reject</button>
        </td>
      `;
      pendingTableBody.appendChild(row);
    });

    // Bind click handlers AFTER all rows are appended
    pendingTableBody.querySelectorAll(".btn-accept").forEach((btn) => {
      btn.addEventListener("click", () => replyToOffer(btn.dataset.id, "yes"));
    });
    pendingTableBody.querySelectorAll(".btn-reject").forEach((btn) => {
      btn.addEventListener("click", () => replyToOffer(btn.dataset.id, "no"));
    });
  } catch (err) {
    console.error("Error loading pending offers:", err);
    pendingTable.style.display = "none";
    pendingMessage.className = "error";
    pendingMessage.textContent =
      "Network error when loading offers: " + (err.message || err);
  }
}

// Reply to offer
async function replyToOffer(offerId, reply) {
  if (!loggedInUser) return;

  const pendingMessage = document.getElementById("pending-message");
  pendingMessage.textContent = "";

  const payload = {
    userName: loggedInUser,
    offerId: Number(offerId),
    replyToOffer: reply,
  };

  try {
    const csrfRes = await fetch("/csrf-token", { credentials: "include" });
    const csrfData = await csrfRes.json();

    const res = await fetch("/exchange/reply", {
      method: "PUT",
      headers: {
        "Content-Type": "application/json",
        "X-CSRF-TOKEN": csrfData.token,
      },
      credentials: "include",
      body: JSON.stringify(payload),
    });

    const result = await res.json();

    if (result.status.toLowerCase() === "success") {
      // Show the message immediately
      const actionText = reply === "yes" ? "accepted" : "rejected";
      pendingMessage.textContent = `Offer ${actionText} successfully!`;
      pendingMessage.className = "success";

      // Then refresh table and plants
      loadPendingOffers();
      loadUserPlants();
      loadMyPlants();
    } else {
      pendingMessage.textContent =
        "Failed: " + (result.message || "Unknown error");
      pendingMessage.className = "error";
    }
  } catch (err) {
    console.error("Error replying to offer:", err);
    pendingMessage.className = "error";
    pendingMessage.textContent = "Network error: " + err.message;
  }
}

// Small helper to avoid XSS in inserted text
function escapeHtml(str) {
  if (str === null || str === undefined) return "";
  return String(str)
    .replace(/&/g, "&amp;")
    .replace(/</g, "&lt;")
    .replace(/>/g, "&gt;")
    .replace(/"/g, "&quot;")
    .replace(/'/g, "&#39;");
}
