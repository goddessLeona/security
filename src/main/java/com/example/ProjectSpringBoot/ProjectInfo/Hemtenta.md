
### Hemtenta ###

## Hot1: SQL injection (20 poäng totalt) ##

### G-frågor (12 poäng) ###

1.1 Hotet och er implementation (8p)

* <mark>Förklara hur SQL injection fungerar mot REST APIs (3p)</mark>


  REST-API:et tar emot data från klienten, oftast i JSON-body eller som query-parametrar. 
  Vilket är en svag punkt mellan klienten och db och kan utgöra en ingångspunkt för en hackare.
  Om serverkoden bygger SQL-frågor genom att direkt sätta in denna data i query-strängen (utan parameterisering) 
  kan en utomstående lägga in skadlig SQL-kod. Detta kan ändra frågans logik, läsa ut känslig data eller till och med 
  radera tabeller.

  Ett bra skydd är att använda parameteriserade queries eller ORM-ramverk som JPA/Hibernate, 
  som automatiskt skyddar mot de flesta SQL-injections. Om man ändå skriver egna queries måste man se 
  till att använda placeholders (?) och binda variabler säkert istället för att slå ihop strängar.


* <mark>Visa kodexemple från era JPA repository-operation som skydar mot SQL injection (5p)</mark>

```
Jag har 3 olika exempel från mitt project på olika versioner av JPA skyd mot SQL injections

1. Här använder man den klasiska inbyggda JPA som inte kräver någon extra repository

//Get a list of all users
    public List<GetAllUsersRespondDTO> getAllUsersWhitOutPagination(){

        List <Users> users = usersRepository.findAll();

        return userMapper.toDTOList(users);
    }
    
2. Här låter man spring Data JPA generera query automatiskt från metod namn

//Search for plants by user
    public SearchPlantsByUserResponseDTO searchByUser (SearchPlantsByUserReqestDTO requestDTO){

        String userName = requestDTO.getUserName();
        List<UsersPlants> entities = usersPlantsRepository.findByUserUserName(userName);
        return searchPlantsByUserMapping.toResponseDTO(entities);

    }
    
    List<UsersPlants> findByUserUserName(String userName);    

3. 
Skriva egen query med @uery ,Säker mot SQL injections men lättare att göra mistag

// find a user by last name
    public List<Users> findUserByLastName(FindUserByLastNameRequestDTO userDto){

        return usersRepository.findByLastNameContainingIgnoreCase(userDto.getLastName());
    }

@Query(value = "SELECT * FROM users WHERE LOWER(last_name) LIKE LOWER(CONCAT('%', :lastName, '%'))", nativeQuery = true)
    List<Users> findByLastNameContainingIgnoreCase(@Param("lastName") String lastName);
    
    
````


1.2 Skyddsmekanismen(4p)

* <mark>Förklara hur JPA/Hibernate förhindrar SQL injections med prepared statements</mark>


  JPA/Hibernate använder prepared statements bakom kulisserna när den skickar SQL-frågor.
  Användarens inmatning blir då separerad från själva SQL-strukturen.
  Det gör att en angripares inmatning inte kan ändra SQL-logiken,
  vilket effektivt skyddar mot SQL-injection.
  Detta är säkrare än att bygga SQL-frågor med strängar och variabler,
  eftersom sådana kan manipuleras manuellt.

### VG-frågor(8 poäng) ###

1.3 Avancerad säkerhet (8p)

* <mark>Visa @Valid-annotation och input-validering från ert project(4p)</mark>

```

// Från min AddNewUserRequestDTO.java där jag har lagt till valederingsannotationer på alla inputs
public class AddNewUserRequestDTO {

    @NotBlank(message = "First name is required")
    @Size(max =50, message = "First name can not be longer than 50 characters")
    @OnlyText(message="First name can not contain nr")
    private String first_name;

    @NotBlank(message = "Last name is required")
    @Size(max =50, message = "Last name can not be longer than 50 characters")
    @OnlyText(message="Last name can not contain nr")
    private String last_name;

    @NotBlank(message = "email is required")
    @UniqueEmail
    @Size(max =100, message = "Please use an email that do not exceed 100 characters")
    @Email(message = "must be a valid email")
    @Pattern(regexp = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$",
            message = "Email must be a valid format (e.g. test@example.com)")
    private String email;

    @NotBlank(message= "Username is required")
    @UniqueUserName
    @Size(min =3, max= 50, message = "Username must be between 3 and 50 characters")
    private String userName;

    @NotBlank
    @Size(min = 8, max= 50, message = "Password must be between 8 and 50 characters long")
    @Pattern(regexp = "^(?=.*[A-Z])(?=.*\\d).*$",
    message = "Have to contain at least one uppercase letter and one digit")
    private String password;

    @NotBlank(message = "city is required")
    @OnlyText(message="Name of city can not contain any numbers")
    @Size(max =50, message = "Name of city can not be longer than 50 characters")
    private String city;

    @NotBlank(message = "state is required")
    @Size(max =50, message = "The state name can not be longer than 50 characters")
    @OnlyText
    private String state;
  
// Från min UsersController.java addNewUser har jag @Valid och BindingResults för de customgjorde valederingsannotationerna

     //add/create a new user in the db
    @PostMapping("/addNewUser")
    public ResponseEntity<ApiResponse<AddNewUserResponsDTO>> addNewUser(
            @RequestBody @Valid AddNewUserRequestDTO userDTO,
            BindingResult result,
            HttpServletRequest request){

        if(result.hasErrors()){
            // Skapa fältspecifika fel till att använda till frontend
            Map<String, String> fieldErrors = result.getFieldErrors().stream()
                    .collect(Collectors.toMap(
                            FieldError::getField,
                            FieldError::getDefaultMessage,
                            (existing, replacement) -> existing + " | " + replacement // Hantera flera fel på samma fält
                    ));

            //strukturerad logg för validationsexcetion (validations error in input frontend)
            logger.warn("event=register status=validation_fail user={} ip{} fieldError={}",
                    userDTO.getUserName(),
                    request.getRemoteAddr(),
                    fieldErrors);


            ApiResponse<AddNewUserResponsDTO> errorResponse = new ApiResponse<>(
                    "error",
                    "Validation failed, please check your input and try again.",
                    null
            );

            errorResponse.setFieldErrors(fieldErrors);

            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(errorResponse);
        }

```

* Beskriv hur ni konfigurerat databas-användare med begränsade rättigheter (4p)

------------------------------------------------------------------------
## Hot 2: Trasig autentication (30 poäng totalt) ##

### G-frågor (18 poäng) ###

2.1 Hotet och lösenordssäkerhet (10p)

* <mark>Beskriv autentiseringsproblem som kan drabba REST APIs (4p)</mark>


  Om REST-API-endpoints inte kräver lösenord, token eller annan autentisering kan vem som 
  helst anropa dem och få åtkomst till känslig data.


  <b>Brute-force-attacker:</b> Utan begränsningar på inloggningsförsök kan angripare testa många lösenord automatiskt 
  tills de lyckas logga in.


  <b>Insecure Direct Object References (IDOR):</b> Om API:et inte kontrollerar åtkomst korrekt kan en användare 
  komma åt en annan användares data genom att manipulera URL-parametrar eller ID:n.


  <b>Ingen TimeOut:</b> Kan ge evig åtkomts till någons konto. (loga altid ut om du är på någon annans dator)

* <mark>Visa kodexempel på BCrypt-hashing och lösenordsvalidering (6p)</mark>

````json

1.
// jag la till en passwordsEncoder i min SecurityConfig.java:
// Detta gör att lösenordet aldrig sparas i klartext.

@Bean
public PasswordEncoder passwordEncoder(){
  return new BCryptPasswordEncoder();
}

2.
//I min UserService.java addNewUser
//Blir nu alla nya användares lösenord sparade som hashade strängar:

//hash the password before saving
user.setPassword(passwordEncoder.encode(user.getPassword()));

3.
// För lösenordsvalidering använde jag mig av Spring Securitys inbyggda AuthenticationManager
// som användersamma PasswordEncoder för att jämnföra inloggat lösenord med hashade versionen i databasen

@Bean
public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception{
return configuration.getAuthenticationManager();
}

````

2.2 Session-baserad autentisering (8p)


* <mark>Förklara hur sessions fungerar för ert API och vad som händer vid inloggning</mark>
![session.drawio.png](session.drawio.png)

### VG-frågor (12 poäng) ###

2.3 JWT implementation (12p)

* Visa kod för JWT-generering och validering (8p)


* <mark>Förklara fördelarna med stateless authentication för REST APIs (4p)</mark>


Eftersom inga sessioner lagras i serverns minne kan servern hantera fler förfrågningar mer effektivt.
Det minskar risken för minnesläckor och gör applikationen mer skalbar.
Dessutom fungerar denna lösning bra när både webb- och mobilklienter använder samma API, 
eftersom varje klient bara behöver skicka sin token i varje request.

----------------------------------------------------------------------------------
## Hot 3: Trasig auktorisering (30 poäng totalt) ##

### G-frågor (18 poäng) ###

3.1 Hotet och rollbaserad säkerhet (12p)


* <mark>Beskriv privilege escalation i APIs med exempel (4p)</mark>

  Privilege escalation uppstår när en användare med begränsade rättigheter lyckas få tillgång till 
  funktioner eller data som de normalt inte ska kunna använda.

  ex.:
  En vanlig användare kan anropa ett admin endpoint, t.ex. admin/delite/users/5, 
  och radera andra användare eftersom API:et saknar korrekt rollkontroll.


* <mark>Visa er Spring Security konfiguration för endpoint-skydd baserat på roller (8p)</mark>

````
@Bean
    public SecurityFilterChain filterChain (HttpSecurity http) throws Exception {

        http

                .cors(Customizer.withDefaults())

                .authorizeHttpRequests(authz -> authz
                        .requestMatchers(  "/users/addNewUser","/","/search/city/{city}", "index.html",
                                "/csrf-token", "/css/**","/js/**","/images/**","/error","/error/**").permitAll()

                        // Tillgänglia endpoints enbart för users med ROLE_ADMIN
                        .requestMatchers("/adminDash.html","/users/all").hasRole("ADMIN")

                        // Tillgänglia endpoints enbart för users med ROLE_USER
                        .requestMatchers("/dash.html","/users/me", "/users/my-plants","/users/me-upload-plant",
                                "/search/byplantname2/{plantName}","/exchange/offer", "/exchange/reply", "/exchange/userOffers/{userName}",
                                "/users/all2", "/search/username/{username}").hasRole("USER")

                        .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                        .anyRequest().denyAll()
                 )

````

3.2 HTTP-statuskoder (6p)

* <mark>Förklara skillnaden mellan 401 och 403, ge exempel från ert API</mark>


  401 – Unauthorized <br>
  Betyder att användaren inte är autentiserad.
  Exempel i vårt API: Om en oinloggad användare försöker hämta /users/me returneras 401 
  – i mitt fall skickas användaren tillbaka till index.html (startsidan).


  403-forbidden: Någon försöker komma åt något de inte har rätt till förexempel om du är inlogad med ROLE_USER och 
  är på dash.html men manuelt skriver in adminDash.html så blir du skickad till 403 
  eftersom din role inte har tillgång till de sidorna. ( kollas genom AccessDeniedHandler)
  

### VG-frågor (12 poäng) ###
3.3 Metodsäkerhet (8p)

* <mark>Visa @PreAuthorize-annotationer från era service-klasser</mark>

````json
//userService.java
//skyddar metoden och ser till att bara användare som är inloggade och har ROLE_USER får anropa den.

//Get a list of all users
    @PreAuthorize("hasRole('USER')")
    public List<GetAllUsersRespondDTO> getAllUsersWhitOutPagination(){

        List <Users> users = usersRepository.findAll();

        return userMapper.toDTOList(users);
    }
````


3.4 Objektbaserad säkerhet (4p)

* <mark>Hur implementerar ni att User A inte kan komma åt User B:s data?</mark>


@PreAuthorize"#id == authentication.principal.id" - gör så att enbart den inloggade användaren får
tillgång till deras profil och ingen annan. (Jämför det begärda id:t med det inloggade användarens id.)

//userService.java
````json
// get profile about a user by user id
    @PreAuthorize("#id == authentication.principal.id")
    public UserProfileDTO getUserProfile(Long id){
        Users user = usersRepository.findById(id)
                .orElseThrow(()-> new RuntimeException("User not found with id " + id));

        UserProfileDTO dto = new UserProfileDTO();
        dto.setId(user.getId());
        dto.setUsername(user.getUserName());
        dto.setRoles(user.getRoles().stream()
                .map(Role::getRole)
                .collect(Collectors.toList())
        );

        return dto;
    }
````
---------------------------------------------------------------------------------------
## Hot 4: Exponering av känslig data (12 poäng totalt) ##

### G-frågor (8 poäng) ###

4.1 Dataskydd (8p)

* <mark>Förklara vilka typer av känslig data som kan läcka via APIs (2p)</mark>

  person information som man inte vill att obehörig ska få tag på som person nummer, lösenord eller telefon nr  


* <mark>Visa hur ni använder DTOs för att filtrera känslig data från API-responses (6p)</mark>

````json

//min response DTO visar bara:

public class UserProfileDTO {

  private long id;
  private String username;
  private List<String> roles;

  // enbart id,username,role skickas till frontend
  // inte förnam,efternam,email,passord som finns i user entitie
  

````

### VG-frågor (4 poäng) ###
4.2 Avancerad datakryptering (4p)

* Visa implementation av kryptering av känslig data utöver lösenord

## Hot 5: Säkerhetskonfigurationsfel (8 poäng totalt) ##

### G-frågor (4 poäng) ###
5.1 Spring Security konfiguration (4p)

* <mark>Visa er SecurityConfiguration-klass och förklara vilka endpoints som är öppna vs skyddade</mark>

´´´

@Bean
public SecurityFilterChain filterChain (HttpSecurity http) throws Exception {

        http
                .exceptionHandling(exception -> exception
                        .accessDeniedHandler(accessDeniedHandler())) //403

                .cors(Customizer.withDefaults())

                .authorizeHttpRequests(authz -> authz
                        //här är alla mina endpoints som är ÖPPEN för alla users
                        .requestMatchers(  "/users/addNewUser","/","/search/city/{city}", "index.html",
                                "/csrf-token", "/css/**","/js/**","/images/**","/error","/error/**").permitAll()

                        //dessa endpponts är SKYDADE bara öppna för användare med ROLE_ADMIN
                        .requestMatchers("/adminDash.html","/users/all").hasRole("ADMIN")

                        //dessa endpponts är SKYDDADE bara öppna för användare med ROLE_USER
                        .requestMatchers("/dash.html","/users/me", "/users/my-plants","/users/me-upload-plant",
                                "/search/byplantname2/{plantName}","/exchange/offer", "/exchange/reply", "/exchange/userOffers/{userName}",
                                "/users/all2", "/search/username/{username}").hasRole("USER")

                        //Endpoints för felhantering ÖPPNA för alla
                        .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()

                        //Alla andra request okontrollerade (ÖPPNA)
                        .anyRequest().permitAll()
                )

´´´

### VG-frågor (4 poäng) ###

5.2 Avancerad konfiguration (4p)

<mark>Visa implementation av antingen säkra HTTP-headers ELLER rate limiting (välj ett)</mark>

I min securityConfig la jag till säkerhetsheader med frameOption, som skydar mot clickjacking.
Men tyvärr så fungerar moderna XSS-skydd (CSP,HST,X-XSS) bara i production med HTTPS, 
men inte med min localhost.

```
.headers(headers -> headers
// hindrar att sidan bäddas in i <iframe> på ett annat domän (skydar mot cklickjacking)
.frameOptions(frameOptions -> frameOptions.sameOrigin()))
````


------------------------------------------------------------------------------------------

