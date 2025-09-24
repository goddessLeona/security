const navBar = document.querySelector(".navbar");

const startPage = document.querySelector("#start-page");
const plantPage = document.querySelector("#plant-page");
//const logoutPage = document.querySelector("#logout-page");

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

//LOG OUT---------------------------------------------------------------------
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

// GET a list of all users----------------------------------------------------
//Prevented XSS by using textContent (and no innerHTML text)

document.addEventListener("DOMContentLoaded", () => {
  const form = document.getElementById("formAllUsers");
  const messageBox = document.getElementById("message-getAllUsers");
  const resultsBox = document.getElementById("results-getAllUsers");

  form.addEventListener("submit", async (event) => {
    event.preventDefault();
    resultsBox.innerHTML = "";

    try {
      // get CSRF token
      const csrfResponse = await fetch("/csrf-token", {
        credentials: "include",
      });
      const csrfData = await csrfResponse.json();
      const csrfToken = csrfData.token;

      let allUsers = [];
      let page = 0;
      const size = 3;
      let totalPages;

      do {
        const response = await fetch(`/users/all?page=${page}&size=${size}`, {
          method: "GET",
          headers: { "X-CSRF-TOKEN": csrfToken },
          credentials: "include",
        });
        const result = await response.json();

        if (!response.ok)
          throw new Error(result.message || "Failed to fetch users");

        allUsers = allUsers.concat(result.data.content);
        totalPages = result.data.totalPages;
        page++;
      } while (page < totalPages);

      // Display backend message
      messageBox.textContent =
        allUsers.length > 0
          ? allUsers.length + " users fetched"
          : "No users found";

      // Render safely
      allUsers.forEach((user) => {
        const div = document.createElement("div");

        const nameEl = document.createElement("strong");
        nameEl.textContent = "Name: " + user.name;
        div.appendChild(nameEl);
        div.appendChild(document.createElement("br"));

        const userNameEl = document.createElement("span");
        userNameEl.textContent = "Username: " + user.userName;
        div.appendChild(userNameEl);
        div.appendChild(document.createElement("br"));

        const emailEl = document.createElement("span");
        emailEl.textContent = "Email: " + user.email;
        div.appendChild(emailEl);
        div.appendChild(document.createElement("br"));

        div.appendChild(document.createElement("hr"));
        resultsBox.appendChild(div);
      });
    } catch (error) {
      // Use backend error message if possible
      messageBox.textContent = "Error: " + error.message;
    }
  });
});
