<!-- invisible top anchor-->
<a id="top"></a>


## Project completed parts ##
### Using DTO and mapping ###

### Plants, Location, Users , Users plants ###

* [POST - Add a new user](#add-new-user)
* [GET - Search users by last name](#search-a-user-by-last-name)
  * using @Query med native SQL
* [POST - User can add a new plant to their personal collection](#add_plant)
* [GET - Search plants by city](#search-by-city)
  * using Stream API in the mapping
* [GET - Search plants by userName and get plant count](#search-by-username)
  * using Stream API in the mapping
* [GET - Get all plants in alphabetical order](#get-all-plants)

### Exchange system ###

* [POST - Do an exchange offer + make 1 week response time](#exchange-offer)
  * using @Transactional
* [PUT - Accept or cancel an offer + stock should go down if accept](#accept_or_cansel_offer)
* [GET - A list of all exchange offers made and there current status](#list-exchange-offers)
* [GET - user should see a list off all exchange offers connected to them](#list-users-offers)
---------------------------------------------------------------

### Extra ###

* [GET - Get a list av all users only showing 3 per page](#pagination)
  * using pagination

* [GET - Get a list of all plants by searching on their name](#plants-by-name)

  There are 2 versions using the same requestDTO and responseDTO
  * SearchPlantByName using custom query - @Query med JPQL
  * findPlantByName using builder and lombok with mapping

--------------------------------------------------------------

### Unit-test on 'GET'- Get all plants in alphabetical order  ###
* Mock testing med @MockBean
### Unit-test/Integration test on 'POST' - Do an exchange offer + make 1 week response time  ###

---------------------------------------------------------------

### Bonus ###
* Check if any exchange offer have expired, every time you start the program.
  If it has expired it should change in the db from PENDING to EXPIRED

----------------------------------------------------------------

### <a id="add-new-user"></a> 'POST' - add a new user ###

**URL:**
`localhost:8080/users/addNewUser`

Add a new user to the database.

You can now:
* "Add a new user along with a new location (city + state)"
* "Add a new user with an existing location without creating duplicates in the db."

The system reuses the existing location (city + state combination) by referencing it's unique Id.

**Example request (In postMan -> Body - raw - JSON:)**

```json
{
    "first_name": "Sofia",
    "last_name": "Nilson",
    "email": "sofia@email.com",
    "userName": "Flower",
    "password": "sofia333",
    "city": "Emaboda",
    "state":"smaland" 
 }

 Example response in postman:

{
    "status": "success",
    "message": "new user got created successfully",
    "data": {
        "id": 5,
        "firstName": "Sofia",
        "lastName": "Nilson",
        "email": "sofia@email.com",
        "userName": "Flower",
        "city": "Emaboda",
        "state": "smaland",
        "registratedAt": "2025-05-16T17:46:25.655282"
    }
}
````
[↑ Back to top](#top)

### <a id="search-a-user-by-last-name"></a> 'GET' - search a user by last name

**URL**
`localhost:8080/users/by-lastname/nilson`
search a user by last name

**Example response (In postMan -> Path veriable )**

```json
{
  "status": "Success",
  "message": "Users found with last name: nilson",
  "data": [
    {
      "id": 4,
      "firstName": "Sofia",
      "lastName": "Nilson",
      "city": "Emaboda"
    },
    {
      "id": 6,
      "firstName": "Tina",
      "lastName": "Nilson",
      "city": "Emaboda"
    }
 }
    
}
````
[↑ Back to top](#top)

### <a id="add_plant"></a> 'POST' - User add a new plant to there collection

**URL:**
`localhost:8080/usersplants/addplant`

A user can add a new plant.

You can now:
* "A user, identified by their username, can add a new plant to their collection."
* "check if the plant already exists in the database before adding a new one or reusing an existing plant’s ID"

**Example request (In postMan -> Body - raw - JSON:)**

```json
{
  "userName": "gunnarGubbe",
  "name": "Sunflower",
  "type": "anual",
  "description":"Big tall, red flower",
  "stock": 5
}

 Example response in postman:

{
        "status": "success",
        "message": "A new plant got created successfully",
        "data": {
        "name": "Sunflower",
        "type": "anual",
        "description": "Big tall, red flower",
        "stock": 5,
        "userName": "gunnarGubbe"
        }
}
````
[↑ Back to top](#top)

## <a id="search-by-city"></a> 'GET' - search plants by city

**URL**
`localhost:8080/search/city/malmö`

You can find plants by searching on a city.

**Example response (In postMan -> Path variable )**

```json
{
  "status": "success",
  "message": "Plants found in city: malmö",
  "data": [
    {
      "userName": "DaniellaSun",
      "city": "malmö",
      "name": "Sunflower",
      "description": "Big tall, yellow flower",
      "stock": 3
    },
    {
      "userName": "gunnarGubbe",
      "city": "malmö",
      "name": "Sunflower",
      "description": "Big tall, red flower",
      "stock": 5
    }
    
}
````
[↑ Back to top](#top)

## <a id="search-by-username"></a> 'GET' - Search plants by userName and get plant count

**URL**
`localhost:8080/search/username/ebba`

Search for a specific user by their username and retrieve all plants they have,
along with a count of how many different plants the user has registered. 

**Example response (In postMan -> Path variable )**

```json
{
  "status": "Success",
  "message": "Plants found for user: ebba",
  "data": {
    "userName": "Ebba",
    "plantCount": 2,
    "plants": [
      {
        "name": "Solhat",
        "description": "röd klasisk blommor",
        "stock": 3
      },
      {
        "name": "Temynta",
        "description": "kan användas till att bryga te på",
        "stock": 7
      }
    ]
  }
}
````
[↑ Back to top](#top)

## <a id="get-all-plants"></a> 'GET' - Get all plants

**URL**
`localhost:8080/search/allplants`

Get all the plants from the database in alphabetical order

**Example response**

```json
{
  "status": "Success",
  "message": "This is all the plants in the database",
  "data": [
    {
      "name": "Anisisop",
      "type": "perenn"
    },
    {
      "name": "Astilbe",
      "type": "perenn"
    },
    {
      "name": "Gulris",
      "type": "perenn"
    },
    {
      "name": "Lavendel",
      "type": "perenn"
    },
    {
      "name": "Pion",
      "type": "perenn"
    },
    {
      "name": "Ringblomma",
      "type": "annual"
    },(...more..)
    
}
````
[↑ Back to top](#top)

### <a id="exchange-offer"></a> 'POST' - Do an exchange offer + make 1 week response time ###

**URL:**
`localhost:8080/exchange/offer`

A user make an exchange offer to another user for exchange of plants.

**Example request (In postMan -> Body - raw - JSON:)**

```json
{
  "userNameSender": "Eva" ,
  "userNameReceiver": "Ebba",
  "validForDays": 7,
  "items": [
    {
      "plantId" : 16,
      "ownerUserName" : "Eva",
      "exchangeType": "OFFER"
    },
    {
      "plantId" : 12,
      "ownerUserName": "Ebba",
      "exchangeType": "WANT"
    }
  ]

}

 Example response in postman:

{
      "status": "success",
      "message": "A new offer got created",
      "data": {
          "userNameSender": "Eva",
          "plantRequested": "Temynta",
          "userNameReceiver": "Ebba",
          "plantOffered": "Ros",
          "status": "PENDING",
          "offerCreated": "2025-05-25 16:29:17",
          "expireAt": "2025-06-01 16:29:17"
      }
}
````
[↑ Back to top](#top)

### <a id="accept_or_cansel_offer"></a> 'PUT' - Accept or cancel an offer + stock should go down ###

**URL:**
`localhost:8080/exchange/reply`

Reply to an offer you get, by replying "yes" or "no" that will change status from pending to "Accepted" or "Canceled".
If yes, accept an offer, the stock on the plants should go down.

**Example request (In postMan -> Body - raw - JSON:)**

```json
{
  "userName": "Ebba",
  "offerId": 1,
  "replyToOffer": "yes"
}

 Example response in postman:

{
    "status": "Success",
    "message": "The status have been updated",
    "data": {
        "offerId": 1,
        "status": "accepted"
    }
}
````
[↑ Back to top](#top)

### <a id="list-exchange-offers"></a> 'GET' - list off all exchange offers and status ###

**URL:**
`localhost:8080/exchange/alloffers`

Get all exchange offers and their current status

**Example response**

```json
{
  "status": "success",
  "message": "This is a list of all th offers made",
  "data": [
    {
      "offerId": 1,
      "status": "ACCEPTED"
    },
    {
      "offerId": 2,
      "status": "PENDING"
    },
    {
      "offerId": 3,
      "status": "EXPIRED"
    },
    {
      "offerId": 4,
      "status": "EXPIRED"
    },
    {
      "offerId": 5,
      "status": "PENDING"
    },
    {
      "offerId": 9,
      "status": "PENDING"
    }
  ]
}
````
[↑ Back to top](#top)

### <a id="list-users-offers"></a> 'GET' - user should see a list off all exchange offers connected to them ###

**URL:**
`localhost:8080/exchange/userOffers/Ebba`

Get a users all exchange offers and their current status

**Example response**

```json
{
  "status": "Success",
  "message": "This is a list of all offers connected to: Ebba",
  "data": [
    {
      "exchangeId": 1,
      "status": "ACCEPTED",
      "exchangeYourPlant": "Temynta",
      "getPlant": "Solhat"
    },
    {
      "exchangeId": 3,
      "status": "PENDING",
      "exchangeYourPlant": "Temynta",
      "getPlant": "Ros"
    }
  ]
}
````
[↑ Back to top](#top)

### <a id="pagination"></a> 'GET' - Get a list av all users only showing 3 per page ###

**URL:**
`localhost:8080/users/all`

using pagination

**Example response**

```json
{
  "status": "Success",
  "message": "This is a list of all users, 3 per page",
  "data": {
    "content": [
      {
        "name": "eva svenson",
        "userName": "Eva",
        "email": "eva@email.com"
      },
      {
        "name": "ebba svenson",
        "userName": "Ebba",
        "email": "ebba@email.com"
      },
      {
        "name": "Karl Nilson",
        "userName": "kål",
        "email": "karl@email.com"
      }
    ],
    "pageable": {
      "pageNumber": 0,
      "pageSize": 3,
      "sort": {
        "empty": true,
        "sorted": false,
        "unsorted": true
      },
      "offset": 0,
      "paged": true,
      "unpaged": false
    },
    "last": false,
    "totalPages": 5,
    "totalElements": 13,
    "size": 3,
    "number": 0,
    "sort": {
      "empty": true,
      "sorted": false,
      "unsorted": true
    },
    "first": true,
    "numberOfElements": 3,
    "empty": false
  }
}
````
[↑ Back to top](#top)

### <a id="plants-by-name"></a> 'GET' - Get a list of plants by searching on plant name ###

**URL:**
`localhost:8080/search/byplantname/sunflower`

**URL:**
`localhost:8080/search/findplantbyname/sunflower`

same result, using two different ways

**Example response**

```json
[
  {
    "userName": "DaniellaSun",
    "city": "malmö",
    "available": 2
  },
  {
    "userName": "gunnarGubbe",
    "city": "malmö",
    "available": 5
  }
]
````
[↑ Back to top](#top)