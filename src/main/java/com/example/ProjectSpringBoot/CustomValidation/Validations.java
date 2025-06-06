package com.example.ProjectSpringBoot.CustomValidation;

import com.example.ProjectSpringBoot.Entities.UsersPlants;
import com.example.ProjectSpringBoot.Repository.UsersPlantsRepository;

public class Validations {

    private Validations(){} // Prevent instantiation

    //add defaulter of 7 days if user do not add any days
    public static Long resolveValidDays(Long days){
        return (days != null && days > 0) ? days : 7L;
    }

    public static void validateStockAvailable(Long stock){
        if(stock == null || stock <= 0){
            throw new RuntimeException("There are no plants to exchange");
        }
    }

    public static void reduceStockValidator(UsersPlantsRepository repository, Long userId, Long plantId){
        UsersPlants usersPlants = repository.findByUserIdAndPlantId(userId, plantId)
                .orElseThrow(()-> new RuntimeException("No plants in combination with that user found"));

        Long stock = usersPlants.getStock();
        validateStockAvailable(stock);

        usersPlants.setStock(stock -1);
        repository.save(usersPlants);
    }
}
