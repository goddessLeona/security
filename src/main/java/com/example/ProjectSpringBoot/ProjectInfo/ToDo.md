
## Over wuie of how I used my endpoints, depending on login and roles ##

### All my endpoints ###

* <mark>/users/addNewUser - register a new user</mark>
* /users/by-lastname/{lastName} - find user by last name
* <mark>/users/all - get all users</mark>

* <mark>/search/city/{city}  -  find plants by city</mark>
* <mark>/search/username/{userName} - find plants by username</mark>
* /search/allplants - get all plants
* <mark>/search/byplantname/{plantName} - get all plants by plant name</mark>
* /search/findplantbyname/{name} - 

* <mark>/exchange/offer - make a exchange offer to another user</mark>
* <mark>/exchange/offer - replay to an offer you got</mark>
* /exchange/alloffers - a list of all offers and the status
* <mark>/exchange/userOffers/{userName} - user get all there offers</mark>

* <mark>/usersplants/addplant - user add a plant</mark>


### BEFORE LOGIN ###

* /search/city/{city} - find plants by city
* /users/addNewUser - register a new user
* login

### AFTER LOGIN ###

* logout
* dash.html = Only for users with the ROLE users
* admindash = only for users with the ROLE admin

### Pages based on ROLES ###

* ROLE USERS - a dashboard page only accessed by users (dash.html)
  * /usersplants/addplant - user add a plant
  * /search/username/{userName} - find plants by username
  * /search/city/{city}  -  find plants by city
  * /exchange/offer - make a exchange offer to another user
  * /exchange/offer - replay to an offer you got
  * /exchange/userOffers/{userName} - user get all there offers


* ROLE ADMIN - a dashboard page only accessed by admin (adminDash.html)
  * /users/all - get all users

------------------------------------------------------------------------------------------

RootPassword: sQldataPetra9