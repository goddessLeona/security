package com.example.ProjectSpringBoot.MappingDTO;

import com.example.ProjectSpringBoot.Entities.Plants;
import com.example.ProjectSpringBoot.ResponseDTO.GetAllPlantsResponseDTO;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class GetAllPlantsMapping {

    public List<GetAllPlantsResponseDTO> toResponseDTOList(List<Plants> plantEntity){

        List<GetAllPlantsResponseDTO> responseList = new ArrayList<>();

        for(Plants plant : plantEntity){
            GetAllPlantsResponseDTO dto = new GetAllPlantsResponseDTO();
            dto.setName(plant.getName());
            dto.setType(plant.getType());
            responseList.add(dto);
        }
        return responseList;
    }




}
