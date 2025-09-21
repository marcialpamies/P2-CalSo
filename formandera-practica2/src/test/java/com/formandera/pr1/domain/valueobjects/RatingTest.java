package com.formandera.pr1.domain.valueobjects;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.api.Test;

class RatingTest {

	//Pruebas parametrizadas con valores promedio de ejemplo dentro y fuera de rango (completar)
	
	@ParameterizedTest
    @CsvSource({
            "4.21,true",
            "3.0,true",
            "2.1,true",
            "1.9,true"
    })
    void test_given_values_between_limits_rating_when_create_then_rating_is_valid(double input){

            assertTrue(Rating.of(input).asDouble()>=0 && Rating.of(input).asDouble()<=5.0);

    }

	// Proponer más casos de prueba que cubran los valores que se encuentran 
	// alrededor de los valores límite de los rating permitidos 
	
	@Test
    void test_given_rating_equals_zeroDotzero_when_create_then_rating_is_valid(double input, boolean valid){
		fail("not implemented yet");
	}
	
	@ParameterizedTest
    @CsvSource({
            
    })
    void test_given_rating_lower_than_zero_when_create_then_throw_exception(double input, boolean valid){
		fail("not implemented yet");
	}
	
	@Test
    void test_given_rating_equals_five_when_create_then_rating_is_valid(double input, boolean valid){
		fail("not implemented yet");
	}
	
	@ParameterizedTest
    @CsvSource({
            
    })
    void test_given_rating_greater_than_five_when_create_then_throw_exception(double input, boolean valid){
		fail("not implemented yet");
	}
	
}
