
// skyddad mot XSS på frontend-sidan

const navBar = document.querySelector(".navbar");

const startPage = document.querySelector("#start-page");
const gitPage = document.querySelector("#git-page");
const signupPage = document.querySelector("#signup-page");
const loginPage = document.querySelector("#login-page");

//move between pages

navBar.addEventListener("click", handelOnNavbarClick);

function handelOnNavbarClick(event) {
  const classList = event.target.classList;
  if (!classList.contains("link")) return;

  handelOnLinkClick(event.target.id);
}

function handelOnLinkClick(id) {
  if (id === "start-link") {
    startPage.classList.add("open");
    gitPage.classList.remove("open");
    signupPage.classList.remove("open");
    loginPage.classList.remove("open");
  }

  if (id === "git-link") {
    startPage.classList.remove("open");
    gitPage.classList.add("open");
    signupPage.classList.remove("open");
    loginPage.classList.remove("open");
  }

  if (id === "signup-link") {
    startPage.classList.remove("open");
    gitPage.classList.remove("open");
    signupPage.classList.add("open");
    loginPage.classList.remove("open");
  }

  if (id === "login-link") {
    startPage.classList.remove("open");
    gitPage.classList.remove("open");
    signupPage.classList.remove("open");
    loginPage.classList.add("open");
  }
}

//LogIn-------------------------------------------------------------------------

// Wait until the DOM is fully loaded
document.addEventListener("DOMContentLoaded", function () {
  const urlParams = new URLSearchParams(window.location.search);
  const loginMessage = document.getElementById("login-message");

  if (urlParams.get("error") === "true" && loginMessage) {
    loginMessage.textContent =
      "Login failed! please check your username and password.";

    document
      .querySelectorAll("section")
      .forEach((section) => section.classList.remove("open"));
    const loginSection = document.getElementById("login-page");

    if (loginSection) {
      loginSection.classList.add("open");
    }

    history.replaceState(null, "", window.location.pathname);
  }

  //if to many failed login attempts
  if (urlParams.get("error") === "tooManyAttempts" && loginMessage) {
    loginMessage.textContent =
      "Too many failed login attempts. Please try again later.";

    document
      .querySelectorAll("section")
      .forEach((section) => section.classList.remove("open"));

    const loginSection = document.getElementById("login-page");
    if (loginSection) {
      loginSection.classList.add("open");
    }

    history.replaceState(null, "", window.location.pathname);
  }

  fetch("http://localhost:8080/csrf-token", {
    credentials: "include",
  })
    .then((res) => res.json())
    .then((data) => {
      const csrfInput = document.getElementById("csrf-token");
      if (csrfInput) {
        csrfInput.value = data.token;
      } else {
        console.warn("CSRF input field not found!");
      }
    })
    .catch((error) => {
      console.error("Error fetching CSRF token:", error);
    });
});

//Find plants by CITY FORM-------------------------------------------------------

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

//REGISTRERA DIG------------------------------------------------------------
document
  .getElementById("signup-form")
  .addEventListener("submit", async function (event) {
    event.preventDefault();

    const firstname = document.getElementById("reg-firstname").value;
    const lastname = document.getElementById("reg-lastname").value;
    const email = document.getElementById("reg-email").value;
    const username = document.getElementById("reg-username").value;
    const password = document.getElementById("reg-password").value;
    const city = document.getElementById("reg-city").value;
    const state = document.getElementById("reg-state").value;

    const signupMessage = document.getElementById("signup-message");

    // Rensa tidigare fel
    [
      "firstname",
      "lastname",
      "email",
      "username",
      "password",
      "city",
      "state",
    ].forEach((key) => {
      const div = document.getElementById(`${key}-error`);
      if (div) div.textContent = "";
    });
    signupMessage.textContent = "";

    try {
      const csrfResponse = await fetch("http://localhost:8080/csrf-token", {
        credentials: "include",
      });
      const csrfData = await csrfResponse.json();
      const csrfToken = csrfData.token;

      const response = await fetch("http://localhost:8080/users/addNewUser", {
        method: "POST",
        headers: {
          "Content-Type": "application/json",
          "X-CSRF-TOKEN": csrfToken,
        },
        body: JSON.stringify({
          first_name: firstname,
          last_name: lastname,
          email,
          userName: username,
          password,
          city,
          state,
        }),
        credentials: "include",
      });

      const result = await response.json();

      if (response.ok) {
        signupMessage.textContent = result.message + " - YOU CAN NOW LOG IN!";
        document.getElementById("signup-form").reset();
      } else {
        if (result.fieldErrors) {
          let hasFieldErrors = false;

          // Mappning mellan backend-namn och frontend-id
          const fieldNameMapping = {
            first_name: "firstname",
            last_name: "lastname",
            userName: "username",
            email: "email",
            password: "password",
            city: "city",
            state: "state",
          };

          for (const [field, message] of Object.entries(result.fieldErrors)) {
            // Mappa backend-fältnamn till frontend-id om det finns
            const frontendField = fieldNameMapping[field] || field;

            const errorDiv = document.getElementById(`${frontendField}-error`);
            if (errorDiv) {
              errorDiv.textContent = message;
              hasFieldErrors = true;
            }
          }

          signupMessage.textContent = hasFieldErrors
            ? "REGISTRATION FAILED"
            : "";
        }
      }
    } catch (error) {
      signupMessage.textContent = "Error: " + error.message;
    }
  });
