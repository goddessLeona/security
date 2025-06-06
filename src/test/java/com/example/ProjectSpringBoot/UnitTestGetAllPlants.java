package com.example.ProjectSpringBoot;

import com.example.ProjectSpringBoot.Entities.Plants;
import com.example.ProjectSpringBoot.MappingDTO.GetAllPlantsMapping;
import com.example.ProjectSpringBoot.MappingDTO.SearchPlantsByCityMappingDTO;
import com.example.ProjectSpringBoot.MappingDTO.SearchPlantsByUserMapping;
import com.example.ProjectSpringBoot.Repository.PlantRepository;
import com.example.ProjectSpringBoot.Repository.UsersPlantsRepository;
import com.example.ProjectSpringBoot.ResponseDTO.GetAllPlantsResponseDTO;
import com.example.ProjectSpringBoot.Service.PlantSearchService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.*;

public class UnitTestGetAllPlants {

    @Mock
    private PlantRepository mockPlantRepository;

    @Mock
    private GetAllPlantsMapping mockMapping;

    //Unused, but required for constructor:
    @Mock
    private UsersPlantsRepository mockUsersPlantsRepository;

    @Mock
    private SearchPlantsByCityMappingDTO mockCityMapping;

    @Mock
    private SearchPlantsByUserMapping mockUserMapping;

    @InjectMocks
    private PlantSearchService service;

    @BeforeEach
    void setUp(){
        MockitoAnnotations.openMocks(this);
    }

    @Test
    public void testGetAllPlants(){

        //Arrange

        List<Plants> mockPlants = Arrays.asList(
                new Plants(1L,"Sunflower", "annual"),
                new Plants(2L,"Rose","perenn")
        );

        List<GetAllPlantsResponseDTO> mockResponseDTOs = Arrays.asList(
                new GetAllPlantsResponseDTO("Sunflower", "annual"),
                new GetAllPlantsResponseDTO( "Rose", "perenn")
        );

        when(mockPlantRepository.findAll()).thenReturn(mockPlants);
        when(mockMapping.toResponseDTOList(anyList())).thenReturn(mockResponseDTOs);

        //Act

        List<GetAllPlantsResponseDTO> result = service.getAllPlants();

        //assert

        //black-box check
        assertEquals(2,result.size());
        assertEquals("Sunflower",result.get(0).getName());
        assertEquals("annual",result.get(0).getType());
        assertEquals("Rose",result.get(1).getName());
        assertEquals("perenn",result.get(1).getType());

        //check how service behave internally, before mapping
        @SuppressWarnings("unchecked")
        ArgumentCaptor<List<Plants>> captor = ArgumentCaptor.forClass(List.class);
        verify(mockMapping).toResponseDTOList(captor.capture());

        //Verify the plants were sorted alphabetically before mapping
        List<Plants> sortedList = captor.getValue();
        assertEquals("Rose",sortedList.get(0).getName());
        assertEquals("Sunflower", sortedList.get(1).getName());

        verify(mockPlantRepository,times(1)).findAll();
        verify(mockMapping,times(1)).toResponseDTOList(anyList());


    }
}
